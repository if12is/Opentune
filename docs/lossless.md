# Lossless audio server / خادم الصوت اللاقطعي

## English

OpenTune Arabic ships its own lossless add-on: a Cloudflare Worker (`services/lossless-addon`) deployed to the fork owner's account at `https://opentune-arabic-lossless.if12is.workers.dev`. It finds native FLAC files (Internet Archive, Musopen, NetEase) and returns the original media URL; audio never passes through the Worker.

**For listeners:** nothing to install. The sources appear under Settings → Audio → Audio add-ons ("Added by admin") on Android/TV, desktop (Sources) and the web player (Audio sources). Turn lossless playback on and set the order in Sources. On a phone, the first lookup silently verifies the device (hardware-backed key). To use lossless on the web player or desktop, open Audio add-ons, press Verify, and approve the link/code in the OpenTune Arabic phone app.

**Redeploy:** push to `main` any change under `services/lossless-addon/` (or run the "Deploy lossless add-on" workflow manually). Required GitHub settings: secrets `CLOUDFLARE_API_TOKEN`, `CLOUDFLARE_ACCOUNT_ID`; variable `SIGNING_CERT_SHA256` (SHA-256 of the release signing certificate). If you change the app's signing key, update that variable and redeploy, otherwise devices are rejected. To pause the service set `PAUSED = "true"` in `wrangler.toml`.

## العربية

يأتي OpenTune Arabic بخادم صوت لاقطعي (FLAC) خاص به: Cloudflare Worker في المجلد `services/lossless-addon` ومنشور على حساب مالك النسخة على العنوان `https://opentune-arabic-lossless.if12is.workers.dev`. يبحث عن ملفات FLAC الأصلية (Internet Archive وMusopen وNetEase) ويعيد رابط الملف الأصلي، ولا يمر الصوت عبر الخادم.

**للمستمعين:** لا حاجة لأي إعداد. تظهر المصادر تلقائياً في الإعدادات ← الصوت ← إضافات الصوت (مصادر «أضافها المشرف») في أندرويد/التلفاز وسطح المكتب والمشغّل على الويب. فعّل التشغيل اللاقطعي ورتّب المصادر. على الهاتف يتم التحقق من الجهاز تلقائياً. أما في المتصفح أو سطح المكتب فاضغط «تحقق» ثم وافق على الرابط/الرمز من تطبيق OpenTune Arabic على الهاتف.

**إعادة النشر:** ادفع أي تعديل داخل `services/lossless-addon/` إلى فرع `main` (أو شغّل سير العمل «Deploy lossless add-on» يدوياً). المطلوب في GitHub: الأسرار `CLOUDFLARE_API_TOKEN` و`CLOUDFLARE_ACCOUNT_ID` والمتغيّر `SIGNING_CERT_SHA256` (بصمة SHA-256 لشهادة توقيع التطبيق). عند تغيير مفتاح التوقيع حدّث المتغيّر وأعد النشر وإلا سترفض الأجهزة. لإيقاف الخدمة مؤقتاً اجعل `PAUSED = "true"` في `wrangler.toml`.
