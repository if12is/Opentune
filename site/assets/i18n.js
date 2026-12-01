// Language, direction and Arabic font for every page. Each page sets window.OT_STRINGS =
// { ar: {...}, en: {...} } before this runs; the strings shared by all pages are below.
// Elements say what they show with data-i18n="key" (innerHTML) and data-i18n-attr="attr:key;...".
// The Arabic text is also written into each page's HTML, so the page reads without scripts.
(() => {
  const FONTS = [
    ["plex", "IBM Plex Sans Arabic"],
    ["readex", "Readex Pro"],
    ["tajawal", "Tajawal"],
    ["kufi", "Noto Kufi Arabic"],
  ];
  const COMMON = {
    ar: {
      "skip": "انتقل إلى المحتوى",
      "brand.suffix": "العربية",
      "brand.aria": "OpenTune العربية، الصفحة الرئيسية",
      "nav.features": "المزايا",
      "nav.download": "التنزيل",
      "nav.releases": "الإصدارات",
      "nav.player": "مشغّل الويب",
      "nav.faq": "الأسئلة الشائعة",
      "nav.get": "حمّل التطبيق",
      "nav.main": "التنقل الرئيسي",
      "nav.getShort": "حمّل",
      "nav.tabs": "التنقل السريع",
      "tab.home": "الرئيسية",
      "tab.faq": "الأسئلة",
      "tab.player": "المشغّل",
      "tab.addons": "الإضافات",
      "tab.privacy": "الخصوصية",
      "lang.toggle": "English",
      "lang.aria": "Switch the page to English",
      "font.label": "الخط العربي",
      "font.name": "الخط",
      "foot.tagline": "مشغّل موسيقى حر ومفتوح المصدر لأندرويد والتلفاز وسطح المكتب والويب.",
      "foot.app": "التطبيق",
      "foot.project": "المشروع",
      "foot.help": "المساعدة",
      "foot.source": "الشيفرة المصدرية",
      "foot.addons": "إضافات الصوت",
      "foot.license": "رخصة <bdi dir=\"ltr\">GPL-3.0</bdi>",
      "foot.privacy": "الخصوصية",
      "foot.issue": "الإبلاغ عن مشكلة",
      "foot.releases": "كل الإصدارات",
      "foot.attrib": "التطبيق في الأصل من تطوير <bdi dir=\"ltr\">justshivv</bdi> باسم <bdi dir=\"ltr\">OpenTune</bdi>، والنسخة العربية ودعم الاتجاه من اليمين لليسار من تطوير <bdi dir=\"ltr\">if12is</bdi>.",
      "foot.legal": "التطبيق غير تابع لـ <bdi dir=\"ltr\">YouTube</bdi> أو <bdi dir=\"ltr\">Google</bdi> أو <bdi dir=\"ltr\">Spotify</bdi> أو أي خدمة موسيقى، ولا تزكّيه هذه الجهات. أغلفة الألبومات تُعرض للتوضيح وهي ملك لأصحابها.",
    },
    en: {
      "skip": "Skip to content",
      "brand.suffix": "Arabic",
      "brand.aria": "OpenTune Arabic, home",
      "nav.features": "Features",
      "nav.download": "Download",
      "nav.releases": "Releases",
      "nav.player": "Web player",
      "nav.faq": "FAQ",
      "nav.get": "Get the app",
      "nav.main": "Main",
      "nav.getShort": "Get",
      "nav.tabs": "Quick navigation",
      "tab.home": "Home",
      "tab.faq": "FAQ",
      "tab.player": "Player",
      "tab.addons": "Add-ons",
      "tab.privacy": "Privacy",
      "lang.toggle": "العربية",
      "lang.aria": "التبديل إلى العربية",
      "font.label": "Arabic font",
      "font.name": "Font",
      "foot.tagline": "A free, open-source music player for Android, TV, desktop and the web.",
      "foot.app": "App",
      "foot.project": "Project",
      "foot.help": "Help",
      "foot.source": "Source code",
      "foot.addons": "Audio add-ons",
      "foot.license": "GPL-3.0 licence",
      "foot.privacy": "Privacy",
      "foot.issue": "Report a problem",
      "foot.releases": "All releases",
      "foot.attrib": "Originally created by <bdi>justshivv</bdi> as <bdi>OpenTune</bdi>. Arabic edition and RTL support by <bdi>if12is</bdi>.",
      "foot.legal": "This app is not affiliated with or endorsed by YouTube, Google, Spotify or any music service. Album covers shown on this page illustrate the app and belong to their owners.",
    },
  };

  const root = document.documentElement;
  const page = window.OT_STRINGS || { ar: {}, en: {} };
  const OT = (window.OT = {
    lang: root.lang === "en" ? "en" : "ar",
    fonts: FONTS,
    dict: { ar: Object.assign({}, COMMON.ar, page.ar), en: Object.assign({}, COMMON.en, page.en) },
    t(key, vars) {
      let s = this.dict[this.lang][key];
      if (s === undefined) { console.warn("Missing string", this.lang, key); return key; }
      if (vars) for (const k in vars) s = s.split("{" + k + "}").join(vars[k]);
      return s;
    },
    /** A number or date formatted for the current language, always with Western digits. */
    locale() { return this.lang === "ar" ? "ar-EG-u-nu-latn" : "en-GB"; },
    apply() {
      root.lang = this.lang;
      root.dir = this.lang === "ar" ? "rtl" : "ltr";
      document.querySelectorAll("[data-i18n]").forEach((el) => { el.innerHTML = this.t(el.dataset.i18n); });
      document.querySelectorAll("[data-i18n-attr]").forEach((el) => {
        el.dataset.i18nAttr.split(";").forEach((pair) => {
          const i = pair.indexOf(":");
          el.setAttribute(pair.slice(0, i).trim(), this.t(pair.slice(i + 1).trim()));
        });
      });
      const title = document.querySelector("title[data-i18n]");
      if (title) document.title = title.textContent.replace(/<[^>]+>/g, "");
      const toggle = document.getElementById("lang-toggle");
      if (toggle) toggle.setAttribute("lang", this.lang === "ar" ? "en" : "ar");
      const fs = document.getElementById("font-wrap");
      if (fs) fs.hidden = this.lang !== "ar";
      document.dispatchEvent(new CustomEvent("ot:lang", { detail: this.lang }));
    },
    setLang(lang) {
      this.lang = lang;
      try { localStorage.setItem("ot-lang", lang); } catch (e) {}
      const u = new URL(location.href);
      if (u.searchParams.has("lang")) { u.searchParams.set("lang", lang); history.replaceState(null, "", u); }
      this.apply();
    },
    setFont(font) {
      root.setAttribute("data-font", font);
      try { localStorage.setItem("ot-font", font); } catch (e) {}
      const u = new URL(location.href);
      if (u.searchParams.has("font")) { u.searchParams.set("font", font); history.replaceState(null, "", u); }
      document.dispatchEvent(new CustomEvent("ot:font", { detail: font }));
    },
  });

  const sel = document.getElementById("font-sel");
  if (sel) {
    FONTS.forEach(([id, name]) => { const o = document.createElement("option"); o.value = id; o.textContent = name; sel.appendChild(o); });
    sel.value = root.getAttribute("data-font") || "plex";
    sel.addEventListener("change", () => OT.setFont(sel.value));
  }
  const toggle = document.getElementById("lang-toggle");
  if (toggle) toggle.addEventListener("click", () => OT.setLang(OT.lang === "ar" ? "en" : "ar"));

  const nav = document.getElementById("nav");
  if (nav) {
    const f = () => nav.classList.toggle("scrolled", scrollY > 8);
    addEventListener("scroll", f, { passive: true });
    f();
  }

  // The HTML is written in Arabic; this makes it match the chosen language before it is first seen.
  OT.apply();
})();
