# تطبيق Qbank للأندرويد (الإصدار الكامل v2.18.0 — مرتبط رسمياً بـ `jokerx.shop/api/v1`)

مشروع Android Studio أصلي 100% (Kotlin + Jetpack Compose Material 3 + Retrofit + OkHttp + Room + Paging 3 + Coil + WorkManager + Hilt) بدون WebView وبدون أي بيانات وهمية، ومبني بالكامل على **عقد OpenAPI 3.1 الرسمي الموجود بالفعل على الاستضافة (`https://jokerx.shop/api/v1`)** — بصفر تعديل على ملفات الموقع أو جداول قاعدة البيانات (110 جداول).

## الميزات الحقيقية المرتبطة 100% بالسيرفر (مستخدم عادي فقط)
- **مصادقة Bearer JWT + تدوير Refresh Token آمن**: `POST /auth/login` (يدعم 2FA OTP)، `POST /auth/refresh` مُسلسَل بـ Lock لحماية التوكن أحادي الاستخدام، وحفظ مشفّر عبر `EncryptedSharedPreferences`.
- **الخلاصة والمجتمع (تصميم Facebook + LinkedIn)**: `GET /feed` بالـ Cursor Pagination + Room Offline-First، إنشاء مناقشة (`POST /discussions` مع `request_key` لمنع التكرار)، الإعجاب (`PUT/DELETE /posts/{id}/like`)، الحفظ (`PUT/DELETE /posts/{id}/saved`)، التعليقات والردود المتداخلة (`GET/POST /posts/{id}/comments`)، والمشاركة الأصلية.
- **الامتحانات والأخطاء ولوحة التقدّم (حقيقية بالكامل)**:
  - دليل الوحدات والامتحانات وحصة المحاولات: `GET /exams/directory`.
  - محرّك امتحان أصلي متكامل: `POST /exams/{id}/attempts`، حفظ الإجابات المرقّمة `PUT /attempts/{id}/answers`، والتسليم `POST /attempts/{id}/submit`.
  - مراجعة الأخطاء وحلّها: `GET /mistakes` و `PUT /mistakes/{id}/resolved`.
  - لوحة التقدّم والإحصائيات: `GET /dashboard`.
- **البحث والإشعارات والملف الشخصي**: `GET /search` (مع Debounce 400ms)، `GET /notifications`، `POST /notifications/read-all`، `GET /me`، وتبديل فوري بين العربية (RTL) والإنجليزية (LTR).
- **حماية الاستضافة**: لا يوجد أي اتصال مباشر بقاعدة البيانات، كاش OkHttp بسعة 20MB، `RateLimitInterceptor` يحترم `429 Retry-After`، مزامنة خلفية كل 60 دقيقة عبر `GET /sync` بترويسة `If-None-Match` (ETag → `304 Not Modified`)، وضغط الصور بـ WebP أقل من 400KB قبل الرفع.

## خطوات توليد ملف APK في Android Studio
1. فك ضغط `Qbank_JokerX_Android_Full_v2.zip` وافتح مجلد `QbankAndroidV2` في **Android Studio (Ladybug 2024.2+)** مع **JDK 17**.
2. انتظر اكتمال **Gradle Sync**.
3. اختر `Build > Build Bundle(s) / APK(s) > Build APK(s)` (أو `Generate Signed Bundle / APK` للنشر).
