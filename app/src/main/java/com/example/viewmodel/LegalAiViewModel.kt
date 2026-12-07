package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AiChatMessage
import com.example.data.repository.LegalAiRepository
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LegalAiViewModel(
    private val aiRepository: LegalAiRepository = LegalAiRepository(),
) : ViewModel() {

  private companion object {
    const val TAG = "LegalAiVM"
    val PACKAGE_TAG_REGEX = Regex("\\[PACKAGE:([a-z0-9_]+)\\]")
  }

  private val chatHistory = mutableListOf<Content>()

  private val _messages =
      MutableStateFlow(
          listOf(
              AiChatMessage(
                  id = "welcome_ai",
                  fromUser = false,
                  text =
                      "أهلاً بك في المكتب الرقمي لمستشارة مها عماد إبراهيم.\nصف لي موضوعك القانوني أو استفسارك وفق القانون المصري، وسأساعدك في فهم الإجراءات الأولية والمستندات المطلوبة والباقة الأنسب لحجز استشارتك.",
                  recommendedPackageId = "deep_60",
              )
          )
      )
  val messages: StateFlow<List<AiChatMessage>> = _messages.asStateFlow()

  private val _isGenerating = MutableStateFlow(false)
  val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

  private val _errorMessage = MutableStateFlow<String?>(null)
  val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

  fun clearError() {
    _errorMessage.value = null
  }

  fun sendMessage(rawInput: String) {
    val prompt = rawInput.trim()
    if (prompt.isEmpty() || _isGenerating.value) return

    _errorMessage.value = null
    _isGenerating.value = true

    val userMsg =
        AiChatMessage(
            id = UUID.randomUUID().toString(),
            fromUser = true,
            text = prompt,
        )
    val aiMsgId = UUID.randomUUID().toString()
    val placeholderAiMsg =
        AiChatMessage(
            id = aiMsgId,
            fromUser = false,
            text = "",
            streaming = true,
        )

    _messages.update { it + userMsg + placeholderAiMsg }

    viewModelScope.launch {
      try {
        val rawReply =
            aiRepository.streamLegalGuidance(
                history = chatHistory.toList(),
                userMessage = prompt,
                onPartialText = { partial ->
                  val cleanedPartial = partial.replace(PACKAGE_TAG_REGEX, "").trim()
                  _messages.update { list ->
                    list.map { msg ->
                      if (msg.id == aiMsgId) {
                        msg.copy(text = cleanedPartial, streaming = true)
                      } else {
                        msg
                      }
                    }
                  }
                },
            )

        if (rawReply.isBlank()) {
          _messages.update { list -> list.filterNot { it.id == aiMsgId } }
          _errorMessage.value = "لم يُرجع المساعد القانوني نصاً. يرجى إعادة المحاولة."
          return@launch
        }

        val packageMatch = PACKAGE_TAG_REGEX.find(rawReply)
        val recommendedPkgId = packageMatch?.groupValues?.getOrNull(1) ?: "deep_60"
        val finalDisplay = rawReply.replace(PACKAGE_TAG_REGEX, "").trim()

        chatHistory.add(content("user") { text(prompt) })
        chatHistory.add(content("model") { text(finalDisplay) })

        _messages.update { list ->
          list.map { msg ->
            if (msg.id == aiMsgId) {
              msg.copy(
                  text = finalDisplay,
                  recommendedPackageId = recommendedPkgId,
                  streaming = false,
              )
            } else {
              msg
            }
          }
        }
      } catch (e: TimeoutCancellationException) {
        Log.e(TAG, "AI legal guidance timed out", e)
        _messages.update { list -> list.filterNot { it.id == aiMsgId } }
        _errorMessage.value = "انتهت مهلة الاتصال بالمساعد الذكي. يرجى المحاولة مرة أخرى."
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "AI legal guidance failed", e)
        _messages.update { list -> list.filterNot { it.id == aiMsgId } }
        _errorMessage.value = e.localizedMessage ?: "تعذر الاتصال بالمساعد القانوني الذكي."
      } finally {
        _isGenerating.value = false
      }
    }
  }
}
