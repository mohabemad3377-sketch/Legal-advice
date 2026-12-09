package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.AdminConfig
import com.example.data.model.BookingDraft
import com.example.data.model.BookingStatus
import com.example.data.model.ConsultationBooking
import com.example.data.model.MemberApplication
import com.example.data.model.MemberRequestStatus
import com.example.data.model.UserProfile
import com.example.security.DocumentIntegrity
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ConsultationRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
  constructor(
      context: Context
  ) : this(
      db =
          FirebaseFirestore.getInstance(
              context.applicationContext.getString(R.string.firestore_database_id)
          )
  )

  private fun requireUserId(): String {
    return auth.currentUser?.uid
        ?: throw IllegalStateException("يجب تسجيل الدخول بحساب Google قبل إجراء العمليات.")
  }

  fun observeIsDeveloperAdmin(userId: String, email: String?, emailVerified: Boolean): Flow<Boolean> {
    if (email.equals(AdminConfig.PRIMARY_DEVELOPER_EMAIL, ignoreCase = true) && emailVerified) {
      return flowOf(true)
    }
    return flow {
      val uid = requireUserId()
      check(uid == userId) { "عدم تطابق هوية المستخدم." }
      emitAll(
          db.collection("admins")
              .document(userId)
              .snapshots()
              .map { it.exists() }
              .catch { error ->
                if (error is CancellationException) throw error
                emit(false)
              }
      )
    }
  }

  fun observeMyMemberApplication(userId: String): Flow<MemberApplication?> = flow {
    val uid = requireUserId()
    check(uid == userId) { "عدم تطابق هوية المستخدم." }
    val docPath = "member_requests/$userId"
    emitAll(
        db.collection("member_requests")
            .document(userId)
            .snapshots()
            .map { snapshot ->
              if (snapshot.exists()) {
                snapshot.toObject(
                    MemberApplication::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                )
              } else {
                null
              }
            }
            .catch { error ->
              val firestoreError =
                  generateSequence(error) { it.cause }
                      .filterIsInstance<FirebaseFirestoreException>()
                      .firstOrNull()
              if (firestoreError == null && error is CancellationException) throw error
              val exceptionToLog = firestoreError ?: (error as? Exception)
              if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                handleFirestoreError(exceptionToLog, OperationType.GET, docPath)
              }
              throw error
            }
    )
  }

  fun observeAllMemberApplications(userId: String): Flow<List<MemberApplication>> = flow {
    val uid = requireUserId()
    check(uid == userId) { "عدم تطابق هوية المستخدم." }
    val path = "member_requests"
    emitAll(
        db.collection("member_requests")
            .orderBy("submittedAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
              snapshot.toObjects(
                  MemberApplication::class.java,
                  DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
              )
            }
            .catch { error ->
              val firestoreError =
                  generateSequence(error) { it.cause }
                      .filterIsInstance<FirebaseFirestoreException>()
                      .firstOrNull()
              if (firestoreError == null && error is CancellationException) throw error
              val exceptionToLog = firestoreError ?: (error as? Exception)
              if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                handleFirestoreError(exceptionToLog, OperationType.LIST, path)
              }
              throw error
            }
    )
  }

  suspend fun submitMemberApplication(
      userId: String,
      fullName: String,
      email: String,
      phone: String,
      nationalIdNumber: String,
      governorate: String,
      preferredService: String,
      idFrontBase64: String,
      idBackBase64: String,
      notes: String?,
  ): Result<Unit> {
    val docPath = "member_requests/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "عدم تطابق هوية المستخدم." }

      val cleanName = fullName.trim().take(100)
      val cleanPhone = phone.trim().take(20)
      val cleanNid = nationalIdNumber.trim()
      val cleanGov = governorate.trim().take(60)
      val cleanService = preferredService.trim().take(120)
      val cleanFront = idFrontBase64.trim()
      val cleanBack = idBackBase64.trim()
      val cleanNotes = notes?.trim()?.takeIf { it.isNotEmpty() }?.take(500)
      val safeEmail = email.trim().takeIf { it.isNotEmpty() }?.take(150)

      require(cleanName.length >= 2) { "يرجى إدخال الاسم الكامل مطابقاً للبطاقة." }
      require(cleanPhone.length in 8..20) { "يرجى إدخال رقم هاتف مصري صحيح." }
      require(cleanNid.matches(Regex("^[0-9]{14}$"))) {
        "يرجى إدخال الرقم القومي المكون من 14 رقماً بشكل صحيح."
      }
      require(cleanGov.length >= 2) { "يرجى اختيار المحافظة." }
      require(cleanService.length >= 2) { "يرجى اختيار الخدمة المطلوبة." }
      require(cleanFront.length in 100..260_000) {
        "يرجى إرفاق صورة واضحة لوجه البطاقة الشخصية."
      }
      require(cleanBack.length in 100..260_000) {
        "يرجى إرفاق صورة واضحة لظهر البطاقة الشخصية."
      }

      val docHash =
          DocumentIntegrity.computeMemberApplicationSha256(
              userId = uid,
              fullName = cleanName,
              phone = cleanPhone,
              nationalIdNumber = cleanNid,
              governorate = cleanGov,
              preferredService = cleanService,
              idFrontBase64 = cleanFront,
              idBackBase64 = cleanBack,
          )

      val docRef = db.collection("member_requests").document(uid)
      val existing = docRef.get().await()
      if (!existing.exists()) {
        val payload =
            mapOf(
                    "userId" to uid,
                    "fullName" to cleanName,
                    "email" to safeEmail,
                    "phone" to cleanPhone,
                    "nationalIdNumber" to cleanNid,
                    "governorate" to cleanGov,
                    "preferredService" to cleanService,
                    "idFrontBase64" to cleanFront,
                    "idBackBase64" to cleanBack,
                    "notes" to cleanNotes,
                    "status" to MemberRequestStatus.PENDING_REVIEW.code,
                    "documentHash" to docHash,
                    "submittedAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                .filterValues { it != null }
        docRef.set(payload).await()
      } else {
        val currentStatus = existing.getString("status") ?: MemberRequestStatus.PENDING_REVIEW.code
        check(currentStatus == MemberRequestStatus.REJECTED.code) {
          "طلب العضوية مرسل بالفعل وقيد المراجعة أو معتمد."
        }
        val updates =
            mapOf(
                    "fullName" to cleanName,
                    "phone" to cleanPhone,
                    "nationalIdNumber" to cleanNid,
                    "governorate" to cleanGov,
                    "preferredService" to cleanService,
                    "idFrontBase64" to cleanFront,
                    "idBackBase64" to cleanBack,
                    "notes" to cleanNotes,
                    "status" to MemberRequestStatus.PENDING_REVIEW.code,
                    "documentHash" to docHash,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                .filterValues { it != null }
        docRef.update(updates).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun reviewMemberApplication(
      targetUserId: String,
      approve: Boolean,
      reviewNotes: String,
  ): Result<Unit> {
    val docPath = "member_requests/$targetUserId"
    return try {
      requireUserId()
      val reviewerEmail =
          auth.currentUser?.email?.trim()?.take(150) ?: AdminConfig.PRIMARY_DEVELOPER_EMAIL
      val cleanNotes = reviewNotes.trim().take(500)
      val nextStatus =
          if (approve) MemberRequestStatus.APPROVED.code else MemberRequestStatus.REJECTED.code

      val requestRef = db.collection("member_requests").document(targetUserId)
      val userRef = db.collection("users").document(targetUserId)
      val userSnapshot = userRef.get().await()

      val batch = db.batch()
      batch.update(
          requestRef,
          mapOf(
              "status" to nextStatus,
              "reviewerEmail" to reviewerEmail,
              "reviewNotes" to cleanNotes,
              "reviewedAt" to FieldValue.serverTimestamp(),
              "updatedAt" to FieldValue.serverTimestamp(),
          ),
      )
      if (approve && userSnapshot.exists()) {
        batch.update(
            userRef,
            mapOf(
                "accountVerified" to true,
                "updatedAt" to FieldValue.serverTimestamp(),
            ),
        )
      }
      batch.commit().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
    val uid = requireUserId()
    check(uid == userId) { "عدم تطابق هوية المستخدم." }
    val docPath = "users/$userId"
    emitAll(
        db.collection("users")
            .document(userId)
            .snapshots()
            .map { snapshot ->
              if (snapshot.exists()) {
                snapshot.toObject(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                )
              } else {
                null
              }
            }
            .catch { error ->
              val firestoreError =
                  generateSequence(error) { it.cause }
                      .filterIsInstance<FirebaseFirestoreException>()
                      .firstOrNull()
              if (firestoreError == null && error is CancellationException) throw error
              val exceptionToLog = firestoreError ?: (error as? Exception)
              if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                handleFirestoreError(exceptionToLog, OperationType.GET, docPath)
              }
              throw error
            }
    )
  }

  suspend fun ensureUserProfile(user: FirebaseUser): Result<Unit> {
    val uid = user.uid
    val docPath = "users/$uid"
    return try {
      val docRef = db.collection("users").document(uid)
      val existingSnapshot = docRef.get().await()
      val safeName =
          user.displayName?.trim()?.takeIf { it.isNotEmpty() }?.take(100) ?: "عميل كريم"
      val safeEmail = user.email?.trim()?.take(150)

      if (!existingSnapshot.exists()) {
        val payload =
            mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "privacyConsentAccepted" to false,
                    "esignatureConsentAccepted" to false,
                    "accountVerified" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                .filterValues { it != null }
        docRef.set(payload).await()
      } else {
        val updates =
            mutableMapOf<String, Any>(
                "displayName" to
                    (existingSnapshot.getString("displayName")?.takeIf { it.isNotBlank() }
                        ?: safeName),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        if (safeEmail != null) {
          updates["email"] = safeEmail
        }
        if (existingSnapshot.getBoolean("privacyConsentAccepted") == null) {
          updates["privacyConsentAccepted"] = false
        }
        if (existingSnapshot.getBoolean("esignatureConsentAccepted") == null) {
          updates["esignatureConsentAccepted"] = false
        }
        if (existingSnapshot.getBoolean("accountVerified") == null) {
          updates["accountVerified"] = false
        }
        docRef.update(updates).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun saveAccountVerification(
      userId: String,
      displayName: String,
      email: String,
      phone: String,
      governorate: String,
      preferredArea: String,
      privacyConsentAccepted: Boolean,
      esignatureConsentAccepted: Boolean,
      defaultSignatureVector: String,
  ): Result<Unit> {
    val docPath = "users/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "عدم تطابق هوية المستخدم." }

      val cleanName = displayName.trim().take(100)
      val cleanPhone = phone.trim().take(20)
      val cleanGov = governorate.trim().take(60)
      val cleanArea = preferredArea.trim().take(100)
      val cleanSig = defaultSignatureVector.trim().take(4000)

      require(cleanName.length >= 2) { "يرجى إدخال الاسم الكامل (حرفين على الأقل)." }
      require(cleanPhone.length in 8..20) { "يرجى إدخال رقم هاتف مصري صحيح (8 أرقام على الأقل)." }
      require(privacyConsentAccepted) { "يجب الموافقة على سياسة الخصوصية وسرية بيانات الموكلين." }
      require(esignatureConsentAccepted) {
        "يجب الموافقة على اعتماد التوقيع الإلكتروني والتوثيق الزمني."
      }

      val docRef = db.collection("users").document(uid)
      val snapshot = docRef.get().await()
      val safeEmail = email.trim().takeIf { it.isNotEmpty() }?.take(150)

      if (!snapshot.exists()) {
        val payload =
            mapOf(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "email" to safeEmail,
                    "phone" to cleanPhone,
                    "governorate" to cleanGov,
                    "preferredArea" to cleanArea,
                    "privacyConsentAccepted" to true,
                    "esignatureConsentAccepted" to true,
                    "accountVerified" to true,
                    "defaultSignatureVector" to cleanSig,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                .filterValues { it != null }
        docRef.set(payload).await()
      } else {
        val updates =
            mapOf(
                    "displayName" to cleanName,
                    "email" to safeEmail,
                    "phone" to cleanPhone,
                    "governorate" to cleanGov,
                    "preferredArea" to cleanArea,
                    "privacyConsentAccepted" to true,
                    "esignatureConsentAccepted" to true,
                    "accountVerified" to true,
                    "defaultSignatureVector" to cleanSig,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                .filterValues { it != null }
        docRef.update(updates).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  fun observeBookings(userId: String): Flow<List<ConsultationBooking>> = flow {
    val uid = requireUserId()
    check(uid == userId) { "عدم تطابق هوية المستخدم." }
    val path = "users/$userId/bookings"
    emitAll(
        db.collection("users")
            .document(userId)
            .collection("bookings")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
              snapshot.toObjects(
                  ConsultationBooking::class.java,
                  DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
              )
            }
            .catch { error ->
              val firestoreError =
                  generateSequence(error) { it.cause }
                      .filterIsInstance<FirebaseFirestoreException>()
                      .firstOrNull()
              if (firestoreError == null && error is CancellationException) throw error
              val exceptionToLog = firestoreError ?: (error as? Exception)
              if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                handleFirestoreError(exceptionToLog, OperationType.LIST, path)
              }
              throw error
            }
    )
  }

  suspend fun createBooking(userId: String, draft: BookingDraft): Result<Pair<String, String>> {
    var docPath = "users/$userId/bookings"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "عدم تطابق هوية المستخدم." }

      val cleanName = draft.clientName.trim().take(100)
      val cleanPhone = draft.clientPhone.trim().take(20)
      val cleanSummary = draft.caseSummary.trim().take(1500)
      val cleanSigner = draft.signerName.trim().take(100)
      val cleanSignature = draft.signatureVector.trim().take(4000)

      require(cleanName.length >= 2) { "يرجى إدخال الاسم الكامل (حرفين على الأقل)." }
      require(cleanPhone.length in 8..20) { "يرجى إدخال رقم هاتف مصري صحيح (8 أرقام على الأقل)." }
      require(cleanSummary.length >= 10) { "يرجى كتابة ملخص موجز للاستشارة (10 أحرف على الأقل)." }
      require(cleanSigner.length >= 2) { "يرجى كتابة اسم الموقّع مطابقاً للاسم القانوني." }
      require(cleanSignature.length >= 10) { "يرجى رسم التوقيع الإلكتروني قبل اعتماد الحجز." }

      val cleanEmail = draft.clientEmail.trim().takeIf { it.isNotEmpty() }?.take(150)
      val cleanPromo = draft.promoCode?.trim()?.uppercase()?.takeIf { it.length >= 2 }?.take(30)
      val cleanPaymentRef =
          draft.paymentReference?.trim()?.takeIf { it.length >= 2 }?.take(80)
      val initialStatus =
          if (cleanPaymentRef != null) {
            BookingStatus.UNDER_REVIEW.code
          } else {
            BookingStatus.PENDING_PAYMENT.code
          }
      val safeDiscount = draft.discountAmountEgp.coerceIn(0L, 20000L)
      val safeFinalPrice = draft.finalPriceEgp.coerceIn(0L, 50000L)

      val documentHash =
          DocumentIntegrity.computeBookingSha256(
              userId = uid,
              clientName = cleanName,
              clientPhone = cleanPhone,
              packageId = draft.packageItem.id,
              practiceArea = draft.practiceAreaTitle,
              formatCode = draft.format.code,
              preferredDate = draft.preferredDate,
              preferredSlot = draft.preferredSlot,
              finalPriceEgp = safeFinalPrice,
              paymentMethodCode = draft.paymentMethod.code,
              signerName = cleanSigner,
              signatureVector = cleanSignature,
          )

      val docRef = db.collection("users").document(uid).collection("bookings").document()
      docPath = docRef.path

      val payload =
          mapOf(
                  "userId" to uid,
                  "clientName" to cleanName,
                  "clientEmail" to cleanEmail,
                  "clientPhone" to cleanPhone,
                  "packageId" to draft.packageItem.id,
                  "packageTitle" to draft.packageItem.titleAr,
                  "practiceArea" to draft.practiceAreaTitle,
                  "format" to draft.format.code,
                  "preferredDate" to draft.preferredDate,
                  "preferredSlot" to draft.preferredSlot,
                  "caseSummary" to cleanSummary,
                  "promoCode" to cleanPromo,
                  "discountAmountEgp" to safeDiscount,
                  "finalPriceEgp" to safeFinalPrice,
                  "paymentMethod" to draft.paymentMethod.code,
                  "paymentReference" to cleanPaymentRef,
                  "status" to initialStatus,
                  "signerName" to cleanSigner,
                  "signatureVector" to cleanSignature,
                  "documentHash" to documentHash,
                  "signedAt" to FieldValue.serverTimestamp(),
                  "createdAt" to FieldValue.serverTimestamp(),
                  "updatedAt" to FieldValue.serverTimestamp(),
              )
              .filterValues { it != null }

      docRef.set(payload).await()
      Result.success(docRef.id to documentHash)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun submitPaymentReference(
      userId: String,
      bookingId: String,
      reference: String,
  ): Result<Unit> {
    val cleanRef = reference.trim().take(80)
    val docPath = "users/$userId/bookings/$bookingId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "عدم تطابق هوية المستخدم." }
      require(bookingId.isNotBlank()) { "معرّف الحجز غير صالح." }
      require(cleanRef.length >= 2) { "يرجى إدخال رقم مرجع التحويل بشكل صحيح." }

      db.collection("users")
          .document(uid)
          .collection("bookings")
          .document(bookingId)
          .update(
              mapOf(
                  "paymentReference" to cleanRef,
                  "status" to BookingStatus.UNDER_REVIEW.code,
                  "updatedAt" to FieldValue.serverTimestamp(),
              )
          )
          .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun updateClientNotes(
      userId: String,
      bookingId: String,
      notes: String,
  ): Result<Unit> {
    val cleanNotes = notes.trim().take(500)
    val docPath = "users/$userId/bookings/$bookingId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "عدم تطابق هوية المستخدم." }
      require(bookingId.isNotBlank()) { "معرّف الحجز غير صالح." }

      db.collection("users")
          .document(uid)
          .collection("bookings")
          .document(bookingId)
          .update(
              mapOf(
                  "clientNotes" to cleanNotes,
                  "updatedAt" to FieldValue.serverTimestamp(),
              )
          )
          .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun cancelBooking(userId: String, bookingId: String): Result<Unit> {
    val docPath = "users/$userId/bookings/$bookingId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "عدم تطابق هوية المستخدم." }
      require(bookingId.isNotBlank()) { "معرّف الحجز غير صالح." }

      db.collection("users")
          .document(uid)
          .collection("bookings")
          .document(bookingId)
          .update(
              mapOf(
                  "status" to BookingStatus.CANCELLED.code,
                  "updatedAt" to FieldValue.serverTimestamp(),
              )
          )
          .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteBooking(userId: String, bookingId: String): Result<Unit> {
    val docPath = "users/$userId/bookings/$bookingId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "عدم تطابق هوية المستخدم." }
      require(bookingId.isNotBlank()) { "معرّف الحجز غير صالح." }

      db.collection("users")
          .document(uid)
          .collection("bookings")
          .document(bookingId)
          .delete()
          .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }
}
