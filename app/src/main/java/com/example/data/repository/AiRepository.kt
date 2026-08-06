package com.example.data.repository

import android.graphics.Bitmap
import android.util.Base64
import com.example.data.api.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

class AiRepository {

    suspend fun askAiAssistant(
        prompt: String,
        bitmapImage: Bitmap? = null
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val apiKey = GeminiApiClient.getApiKey()
            if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
                return@withContext Result.failure(
                    Exception("يرجى إدخال مفتاح Gemini API Key في لوحة Secrets للاستفادة من المساعد الذكي بالكامل.")
                )
            }

            val partsList = mutableListOf<Part>()
            partsList.add(Part(text = prompt))

            if (bitmapImage != null) {
                val base64Img = bitmapImage.toBase64()
                partsList.add(
                    Part(
                        inlineData = InlineData(
                            mimeType = "image/jpeg",
                            data = base64Img
                        )
                    )
                )
            }

            val systemInstructionText = """
                أنت "MDF Master AI" - خبير ومساعد ذكي محترف ومتخصص في تصميم المطابخ، أعمال النجارة، تقطيع وتجميع ألواح MDF، إكسسوارات الأثاث (Blum, Hettich, Salice)، حسابات التكلفة وقوائم القص (Cut List)، ومكائن CNC وبرمجة G-Code.
                قم بالإجابة بدقة ووضوح وبأسلوب مهني مشجع للنجارين والمصممين باللغة العربية. قدم قياسات عملية وحلول فنية وخطوات تصنيع ملموسة.
            """.trimIndent()

            val request = GenerateContentRequest(
                contents = listOf(Content(parts = partsList)),
                systemInstruction = Content(parts = listOf(Part(text = systemInstructionText)))
            )

            val response = GeminiApiClient.service.generateContent(apiKey, request)
            val answer = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "لم يتم استلام رد من المساعد الذكي."

            Result.success(answer)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun Bitmap.toBase64(): String {
        val outputStream = ByteArrayOutputStream()
        compress(Bitmap.CompressFormat.JPEG, 75, outputStream)
        return Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
    }
}
