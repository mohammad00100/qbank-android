# دليل التوقيع والنشر على متجر Google Play (Qbank Android v8)

## 1. توليد APK و AAB موقّع تلقائياً عبر GitHub Actions
1. أنشئ مفتاح توقيع واحد (Keystore) على جهازك:
   `keytool -genkey -v -keystore qbank-release.jks -keyalg RSA -keysize 2048 -validity 10000 -alias qbank`
2. حوّل الملف إلى Base64 وأضفه مع كلمات المرور في **GitHub Repo > Settings > Secrets and variables > Actions**:
   - `KEYSTORE_BASE64`
   - `KEYSTORE_PASSWORD`
   - `KEY_ALIAS` (`qbank`)
   - `KEY_PASSWORD`
3. عند كل Push أو تشغيل يدوي من تبويب **Actions**، سيُنتج GitHub تلقائياً:
   - `Qbank-Release-APK` (للتثبيت المباشر على أندرويد — الحجم المتوقّع ~5–7 MB)
   - `Qbank-PlayStore-AAB` (للرفع المباشر على Google Play Console)

## 2. قائمة امتثال Google Play Data Safety (جاهزة داخل الكود)
- **حذف الحساب داخل التطبيق:** متوفر عبر `POST /api/v1/data/requests` (مطلب إلزامي من Google Play).
- **تشفير الجلسات:** جميع الرموز محفوظة بـ `EncryptedSharedPreferences` (AES256-GCM) والاتصال HTTPS حصراً (`cleartextTrafficPermitted="false"`).
- **صلاحيات محدودة:** فقط `INTERNET`, `ACCESS_NETWORK_STATE`, و`POST_NOTIFICATIONS` الاختياري للتذكير المحلي.
