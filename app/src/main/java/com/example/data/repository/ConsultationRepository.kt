package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.BookingDraft
import com.example.data.model.BookingStatus
import com.example.data.model.ConsultationBooking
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
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                .filterValues { it != null }
        docRef.set(payload).await()
      } else {
        val updates =
            mapOf(
                    "displayName" to safeName,
                    "email" to safeEmail,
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

  suspend fun createBooking(userId: String, draft: BookingDraft): Result<String> {
    var docPath = "users/$userId/bookings"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "عدم تطابق هوية المستخدم." }

      val cleanName = draft.clientName.trim().take(100)
      val cleanPhone = draft.clientPhone.trim().take(20)
      val cleanSummary = draft.caseSummary.trim().take(1500)
      require(cleanName.length >= 2) { "يرجى إدخال الاسم الكامل (حرفين على الأقل)." }
      require(cleanPhone.length in 8..20) { "يرجى إدخال رقم هاتف مصري صحيح (8 أرقام على الأقل)." }
      require(cleanSummary.length >= 10) { "يرجى كتابة ملخص موجز للاستشارة (10 أحرف على الأقل)." }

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
                  "discountAmountEgp" to draft.discountAmountEgp.coerceIn(0L, 20000L),
                  "finalPriceEgp" to draft.finalPriceEgp.coerceIn(0L, 50000L),
                  "paymentMethod" to draft.paymentMethod.code,
                  "paymentReference" to cleanPaymentRef,
                  "status" to initialStatus,
                  "createdAt" to FieldValue.serverTimestamp(),
                  "updatedAt" to FieldValue.serverTimestamp(),
              )
              .filterValues { it != null }

      docRef.set(payload).await()
      Result.success(docRef.id)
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
