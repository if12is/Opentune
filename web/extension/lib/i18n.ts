/**
 * The extension's own pages (popup, lyric/add-on grant, Discord connect) in Arabic or English.
 * Written in English at every call site; `t` looks the sentence up in AR and falls back to it.
 * The language follows the browser: any Arabic locale means Arabic and right-to-left.
 */

export type Lang = 'ar' | 'en';

export function detectLang(languages: readonly string[] | undefined | null): Lang {
  return (languages ?? []).some((l) => /^ar(\b|-|_)/i.test(l ?? '')) ? 'ar' : 'en';
}

function browserLanguages(): string[] {
  try {
    const list = typeof navigator !== 'undefined' ? navigator.languages : undefined;
    if (list?.length) return [...list];
    return typeof navigator !== 'undefined' && navigator.language ? [navigator.language] : [];
  } catch {
    return [];
  }
}

export const lang: Lang = detectLang(browserLanguages());

const AR: Record<string, string> = {
  'OpenTune Arabic': 'OpenTune العربية',
  // Popup: headings and chrome
  'Player': 'المشغّل',
  'Accounts': 'الحسابات',
  'Lyric sources': 'مصادر الكلمات',
  'Audio add-ons': 'إضافات الصوت',
  'Open player': 'افتح المشغّل',
  'Show player': 'أظهر المشغّل',
  'Extension updates': 'تحديثات الإضافة',
  // Player rows
  'Not open': 'غير مفتوح',
  'Open the player to start listening.': 'افتح المشغّل لتبدأ الاستماع.',
  'Open in {n} tabs': 'مفتوح في {n} علامات تبويب',
  'Open in a tab': 'مفتوح في علامة تبويب',
  'Connected': 'متصل',
  'Show': 'إظهار',
  'Open, not connected': 'مفتوح وغير متصل',
  'Reload the tab if this doesn’t change.': 'أعد تحميل علامة التبويب إن لم يتغير هذا.',
  'Reload': 'إعادة تحميل',
  // Accounts
  'Checking…': 'جارٍ الفحص…',
  'Sign in': 'تسجيل الدخول',
  'Signed out in this browser': 'غير مسجَّل الدخول في هذا المتصفح',
  'Not used by OpenTune Arabic': 'لا يستخدمه OpenTune العربية',
  'Connect': 'اتصال',
  'Couldn’t read your account': 'تعذّرت قراءة حسابك',
  'Retry': 'أعد المحاولة',
  'Disconnect': 'قطع الاتصال',
  'Stop using this account in OpenTune Arabic. You stay signed in to YouTube.': 'أوقف استخدام هذا الحساب في OpenTune العربية. تبقى مسجَّل الدخول في YouTube.',
  'Stop using this account in OpenTune Arabic. You stay signed in to Spotify.': 'أوقف استخدام هذا الحساب في OpenTune العربية. تبقى مسجَّل الدخول في Spotify.',
  'Couldn’t read the session': 'تعذّرت قراءة الجلسة',
  'Not connected': 'غير متصل',
  'Showing what you play': 'يعرض ما تشغّله',
  'Connecting…': 'جارٍ الاتصال…',
  'Couldn’t connect': 'تعذّر الاتصال',
  'On, waiting for a song': 'يعمل وينتظر أغنية',
  'Presence off': 'العرض متوقف',
  'Forget this Discord account.': 'انسَ حساب Discord هذا.',
  'Failed, retry': 'فشل، أعد المحاولة',
  'The extension’s background didn’t answer.': 'لم تردّ خلفية الإضافة.',
  // Host access
  'Remove': 'إزالة',
  'The browser kept this permission.': 'أبقى المتصفح هذا الإذن.',
  'Stop OpenTune Arabic reaching {host}. The player asks again if it needs it.': 'أوقف وصول OpenTune العربية إلى {host}. يطلبه المشغّل من جديد إن احتاجه.',
  '{n} of {total} allowed': 'المسموح {n} من {total}',
  'None allowed. The player asks when it needs one.': 'لا شيء مسموح. يطلب المشغّل الإذن عند الحاجة.',
  'OpenTune Arabic can’t reach every site it needs': 'لا يستطيع OpenTune العربية الوصول إلى كل المواقع التي يحتاجها',
  'Without it, YouTube Music, sign-in or the player connection may not work.': 'من دون ذلك قد لا يعمل YouTube Music أو تسجيل الدخول أو اتصال المشغّل.',
  'Allow access': 'السماح بالوصول',
  'Not allowed.': 'غير مسموح.',
  'Couldn’t read the permissions.': 'تعذّرت قراءة الأذونات.',
  // Updates
  'Check for updates': 'التحقق من التحديثات',
  'Open extension manager': 'افتح مدير الإضافات',
  'Open about:addons in a new tab.': 'افتح about:addons في علامة تبويب جديدة.',
  'Open chrome://extensions in a new tab.': 'افتح chrome://extensions في علامة تبويب جديدة.',
  'Checking for updates…': 'جارٍ التحقق من التحديثات…',
  'A browser-verified update is ready.': 'يتوفر تحديث تحقّق منه المتصفح.',
  'Restart extension to update': 'أعد تشغيل الإضافة للتحديث',
  'Update service is unavailable. Try again later.': 'خدمة التحديث غير متاحة. جرّب لاحقًا.',
  'The update information is invalid.': 'معلومات التحديث غير صالحة.',
  'You’re up to date (v{v}).': 'أنت على أحدث إصدار (v{v}).',
  'The update download is invalid.': 'رابط تنزيل التحديث غير صالح.',
  'v{v} is available. Browser-store installs update automatically. For a ZIP install, download, replace the unpacked files, then reload it in the extension manager.': 'الإصدار v{v} متاح. تُحدَّث النسخ المثبّتة من متجر المتصفح تلقائيًا. إن ثبّتّ الإضافة من ملف ZIP فنزّله واستبدل الملفات المفكوكة ثم أعد تحميلها من مدير الإضافات.',
  'Download v{v}': 'تنزيل v{v}',
  'Could not check for updates.': 'تعذّر التحقق من التحديثات.',
  // Grant page
  'OpenTune Arabic: lyric sources': 'OpenTune العربية: مصادر الكلمات',
  'Allow lyric sources': 'السماح بمصادر الكلمات',
  'These lyric providers don’t let web pages ask them directly, so OpenTune Arabic asks through the extension. Your browser will ask you to confirm.': 'لا تسمح جهات الكلمات هذه لصفحات الويب بطلبها مباشرة، لذا يطلبها OpenTune العربية عبر الإضافة. سيطلب منك المتصفح التأكيد.',
  'Allow': 'السماح',
  'OpenTune Arabic: audio add-ons': 'OpenTune العربية: إضافات الصوت',
  'Allow audio add-ons': 'السماح بإضافات الصوت',
  'Allow this audio add-on': 'السماح بإضافة الصوت هذه',
  'These add-ons don’t let web pages ask them directly, so the OpenTune Arabic web player asks through the extension. Your browser will ask you to confirm.': 'لا تسمح هذه الإضافات لصفحات الويب بطلبها مباشرة، لذا يطلبها مشغّل الويب في OpenTune العربية عبر الإضافة. سيطلب منك المتصفح التأكيد.',
  'Nothing to allow here. Go back to OpenTune Arabic and try again.': 'لا شيء للسماح به هنا. ارجع إلى OpenTune العربية وحاول مرة أخرى.',
  'Already allowed. You can close this tab.': 'مسموح بالفعل. يمكنك إغلاق علامة التبويب هذه.',
  'Done. You can close this tab and go back to OpenTune Arabic. You can remove access any time from the OpenTune Arabic toolbar button.': 'تم. يمكنك إغلاق علامة التبويب والعودة إلى OpenTune العربية. ويمكنك إزالة الوصول في أي وقت من زر OpenTune العربية في شريط الأدوات.',
  'Not allowed. Those sources stay off.': 'غير مسموح. تبقى تلك المصادر متوقفة.',
  // Discord page
  'OpenTune Arabic: connect Discord': 'OpenTune العربية: ربط Discord',
  'Show what you’re playing on Discord': 'اعرض ما تستمع إليه على Discord',
  'OpenTune Arabic reads your Discord session from a discord.com tab and keeps it in this extension. The web player never sees it.': 'يقرأ OpenTune العربية جلسة Discord من علامة تبويب discord.com ويحتفظ بها داخل هذه الإضافة. لا يراها مشغّل الويب أبدًا.',
  'This uses your account’s own token, which Discord’s terms don’t allow. Use it at your own risk.': 'يستخدم هذا رمز حسابك نفسه، وشروط Discord لا تسمح بذلك. استخدمه على مسؤوليتك.',
  'Connect Discord': 'ربط Discord',
  'To show what you play, the extension talks to Discord with the session your phone hands it. Allow it to reach discord.com, then go back to OpenTune Arabic and scan the code with your phone.': 'لعرض ما تشغّله تتحدث الإضافة مع Discord بالجلسة التي يسلّمها هاتفك. اسمح لها بالوصول إلى discord.com ثم ارجع إلى OpenTune العربية وامسح الرمز بهاتفك.',
  'Allow discord.com': 'السماح بـ discord.com',
  'Not allowed. Discord stays off.': 'غير مسموح. يبقى Discord متوقفًا.',
  'Allowed. Go back to OpenTune Arabic and make the code.': 'تم السماح. ارجع إلى OpenTune العربية وأنشئ الرمز.',
  'Connected as {name}. You can close this tab.': 'تم الربط باسم {name}. يمكنك إغلاق علامة التبويب هذه.',
  'your account': 'حسابك',
  'Waiting for you to sign in to Discord in its tab…': 'بانتظار تسجيل دخولك إلى Discord في علامة تبويبه…',
  'Still trying to read the Discord tab ({problem}).': 'ما زلنا نحاول قراءة علامة تبويب Discord ({problem}).',
  'Couldn’t read your Discord session ({problem}). Reload discord.com and press Connect again.': 'تعذّرت قراءة جلسة Discord ({problem}). أعد تحميل discord.com ثم اضغط «ربط» من جديد.',
  'Sign in to Discord in the tab that opened. This page will notice.': 'سجّل الدخول إلى Discord في علامة التبويب التي فُتحت. ستلاحظ هذه الصفحة ذلك.',
  'Reading your Discord session…': 'جارٍ قراءة جلسة Discord…',
  'Checking the session with Discord…': 'جارٍ التحقق من الجلسة مع Discord…',
  'Opened Discord in a new tab to read your session there. Sign in if it asks.': 'فتحنا Discord في علامة تبويب جديدة لقراءة جلستك هناك. سجّل الدخول إن طُلب منك.',
  'Discord shows as signed out in its tab. Sign in at discord.com, then press Connect again.': 'يظهر Discord غير مسجَّل الدخول في علامة تبويبه. سجّل الدخول في discord.com ثم اضغط «ربط» من جديد.',
};

function fill(text: string, vars?: Record<string, string | number>): string {
  if (!vars) return text;
  return text.replace(/\{(\w+)\}/g, (whole, key: string) => (vars[key] === undefined ? whole : String(vars[key])));
}

/** The sentence in the page's language. Unknown sentences (a browser's own error text) pass through. */
export function t(en: string, vars?: Record<string, string | number>): string {
  return fill(lang === 'ar' ? (AR[en] ?? en) : en, vars);
}

/** The English text of an element is its key: `<h2 data-t>Accounts</h2>`. Also sets lang and direction. */
export function translatePage(root: ParentNode = document): void {
  document.documentElement.lang = lang;
  document.documentElement.dir = lang === 'ar' ? 'rtl' : 'ltr';
  if (lang !== 'ar') return;
  root.querySelectorAll<HTMLElement>('[data-t]').forEach((el) => {
    el.textContent = t((el.textContent ?? '').replace(/\s+/g, ' ').trim());
  });
  root.querySelectorAll<HTMLElement>('[data-t-attr]').forEach((el) => {
    const [attr, ...rest] = (el.dataset.tAttr ?? '').split(':');
    const key = rest.join(':');
    if (attr && key) el.setAttribute(attr, t(key));
  });
  const title = document.title;
  document.title = t(title);
}
