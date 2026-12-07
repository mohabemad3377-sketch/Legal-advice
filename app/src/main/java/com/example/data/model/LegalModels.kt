package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>

  data class Success<T>(val data: T) : UiState<T>

  data class Error(val message: String) : UiState<Nothing>
}

enum class PracticeIcon {
  FAMILY,
  REAL_ESTATE,
  CORPORATE,
  GENERAL,
}

data class PracticeArea(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val highlightLawAr: String,
    val servicesAr: List<String>,
    val recommendedPackageId: String,
    val icon: PracticeIcon,
)

data class ConsultationPackage(
    val id: String,
    val titleAr: String,
    val badgeAr: String?,
    val durationAr: String,
    val priceEgp: Long,
    val summaryAr: String,
    val featuresAr: List<String>,
    val featured: Boolean = false,
)

enum class ConsultationFormat(val code: String, val labelAr: String, val detailAr: String) {
  VIDEO("VIDEO", "استشارة مرئية (فيديو)", "جلسة مشفرة وجهاً لوجه عبر الإنترنت"),
  OFFICE("OFFICE", "حضور بمكتب المستشارة", "مقر المكتب الرئيسي — القاهرة"),
  PHONE("PHONE", "مكالمة هاتفية مباشرة", "اتصال مباشر في الموعد المحدد"),
  WRITTEN("WRITTEN", "استشارة مكتوبة موثقة", "تقرير قانوني مكتوب ومفصل بصيغة PDF");

  companion object {
    fun fromRaw(raw: String): ConsultationFormat =
        entries.firstOrNull { it.name == raw || it.code == raw } ?: VIDEO
  }
}

enum class PaymentMethod(val code: String, val labelAr: String, val instructionAr: String) {
  INSTAPAY("INSTAPAY", "إنستاباي (InstaPay)", "تحويل فوري على عنوان الدفع المعتمد للمكتب"),
  VODAFONE_CASH("VODAFONE_CASH", "فودافون كاش", "تحويل عبر المحفظة الإلكترونية وإدخال رقم العملية"),
  FAWRY("FAWRY", "فوري (Fawry)", "إصدار كود سداد فوري بعد تأكيد الطلب"),
  CARD("CARD", "بطاقة بنكية", "رابط سداد آمن يُرسل فور مراجعة الموعد");

  companion object {
    fun fromRaw(raw: String): PaymentMethod =
        entries.firstOrNull { it.name == raw || it.code == raw } ?: INSTAPAY
  }
}

enum class BookingStatus(val code: String, val labelAr: String) {
  PENDING_PAYMENT("PENDING_PAYMENT", "بانتظار السداد"),
  UNDER_REVIEW("UNDER_REVIEW", "قيد المراجعة والتأكيد"),
  CONFIRMED("CONFIRMED", "موعد مؤكد"),
  CANCELLED("CANCELLED", "ملغاة");

  companion object {
    fun fromRaw(raw: String): BookingStatus =
        entries.firstOrNull { it.name == raw || it.code == raw } ?: PENDING_PAYMENT
  }
}

data class LegalArticle(
    val id: String,
    val titleAr: String,
    val categoryId: String,
    val categoryTitleAr: String,
    val readTimeAr: String,
    val summaryAr: String,
    val keyPointsAr: List<String>,
    val recommendedPackageId: String,
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val phone: String = "",
    val preferredArea: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ConsultationBooking(
    @DocumentId val id: String = "",
    val userId: String = "",
    val clientName: String = "",
    val clientEmail: String = "",
    val clientPhone: String = "",
    val packageId: String = "",
    val packageTitle: String = "",
    val practiceArea: String = "",
    val format: String = ConsultationFormat.VIDEO.code,
    val preferredDate: String = "",
    val preferredSlot: String = "",
    val caseSummary: String = "",
    val promoCode: String? = null,
    val discountAmountEgp: Long = 0L,
    val finalPriceEgp: Long = 0L,
    val paymentMethod: String = PaymentMethod.INSTAPAY.code,
    val paymentReference: String? = null,
    val status: String = BookingStatus.PENDING_PAYMENT.code,
    val clientNotes: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

data class BookingDraft(
    val clientName: String,
    val clientEmail: String,
    val clientPhone: String,
    val packageItem: ConsultationPackage,
    val practiceAreaTitle: String,
    val format: ConsultationFormat,
    val preferredDate: String,
    val preferredSlot: String,
    val caseSummary: String,
    val promoCode: String?,
    val discountAmountEgp: Long,
    val finalPriceEgp: Long,
    val paymentMethod: PaymentMethod,
    val paymentReference: String?,
)

data class AiChatMessage(
    val id: String,
    val fromUser: Boolean,
    val text: String,
    val recommendedPackageId: String? = null,
    val streaming: Boolean = false,
)

object LegalContentCatalog {
  val practiceAreas: List<PracticeArea> =
      listOf(
          PracticeArea(
              id = "family",
              titleAr = "الأحوال الشخصية والأسرة",
              subtitleAr = "حماية الحقوق الأسرية والشرعية بأقصى درجات الخصوصية والسرعة",
              highlightLawAr = "قانون الأحوال الشخصية المصري رقم 1 لسنة 2000 وتعديلاته",
              servicesAr =
                  listOf(
                      "دعاوى الطلاق والخلع وإثبات الضرر",
                      "تقدير وتنفيذ النفقات (زوجية، صغار، مسكن، أجر حضانة)",
                      "الحضانة والرؤية ونقل الحضانة والولاية التعليمية",
                      "استرداد قائمة المنقولات الزوجية ومؤخر الصداق",
                  ),
              recommendedPackageId = "deep_60",
              icon = PracticeIcon.FAMILY,
          ),
          PracticeArea(
              id = "real_estate",
              titleAr = "المدني والعقارات والشهر العقاري",
              subtitleAr = "تأمين الثروة العقارية وصياغة العقود والتسجيل الرسمي في مصر",
              highlightLawAr = "القانون المدني المصري وقانون الشهر العقاري رقم 9 لسنة 2022",
              servicesAr =
                  listOf(
                      "فحص تسلسل الملكية قبل الشراء لتجنب النصب العقاري",
                      "إجراءات تسجيل الشقق والأراضي بالشهر العقاري",
                      "دعاوى صحة التوقيع وصحة ونفاذ عقود البيع",
                      "منازعات الإيجار القديم والجديد والطرد والتمكين",
                  ),
              recommendedPackageId = "contract_review",
              icon = PracticeIcon.REAL_ESTATE,
          ),
          PracticeArea(
              id = "corporate",
              titleAr = "تأسيس الشركات والاستثمار والتجاري",
              subtitleAr = "بناء كيانك التجاري والامتثال القانوني وفق الهيئة العامة للاستثمار",
              highlightLawAr = "قانون الشركات رقم 159 لسنة 1981 وقانون الاستثمار رقم 72 لسنة 2017",
              servicesAr =
                  listOf(
                      "تأسيس شركات ذات مسؤولية محدودة، مساهمة، وشخص واحد",
                      "صياغة عقود الشراكة والاتفاقيات التجارية وتوريد الخدمات",
                      "حماية العلامات التجارية والملكية الفكرية والتراخيص",
                      "حوكمة الشركات وتعديل السجل التجاري والجمعيات العمومية",
                  ),
              recommendedPackageId = "corporate_retainer",
              icon = PracticeIcon.CORPORATE,
          ),
          PracticeArea(
              id = "comprehensive",
              titleAr = "الاستشارات الشاملة والمنازعات",
              subtitleAr = "حلول استراتيجية متكاملة للمواريث والقضايا العمالية والمدنية",
              highlightLawAr = "التشريعات المصرية المعمول بها وأحكام محكمة النقض",
              servicesAr =
                  listOf(
                      "إعلام الوراثة وتوزيع التركات وتصفية المنازعات العائلية",
                      "صياغة اللوائح الداخلية وعقود العمل ومنازعات التعويض",
                      "مراجعة الإقرارات الضريبية والقانونية للأفراد والمنشآت",
                      "تقييم فرص النجاح قبل رفع الدعوى أو الطعن",
                  ),
              recommendedPackageId = "express_30",
              icon = PracticeIcon.GENERAL,
          ),
      )

  val packages: List<ConsultationPackage> =
      listOf(
          ConsultationPackage(
              id = "express_30",
              titleAr = "الاستشارة الفورية السريعة",
              badgeAr = "استجابة خلال ساعتين",
              durationAr = "30 دقيقة",
              priceEgp = 650L,
              summaryAr = "مثالية للأسئلة العاجلة وتوضيح الموقف القانوني السريع قبل اتخاذ قرار.",
              featuresAr =
                  listOf(
                      "تقييم قانوني مباشر مع فريق أو مكتب المستشارة",
                      "تحديد الخطوات الإجرائية العاجلة والمستندات المطلوبة",
                      "متاحة عبر الهاتف أو الفيديو أو الاستشارة المكتوبة",
                  ),
              featured = false,
          ),
          ConsultationPackage(
              id = "deep_60",
              titleAr = "الاستشارة المتخصصة المعمّقة",
              badgeAr = "الأكثر طلباً",
              durationAr = "60 دقيقة",
              priceEgp = 1250L,
              summaryAr = "دراسة شاملة للقضية والمستندات مع خارطة طريق قانونية متكاملة ومكتوبة.",
              featuresAr =
                  listOf(
                      "جلسة تحليل معمقة مع مستشارة مها عماد إبراهيم",
                      "مراجعة أولية للمستندات والإنذارات والمحاضر",
                      "ملخص مكتوب بالخطة القانونية وفرص النجاح المتوقعة",
                  ),
              featured = true,
          ),
          ConsultationPackage(
              id = "contract_review",
              titleAr = "باقة صياغة ومراجعة العقود",
              badgeAr = "حماية استثمارك",
              durationAr = "تقرير + جلسة 45 دقيقة",
              priceEgp = 2400L,
              summaryAr = "فحص دقيق لعقود البيع أو الشراكة أو الإيجار لسد أي ثغرات قانونية.",
              featuresAr =
                  listOf(
                      "مراجعة بنداً ببند وفق القانون المدني والتجاري المصري",
                      "إضافة البنود الجزائية وضمانات التسليم والتسجيل",
                      "تعديلات غير محدودة لمرة واحدة وجلسة شرح للبنود",
                  ),
              featured = false,
          ),
          ConsultationPackage(
              id = "corporate_retainer",
              titleAr = "باقة الشركات ورواد الأعمال",
              badgeAr = "أعلى قيمة للمستثمرين",
              durationAr = "اشتراك شهري",
              priceEgp = 6500L,
              summaryAr = "مكتبك القانوني الدائم لتأسيس الشركات، مراجعة العقود، والاستشارات الدورية.",
              featuresAr =
                  listOf(
                      "حتى 4 جلسات استشارية متخصصة شهرياً",
                      "مراجعة حتى 5 عقود تجارية أو عقود عمل شهرياً",
                      "أولوية قصوى في الرد الفوري والتمثيل الإجرائي",
                  ),
              featured = false,
          ),
      )

  val articles: List<LegalArticle> =
      listOf(
          LegalArticle(
              id = "article_real_estate_2022",
              titleAr = "دليلك العملي لتسجيل شقة في الشهر العقاري وفق التعديلات الجديدة",
              categoryId = "real_estate",
              categoryTitleAr = "العقارات والشهر العقاري",
              readTimeAr = "4 دقائق قراءة",
              summaryAr =
                  "تعرف على الفرق الجوهري بين دعوى صحة التوقيع والتسجيل بالشهر العقاري وفق القانون رقم 9 لسنة 2022 لتأمين ملكيتك العقارية.",
              keyPointsAr =
                  listOf(
                      "صحة التوقيع دعوى تحفظية لا تنقل الملكية ولا تحمي من البيع المكرر بمفردها.",
                      "التعديل الجديد أتاح التسجيل بوضع اليد المستمر 5 سنوات أو بحكم صحة ونفاذ أو بعقد ابتدائي مع حيازة.",
                      "تقديم الطلب يتطلب خريطة مساحية رقمية وإيصالات المرافق وسند التسلسل.",
                  ),
              recommendedPackageId = "contract_review",
          ),
          LegalArticle(
              id = "article_family_rights",
              titleAr = "حقوق الزوجة والأبناء في النفقة والحضانة وقائمة المنقولات",
              categoryId = "family",
              categoryTitleAr = "الأحوال الشخصية والأسرة",
              readTimeAr = "5 دقائق قراءة",
              summaryAr =
                  "شرح مبسط للخطوات القانونية لضمان الحقوق المالية للزوجة والصغار وتفادي الأخطاء الإجرائية الشائعة في محاكم الأسرة.",
              keyPointsAr =
                  listOf(
                      "الخلع يُنهي العلاقة الزوجية سريعاً مقابل رد مقدم الصداق دون المساس بحقوق الصغار.",
                      "نفقة الصغار وأجر الحضانة ومسكن الحضانة حقوق أصيلة لا تسقط بالتنازل في الخلع.",
                      "توثيق الدخل الفعلي للزوج عبر التحريات الرسمية يضمن حكماً عادلاً في النفقة.",
                  ),
              recommendedPackageId = "deep_60",
          ),
          LegalArticle(
              id = "article_llc_setup",
              titleAr = "خطوات تأسيس شركة ذات مسؤولية محدودة في مصر وحماية الشركاء",
              categoryId = "corporate",
              categoryTitleAr = "تأسيس الشركات والاستثمار",
              readTimeAr = "4 دقائق قراءة",
              summaryAr =
                  "ما تحتاج معرفته قبل التوجه لهيئة الاستثمار لتأسيس شركتك، وكيف تحمي حصتك عبر بنود عقد التأسيس.",
              keyPointsAr =
                  listOf(
                      "تحديد نشاط الشركة بدقة يتفادى تعطيل استخراج البطاقة الضريبية والسجل التجاري.",
                      "صياغة بنود الإدارة والتخارج والبيع المسبق تمنع النزاعات المستقبلية بين المؤسسين.",
                      "تسجيل العلامة التجارية مبكراً يحمي اسمك التجاري من الاستحواذ أو التقليد.",
                  ),
              recommendedPackageId = "corporate_retainer",
          ),
          LegalArticle(
              id = "article_sale_contract_traps",
              titleAr = "5 ثغرات خطيرة احذرها قبل توقيع عقد بيع ابتدائي في مصر",
              categoryId = "comprehensive",
              categoryTitleAr = "صياغة العقود والحماية",
              readTimeAr = "3 دقائق قراءة",
              summaryAr =
                  "تحليل عملي لأكثر البنود التي تسبب خسائر مالية في عقود البيع الابتدائية وكيف تضمن حقك بشرط جزائي متوازن.",
              keyPointsAr =
                  listOf(
                      "التحقق من أصل التوكيلات وصحتها ومن عدم وجود حظر تصرف أو رهن بنكي.",
                      "إثبات تسلسل الملكية بالكامل وليس الاكتفاء بآخر عقد بيع فقط.",
                      "ربط الدفعات المالية بمراحل التسليم والتسجيل مع شرط جزائي رادع.",
                  ),
              recommendedPackageId = "contract_review",
          ),
      )

  val availableDates: List<String> =
      listOf("غداً", "بعد غد", "الأحد القادم", "الإثنين القادم", "الثلاثاء القادم", "الأربعاء القادم")

  val availableSlots: List<String> =
      listOf("12:00 ظهراً", "02:30 عصراً", "05:00 مساءً", "07:00 مساءً", "09:00 مساءً")

  val quickAiPrompts: List<String> =
      listOf(
          "ما إجراءات تسجيل شقة في الشهر العقاري وما المستندات المطلوبة؟",
          "أريد معرفة خطوات دعوى النفقة والحضانة في القانون المصري",
          "كيف أؤسس شركة ذات مسؤولية محدودة في هيئة الاستثمار؟",
          "ما البنود الأساسية الواجب مراجعتها قبل توقيع عقد بيع عقار؟",
      )

  fun findPackage(packageId: String?): ConsultationPackage =
      packages.firstOrNull { it.id == packageId } ?: packages[1]

  fun evaluatePromoDiscountPercent(code: String): Int =
      when (code.trim().uppercase()) {
        "MAHA10" -> 10
        "EGYPT2030", "FIRST15" -> 15
        "VIP20" -> 20
        else -> 0
      }

  const val OFFICE_BRAND_NAME = "مكتب مستشارة مها عماد إبراهيم"
  const val WHATSAPP_DISPLAY = "01033271362"
  const val WHATSAPP_E164 = "201033271362"
  const val PHONE_DISPLAY = "01115362884"

  val officeBranches: List<Pair<String, String>> =
      listOf(
          "الفرع الرئيسي" to "132 شارع مصر والسودان - بجوار استديو هيلتون - مدخل استديو زغلول - الدور الثاني - القاهرة",
          "فرع حدائق القبة" to "51 شارع المحروسة - حدائق القبة - الدور الثاني - القاهرة",
      )
}
