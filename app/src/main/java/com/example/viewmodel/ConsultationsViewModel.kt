package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.BookingDraft
import com.example.data.model.ConsultationBooking
import com.example.data.model.ConsultationFormat
import com.example.data.model.ConsultationPackage
import com.example.data.model.LegalContentCatalog
import com.example.data.model.PaymentMethod
import com.example.data.model.UiState
import com.example.data.repository.ConsultationRepository
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BookingFormState(
    val selectedPackage: ConsultationPackage = LegalContentCatalog.packages[1],
    val practiceAreaTitle: String = LegalContentCatalog.practiceAreas.first().titleAr,
    val format: ConsultationFormat = ConsultationFormat.VIDEO,
    val preferredDate: String = LegalContentCatalog.availableDates.first(),
    val preferredSlot: String = LegalContentCatalog.availableSlots[2],
    val clientName: String = "",
    val clientEmail: String = "",
    val clientPhone: String = "",
    val caseSummary: String = "",
    val promoCodeInput: String = "",
    val appliedPromoCode: String? = null,
    val discountPercent: Int = 0,
    val promoMessage: String? = null,
    val paymentMethod: PaymentMethod = PaymentMethod.INSTAPAY,
    val paymentReference: String = "",
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val createdBookingId: String? = null,
) {
  val discountAmountEgp: Long
    get() = (selectedPackage.priceEgp * discountPercent) / 100L

  val finalPriceEgp: Long
    get() = (selectedPackage.priceEgp - discountAmountEgp).coerceAtLeast(0L)
}

class ConsultationsViewModel(
    private val repository: ConsultationRepository,
    private val currentUserId: String,
    initialUser: FirebaseUser?,
) : ViewModel() {

  private companion object {
    const val TAG = "ConsultationsVM"
    const val STOP_TIMEOUT_MILLIS = 5000L
  }

  val bookingsState: StateFlow<UiState<List<ConsultationBooking>>> =
      repository
          .observeBookings(currentUserId)
          .map<List<ConsultationBooking>, UiState<List<ConsultationBooking>>> {
            UiState.Success(it)
          }
          .catch { error ->
            val firestoreError =
                generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing bookings", rootError)
            emit(UiState.Error(rootError.message ?: "تعذر تحميل حجوزات الاستشارات."))
          }
          .stateIn(
              scope = viewModelScope,
              started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
              initialValue = UiState.Loading,
          )

  private val _formState =
      MutableStateFlow(
          BookingFormState(
              clientName = initialUser?.displayName.orEmpty(),
              clientEmail = initialUser?.email.orEmpty(),
          )
      )
  val formState: StateFlow<BookingFormState> = _formState.asStateFlow()

  private val _actionMessage = MutableStateFlow<String?>(null)
  val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

  init {
    if (initialUser != null) {
      viewModelScope.launch { repository.ensureUserProfile(initialUser) }
    }
  }

  fun selectPackage(pkg: ConsultationPackage) {
    _formState.update { it.copy(selectedPackage = pkg, errorMessage = null, createdBookingId = null) }
  }

  fun prefillFromContext(packageId: String?, practiceAreaTitle: String?, caseHint: String? = null) {
    val pkg = LegalContentCatalog.findPackage(packageId)
    _formState.update { current ->
      current.copy(
          selectedPackage = pkg,
          practiceAreaTitle = practiceAreaTitle ?: current.practiceAreaTitle,
          caseSummary =
              if (!caseHint.isNullOrBlank() && current.caseSummary.isBlank()) {
                caseHint.take(1500)
              } else {
                current.caseSummary
              },
          errorMessage = null,
          createdBookingId = null,
      )
    }
  }

  fun selectPracticeArea(title: String) {
    _formState.update { it.copy(practiceAreaTitle = title, errorMessage = null) }
  }

  fun selectFormat(format: ConsultationFormat) {
    _formState.update { it.copy(format = format, errorMessage = null) }
  }

  fun selectDate(date: String) {
    _formState.update { it.copy(preferredDate = date, errorMessage = null) }
  }

  fun selectSlot(slot: String) {
    _formState.update { it.copy(preferredSlot = slot, errorMessage = null) }
  }

  fun updateClientName(name: String) {
    _formState.update { it.copy(clientName = name, errorMessage = null) }
  }

  fun updateClientPhone(phone: String) {
    _formState.update { it.copy(clientPhone = phone, errorMessage = null) }
  }

  fun updateCaseSummary(summary: String) {
    _formState.update { it.copy(caseSummary = summary, errorMessage = null) }
  }

  fun updatePromoInput(code: String) {
    _formState.update { it.copy(promoCodeInput = code, promoMessage = null) }
  }

  fun applyPromoCode() {
    val code = _formState.value.promoCodeInput.trim().uppercase()
    if (code.isEmpty()) {
      _formState.update {
        it.copy(
            appliedPromoCode = null,
            discountPercent = 0,
            promoMessage = "يرجى إدخال كود الخصم أولاً.",
        )
      }
      return
    }
    val pct = LegalContentCatalog.evaluatePromoDiscountPercent(code)
    if (pct > 0) {
      _formState.update {
        it.copy(
            appliedPromoCode = code,
            discountPercent = pct,
            promoMessage = "تم تفعيل خصم $pct% بكود $code بنجاح.",
        )
      }
    } else {
      _formState.update {
        it.copy(
            appliedPromoCode = null,
            discountPercent = 0,
            promoMessage = "الكود غير صالح. جرّب MAHA10 أو EGYPT2030.",
        )
      }
    }
  }

  fun selectPaymentMethod(method: PaymentMethod) {
    _formState.update { it.copy(paymentMethod = method, errorMessage = null) }
  }

  fun updatePaymentReference(reference: String) {
    _formState.update { it.copy(paymentReference = reference, errorMessage = null) }
  }

  fun clearBookingConfirmation() {
    _formState.update {
      it.copy(
          createdBookingId = null,
          caseSummary = "",
          paymentReference = "",
          errorMessage = null,
      )
    }
  }

  fun clearActionMessage() {
    _actionMessage.value = null
  }

  fun submitBooking() {
    val form = _formState.value
    if (form.isSubmitting) return

    val cleanName = form.clientName.trim()
    val cleanPhone = form.clientPhone.trim()
    val cleanSummary = form.caseSummary.trim()

    if (cleanName.length < 2) {
      _formState.update { it.copy(errorMessage = "يرجى إدخال الاسم الكامل (حرفين على الأقل).") }
      return
    }
    if (cleanPhone.length < 8) {
      _formState.update { it.copy(errorMessage = "يرجى إدخال رقم هاتف مصري صحيح للتواصل.") }
      return
    }
    if (cleanSummary.length < 10) {
      _formState.update {
        it.copy(errorMessage = "يرجى كتابة نبذة واضحة عن الموضوع القانوني (10 أحرف على الأقل).")
      }
      return
    }

    _formState.update { it.copy(isSubmitting = true, errorMessage = null) }
    viewModelScope.launch {
      val draft =
          BookingDraft(
              clientName = cleanName,
              clientEmail = form.clientEmail.trim(),
              clientPhone = cleanPhone,
              packageItem = form.selectedPackage,
              practiceAreaTitle = form.practiceAreaTitle,
              format = form.format,
              preferredDate = form.preferredDate,
              preferredSlot = form.preferredSlot,
              caseSummary = cleanSummary,
              promoCode = form.appliedPromoCode,
              discountAmountEgp = form.discountAmountEgp,
              finalPriceEgp = form.finalPriceEgp,
              paymentMethod = form.paymentMethod,
              paymentReference = form.paymentReference.trim().takeIf { it.isNotEmpty() },
          )
      val result = repository.createBooking(currentUserId, draft)
      result
          .onSuccess { newId ->
            _formState.update {
              it.copy(
                  isSubmitting = false,
                  createdBookingId = newId,
                  errorMessage = null,
              )
            }
          }
          .onFailure { err ->
            _formState.update {
              it.copy(
                  isSubmitting = false,
                  errorMessage = err.localizedMessage ?: "تعذر حفظ الحجز، يرجى المحاولة مرة أخرى.",
              )
            }
          }
    }
  }

  fun submitPaymentReference(bookingId: String, reference: String) {
    if (reference.trim().length < 2) {
      _actionMessage.value = "يرجى إدخال رقم مرجع التحويل."
      return
    }
    viewModelScope.launch {
      repository
          .submitPaymentReference(currentUserId, bookingId, reference)
          .onSuccess {
            _actionMessage.value = "تم إرسال مرجع السداد للمراجعة وسيتم تأكيد الموعد قريباً."
          }
          .onFailure { err ->
            _actionMessage.value = err.localizedMessage ?: "تعذر تحديث مرجع السداد."
          }
    }
  }

  fun updateClientNotes(bookingId: String, notes: String) {
    viewModelScope.launch {
      repository
          .updateClientNotes(currentUserId, bookingId, notes)
          .onSuccess { _actionMessage.value = "تم حفظ الملاحظة على ملف الاستشارة." }
          .onFailure { err ->
            _actionMessage.value = err.localizedMessage ?: "تعذر حفظ الملاحظة."
          }
    }
  }

  fun cancelBooking(bookingId: String) {
    viewModelScope.launch {
      repository
          .cancelBooking(currentUserId, bookingId)
          .onSuccess { _actionMessage.value = "تم إلغاء الحجز بنجاح." }
          .onFailure { err ->
            _actionMessage.value = err.localizedMessage ?: "تعذر إلغاء الحجز."
          }
    }
  }

  fun deleteBooking(bookingId: String) {
    viewModelScope.launch {
      repository
          .deleteBooking(currentUserId, bookingId)
          .onSuccess { _actionMessage.value = "تم حذف السجل بنجاح." }
          .onFailure { err ->
            _actionMessage.value = err.localizedMessage ?: "تعذر حذف السجل."
          }
    }
  }
}
