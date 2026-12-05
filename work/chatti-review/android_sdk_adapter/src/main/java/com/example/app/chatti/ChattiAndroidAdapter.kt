package com.example.app.chatti

import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.ServerSocket
import java.net.Socket
import java.net.URL
import java.util.UUID
import java.util.concurrent.Executors
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject

class ChattiAndroidAdapter(
    private val chattiBaseUrl: String,
    private val phoneCallbackBaseUrl: String,
    private val appName: String = "android_sdk_app",
    private val downloadDir: File,
    private val activeModelProvider: ActiveHostModelProvider,
    private val onPeerHandoffReceived: (envelope: JSONObject, downloadedFiles: Map<String, File>) -> JSONObject?
) {
    private var serverSocket: ServerSocket? = null
    private val pool = Executors.newCachedThreadPool()

    fun startCallbackServer(port: Int = 9105) {
        if (serverSocket != null) return
        val ss = ServerSocket(port)
        serverSocket = ss
        pool.execute {
            while (!ss.isClosed) {
                try {
                    val client = ss.accept()
                    pool.execute { handleClientSocket(client) }
                } catch (_: Exception) {
                    if (ss.isClosed) break
                }
            }
        }
    }

    fun stopCallbackServer() {
        serverSocket?.close()
        serverSocket = null
        pool.shutdownNow()
    }

    fun sendWorkPacket(
        prompt: String,
        engine: String? = null,
        inputs: JSONObject = JSONObject(),
        formats: List<String> = emptyList(),
        baseFilename: String? = null,
        autoHandoffBackToPhone: Boolean = true
    ): JSONObject {
        val base = phoneCallbackBaseUrl.trimEnd('/')
        val context = JSONObject().apply {
            put("model_callback_url", "$base/v1/model/complete")
            if (autoHandoffBackToPhone) {
                put("handoff_to_peer", appName)
                put("handoff_callback_url", "$base/v1/peer/handoff")
                put("handoff_task_type", "deliver_to_phone")
                put("handoff_instruction", "Deliver verified artifacts to $appName")
            }
        }
        val packet = JSONObject().apply {
            put("packet_id", "pkt_${UUID.randomUUID().toString().take(12)}")
            put("correlation_id", "corr_${UUID.randomUUID().toString().take(12)}")
            put("source_app", appName)
            put("target_app", "chatti")
            put("prompt", prompt)
            put("engine", engine ?: JSONObject.NULL)
            put("inputs", inputs)
            put("source_files", JSONArray())
            put("output_dir", "exports")
            put("base_filename", baseFilename ?: JSONObject.NULL)
            put("formats", JSONArray(formats))
            put("context", context)
        }
        val response = postJson("${chattiBaseUrl.trimEnd('/')}/v1/packet", packet)
        downloadArtifactsFromResponse(response)
        return response
    }

    fun handoffToChatti(taskType: String, instruction: String, payload: JSONObject): JSONObject {
        val base = phoneCallbackBaseUrl.trimEnd('/')
        val ctx = payload.optJSONObject("context") ?: JSONObject()
        ctx.put("model_callback_url", "$base/v1/model/complete")
        payload.put("context", ctx)
        val envelope = JSONObject().apply {
            put("handoff_id", "ho_${UUID.randomUUID().toString().take(12)}")
            put("correlation_id", "corr_${UUID.randomUUID().toString().take(12)}")
            put("direction", "to_chatti")
            put("from_app", appName)
            put("to_app", "chatti")
            put("task_type", taskType)
            put("instruction", instruction)
            put("payload", payload)
        }
        return postJson("${chattiBaseUrl.trimEnd('/')}/v1/handoff", envelope)
    }

    private fun downloadArtifactsFromResponse(response: JSONObject): Map<String, File> {
        downloadDir.mkdirs()
        val artifacts = response.optJSONObject("artifacts") ?: return emptyMap()
        val saved = mutableMapOf<String, File>()
        val keys = artifacts.keys()
        while (keys.hasNext()) {
            val fmt = keys.next()
            val item = artifacts.optJSONObject(fmt) ?: continue
            val endpoint = item.optString("download_endpoint", "")
            val rawPath = item.optString("path", "deliverable.$fmt")
            if (endpoint.isNotEmpty()) {
                val outFile = File(downloadDir, File(rawPath).name)
                downloadFile("${chattiBaseUrl.trimEnd('/')}$endpoint", outFile)
                saved[fmt] = outFile
            }
        }
        return saved
    }

    private fun handleClientSocket(socket: Socket) {
        socket.use { sock ->
            val input = BufferedInputStream(sock.getInputStream())
            val output = BufferedOutputStream(sock.getOutputStream())
            val headerBytes = ByteArrayOutputStream()
            var prev = -1
            var crlfCount = 0
            while (true) {
                val b = input.read()
                if (b == -1) return
                headerBytes.write(b)
                if (prev == '\r'.code && b == '\n'.code) {
                    crlfCount++
                    if (crlfCount == 2) break
                } else if (b != '\r'.code) {
                    crlfCount = 0
                }
                prev = b
            }
            val headerLines = headerBytes.toString("UTF-8").split("\r\n")
            val parts = (headerLines.firstOrNull() ?: return).split(" ")
            val method = parts.getOrElse(0) { "" }
            val path = parts.getOrElse(1) { "" }
            val contentLength = headerLines.firstOrNull { it.startsWith("Content-Length:", true) }?.substringAfter(":")?.trim()?.toIntOrNull() ?: 0
            val bodyBytes = ByteArray(contentLength)
            var offset = 0
            while (offset < contentLength) {
                val read = input.read(bodyBytes, offset, contentLength - offset)
                if (read == -1) break
                offset += read
            }
            val bodyJson = if (bodyBytes.isNotEmpty()) JSONObject(String(bodyBytes, Charsets.UTF_8)) else JSONObject()
            val responseJson = when {
                method == "POST" && path == "/v1/model/complete" -> handleModelComplete(bodyJson)
                method == "POST" && path == "/v1/peer/handoff" -> handlePeerHandoff(bodyJson)
                else -> JSONObject().put("error", "not_found")
            }
            val rawResp = responseJson.toString().toByteArray(Charsets.UTF_8)
            val statusLine = if (responseJson.optString("error") == "not_found") "HTTP/1.1 404 Not Found" else "HTTP/1.1 200 OK"
            val headers = "$statusLine\r\nContent-Type: application/json\r\nContent-Length: ${rawResp.size}\r\nConnection: close\r\n\r\n"
            output.write(headers.toByteArray(Charsets.UTF_8))
            output.write(rawResp)
            output.flush()
        }
    }

    private fun handleModelComplete(req: JSONObject): JSONObject {
        val requestId = req.optString("request_id")
        return try {
            val result = runBlocking {
                activeModelProvider.generateForChatti(
                    systemPrompt = req.optString("system_prompt", ""),
                    userPrompt = req.optString("user_prompt", ""),
                    jsonSchema = req.optJSONObject("json_schema"),
                    temperature = req.optDouble("temperature", 0.2),
                    maxTokens = req.optInt("max_tokens", 2048)
                )
            }
            JSONObject().apply {
                put("request_id", requestId)
                put("provider", result.provider)
                put("model", result.model)
                put("content", result.content)
                put("parsed_json", result.parsedJson ?: JSONObject.NULL)
                put("error", JSONObject.NULL)
            }
        } catch (e: Exception) {
            JSONObject().apply {
                put("request_id", requestId)
                put("provider", "android_host")
                put("model", "error")
                put("content", "")
                put("error", e.message ?: "Model execution failed")
            }
        }
    }

    private fun handlePeerHandoff(envelope: JSONObject): JSONObject {
        val handoffId = envelope.optString("handoff_id")
        val correlationId = envelope.optString("correlation_id")
        return try {
            val chattiResult = envelope.optJSONObject("payload")?.optJSONObject("chatti_result") ?: JSONObject()
            val files = downloadArtifactsFromResponse(chattiResult)
            val followUpPacket = onPeerHandoffReceived(envelope, files)
            JSONObject().apply {
                put("handoff_id", handoffId)
                put("correlation_id", correlationId)
                put("responder_app", appName)
                put("status", "completed")
                put("outputs", JSONObject().put("saved_files", JSONArray(files.values.map { it.absolutePath })))
                put("artifacts", envelope.optJSONObject("artifacts") ?: JSONObject())
                put("follow_up_packet", followUpPacket ?: JSONObject.NULL)
                put("error", JSONObject.NULL)
            }
        } catch (e: Exception) {
            JSONObject().apply {
                put("handoff_id", handoffId)
                put("correlation_id", correlationId)
                put("responder_app", appName)
                put("status", "failed")
                put("outputs", JSONObject())
                put("artifacts", JSONObject())
                put("error", e.message ?: "Peer handoff failed")
            }
        }
    }

    private fun postJson(urlStr: String, body: JSONObject): JSONObject {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15_000
            readTimeout = 60_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
        }
        conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
        val stream: InputStream = if (conn.responseCode in 200..299) conn.inputStream else conn.errorStream
        val text = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        conn.disconnect()
        return JSONObject(text)
    }

    private fun downloadFile(urlStr: String, destination: File) {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15_000
            readTimeout = 60_000
        }
        conn.inputStream.use { input -> destination.outputStream().use { out -> input.copyTo(out) } }
        conn.disconnect()
    }
}
