package com.nova.agent

import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.MultiFormatReader
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeWriter
import java.awt.image.BufferedImage
import java.io.File
import java.io.InputStream
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.security.MessageDigest
import java.util.Base64

/**
 * Vc102LinkFixture — host proof for vc102, the connection
 * (owner order 2026-11-19 15:58 EST, by card tap after the
 * vc73 no-link position was put to him plainly: "Build a real
 * Tailscale connection into Nova"; he enters NOTHING, 15:59
 * EST; pairing is BY QR CODE, 16:00 EST).
 *
 * Drives the production pure/network seam of NovaLink against
 * the protocol of record (the IDE tree's bridge record —
 * INSPECTION-AND-DESIGN §§2–4):
 *
 *  - the NOVA1- parser: a valid code yields exactly its
 *    v/h/p/s; truncated / wrong-version / missing-field /
 *    garbage codes refuse (ok=false); the parser is pure —
 *    repeat calls give identical results, nothing is stored;
 *  - secretHashHex matches known SHA-256 test vectors;
 *  - healthOk / isHelloFrame read the record's shapes: the
 *    /health body {"ok":true,…} and the server's hello frame
 *    {type:"hello", text};
 *  - reachability: a fixture ServerSocket answering
 *    GET /health probes reachable; a dead port probes
 *    not-reachable with a named stage; an unresolvable host
 *    probes not-reachable with the stage naming resolution;
 *  - the WebSocket handshake: a fixture server performing
 *    the RFC 6455 accept and checking the
 *    x-nova-secret-hash header — the correct hash connects
 *    and receives the hello frame; a wrong hash is refused
 *    (HTTP 403) with the refusal named;
 *  - no burned-in target: NovaLink.kt carries no 100.x dial
 *    literal, and (vc118 amendment, owner order 2026-11-20,
 *    Track C F-C5) NO shipped candidate at all: the
 *    CANDIDATE_NAME constant is deleted, endpointHost() is
 *    "" while unpaired, and runCheck returns the NOT_PAIRED
 *    outcome before any resolution or probe — pairing is
 *    the only source of a target name. (The pairing-code
 *    cases below still use a sample host name as payload
 *    DATA: a code may carry any host, and that stays
 *    legitimate.)
 *  - ZXing round-trip: a generated QR of a sample NOVA1-
 *    string decodes back to the identical string (the
 *    vendored ZXing core the scanner stands on).
 *
 * Usage: Vc102LinkFixture <tempdir> <treeRoot>
 */
object Vc102LinkFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else {
            failures++
            println("FAIL $name")
        }
    }

    private fun b64url(text: String): String =
        Base64.getUrlEncoder().withoutPadding()
            .encodeToString(text.toByteArray(Charsets.UTF_8))

    private fun pairingCode(v: Int, h: String, p: Int, s: String): String =
        "NOVA1-" + b64url("{\"v\":$v,\"h\":\"$h\",\"p\":$p,\"s\":\"$s\"}")

    /** Read an HTTP head (request or response) up to CRLFCRLF. */
    private fun readHttpHead(input: InputStream): String {
        val out = StringBuilder()
        var matched = 0
        val terminator = "\r\n\r\n"
        while (true) {
            val b = input.read()
            if (b < 0) break
            val c = b.toChar()
            out.append(c)
            matched = if (c == terminator[matched]) matched + 1 else if (c == '\r') 1 else 0
            if (matched == 4) break
        }
        return out.toString()
    }

    private fun serveOnce(server: ServerSocket, handler: (Socket) -> Unit) {
        val t = Thread {
            try {
                server.accept().use { sock ->
                    sock.soTimeout = 15000
                    handler(sock)
                }
            } catch (e: Exception) {
                // A fixture-side failure surfaces as the client
                // check failing, never as a hang.
            }
        }
        t.isDaemon = true
        t.start()
    }

    private fun loopbackServer(): ServerSocket {
        val s = ServerSocket()
        s.bind(InetSocketAddress("127.0.0.1", 0))
        s.soTimeout = 20000
        return s
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args.getOrElse(1) { args.getOrElse(0) { "." } })
        val secret = "fixture-secret-0123456789abcdef"

        // ---------- (a) the NOVA1- parser ----------
        val code = pairingCode(1, "desktop-tsl2l30", 17655, secret)
        val parsed = NovaLink.parsePairingCode(code)
        check(
            "vc102 link: parser — a valid NOVA1- code yields exactly its h/p/s",
            parsed.ok && parsed.host == "desktop-tsl2l30" && parsed.port == 17655 && parsed.secret == secret
        )
        val parsedAgain = NovaLink.parsePairingCode(code)
        check(
            "vc102 link: parser is pure — repeat calls give identical results (nothing stored)",
            parsedAgain.ok && parsedAgain.host == parsed.host && parsedAgain.port == parsed.port &&
                parsedAgain.secret == parsed.secret && parsedAgain.reason == parsed.reason
        )
        check(
            "vc102 link: parser — a truncated code refuses",
            !NovaLink.parsePairingCode(code.dropLast(8)).ok
        )
        check(
            "vc102 link: parser — a wrong-version code refuses",
            !NovaLink.parsePairingCode(pairingCode(2, "desktop-tsl2l30", 17655, secret)).ok
        )
        check(
            "vc102 link: parser — a missing-field code refuses (no secret)",
            !NovaLink.parsePairingCode("NOVA1-" + b64url("{\"v\":1,\"h\":\"desktop-tsl2l30\",\"p\":17655}")).ok
        )
        check(
            "vc102 link: parser — garbage refuses",
            !NovaLink.parsePairingCode("not a pairing code").ok &&
                !NovaLink.parsePairingCode("NOVA1-!!!").ok &&
                !NovaLink.parsePairingCode("").ok
        )

        // ---------- (b) secretHashHex: SHA-256 test vectors ----------
        check(
            "vc102 link: secretHashHex(\"abc\") is the SHA-256 vector",
            NovaLink.secretHashHex("abc") == "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"
        )
        check(
            "vc102 link: secretHashHex(quick-brown-fox) is the SHA-256 vector",
            NovaLink.secretHashHex("The quick brown fox jumps over the lazy dog") ==
                "d7a8fbb307d7809469ca9abcb0082e4f8d5651e46d3cdb762d02d0bf37c9e592"
        )

        // ---------- (c) the record's shapes ----------
        check(
            "vc102 link: healthOk — {\"ok\":true,…} is healthy",
            NovaLink.healthOk("{\"ok\":true,\"clients\":0,\"roads\":[]}")
        )
        check(
            "vc102 link: healthOk — {\"ok\":false} and garbage are not healthy",
            !NovaLink.healthOk("{\"ok\":false}") && !NovaLink.healthOk("not json")
        )
        check(
            "vc102 link: isHelloFrame — the record's hello shape is a hello",
            NovaLink.isHelloFrame("{\"type\":\"hello\",\"text\":\"Nova live stream connected (tunnel road). PC job steps will arrive here as they happen.\"}")
        )
        check(
            "vc102 link: isHelloFrame — other JSON and garbage are not hellos",
            !NovaLink.isHelloFrame("{\"type\":\"step\",\"text\":\"working\"}") && !NovaLink.isHelloFrame("not json")
        )

        // ---------- (d) reachability ----------
        val healthServer = loopbackServer()
        serveOnce(healthServer) { sock ->
            readHttpHead(sock.getInputStream())
            val body = "{\"ok\":true}".toByteArray(Charsets.UTF_8)
            val out = sock.getOutputStream()
            out.write(
                "HTTP/1.1 200 OK\r\nContent-Type: application/json\r\nContent-Length: ${body.size}\r\nConnection: close\r\n\r\n"
                    .toByteArray(Charsets.US_ASCII)
            )
            out.write(body)
            out.flush()
        }
        val healthPort = healthServer.localPort
        val probeOk = NovaLink.probeHealth("127.0.0.1", healthPort, 5000)
        check("vc102 link: probeHealth — a fixture /health endpoint probes reachable", probeOk.ok)
        healthServer.close()

        val deadSocket = loopbackServer()
        val deadPort = deadSocket.localPort
        deadSocket.close()
        val probeDead = NovaLink.probeHealth("127.0.0.1", deadPort, 3000)
        check(
            "vc102 link: probeHealth — a dead port probes not-reachable with a named stage (no fake green)",
            !probeDead.ok && probeDead.stage.isNotBlank()
        )
        val probeNoHost = NovaLink.probeHealth("vc102-no-such-host.invalid", 17655, 5000)
        val noHostText = (probeNoHost.stage + " " + probeNoHost.detail).lowercase()
        check(
            "vc102 link: probeHealth — an unresolvable host probes not-reachable, stage naming resolution",
            !probeNoHost.ok &&
                listOf("resol", "dns", "lookup", "unknown host", "no such host", "unresolvable").any { it in noHostText }
        )

        // ---------- (e) the WebSocket handshake ----------
        val hash = NovaLink.secretHashHex(secret)
        val helloText = "{\"type\":\"hello\",\"text\":\"Nova live stream connected (fixture road).\"}"
        fun wsServe(server: ServerSocket) {
            serveOnce(server) { sock ->
                val head = readHttpHead(sock.getInputStream())
                fun header(name: String): String? =
                    head.lines().firstOrNull { it.startsWith(name, ignoreCase = true) }
                        ?.substringAfter(':')?.trim()
                val out = sock.getOutputStream()
                val presented = header("x-nova-secret-hash")
                if (presented == null || !presented.equals(hash, ignoreCase = true)) {
                    out.write("HTTP/1.1 403 Forbidden\r\nContent-Length: 0\r\nConnection: close\r\n\r\n".toByteArray(Charsets.US_ASCII))
                    out.flush()
                } else {
                    val key = header("Sec-WebSocket-Key") ?: ""
                    val accept = Base64.getEncoder().encodeToString(
                        MessageDigest.getInstance("SHA-1")
                            .digest((key + "258EAFA5-E914-47DA-95CA-C5AB0DC85B11").toByteArray(Charsets.US_ASCII))
                    )
                    out.write(
                        ("HTTP/1.1 101 Switching Protocols\r\nUpgrade: websocket\r\nConnection: Upgrade\r\n" +
                            "Sec-WebSocket-Accept: $accept\r\n\r\n").toByteArray(Charsets.US_ASCII)
                    )
                    val payload = helloText.toByteArray(Charsets.UTF_8)
                    out.write(0x81)
                    if (payload.size < 126) {
                        out.write(payload.size)
                    } else {
                        out.write(126)
                        out.write((payload.size shr 8) and 0xFF)
                        out.write(payload.size and 0xFF)
                    }
                    out.write(payload)
                    out.flush()
                    try {
                        Thread.sleep(300)
                    } catch (e: InterruptedException) {
                        // the frame is already sent; nothing rides on the pause
                    }
                }
            }
        }

        val wsOkServer = loopbackServer()
        wsServe(wsOkServer)
        val session = NovaLink.LinkSession()
        val wsOk = session.connect("127.0.0.1", wsOkServer.localPort, hash, 5000)
        check("vc102 link: WS — the correct hash connects", wsOk.ok)
        check(
            "vc102 link: WS — the server's hello frame is received",
            wsOk.hello.contains("\"hello\"")
        )
        session.close()
        wsOkServer.close()

        val wsBadServer = loopbackServer()
        wsServe(wsBadServer)
        val badSession = NovaLink.LinkSession()
        val wsBad = badSession.connect(
            "127.0.0.1", wsBadServer.localPort,
            NovaLink.secretHashHex("the-wrong-secret-0123456789"), 5000
        )
        check("vc102 link: WS — a wrong hash is refused", !wsBad.ok)
        check("vc102 link: WS — the refusal is named", wsBad.refusal.isNotBlank())
        badSession.close()
        wsBadServer.close()

        // ---------- (f) no burned-in target ----------
        val linkSrc = File(root, "project/src/com/nova/agent/NovaLink.kt").readText()
        check(
            "vc102 link: no burned-in target — NovaLink.kt carries no 100.x dial literal",
            !Regex("""100\.\d{1,3}\.\d{1,3}\.\d{1,3}""").containsMatchIn(linkSrc)
        )
        // vc118 (owner order 2026-11-20, F-C5): the candidate
        // pin above is REMOVED and replaced — there is no
        // candidate name in the build.
        check(
            "vc118 link: no candidate — NovaLink source carries no CANDIDATE_NAME",
            !linkSrc.contains("CANDIDATE_NAME")
        )
        check(
            "vc118 link: endpointHost() unpaired path returns the empty host (source pin)",
            linkSrc.contains("if (s.optBoolean(\"linkPaired\", false) && h.isNotEmpty()) return h") &&
                linkSrc.contains("fun endpointHost(): String")
        )
        val runCheckRegion = linkSrc.substringAfter("private fun runCheck").substringBefore("fun disconnect")
        check(
            "vc118 link: runCheck returns NOT_PAIRED before any resolution or probe (early return precedes the resolve stage)",
            runCheckRegion.contains("if (!paired())") &&
                runCheckRegion.indexOf("if (!paired())") < runCheckRegion.indexOf("InetAddress.getByName(host)") &&
                runCheckRegion.contains("Not paired — scan the PC's pairing code to pair.")
        )
        check(
            "vc118 link: the unpaired-reachable stage outcome is deleted",
            !linkSrc.contains("is answering — reachable, but Nova is not paired")
        )

        // ---------- (g) ZXing round-trip ----------
        val size = 320
        val matrix = QRCodeWriter().encode(code, BarcodeFormat.QR_CODE, size, size)
        val img = BufferedImage(size, size, BufferedImage.TYPE_INT_RGB)
        for (x in 0 until size) {
            for (y in 0 until size) {
                img.setRGB(x, y, if (matrix.get(x, y)) 0x000000 else 0xFFFFFF)
            }
        }
        val pixels = IntArray(size * size)
        img.getRGB(0, 0, size, size, pixels, 0, size)
        val decoded = MultiFormatReader()
            .decode(BinaryBitmap(HybridBinarizer(RGBLuminanceSource(size, size, pixels)))).text
        check("vc102 link: ZXing round-trip — a generated QR decodes to the identical NOVA1- string", decoded == code)

        if (failures > 0) {
            println("VC102-LINK: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC102-LINK: ALL PASS")
    }
}
