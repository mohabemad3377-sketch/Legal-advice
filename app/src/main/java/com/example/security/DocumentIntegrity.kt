package com.example.security

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import com.example.data.model.BrandAttribution
import com.google.firebase.Timestamp
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object DocumentIntegrity {
  private val cairoTimeZone: TimeZone = TimeZone.getTimeZone("Africa/Cairo")

  fun computeBookingSha256(
      userId: String,
      clientName: String,
      clientPhone: String,
      packageId: String,
      practiceArea: String,
      formatCode: String,
      preferredDate: String,
      preferredSlot: String,
      finalPriceEgp: Long,
      paymentMethodCode: String,
      signerName: String,
      signatureVector: String,
  ): String {
    val canonicalPayload =
        listOf(
                BrandAttribution.BRAND_NAME,
                userId.trim(),
                clientName.trim(),
                clientPhone.trim(),
                packageId.trim(),
                practiceArea.trim(),
                formatCode.trim(),
                preferredDate.trim(),
                preferredSlot.trim(),
                finalPriceEgp.toString(),
                paymentMethodCode.trim(),
                signerName.trim(),
                signatureVector.trim(),
            )
            .joinToString(separator = "|")
    val digest = MessageDigest.getInstance("SHA-256").digest(canonicalPayload.toByteArray(Charsets.UTF_8))
    return digest.joinToString(separator = "") { byte -> "%02x".format(Locale.US, byte) }
  }

  fun computeMemberApplicationSha256(
      userId: String,
      fullName: String,
      phone: String,
      nationalIdNumber: String,
      governorate: String,
      preferredService: String,
      idFrontBase64: String,
      idBackBase64: String,
  ): String {
    val canonicalPayload =
        listOf(
                BrandAttribution.BRAND_NAME,
                userId.trim(),
                fullName.trim(),
                phone.trim(),
                nationalIdNumber.trim(),
                governorate.trim(),
                preferredService.trim(),
                idFrontBase64.trim(),
                idBackBase64.trim(),
            )
            .joinToString(separator = "|")
    val digest = MessageDigest.getInstance("SHA-256").digest(canonicalPayload.toByteArray(Charsets.UTF_8))
    return digest.joinToString(separator = "") { byte -> "%02x".format(Locale.US, byte) }
  }

  fun formatCairoTimestamp(timestamp: Timestamp?): String {
    if (timestamp == null) return "قيد المزامنة الزمنية من الخادم"
    val formatter = SimpleDateFormat("yyyy/MM/dd — hh:mm:ss a", Locale("ar", "EG"))
    formatter.timeZone = cairoTimeZone
    return "${formatter.format(timestamp.toDate())} (توقيت القاهرة)"
  }

  fun currentCairoDateTimeFormatted(nowMillis: Long = System.currentTimeMillis()): String {
    val formatter = SimpleDateFormat("yyyy/MM/dd • hh:mm:ss a", Locale.US)
    formatter.timeZone = cairoTimeZone
    return "${formatter.format(Date(nowMillis))} • Cairo"
  }

  fun shortHashBadge(hash: String): String {
    val clean = hash.trim()
    return if (clean.length >= 16) {
      "${clean.take(8).uppercase()}…${clean.takeLast(6).uppercase()}"
    } else {
      clean.uppercase()
    }
  }

  fun launchExternalSafely(
      context: Context,
      intent: Intent,
      onUnavailable: () -> Unit,
  ) {
    try {
      context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
      onUnavailable()
    } catch (_: SecurityException) {
      onUnavailable()
    }
  }
}
