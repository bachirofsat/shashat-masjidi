# شاشة مسجدي — Shashat Masjidi (v1.5.0)

**منظومة أندرويد جزائرية مفتوحة المصدر ومجانية 100%** لشاشات مواقيت الصلاة في المساجد (TV Box 16:9) والهواتف الذكية، مصمّمة وفق المرجعية الدينية الوطنية الجزائرية (وزارة الشؤون الدينية والأوقاف).

- **صاحب المبادرة والمطوّر:** حميدي البشير (`0696380965` — `bachirofsat@gmail.com`)
- **الصفة:** مشروع مجاني 100% في سبيل الله (صدقة جارية على والده رحمه الله) — متاح للتبني الكامل والتطوير المؤسسي من طرف **وزارة الشؤون الدينية والأوقاف** ومديرياتها الولائية.
- **الترخيص:** رخصة المصدر المفتوح **MIT License** (انظر ملف `LICENSE`).

---

## الروابط الرسمية المباشرة
- **صفحة المشروع والمصلين:** https://bachirofsat.github.io/shashat-masjidi/
- **لوحة تحكم الإمام عن بُعد (Gmail):** https://bachirofsat.github.io/shashat-masjidi/imam.html
- **التحميل المباشر لملف APK (`v1.5.0`):** https://bachirofsat.github.io/shashat-masjidi/shashat-masjidi.apk
- **كود تطبيق Downloader على TV Box:** `6549653`
- **ملف التحديث التلقائي (OTA):** https://bachirofsat.github.io/shashat-masjidi/version.json

---

## بنية المصدر المفتوح (Source Code Structure)
```text
shashat-masjidi/
├── app/
│   ├── build.gradle.kts                  # إعدادات البناء (Kotlin + Jetpack Compose, SDK 35)
│   └── src/main/
│       ├── AndroidManifest.xml           # صلاحيات BOOT_COMPLETED وFileProvider وDeep Links
│       ├── assets/
│       │   ├── algeria_mosques.geojson   # قاعدة 8,012 مسجداً جزائرياً (OpenStreetMap ODbL)
│       │   ├── quran_warsh.json          # المصحف الشريف كاملاً برواية ورش عن نافع (KFGQPC)
│       │   └── quran_hafs.json           # المصحف الشريف كاملاً برواية حفص عن عاصم (KFGQPC)
│       ├── res/
│       │   ├── font/                     # الخط القندوسي المغاربي + خطوط المصحف ورش وحفص
│       │   └── raw/                      # تسجيلات الأذان الحقيقي (عادي + الفجر + تنبيه)
│       └── java/dz/masjidi/screen/
│           ├── MainActivity.kt           # النواة الرئيسية والمؤقت التلقائي والمزامنة السحابية
│           ├── calc/                     # الحساب الفلكي الجزائري (18°/17° مالكي) والقبلة والهجري
│           ├── data/                     # الإعدادات، SQLite للمساجد والمصحف، حمائم المسجد، CloudSync
│           ├── audio/                    # مشغّل الأذان والتنبيهات
│           ├── boot/                     # التشغيل التلقائي بعد الإقلاع وانقطاع الكهرباء
│           ├── update/                   # نظام التحديث التلقائي المباشر OTA
│           └── ui/                       # شاشات Compose (المواقيت، المصحف، حمائم ورمضان، الوزارة، الإعدادات)
├── docs/
│   ├── index.html                        # صفحة الهبوط للمصلين
│   ├── imam.html                         # لوحة تحكم الإمام عن بُعد (Firebase Auth + Firestore)
│   ├── version.json                      # ملف تعريف الإصدار للتحديث التلقائي
│   └── study-djelfa-a4.pdf               # دراسة المشروع الرسمية لمديرية الشؤون الدينية بالجلفة
├── firestore.rules                       # قواعد أمان قاعدة البيانات السحابية
└── LICENSE                               # رخصة المصدر المفتوح MIT
```

---

## طريقة بناء التطبيق من المصدر (للفريق التقني بالمديرية / الوزارة)
### المتطلبات
- **JDK 17** أو **JDK 21**
- **Android SDK** (`compileSdk 35`, `build-tools 35.0.0`)
- **Gradle 8.8** (أو عبر **Android Studio**)

### أوامر البناء
```bash
git clone https://github.com/bachirofsat/shashat-masjidi.git
cd shashat-masjidi
gradle assembleRelease --no-daemon
```
يُنتج ملف الـ APK الجاهز في:
`app/build/outputs/apk/release/app-release.apk`

### نقل ملكية السحابة إلى الوزارة (اختياري عند التبني الوطني)
يمكن للفريق التقني بالوزارة استبدال إعدادات Firebase في `docs/imam.html` و`CloudSyncManager.kt` بمشروع Firebase/GCP الرسمي للوزارة ونشر نفس ملف `firestore.rules` خلال دقائق، مع الاحتفاظ بملكية كاملة للبيانات والكود.
