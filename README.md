# Mono Studio Launcher

مشروع Android أصلي باسم الحزمة `com.monostudio.launcher`، مبني بـ Kotlin وJetpack Compose، بواجهة داكنة أحادية اللون.

## المرحلة الأولى

- تهيئة مشروع Android/Gradle من المستودع الفارغ.
- تعريف التطبيق كمرشح لدور الشاشة الرئيسية في Android.
- قراءة التطبيقات القابلة للتشغيل من `PackageManager` بدل بيانات تجريبية.
- عرض التطبيقات وفتحها، مع درج تطبيقات وبحث فوري.
- واجهة عربية أولية بألوان الأسود والأبيض والرمادي.
- بناء APK Debug على GitHub Actions ورفعه كملف قابل للتنزيل.

## تنزيل APK من الهاتف

بعد تشغيل سير عمل GitHub Actions، افتح تبويب **Actions** في المستودع، واختر أحدث تشغيل ناجح باسم **Build Android APK**، ثم نزّل ملف **MonoStudioLauncher-debug** من قسم Artifacts. يحتوي الأرشيف المنزّل على `app-debug.apk`.

## البناء محليًا

افتح المشروع في Android Studio وثبّت Android SDK Platform 35 عند الطلب، ثم نفّذ Gradle Sync وابنِ وحدة `app`. يتضمن المشروع Gradle Wrapper، والحد الأدنى المدعوم حاليًا Android 8.0 (API 26).
