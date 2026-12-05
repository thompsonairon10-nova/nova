package com.example.app.chatti

import org.json.JSONObject

data class HostModelTurnResult(
    val provider: String,
    val model: String,
    val content: String,
    val parsedJson: JSONObject? = null
)

fun interface ActiveHostModelProvider {
    suspend fun generateForChatti(
        systemPrompt: String,
        userPrompt: String,
        jsonSchema: JSONObject?,
        temperature: Double,
        maxTokens: Int
    ): HostModelTurnResult
}
