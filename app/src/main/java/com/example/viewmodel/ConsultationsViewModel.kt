package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.BookingDraft
import com.example.data.model.ConsultationBooking
import com.example.data.model.ConsultationFormat
import com.example.data.model.ConsultationPackage
import com.example.data.model.LegalContentCatalog
import com.example.data.model.MemberApplication
import com.example.data.model.PaymentMethod
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.repository.ConsultationRepository
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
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
    val signerName: String = "",
    val signatureVector: String = "",
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val createdBookingId: String? = null,
    val createdBookingHash: String? = null,
    val createdSignatureVector: String = "",
) {
  val discountAmountEgp: Long
    get() = (selectedPackage.priceEgp * discountPercent) / 100L

  val finalPriceEgp: Long
    get() = (selectedPackage.priceEgp - discountAmountEgp).coerceAtLeast(0L)
}

@OptIn(ExperimentalCoroutinesApi::class)
class ConsultationsViewModel(
    private val repository: ConsultationRepository,
    private val currentUserId: String,
    initialUser: FirebaseUser?,
) : ViewModel() {

  private companion object {
    const val TAG = "ConsultationsVM"
    const val STOP_TIMEOUT_MILLIS = 5000L
  }

  val isDeveloperAdmin: StateFlow<Boolean> =
      repository
          .observeIsDeveloperAdmin(
              userId = currentUserId,
              email = initialUser?.email,
              emailVerified = initialUser?.isEmailVerified == true,
          )
          .stateIn(
              scope = viewModelScope,
              started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
              initialValue = false,
          )

  val userProfileState: StateFlow<UiState<UserProfile?>> =
      repository
          .observeUserProfile(currentUserId)
          .map<UserProfile?, UiState<UserProfile?>> { profile ->
            if (profile != null) {
              _formState.update { current ->
                current.copy(
                    clientName = current.clientName.ifBlank { profile.displayName },
                    clientEmail = current.clientEmail.ifBlank { profile.email },
                    clientPhone = current.clientPhone.ifBlank { profile.phone },
                    signerName = current.signerName.ifBlank { profile.displayName },
                    signatureVector =
                        current.signatureVector.ifBlank { profile.defaultSignatureVector },
                )
              }
            }
            UiState.Success(profile)
          }
          .catch { error ->
            val firestoreError =
                generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing profile", rootError)
            emit(UiState.Error(rootError.message ?: "تعذر تحميل ملف الحساب."))
          }
          .stateIn(
              scope = viewModelScope,
              started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
              initialValue = UiState.Loading,
          )

  val myMemberApplicationState: StateFlow<UiState<MemberApplication?>> =
      repository
          .observeMyMemberApplication(currentUserId)
          .map<MemberApplication?, UiState<MemberApplication?>> { UiState.Success(it) }
          .catch { error ->
            val firestoreError =
                generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing member application", rootError)
            emit(UiState.Error(rootError.message ?: "تعذر تحميل حالة طلب العضوية."))
          }
          .stateIn(
              scope = viewModelScope,
              started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
              initialValue = UiState.Loading,
          )

  val allMemberApplicationsState: StateFlow<UiState<List<MemberApplication>>> =
      isDeveloperAdmin
          .flatMapLatest { admin ->
            if (!admin) {
              flowOf(UiState.Success(emptyList()))
            } else {
              repository
                  .observeAllMemberApplications(currentUserId)
                  .map<List<MemberApplication>, UiState<List<MemberApplication>>> {
                    UiState.Success(it)
                  }
                  .catch { error ->
                    val firestoreError =
                        generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing admin member queue", rootError)
                    emit(UiState.Error(rootError.message ?: "تعذر تحميل طلبات العضوية."))
                  }
            }
          }
          .stateIn(
              scope = viewModelScope,
              started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
              initialValue = UiState.Loading,
          )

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
              signerName = initialUser?.displayName.orEmpty(),
          )
      )
  val formState: StateFlow<BookingFormState> = _formState.asStateFlow()

  private val _isSavingVerification = MutableStateFlow(false)
  val isSavingVerification: StateFlow<Boolean> = _isSavingVerification.asStateFlow()

  private val _verificationError = MutableStateFlow<String?>(null)
  val verificationError: StateFlow<String?> = _verificationError.asStateFlow()

  private val _isSubmittingMemberApp = MutableStateFlow(false)
  val isSubmittingMemberApp: StateFlow<Boolean> = _isSubmittingMemberApp.asStateFlow()

  private val _memberAppError = MutableStateFlow<String?>(null)
  val memberAppError: StateFlow<String?> = _memberAppError.asStateFlow()

  private val _reviewingMemberId = MutableStateFlow<String?>(null)
  val reviewingMemberId: StateFlow<String?> = _reviewingMemberId.asStateFlow()

  private val _actionMessage = MutableStateFlow<String?>(null)
  val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

  init {
    if (initialUser != null) {
      viewModelScope.launch { repository.ensureUserProfile(initialUser) }
    }
  }

  fun selectPackage(pkg: ConsultationPackage) {
    _formState.update {
      it.copy(
          selectedPackage = pkg,
          errorMessage = null,
          createdBookingId = null,
          createdBookingHash = null,
      )
    }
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
          createdBookingHash = null,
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
    _formState.update { current ->
      val shouldSyncSigner = current.signerName.isBlank() || current.signerName == current.clientName
      current.copy(
          clientName = name,
          signerName = if (shouldSyncSigner) name else current.signerName,
          errorMessage = null,
      )
    }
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

  fun updateSignerName(name: String) {
    _formState.update { it.copy(signerName = name, errorMessage = null) }
  }

  fun updateSignatureVector(vector: String) {
    _formState.update { it.copy(signatureVector = vector, errorMessage = null) }
  }

  fun clearBookingConfirmation() {
    _formState.update {
      it.copy(
          createdBookingId = null,
          createdBookingHash = null,
          createdSignatureVector = "",
          caseSummary = "",
          paymentReference = "",
          errorMessage = null,
      )
    }
  }

  fun clearActionMessage() {
    _actionMessage.value = null
  }

  fun clearMemberAppError() {
    _memberAppError.value = null
  }

  fun saveAccountVerification(
      displayName: String,
      email: String,
      phone: String,
      governorate: String,
      preferredArea: String,
      privacyConsentAccepted: Boolean,
      esignatureConsentAccepted: Boolean,
      defaultSignatureVector: String,
      onSuccess: () -> Unit = {},
  ) {
    if (_isSavingVerification.value) return
    _isSavingVerification.value = true
    _verificationError.value = null

    viewModelScope.launch {
      repository
          .saveAccountVerification(
              userId = currentUserId,
              displayName = displayName,
              email = email,
              phone = phone,
              governorate = governorate,
              preferredArea = preferredArea,
              privacyConsentAccepted = privacyConsentAccepted,
              esignatureConsentAccepted = esignatureConsentAccepted,
              defaultSignatureVector = defaultSignatureVector,
          )
          .onSuccess {
            _isSavingVerification.value = false
            _formState.update { current ->
              current.copy(
                  clientName = displayName.trim(),
                  clientPhone = phone.trim(),
                  practiceAreaTitle = preferredArea.ifBlank { current.practiceAreaTitle },
                  signerName = displayName.trim(),
                  signatureVector =
                      defaultSignatureVector.ifBlank { current.signatureVector },
              )
            }
            _actionMessage.value = "تم توثيق حسابك وإقرارات الخصوصية والتوقيع الإلكتروني بنجاح."
            onSuccess()
          }
          .onFailure { err ->
            _isSavingVerification.value = false
            _verificationError.value = err.localizedMessage ?: "تعذر حفظ بيانات التوثيق."
          }
    }
  }

  fun submitMemberApplication(
      fullName: String,
      email: String,
      phone: String,
      nationalIdNumber: String,
      governorate: String,
      preferredService: String,
      idFrontBase64: String,
      idBackBase64: String,
      notes: String?,
  ) {
    if (_isSubmittingMemberApp.value) return
    _isSubmittingMemberApp.value = true
    _memberAppError.value = null

    viewModelScope.launch {
      repository
          .submitMemberApplication(
              userId = currentUserId,
              fullName = fullName,
              email = email,
              phone = phone,
              nationalIdNumber = nationalIdNumber,
              governorate = governorate,
              preferredService = preferredService,
              idFrontBase64 = idFrontBase64,
              idBackBase64 = idBackBase64,
              notes = notes,
          )
          .onSuccess {
            _isSubmittingMemberApp.value = false
            _actionMessage.value =
                "تم إرسال طلب العضوية وصور الهوية الوطنية للوحة المطورين للمراجعة والاعتماد."
          }
          .onFailure { err ->
            _isSubmittingMemberApp.value = false
            _memberAppError.value = err.localizedMessage ?: "تعذر إرسال طلب العضوية."
          }
    }
  }

  fun reviewMemberApplication(targetUserId: String, approve: Boolean, reviewNotes: String) {
    if (_reviewingMemberId.value != null) return
    _reviewingMemberId.value = targetUserId
    viewModelScope.launch {
      repository
          .reviewMemberApplication(
              targetUserId = targetUserId,
              approve = approve,
              reviewNotes = reviewNotes,
          )
          .onSuccess {
            _reviewingMemberId.value = null
            _actionMessage.value =
                if (approve) {
                  "تم قبول طلب العضوية وتفعيل الحساب بنجاح."
                } else {
                  "تم تسجيل رفض الطلب مع ملاحظات التعديل للعضو."
                }
          }
          .onFailure { err ->
            _reviewingMemberId.value = null
            _actionMessage.value = err.localizedMessage ?: "تعذر تحديث حالة طلب العضوية."
          }
    }
  }

  fun submitBooking() {
    val form = _formState.value
    if (form.isSubmitting) return

    val profile = (userProfileState.value as? UiState.Success)?.data
    if (profile == null ||
        !profile.accountVerified ||
        !profile.privacyConsentAccepted ||
        !profile.esignatureConsentAccepted
    ) {
      _formState.update {
        it.copy(
            errorMessage =
                "يرجى استكمال توثيق حسابك والموافقة على إقرارات الخصوصية والتوقيع الإلكتروني من صفحة حسابي قبل تأكيد الحجز."
        )
      }
      return
    }

    val cleanName = form.clientName.trim()
    val cleanPhone = form.clientPhone.trim()
    val cleanSummary = form.caseSummary.trim()
    val cleanSigner = form.signerName.trim()
    val cleanSig = form.signatureVector.trim()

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
    if (cleanSigner.length < 2) {
      _formState.update { it.copy(errorMessage = "يرجى كتابة اسم الموقّع لاعتماد المستند.") }
      return
    }
    if (cleanSig.length < 10) {
      _formState.update {
        it.copy(errorMessage = "يرجى رسم التوقيع الإلكتروني بداخل لوحة التوقيع قبل الإرسال.")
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
              signerName = cleanSigner,
              signatureVector = cleanSig,
          )
      val result = repository.createBooking(currentUserId, draft)
      result
          .onSuccess { (newId, docHash) ->
            _formState.update {
              it.copy(
                  isSubmitting = false,
                  createdBookingId = newId,
                  createdBookingHash = docHash,
                  createdSignatureVector = cleanSig,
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
