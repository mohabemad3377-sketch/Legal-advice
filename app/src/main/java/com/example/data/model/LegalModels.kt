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

data class BilingualServiceItem(
    val titleAr: String,
    val titleEn: String,
)

data class PracticeArea(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val highlightLawAr: String,
    val highlightLawEn: String,
    val services: List<BilingualServiceItem>,
    val recommendedPackageId: String,
    val icon: PracticeIcon,
)

data class ConsultationPackage(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val badgeAr: String?,
    val durationAr: String,
    val durationEn: String,
    val priceEgp: Long,
    val summaryAr: String,
    val summaryEn: String,
    val features: List<BilingualServiceItem>,
    val featured: Boolean = false,
)

enum class ConsultationFormat(val code: String, val labelAr: String, val detailAr: String) {
  VIDEO("VIDEO", "استشارة مرئية (فيديو)", "جلسة مشفرة وجهاً لوجه عبر الإنترنت"),
  OFFICE(
      "OFFICE",
      "حضور بمكتب المستشارة",
      "132 شارع مصر والسودان - بجوار استديو هيلتون - الدور الثاني - القاهرة",
  ),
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

enum class MemberRequestStatus(val code: String, val labelAr: String, val labelEn: String) {
  PENDING_REVIEW("PENDING_REVIEW", "قيد المراجعة", "Pending Review"),
  APPROVED("APPROVED", "عضوية معتمدة", "Approved"),
  REJECTED("REJECTED", "مرفوض للتعديل", "Rejected");

  companion object {
    fun fromRaw(raw: String): MemberRequestStatus =
        entries.firstOrNull { it.name == raw || it.code == raw } ?: PENDING_REVIEW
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
    val governorate: String = "",
    val preferredArea: String = "",
    val privacyConsentAccepted: Boolean = false,
    val esignatureConsentAccepted: Boolean = false,
    val accountVerified: Boolean = false,
    val defaultSignatureVector: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class MemberApplication(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val nationalIdNumber: String = "",
    val governorate: String = "",
    val preferredService: String = "",
    val idFrontBase64: String = "",
    val idBackBase64: String = "",
    val notes: String? = null,
    val status: String = MemberRequestStatus.PENDING_REVIEW.code,
    val reviewerEmail: String? = null,
    val reviewNotes: String? = null,
    val documentHash: String = "",
    @ServerTimestamp val submittedAt: Timestamp? = null,
    @ServerTimestamp val reviewedAt: Timestamp? = null,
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
    val signerName: String = "",
    val signatureVector: String = "",
    val documentHash: String = "",
    @ServerTimestamp val signedAt: Timestamp? = null,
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
    val signerName: String,
    val signatureVector: String,
)

data class AiChatMessage(
    val id: String,
    val fromUser: Boolean,
    val text: String,
    val recommendedPackageId: String? = null,
    val streaming: Boolean = false,
)

object AdminConfig {
  const val PRIMARY_DEVELOPER_EMAIL = "mohab.emad6677@gmail.com"
}

object BrandAttribution {
  const val BRAND_NAME = "AboYoussefJokerEgypt 7.7"
  const val SEAL_TITLE_AR = "موثّق إلكترونياً ومحمي ضد التلاعب • $BRAND_NAME"
  const val COPYRIGHT_NOTICE_AR =
      "جميع الحقوق والتوزيع الإلكتروني والتوثيق الزمني محمية لصالح $BRAND_NAME — يُمنع أي تلاعب بالمستندات أو المشروع"
  const val COPYRIGHT_NOTICE_EN =
      "Protected E-Distribution, Copyright & Tamper-Proof Cairo Timestamping • $BRAND_NAME"
}

object LegalContentCatalog {
  val practiceAreas: List<PracticeArea> =
      listOf(
          PracticeArea(
              id = "family",
              titleAr = "الأحوال الشخصية والأسرة",
              titleEn = "Family & Personal Status Law",
              subtitleAr = "حماية الحقوق الأسرية والشرعية بأقصى درجات الخصوصية والسرعة",
              subtitleEn = "Confidential protection of family, custody, and alimony rights in Egypt",
              highlightLawAr = "قانون الأحوال الشخصية المصري رقم 1 لسنة 2000 وتعديلاته",
              highlightLawEn = "Egyptian Personal Status Law No. 1 of 2000 & Amendments",
              services =
                  listOf(
                      BilingualServiceItem(
                          "دعاوى الطلاق والخلع وإثبات الضرر",
                          "Divorce, Khula & Harm Proof Litigation",
                      ),
                      BilingualServiceItem(
                          "تقدير وتنفيذ النفقات (زوجية، صغار، مسكن، أجر حضانة)",
                          "Spousal, Child Support, Housing & Custody Allowance",
                      ),
                      BilingualServiceItem(
                          "الحضانة والرؤية ونقل الحضانة والولاية التعليمية",
                          "Child Custody, Visitation & Educational Guardianship",
                      ),
                      BilingualServiceItem(
                          "استرداد قائمة المنقولات الزوجية ومؤخر الصداق",
                          "Matrimonial Inventory Recovery & Deferred Dowry",
                      ),
                  ),
              recommendedPackageId = "deep_60",
              icon = PracticeIcon.FAMILY,
          ),
          PracticeArea(
              id = "real_estate",
              titleAr = "المدني والعقارات والشهر العقاري",
              titleEn = "Civil, Real Estate & Notary Registration",
              subtitleAr = "تأمين الثروة العقارية وصياغة العقود والتسجيل الرسمي في مصر",
              subtitleEn = "Securing real estate ownership, title checks & official registration",
              highlightLawAr = "القانون المدني المصري وقانون الشهر العقاري رقم 9 لسنة 2022",
              highlightLawEn = "Egyptian Civil Code & Real Estate Registration Law No. 9 of 2022",
              services =
                  listOf(
                      BilingualServiceItem(
                          "فحص تسلسل الملكية قبل الشراء لتجنب النصب العقاري",
                          "Pre-Purchase Title Chain Due Diligence",
                      ),
                      BilingualServiceItem(
                          "إجراءات تسجيل الشقق والأراضي بالشهر العقاري",
                          "Notary Public Apartment & Land Title Registration",
                      ),
                      BilingualServiceItem(
                          "دعاوى صحة التوقيع وصحة ونفاذ عقود البيع",
                          "Signature Validity & Enforceability Sale Lawsuits",
                      ),
                      BilingualServiceItem(
                          "منازعات الإيجار القديم والجديد والطرد والتمكين",
                          "Commercial & Residential Lease Disputes & Eviction",
                      ),
                  ),
              recommendedPackageId = "contract_review",
              icon = PracticeIcon.REAL_ESTATE,
          ),
          PracticeArea(
              id = "corporate",
              titleAr = "تأسيس الشركات والاستثمار والتجاري",
              titleEn = "Corporate Formation, Commercial & Investment",
              subtitleAr = "بناء كيانك التجاري والامتثال القانوني وفق الهيئة العامة للاستثمار",
              subtitleEn = "Company incorporation, governance & GAFI investment compliance",
              highlightLawAr = "قانون الشركات رقم 159 لسنة 1981 وقانون الاستثمار رقم 72 لسنة 2017",
              highlightLawEn = "Companies Law No. 159/1981 & Investment Law No. 72/2017",
              services =
                  listOf(
                      BilingualServiceItem(
                          "تأسيس شركات ذات مسؤولية محدودة، مساهمة، وشخص واحد",
                          "LLC, Joint-Stock & Sole Person Company Incorporation",
                      ),
                      BilingualServiceItem(
                          "صياغة عقود الشراكة والاتفاقيات التجارية وتوريد الخدمات",
                          "Shareholder Agreements & Commercial Service Contracts",
                      ),
                      BilingualServiceItem(
                          "حماية العلامات التجارية والملكية الفكرية والتراخيص",
                          "Trademark Protection, IP & Commercial Licensing",
                      ),
                      BilingualServiceItem(
                          "حوكمة الشركات وتعديل السجل التجاري والجمعيات العمومية",
                          "Corporate Governance, Commercial Registry & Assemblies",
                      ),
                  ),
              recommendedPackageId = "corporate_retainer",
              icon = PracticeIcon.CORPORATE,
          ),
          PracticeArea(
              id = "comprehensive",
              titleAr = "الاستشارات الشاملة والمنازعات",
              titleEn = "Comprehensive Legal Advisory & Disputes",
              subtitleAr = "حلول استراتيجية متكاملة للمواريث والقضايا العمالية والمدنية",
              subtitleEn = "Integrated legal solutions for inheritance, labor & civil disputes",
              highlightLawAr = "التشريعات المصرية المعمول بها وأحكام محكمة النقض",
              highlightLawEn = "Egyptian Statutory Law & Court of Cassation Precedents",
              services =
                  listOf(
                      BilingualServiceItem(
                          "إعلام الوراثة وتوزيع التركات وتصفية المنازعات العائلية",
                          "Inheritance Certificates & Estate Distribution",
                      ),
                      BilingualServiceItem(
                          "صياغة اللوائح الداخلية وعقود العمل ومنازعات التعويض",
                          "HR Bylaws, Employment Contracts & Compensation Claims",
                      ),
                      BilingualServiceItem(
                          "مراجعة الإقرارات الضريبية والقانونية للأفراد والمنشآت",
                          "Tax & Regulatory Compliance Reviews",
                      ),
                      BilingualServiceItem(
                          "تقييم فرص النجاح قبل رفع الدعوى أو الطعن",
                          "Pre-Litigation Case Merits & Appeal Assessment",
                      ),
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
              titleEn = "Express Consultation",
              badgeAr = "استجابة خلال ساعتين",
              durationAr = "30 دقيقة",
              durationEn = "30 Minutes",
              priceEgp = 650L,
              summaryAr = "مثالية للأسئلة العاجلة وتوضيح الموقف القانوني أو الإجرائي قبل اتخاذ قرار.",
              summaryEn = "Ideal for urgent inquiries and rapid procedural clarity before deciding.",
              features =
                  listOf(
                      BilingualServiceItem(
                          "تقييم مباشر مع فريق ومكتب المستشارة",
                          "Direct evaluation with the Counselor's specialized team",
                      ),
                      BilingualServiceItem(
                          "تحديد الخطوات الإجرائية العاجلة والمستندات المطلوبة",
                          "Actionable procedural roadmap & required documents",
                      ),
                      BilingualServiceItem(
                          "متاحة عبر الهاتف أو الفيديو أو الاستشارة المكتوبة",
                          "Available via Phone, Video Call, or Written Report",
                      ),
                  ),
              featured = false,
          ),
          ConsultationPackage(
              id = "deep_60",
              titleAr = "الاستشارة المتخصصة المعمّقة",
              titleEn = "Executive Deep Consultation",
              badgeAr = "الأكثر طلباً",
              durationAr = "60 دقيقة",
              durationEn = "60 Minutes",
              priceEgp = 1250L,
              summaryAr = "دراسة شاملة للملف والمستندات القانونية مع خارطة طريق إجرائية متكاملة.",
              summaryEn = "Comprehensive file & legal document review with a full strategic roadmap.",
              features =
                  listOf(
                      BilingualServiceItem(
                          "جلسة تحليل معمقة مع مستشارة مها عماد إبراهيم",
                          "In-depth advisory session with Counselor Maha Emad Ibrahim",
                      ),
                      BilingualServiceItem(
                          "مراجعة أولية للمستندات القانونية والعقود والإنذارات",
                          "Preliminary review of legal documents, contracts & notices",
                      ),
                      BilingualServiceItem(
                          "ملخص مكتوب بالخطة القانونية وفرص النجاح والتنسيق",
                          "Written legal strategy summary & follow-up coordination",
                      ),
                  ),
              featured = true,
          ),
          ConsultationPackage(
              id = "contract_review",
              titleAr = "باقة صياغة ومراجعة العقود",
              titleEn = "Contract Drafting & Audit",
              badgeAr = "حماية استثمارك",
              durationAr = "تقرير + جلسة 45 دقيقة",
              durationEn = "Report + 45 Min Session",
              priceEgp = 2400L,
              summaryAr = "فحص دقيق لعقود البيع أو الشراكة أو الإيجار لسد أي ثغرات قانونية.",
              summaryEn = "Line-by-line legal review of sale, partnership, and lease agreements.",
              features =
                  listOf(
                      BilingualServiceItem(
                          "مراجعة بنداً ببند وفق القانون المدني والتجاري المصري",
                          "Clause-by-clause audit under Egyptian Civil & Commercial Law",
                      ),
                      BilingualServiceItem(
                          "إضافة البنود الجزائية وضمانات التسليم والتسجيل",
                          "Penalty clauses, delivery & registration safeguards",
                      ),
                      BilingualServiceItem(
                          "تعديلات شاملة وجلسة شرح للبنود",
                          "Full revision round + explanatory walkthrough session",
                      ),
                  ),
              featured = false,
          ),
          ConsultationPackage(
              id = "corporate_retainer",
              titleAr = "باقة الشركات ورواد الأعمال",
              titleEn = "Corporate & Investment Retainer",
              badgeAr = "أعلى قيمة للمستثمرين",
              durationAr = "اشتراك شهري",
              durationEn = "Monthly Subscription",
              priceEgp = 6500L,
              summaryAr = "مكتبك القانوني الدائم لتأسيس الشركات، التراخيص التجارية، ومراجعة العقود.",
              summaryEn = "Dedicated monthly legal counsel for incorporation, licensing & commercial contracts.",
              features =
                  listOf(
                      BilingualServiceItem(
                          "حتى 4 جلسات استشارية متخصصة شهرياً",
                          "Up to 4 specialized advisory sessions monthly",
                      ),
                      BilingualServiceItem(
                          "مراجعة حتى 5 عقود تجارية أو عقود عمل شهرياً",
                          "Review of up to 5 commercial or employment contracts/month",
                      ),
                      BilingualServiceItem(
                          "أولوية قصوى في الرد الفوري والتمثيل الإجرائي",
                          "Priority urgent response & procedural representation",
                      ),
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
              id = "article_inheritance_estates",
              titleAr = "دليل إعلام الوراثة وتوزيع التركات وحماية الأنصبة الشرعية في مصر",
              categoryId = "comprehensive",
              categoryTitleAr = "الاستشارات الشاملة والمنازعات",
              readTimeAr = "4 دقائق قراءة",
              summaryAr =
                  "خطوات استخراج إعلام الوراثة من محكمة الأسرة، ومستندات حصر التركة، وضمان حقوق الورثة دون نزاعات ممتدة.",
              keyPointsAr =
                  listOf(
                      "يُشترط تقديم شهادة الوفاة وصور بطاقات الورثة وإعلان الجلسة لإصدار إعلام الوراثة رسمياً.",
                      "تقييم أعيان التركة العقارية والمنقولة ودياً عبر محامٍ متخصص يمنع تجميد الأموال لسنوات.",
                      "الامتناع عن تسليم ميراث أي وريث يرتب مسؤولية مدنية وجنائية وفق تعديلات قانون المواريث.",
                  ),
              recommendedPackageId = "deep_60",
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
          "كيف أحصل على إعلام الوراثة وما إجراءات تقسيم التركة قانونياً؟",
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

  const val COUNSELOR_NAME_AR = "مستشارة مها عماد إبراهيم"
  const val COUNSELOR_NAME_EN = "Counselor Maha Emad Ibrahim"
  const val COUNSELOR_TITLE_AR = "محاماة واستشارات قانونية متكاملة — جمهورية مصر العربية"
  const val COUNSELOR_TITLE_EN = "Attorney & Legal Consultant — Arab Republic of Egypt"
  const val OFFICE_BRAND_NAME = "مكتب مستشارة مها عماد إبراهيم"
  const val OFFICE_ADDRESS_AR =
      "132 شارع مصر والسودان - بجوار استديو هيلتون - مدخل استديو زغلول - الدور الثاني - القاهرة"
  const val OFFICE_HOURS_AR = "السبت – الخميس • 12:00 ظهراً – 09:00 مساءً (بتوقيت القاهرة)"
  const val WHATSAPP_DISPLAY = "01033271362"
  const val WHATSAPP_E164 = "201033271362"
  const val PHONE_DISPLAY = "01115362884"

  val egyptGovernorates: List<String> =
      listOf(
          "القاهرة",
          "الجيزة",
          "الإسكندرية",
          "القليوبية",
          "الدقهلية",
          "الشرقية",
          "الغربية",
          "المنوفية",
          "أسيوط",
          "سوهاج",
          "الأقصر وأسوان",
          "مدن القناة والبحر الأحمر",
          "أخرى داخل مصر / مقيم بالخارج",
      )

  val officeBranches: List<Pair<String, String>> =
      listOf(
          "المقر الرئيسي المعتمد — القاهرة" to OFFICE_ADDRESS_AR,
      )
}
