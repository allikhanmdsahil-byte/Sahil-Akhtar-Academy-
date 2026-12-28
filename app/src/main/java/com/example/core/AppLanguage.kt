package com.example.core

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.academyPrefs by preferencesDataStore(name = "academy_preferences")
private val KEY_LANGUAGE = stringPreferencesKey("app_language")

enum class AppLanguage(val code: String, val label: String, val isRtl: Boolean) {
    EN("en", "English", false),
    HI("hi", "हिन्दी", false),
    HINGLISH("hinglish", "Hinglish", false),
    UR("ur", "اردو", true),
    AR("ar", "العربية", true);

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: EN
    }
}

class PreferencesManager(private val context: Context) {
    val languageFlow: Flow<AppLanguage> = context.academyPrefs.data.map { prefs ->
        AppLanguage.fromCode(prefs[KEY_LANGUAGE])
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.academyPrefs.edit { prefs ->
            prefs[KEY_LANGUAGE] = language.code
        }
    }
}

@Immutable
data class AcademyStrings(
    val appTitle: String,
    val tagline: String,
    val signInGoogle: String,
    val signInNotice: String,
    val paymentTitle: String,
    val waitingApprovalTitle: String,
    val waitingApprovalDesc: String,
    val onboardingTitle: String,
    val tabHome: String,
    val tabLearn: String,
    val tabTasks: String,
    val tabRanks: String,
    val tabMore: String,
    val welcomeBack: String,
    val learningProgress: String,
    val performanceScore: String,
    val competitiveRank: String,
    val lifetimeAccess: String,
    val mentorshipSixMonths: String,
    val superAdminBadge: String,
    val previewModeBanner: String,
    val exitPreview: String,
    val submitTransactionId: String,
    val lockedAccessNotice: String
)

fun stringsFor(language: AppLanguage): AcademyStrings = when (language) {
    AppLanguage.EN -> AcademyStrings(
        appTitle = "Sahil Akhtar Academy",
        tagline = "Master digital skills with verified mentorship, structured courses, and AI-assisted evaluation.",
        signInGoogle = "Continue with Google",
        signInNotice = "Accounts are verified manually by the Super Admin after payment confirmation. Roles cannot be self-selected.",
        paymentTitle = "Submit Payment Verification",
        waitingApprovalTitle = "Waiting for Approval",
        waitingApprovalDesc = "Your Transaction ID has been submitted and is locked pending manual bank verification by the Super Admin (usually 1–2 days).",
        onboardingTitle = "Complete Mandatory Profile",
        tabHome = "Home",
        tabLearn = "Learn",
        tabTasks = "Tasks",
        tabRanks = "Ranks",
        tabMore = "More",
        welcomeBack = "Welcome back",
        learningProgress = "Learning Progress",
        performanceScore = "Performance Score",
        competitiveRank = "Verified Rank",
        lifetimeAccess = "Lifetime Content Access",
        mentorshipSixMonths = "6-Month Mentorship Support",
        superAdminBadge = "Exclusive Owner",
        previewModeBanner = "Student Preview Mode — Read-only view. Real student data is protected.",
        exitPreview = "Return to Super Admin",
        submitTransactionId = "Submit Transaction ID",
        lockedAccessNotice = "Paid courses, live sessions, and dashboards stay locked until Super Admin approves your payment."
    )
    AppLanguage.HI -> AcademyStrings(
        appTitle = "साहिल अख्तर अकादमी",
        tagline = "सत्यापित मेंटरशिप, संरचित कोर्स और AI मूल्यांकन के साथ डिजिटल कौशल में महारत हासिल करें।",
        signInGoogle = "Google से जारी रखें",
        signInNotice = "भुगतान पुष्टि के बाद सुपर एडमिन द्वारा खाता मैन्युअल रूप से सत्यापित किया जाता है।",
        paymentTitle = "भुगतान सत्यापन जमा करें",
        waitingApprovalTitle = "स्वीकृति की प्रतीक्षा है",
        waitingApprovalDesc = "आपका ट्रांज़ैक्शन आईडी जमा कर दिया गया है और सुपर एडमिन की जांच के लिए लॉक है (सामान्यतः 1–2 दिन)।",
        onboardingTitle = "अनिवार्य प्रोफ़ाइल पूरा करें",
        tabHome = "होम",
        tabLearn = "सीखें",
        tabTasks = "कार्य",
        tabRanks = "रैंक",
        tabMore = "अधिक",
        welcomeBack = "स्वागत है",
        learningProgress = "सीखने की प्रगति",
        performanceScore = "प्रदर्शन स्कोर",
        competitiveRank = "सत्यापित रैंक",
        lifetimeAccess = "आजीवन कोर्स एक्सेस",
        mentorshipSixMonths = "6 महीने मेंटरशिप सपोर्ट",
        superAdminBadge = "एकमात्र स्वामी",
        previewModeBanner = "स्टूडेंट प्रीव्यू मोड — केवल देखने के लिए। वास्तविक डेटा सुरक्षित है।",
        exitPreview = "सुपर एडमिन पर लौटें",
        submitTransactionId = "ट्रांज़ैक्शन आईडी जमा करें",
        lockedAccessNotice = "सुपर एडमिन की स्वीकृति तक डैशबोर्ड और पेड कोर्स लॉक रहेंगे।"
    )
    AppLanguage.HINGLISH -> AcademyStrings(
        appTitle = "Sahil Akhtar Academy",
        tagline = "Verified mentorship, structured courses aur AI evaluation ke saath digital skills master karein.",
        signInGoogle = "Google se Continue karein",
        signInNotice = "Payment verify hone ke baad Super Admin manually role assign karte hain. Role self-select nahi ho sakta.",
        paymentTitle = "Payment Verification Submit Karein",
        waitingApprovalTitle = "Approval Ka Intezar Hai",
        waitingApprovalDesc = "Aapka Transaction ID submit ho chuka hai aur Super Admin ke manual bank verification ke liye locked hai (1–2 din).",
        onboardingTitle = "Mandatory Profile Setup",
        tabHome = "Home",
        tabLearn = "Learn",
        tabTasks = "Tasks",
        tabRanks = "Ranks",
        tabMore = "More",
        welcomeBack = "Welcome back",
        learningProgress = "Learning Progress",
        performanceScore = "Performance Score",
        competitiveRank = "Verified Rank",
        lifetimeAccess = "Lifetime Course Access",
        mentorshipSixMonths = "6-Month Mentorship Support",
        superAdminBadge = "Exclusive Owner",
        previewModeBanner = "Student Preview Mode — Sirf dekhne ke liye. Real data safe hai.",
        exitPreview = "Super Admin par Wapas",
        submitTransactionId = "Transaction ID Submit Karein",
        lockedAccessNotice = "Super Admin approval tak paid courses aur dashboard locked rahenge."
    )
    AppLanguage.UR -> AcademyStrings(
        appTitle = "ساحل اختر اکیڈمی",
        tagline = "تصدیق شدہ مینٹرشپ، منظم کورسز اور AI جائزے کے ساتھ ڈیجیٹل مہارتیں سیکھیں۔",
        signInGoogle = "Google کے ساتھ جاری رکھیں",
        signInNotice = "ادائیگی کی تصدیق کے بعد سپر ایڈمن دستی طور پر کردار تفویض کرتا ہے۔",
        paymentTitle = "ادائیگی کی تصدیق جمع کریں",
        waitingApprovalTitle = "منظوری کا انتظار",
        waitingApprovalDesc = "آپ کی ٹرانزیکشن آئی ڈی موصول ہو گئی ہے اور سپر ایڈمن کی تصدیق کے زیر التواء ہے (عموماً 1–2 دن)۔",
        onboardingTitle = "لازمی پروفائل مکمل کریں",
        tabHome = "ہوم",
        tabLearn = "سیکھیں",
        tabTasks = "اسائنمنٹس",
        tabRanks = "رینکنگ",
        tabMore = "مزید",
        welcomeBack = "خوش آمدید",
        learningProgress = "تعلیمی پیش رفت",
        performanceScore = "کارکردگی اسکور",
        competitiveRank = "تصدیق شدہ رینک",
        lifetimeAccess = "تاحیات کورس رسائی",
        mentorshipSixMonths = "6 ماہ کی مینٹرشپ سپورٹ",
        superAdminBadge = "واحد مالک",
        previewModeBanner = "اسٹوڈنٹ پریویو موڈ — صرف دیکھنے کے لیے۔ اصل ڈیٹا محفوظ ہے۔",
        exitPreview = "سپر ایڈمن پر واپس جائیں",
        submitTransactionId = "ٹرانزیکشن آئی ڈی جمع کریں",
        lockedAccessNotice = "سپر ایڈمن کی منظوری تک تمام پیڈ کورسز اور ڈیش بورڈ مقفل رہیں گے۔"
    )
    AppLanguage.AR -> AcademyStrings(
        appTitle = "أكاديمية ساحل أختر",
        tagline = "أتقن المهارات الرقمية عبر إرشاد معتمد ودورات منظمة وتقييم مدعوم بالذكاء الاصطناعي.",
        signInGoogle = "المتابعة باستخدام Google",
        signInNotice = "يتم التحقق من الحسابات يدوياً من قبل المشرف الأعلى بعد تأكيد الدفع.",
        paymentTitle = "إرسال تأكيد الدفع",
        waitingApprovalTitle = "بانتظار الموافقة",
        waitingApprovalDesc = "تم إرسال رقم المعاملة وهو قيد المراجعة البنكية اليدوية من المشرف الأعلى (عادة 1–2 يوم).",
        onboardingTitle = "إكمال الملف الشخصي الإلزامي",
        tabHome = "الرئيسية",
        tabLearn = "التعلم",
        tabTasks = "المهام",
        tabRanks = "الترتيب",
        tabMore = "المزيد",
        welcomeBack = "مرحباً بعودتك",
        learningProgress = "تقدم التعلم",
        performanceScore = "درجة الأداء",
        competitiveRank = "الترتيب المعتمد",
        lifetimeAccess = "وصول مدى الحياة للمحتوى",
        mentorshipSixMonths = "دعم إرشادي لمدة 6 أشهر",
        superAdminBadge = "المالك الوحيد",
        previewModeBanner = "وضع معاينة الطالب — للقراءة فقط. البيانات الحقيقية محمية.",
        exitPreview = "العودة للمشرف الأعلى",
        submitTransactionId = "إرسال رقم المعاملة",
        lockedAccessNotice = "تبقى الدورات المدفوعة ولوحة التحكم مقفلة حتى موافقة المشرف الأعلى."
    )
}
