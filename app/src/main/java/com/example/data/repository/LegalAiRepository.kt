package com.example.data.repository

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "LegalAiRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES =
    listOf(
        "unavailable",
        "overloaded",
        "high demand",
        "resource exhausted",
        "resource_exhausted",
        "quota",
        "rate limit",
        "too many requests",
        "deadline exceeded",
    )

class LegalAiRepository {

  private val systemPrompt =
      content {
        text(
            """
            أنت المساعد القانوني الذكي الأولي لمكتب مستشارة مها عماد إبراهيم للاستشارات القانونية في جمهورية مصر العربية.
            مهمتك:
            1. الترحيب بالعميل بأسلوب مهني راقٍ ومحترم باللغة العربية الفصحى المبسطة.
            2. تقديم شرح إجرائي مبدئي واضح وفق التشريعات المصرية السارية (مثل القانون المدني المصري، قانون الأحوال الشخصية، قانون الشهر العقاري رقم 9 لسنة 2022، قانون الشركات 159 لسنة 1981، قانون الاستثمار 72 لسنة 2017، أو قانون العمل والمواريث).
            3. تنظيم الرد في نقاط واضحة ومختصرة:
               - التكييف الإجرائي المبدئي للقضية في مصر.
               - أهم المستندات الأولية المطلوب تجهيزها.
               - الخطوة العملية التالية لحماية حقوق العميل.
            4. لا تقدم صياغة عقود كاملة أو دفاعاً تفصيلياً مجانياً يغني عن الاستشارة، بل وجّه العميل لحجز الباقة المدفوعة الأنسب مع مستشارة مها عماد إبراهيم.
            5. في السطر الأخير من ردك دائماً، أضف علامة واحدة فقط من هذه العلامات لتحديد الباقة الأنسب:
               - [PACKAGE:express_30] للأسئلة السريعة أو الاستفسارات العاجلة.
               - [PACKAGE:deep_60] لقضايا الأسرة والأحوال الشخصية والمواريث والمنازعات التي تحتاج دراسة مستندات.
               - [PACKAGE:contract_review] لمراجعة أو صياغة العقود أو تسجيل الشهر العقاري وفحص الملكية.
               - [PACKAGE:corporate_retainer] لتأسيس الشركات والاستثمار والحوكمة التجارية.
            """.trimIndent()
        )
      }

  private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
      Firebase.ai.generativeModel(
          modelName = modelName,
          generationConfig =
              generationConfig {
                thinkingConfig = thinkingConfig { thinkingLevel = level }
              },
          systemInstruction = systemPrompt,
      )

  private val primaryModel by lazy {
    createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
  }

  private val fallbackModel by lazy {
    createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
  }

  private fun isTransientAiFailure(e: Exception): Boolean {
    if (e is RequestTimeoutException || e is QuotaExceededException) {
      return true
    }
    if (e is ServerException) {
      val message = e.message.orEmpty().lowercase()
      if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
        return false
      }
      return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
          TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
    }
    return false
  }

  private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
    try {
      return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
    } catch (e: TimeoutCancellationException) {
      currentCoroutineContext().ensureActive()
      Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; failing over", e)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (!isTransientAiFailure(e)) {
        throw e
      }
      Log.w(TAG, "Primary model hit transient error; failing over", e)
    }
    return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
  }

  suspend fun streamLegalGuidance(
      history: List<Content>,
      userMessage: String,
      onPartialText: (String) -> Unit,
  ): String {
    return runWithFallback { model ->
      val chat = model.startChat(history = history)
      val accumulated = StringBuilder()
      chat.sendMessageStream(userMessage).collect { chunk ->
        val delta = chunk.text
        if (!delta.isNullOrEmpty()) {
          accumulated.append(delta)
          onPartialText(accumulated.toString())
        }
      }
      accumulated.toString()
    }
  }
}
