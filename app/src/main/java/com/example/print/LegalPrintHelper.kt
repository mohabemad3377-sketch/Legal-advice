package com.example.print

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.print.pdf.PrintedPdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.model.BookingStatus
import com.example.data.model.BrandAttribution
import com.example.data.model.ConsultationBooking
import com.example.data.model.ConsultationFormat
import com.example.data.model.LegalContentCatalog
import com.example.data.model.MemberApplication
import com.example.data.model.MemberRequestStatus
import com.example.data.model.PaymentMethod
import com.example.security.DocumentIntegrity
import com.example.ui.components.parseSignatureVector
import com.example.viewmodel.BookingFormState
import java.io.FileOutputStream

enum class PrintColorProfile(val labelAr: String, val labelEn: String) {
  ROYAL_EMERALD_GOLD("ملكي ملون (زمردي وذهبي)", "Royal Emerald & Gold"),
  CLASSIC_IVORY_GOLD("كلاسيكي ملون (عاجي وذهبي)", "Classic Ivory Stationery"),
}

data class PrintableDocumentField(
    val labelAr: String,
    val value: String,
    val emphasize: Boolean = false,
)

data class PrintableLegalDocument(
    val jobName: String,
    val titleAr: String,
    val titleEn: String,
    val documentRef: String,
    val statusBadgeAr: String? = null,
    val fields: List<PrintableDocumentField>,
    val summaryNoteAr: String? = null,
    val signerName: String,
    val signatureVector: String,
    val signedAt: com.google.firebase.Timestamp? = null,
    val documentHash: String,
)

object LegalPrintHelper {

  fun fromBooking(booking: ConsultationBooking): PrintableLegalDocument {
    val status = BookingStatus.fromRaw(booking.status)
    val format = ConsultationFormat.fromRaw(booking.format)
    val payment = PaymentMethod.fromRaw(booking.paymentMethod)
    val refCode = booking.id.ifBlank { "MAHA" }.take(12).uppercase()
    return PrintableLegalDocument(
        jobName = "MahaLegal_Booking_$refCode",
        titleAr = "سند حجز استشارة قانونية موثق",
        titleEn = "Certified Legal Consultation Receipt",
        documentRef = "REF-$refCode",
        statusBadgeAr = status.labelAr,
        fields =
            listOfNotNull(
                PrintableDocumentField("اسم الموكل", booking.clientName),
                PrintableDocumentField("رقم الهاتف", booking.clientPhone),
                booking.clientEmail.takeIf { it.isNotBlank() }?.let {
                  PrintableDocumentField("البريد الإلكتروني", it)
                },
                PrintableDocumentField("الباقة القانونية", booking.packageTitle),
                PrintableDocumentField("التخصص القانوني", booking.practiceArea),
                PrintableDocumentField("صيغة الاستشارة", format.labelAr),
                PrintableDocumentField(
                    "الموعد المحدد",
                    "${booking.preferredDate} — ${booking.preferredSlot}",
                ),
                PrintableDocumentField("وسيلة السداد", payment.labelAr),
                booking.paymentReference?.takeIf { it.isNotBlank() }?.let {
                  PrintableDocumentField("مرجع التحويل", it)
                },
                if (booking.discountAmountEgp > 0L) {
                  PrintableDocumentField("الخصم المطبق", "${booking.discountAmountEgp} ج.م")
                } else null,
                PrintableDocumentField(
                    "الإجمالي المستحق",
                    "${booking.finalPriceEgp} جنيه مصري",
                    emphasize = true,
                ),
            ),
        summaryNoteAr =
            listOfNotNull(
                    booking.caseSummary.takeIf { it.isNotBlank() }?.let { "ملخص الاستشارة: $it" },
                    booking.clientNotes?.takeIf { it.isNotBlank() }?.let { "ملاحظات الموكل: $it" },
                )
                .joinToString("\n")
                .takeIf { it.isNotBlank() },
        signerName = booking.signerName.ifBlank { booking.clientName },
        signatureVector = booking.signatureVector,
        signedAt = booking.signedAt ?: booking.createdAt,
        documentHash = booking.documentHash,
    )
  }

  fun fromCreatedReceipt(
      form: BookingFormState,
      bookingId: String,
      docHash: String,
  ): PrintableLegalDocument {
    val refCode = bookingId.take(12).uppercase()
    return PrintableLegalDocument(
        jobName = "MahaLegal_Receipt_$refCode",
        titleAr = "إيصال حجز وتوقيع إلكتروني معتمد",
        titleEn = "Certified Consultation & E-Signature Receipt",
        documentRef = "REF-$refCode",
        statusBadgeAr = BookingStatus.PENDING_PAYMENT.labelAr,
        fields =
            listOfNotNull(
                PrintableDocumentField("اسم الموكل", form.clientName),
                PrintableDocumentField("رقم الهاتف", form.clientPhone),
                PrintableDocumentField("الباقة المختارة", form.selectedPackage.titleAr),
                PrintableDocumentField("التخصص القانوني", form.practiceAreaTitle),
                PrintableDocumentField("صيغة الاستشارة", form.format.labelAr),
                PrintableDocumentField(
                    "الموعد المختار",
                    "${form.preferredDate} — ${form.preferredSlot}",
                ),
                PrintableDocumentField("وسيلة الدفع", form.paymentMethod.labelAr),
                form.paymentReference.takeIf { it.isNotBlank() }?.let {
                  PrintableDocumentField("مرجع التحويل", it)
                },
                if (form.discountAmountEgp > 0L) {
                  PrintableDocumentField(
                      "قيمة الخصم (${form.discountPercent}%)",
                      "- ${form.discountAmountEgp} ج.م",
                  )
                } else null,
                PrintableDocumentField(
                    "الإجمالي المستحق",
                    "${form.finalPriceEgp} جنيه مصري",
                    emphasize = true,
                ),
            ),
        summaryNoteAr =
            form.caseSummary.takeIf { it.isNotBlank() }?.let { "موجز الموضوع القانوني: $it" },
        signerName = form.signerName.ifBlank { form.clientName },
        signatureVector = form.createdSignatureVector.ifBlank { form.signatureVector },
        signedAt = null,
        documentHash = docHash,
    )
  }

  fun fromOfficeIdentity(): PrintableLegalDocument {
    val integrityHash =
        DocumentIntegrity.computeBookingSha256(
            userId = "COUNSELOR-OFFICE-CAIRO",
            clientName = LegalContentCatalog.COUNSELOR_NAME_AR,
            clientPhone = LegalContentCatalog.WHATSAPP_DISPLAY,
            packageId = "OFFICIAL_DIRECTORY_CARD",
            practiceArea = LegalContentCatalog.OFFICE_BRAND_NAME,
            formatCode = "OFFICE",
            preferredDate = DocumentIntegrity.currentCairoDateTimeFormatted(),
            preferredSlot = LegalContentCatalog.OFFICE_HOURS_AR,
            finalPriceEgp = 0L,
            paymentMethodCode = "OFFICIAL",
            signerName = LegalContentCatalog.COUNSELOR_NAME_AR,
            signatureVector = BrandAttribution.BRAND_NAME,
        )
    return PrintableLegalDocument(
        jobName = "MahaLegal_Official_Office_Card",
        titleAr = "بطاقة التعريف الرسمية والمقر المعتمد",
        titleEn = "Official Counselor Credentials & Cairo Chambers",
        documentRef = "CARD-CAIRO-2030",
        statusBadgeAr = "مكتب معتمد رسمياً",
        fields =
            listOf(
                PrintableDocumentField("المستشارة", LegalContentCatalog.COUNSELOR_NAME_AR, emphasize = true),
                PrintableDocumentField("الاسم بالإنجليزية", LegalContentCatalog.COUNSELOR_NAME_EN),
                PrintableDocumentField("الصفة المهنية", LegalContentCatalog.COUNSELOR_TITLE_AR),
                PrintableDocumentField("العنوان المعتمد الوحيد", LegalContentCatalog.OFFICE_ADDRESS_AR, emphasize = true),
                PrintableDocumentField("واتساب المكتب", LegalContentCatalog.WHATSAPP_DISPLAY),
                PrintableDocumentField("الهاتف المباشر", LegalContentCatalog.PHONE_DISPLAY),
                PrintableDocumentField("مواعيد العمل", LegalContentCatalog.OFFICE_HOURS_AR),
            ),
        summaryNoteAr =
            "التخصصات: الأحوال الشخصية والأسرة • المدني والعقارات والشهر العقاري • تأسيس الشركات والاستثمار • المواريث والمنازعات الشاملة.",
        signerName = LegalContentCatalog.COUNSELOR_NAME_AR,
        signatureVector = "",
        signedAt = com.google.firebase.Timestamp.now(),
        documentHash = integrityHash,
    )
  }

  fun fromMemberApplication(application: MemberApplication): PrintableLegalDocument {
    val status = MemberRequestStatus.fromRaw(application.status)
    return PrintableLegalDocument(
        jobName = "MahaLegal_Member_${application.userId.take(8).uppercase()}",
        titleAr = "وثيقة طلب العضوية وتوثيق الهوية الوطنية",
        titleEn = "Member Onboarding & National ID Dossier",
        documentRef = "MEM-${application.userId.take(10).uppercase()}",
        statusBadgeAr = "${status.labelAr} • ${status.labelEn}",
        fields =
            listOfNotNull(
                PrintableDocumentField("الاسم الرباعي", application.fullName, emphasize = true),
                PrintableDocumentField("الرقم القومي", application.nationalIdNumber),
                PrintableDocumentField("البريد الإلكتروني", application.email),
                PrintableDocumentField("رقم الهاتف", application.phone),
                PrintableDocumentField("المحافظة", application.governorate),
                PrintableDocumentField("الخدمة القانونية المطلوبة", application.preferredService),
                application.reviewerEmail?.takeIf { it.isNotBlank() }?.let {
                  PrintableDocumentField("البريد الإلكتروني للمراجع", it)
                },
            ),
        summaryNoteAr =
            listOfNotNull(
                    application.notes?.takeIf { it.isNotBlank() }?.let { "ملاحظات المتقدم: $it" },
                    application.reviewNotes?.takeIf { it.isNotBlank() }?.let { "قرار وملاحظات المراجعة: $it" },
                )
                .joinToString("\n")
                .takeIf { it.isNotBlank() },
        signerName = application.fullName,
        signatureVector = "",
        signedAt = application.reviewedAt ?: application.submittedAt,
        documentHash = application.documentHash,
    )
  }

  fun printDocument(
      context: Context,
      document: PrintableLegalDocument,
      colorProfile: PrintColorProfile,
  ): Result<Unit> = runCatching {
    val printManager =
        context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
            ?: error("خدمة الطباعة غير متوفرة على هذا الجهاز.")
    val attributes =
        PrintAttributes.Builder()
            .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
            .build()
    val adapter = ColoredLegalPrintAdapter(context, document, colorProfile)
    printManager.print(document.jobName, adapter, attributes)
  }
}

private class ColoredLegalPrintAdapter(
    private val context: Context,
    private val document: PrintableLegalDocument,
    private val colorProfile: PrintColorProfile,
) : PrintDocumentAdapter() {

  private var pdfDocument: PrintedPdfDocument? = null
  private var printAttributes: PrintAttributes? = null

  override fun onLayout(
      oldAttributes: PrintAttributes?,
      newAttributes: PrintAttributes,
      cancellationSignal: CancellationSignal?,
      callback: LayoutResultCallback,
      extras: Bundle?,
  ) {
    pdfDocument?.close()
    printAttributes = newAttributes
    pdfDocument = PrintedPdfDocument(context, newAttributes)

    if (cancellationSignal?.isCanceled == true) {
      callback.onLayoutCancelled()
      return
    }

    val info =
        PrintDocumentInfo.Builder("${document.jobName}.pdf")
            .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
            .setPageCount(1)
            .build()
    callback.onLayoutFinished(info, true)
  }

  override fun onWrite(
      pages: Array<out PageRange>?,
      destination: ParcelFileDescriptor,
      cancellationSignal: CancellationSignal?,
      callback: WriteResultCallback,
  ) {
    val doc = pdfDocument ?: run {
      callback.onWriteFailed("تعذر تهيئة مستند الطباعة.")
      return
    }

    if (cancellationSignal?.isCanceled == true) {
      callback.onWriteCancelled()
      return
    }

    try {
      val page = doc.startPage(0)
      drawColoredA4Page(page.canvas, page.info.pageWidth.toFloat(), page.info.pageHeight.toFloat())
      doc.finishPage(page)
      FileOutputStream(destination.fileDescriptor).use { out ->
        doc.writeTo(out)
      }
      callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
    } catch (e: Exception) {
      callback.onWriteFailed(e.localizedMessage ?: "حدث خطأ أثناء إعداد ملف الطباعة الملون.")
    } finally {
      doc.close()
      pdfDocument = null
    }
  }

  override fun onFinish() {
    pdfDocument?.close()
    pdfDocument = null
  }

  private fun drawColoredA4Page(canvas: Canvas, width: Float, height: Float) {
    val isRoyal = colorProfile == PrintColorProfile.ROYAL_EMERALD_GOLD
    val paperColor = if (isRoyal) Color.parseColor("#FDFBF6") else Color.WHITE
    val emerald = Color.parseColor("#073B2E")
    val emeraldSoft = Color.parseColor("#E6F2EE")
    val gold = Color.parseColor("#A87D22")
    val goldBright = Color.parseColor("#DFBA55")
    val inkDark = Color.parseColor("#0B221C")
    val inkMuted = Color.parseColor("#445D55")

    val fontCalligraphy = ResourcesCompat.getFont(context, R.font.aref_ruqaa) ?: Typeface.DEFAULT_BOLD
    val fontCairo = ResourcesCompat.getFont(context, R.font.cairo) ?: Typeface.DEFAULT_BOLD
    val fontTajawal = ResourcesCompat.getFont(context, R.font.tajawal) ?: Typeface.DEFAULT
    val fontCinzel = ResourcesCompat.getFont(context, R.font.cinzel) ?: Typeface.SERIF

    // Page background
    canvas.drawColor(paperColor)

    // Outer double luxury frame
    val margin = 24f
    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      color = gold
      strokeWidth = 2.2f
    }
    canvas.drawRoundRect(RectF(margin, margin, width - margin, height - margin), 14f, 14f, borderPaint)
    borderPaint.color = emerald
    borderPaint.strokeWidth = 0.9f
    canvas.drawRoundRect(RectF(margin + 5f, margin + 5f, width - margin - 5f, height - margin - 5f), 11f, 11f, borderPaint)

    // Top Sovereign Header Banner
    val headerTop = margin + 10f
    val headerBottom = headerTop + 122f
    val headerRect = RectF(margin + 12f, headerTop, width - margin - 12f, headerBottom)
    val headerBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
      color = if (isRoyal) emerald else emeraldSoft
    }
    canvas.drawRoundRect(headerRect, 12f, 12f, headerBgPaint)

    if (!isRoyal) {
      val hbStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = gold
        strokeWidth = 1.4f
      }
      canvas.drawRoundRect(headerRect, 12f, 12f, hbStroke)
    }

    // Emblem Bitmap on Left inside Header
    val emblemBmp = BitmapFactory.decodeResource(context.resources, R.drawable.img_counselor_emerald_emblem_1796857343167)
    if (emblemBmp != null) {
      val emblemSize = 76f
      val ex = headerRect.left + 16f
      val ey = headerRect.top + (headerRect.height() - emblemSize) / 2f
      val clipPath = Path().apply {
        addOval(RectF(ex, ey, ex + emblemSize, ey + emblemSize), Path.Direction.CW)
      }
      canvas.save()
      canvas.clipPath(clipPath)
      canvas.drawBitmap(emblemBmp, null, RectF(ex, ey, ex + emblemSize, ey + emblemSize), null)
      canvas.restore()
      val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = if (isRoyal) goldBright else gold
        strokeWidth = 2.2f
      }
      canvas.drawOval(RectF(ex, ey, ex + emblemSize, ey + emblemSize), ringPaint)
      emblemBmp.recycle()
    }

    // Header Counselor Titles (Right-aligned RTL)
    val headerRight = headerRect.right - 18f
    val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = fontCalligraphy
      textSize = 23f
      color = if (isRoyal) goldBright else emerald
      textAlign = Paint.Align.RIGHT
    }
    val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = fontCinzel
      textSize = 11.5f
      letterSpacing = 0.08f
      color = if (isRoyal) Color.WHITE else gold
      textAlign = Paint.Align.RIGHT
    }
    val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = fontTajawal
      textSize = 9.5f
      color = if (isRoyal) Color.parseColor("#D5EAE3") else inkMuted
      textAlign = Paint.Align.RIGHT
    }

    canvas.drawText(LegalContentCatalog.COUNSELOR_NAME_AR, headerRight, headerRect.top + 34f, titlePaint)
    canvas.drawText("MAHA EMAD IBRAHIM • ATTORNEY & LEGAL COUNSEL", headerRight, headerRect.top + 53f, subPaint)
    canvas.drawText(LegalContentCatalog.OFFICE_ADDRESS_AR, headerRight, headerRect.top + 74f, metaPaint)
    canvas.drawText(
        "WhatsApp: ${LegalContentCatalog.WHATSAPP_DISPLAY}   •   Tel: ${LegalContentCatalog.PHONE_DISPLAY}",
        headerRight,
        headerRect.top + 92f,
        metaPaint,
    )
    val printNow = DocumentIntegrity.currentCairoDateTimeFormatted()
    canvas.drawText("توقيت الطباعة: $printNow", headerRight, headerRect.top + 109f, metaPaint)

    // Document Title Section
    var y = headerBottom + 24f
    val docTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = fontCairo
      textSize = 16.5f
      color = emerald
      textAlign = Paint.Align.RIGHT
    }
    val docEnPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = fontCinzel
      textSize = 10f
      color = gold
      textAlign = Paint.Align.RIGHT
    }
    canvas.drawText(document.titleAr, headerRect.right, y, docTitlePaint)
    y += 15f
    canvas.drawText("${document.titleEn.uppercase()}  •  ${document.documentRef}", headerRect.right, y, docEnPaint)

    if (!document.statusBadgeAr.isNullOrBlank()) {
      val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = emeraldSoft
      }
      val badgeBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = emerald
        strokeWidth = 1f
      }
      val badgeRect = RectF(headerRect.left, y - 24f, headerRect.left + 150f, y + 2f)
      canvas.drawRoundRect(badgeRect, 12f, 12f, badgePaint)
      canvas.drawRoundRect(badgeRect, 12f, 12f, badgeBorder)
      val badgeTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = fontCairo
        textSize = 9.5f
        color = emerald
        textAlign = Paint.Align.CENTER
      }
      canvas.drawText(document.statusBadgeAr, badgeRect.centerX(), badgeRect.centerY() + 3.5f, badgeTextPaint)
    }

    y += 14f
    val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = gold
      strokeWidth = 1.2f
    }
    canvas.drawLine(headerRect.left, y, headerRect.right, y, dividerPaint)
    y += 16f

    // Fields Table
    val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = fontCairo
      textSize = 10.5f
      color = inkMuted
      textAlign = Paint.Align.RIGHT
    }
    val valPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = fontTajawal
      textSize = 11f
      color = inkDark
      textAlign = Paint.Align.LEFT
    }
    val rowBgPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    document.fields.forEachIndexed { idx, field ->
      val rowHeight = 28f
      rowBgPaint.color =
          if (field.emphasize) {
            emeraldSoft
          } else if (idx % 2 == 0) {
            Color.parseColor("#F5F2EA")
          } else {
            Color.TRANSPARENT
          }
      if (rowBgPaint.color != Color.TRANSPARENT) {
        canvas.drawRoundRect(RectF(headerRect.left, y, headerRect.right, y + rowHeight), 6f, 6f, rowBgPaint)
      }
      canvas.drawText(field.labelAr, headerRect.right - 10f, y + 18f, labelPaint)

      valPaint.color = if (field.emphasize) emerald else inkDark
      valPaint.typeface = if (field.emphasize) fontCairo else fontTajawal
      canvas.drawText(field.value, headerRect.left + 10f, y + 18f, valPaint)
      y += rowHeight + 4f
    }

    // Summary Notes if present
    if (!document.summaryNoteAr.isNullOrBlank()) {
      y += 8f
      val notePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = fontTajawal
        textSize = 10f
        color = inkDark
      }
      val layout =
          StaticLayout.Builder.obtain(
                  document.summaryNoteAr,
                  0,
                  document.summaryNoteAr.length,
                  notePaint,
                  (headerRect.width() - 20f).toInt(),
              )
              .setAlignment(Layout.Alignment.ALIGN_NORMAL)
              .setLineSpacing(2f, 1.15f)
              .build()
      val noteRect = RectF(headerRect.left, y, headerRect.right, y + layout.height + 16f)
      val noteBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F7F4EA") }
      canvas.drawRoundRect(noteRect, 8f, 8f, noteBg)
      canvas.save()
      canvas.translate(headerRect.left + 10f, y + 8f)
      layout.draw(canvas)
      canvas.restore()
      y += layout.height + 24f
    }

    // E-Signature & Anti-Tamper Seal Footer Box (Anchored near bottom)
    val sealBoxHeight = 148f
    val sealBoxTop = (height - margin - 52f - sealBoxHeight).coerceAtLeast(y + 12f)
    val sealRect = RectF(headerRect.left, sealBoxTop, headerRect.right, sealBoxTop + sealBoxHeight)
    val sealBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = if (isRoyal) emeraldSoft else Color.parseColor("#F8F6EE") }
    val sealBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      color = gold
      strokeWidth = 1.4f
    }
    canvas.drawRoundRect(sealRect, 12f, 12f, sealBg)
    canvas.drawRoundRect(sealRect, 12f, 12f, sealBorder)

    val sealTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = fontCairo
      textSize = 10.5f
      color = emerald
      textAlign = Paint.Align.RIGHT
    }
    canvas.drawText("التوقيع الإلكتروني الرسمي والختم الزمني ضد التلاعب", sealRect.right - 14f, sealRect.top + 20f, sealTitlePaint)

    val signerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = fontTajawal
      textSize = 10f
      color = inkDark
      textAlign = Paint.Align.RIGHT
    }
    canvas.drawText("الموقّع القانوني: ${document.signerName}", sealRect.right - 14f, sealRect.top + 38f, signerPaint)
    canvas.drawText(
        "الختم الزمني المعتمد: ${DocumentIntegrity.formatCairoTimestamp(document.signedAt)}",
        sealRect.right - 14f,
        sealRect.top + 54f,
        signerPaint,
    )
    canvas.drawText(
        "بصمة التوثيق SHA-256: ${DocumentIntegrity.shortHashBadge(document.documentHash)}",
        sealRect.right - 14f,
        sealRect.top + 70f,
        metaPaint.apply { color = gold },
    )

    // Render E-Signature Canvas Box on Left side of Seal Box
    val sigArea = RectF(sealRect.left + 14f, sealRect.top + 14f, sealRect.left + 210f, sealRect.top + 96f)
    val sigBoxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
    val sigBoxBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      color = gold
      strokeWidth = 1f
    }
    canvas.drawRoundRect(sigArea, 8f, 8f, sigBoxPaint)
    canvas.drawRoundRect(sigArea, 8f, 8f, sigBoxBorder)

    val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      color = Color.parseColor("#C8C1AE")
      strokeWidth = 1f
      pathEffect = DashPathEffect(floatArrayOf(6f, 4f), 0f)
    }
    val baseLineY = sigArea.top + sigArea.height() * 0.76f
    canvas.drawLine(sigArea.left + 12f, baseLineY, sigArea.right - 12f, baseLineY, dashPaint)

    val strokes = parseSignatureVector(document.signatureVector)
    if (strokes.isNotEmpty()) {
      val sigInkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = emerald
        strokeWidth = 2.6f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
      }
      strokes.forEach { stroke ->
        if (stroke.size >= 2) {
          val path = Path()
          val first = stroke.first()
          path.moveTo(
              sigArea.left + 8f + first.x * (sigArea.width() - 16f),
              sigArea.top + 6f + first.y * (sigArea.height() - 12f),
          )
          for (i in 1 until stroke.size) {
            val prev = stroke[i - 1]
            val curr = stroke[i]
            val px = sigArea.left + 8f + prev.x * (sigArea.width() - 16f)
            val py = sigArea.top + 6f + prev.y * (sigArea.height() - 12f)
            val mx = sigArea.left + 8f + ((prev.x + curr.x) * 0.5f) * (sigArea.width() - 16f)
            val my = sigArea.top + 6f + ((prev.y + curr.y) * 0.5f) * (sigArea.height() - 12f)
            path.quadTo(px, py, mx, my)
          }
          val last = stroke.last()
          path.lineTo(
              sigArea.left + 8f + last.x * (sigArea.width() - 16f),
              sigArea.top + 6f + last.y * (sigArea.height() - 12f),
          )
          canvas.drawPath(path, sigInkPaint)
        }
      }
    } else {
      val noSigPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = fontCalligraphy
        textSize = 13f
        color = emerald
        textAlign = Paint.Align.CENTER
      }
      canvas.drawText(document.signerName, sigArea.centerX(), sigArea.centerY() + 4f, noSigPaint)
    }

    // Bottom Copyright & Tamper-Proof Attribution Line
    val brandBarY = sealRect.bottom - 18f
    val brandPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = fontCinzel
      textSize = 9.5f
      color = gold
      textAlign = Paint.Align.CENTER
    }
    canvas.drawText(
        "© ${BrandAttribution.BRAND_NAME}  •  OFFICIAL ANTI-TAMPER CERTIFIED LEGAL PRINT",
        sealRect.centerX(),
        brandBarY,
        brandPaint,
    )

    val footerArPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = fontTajawal
      textSize = 8.5f
      color = inkMuted
      textAlign = Paint.Align.CENTER
    }
    canvas.drawText(
        BrandAttribution.COPYRIGHT_NOTICE_AR,
        width / 2f,
        height - margin - 18f,
        footerArPaint,
    )
  }
}
