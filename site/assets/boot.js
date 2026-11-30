// Runs in the <head>, before first paint: picks the language and the Arabic font so the
// page never flashes the wrong direction. ?lang=ar|en and ?font=... win over what this
// browser remembered; Arabic is the default.
(function () {
  var d = document.documentElement, q = new URLSearchParams(location.search), lang = "ar", font = "plex";
  function get(k) { try { return localStorage.getItem(k); } catch (e) { return null; } }
  function set(k, v) { try { localStorage.setItem(k, v); } catch (e) {} }
  var ql = q.get("lang"), qf = q.get("font");
  if (ql === "ar" || ql === "en") { lang = ql; set("ot-lang", ql); }
  else { var sl = get("ot-lang"); if (sl === "ar" || sl === "en") lang = sl; }
  var fonts = ["plex", "readex", "tajawal", "kufi"];
  if (qf && fonts.indexOf(qf) > -1) { font = qf; set("ot-font", qf); }
  else { var sf = get("ot-font"); if (sf && fonts.indexOf(sf) > -1) font = sf; }
  d.lang = lang;
  d.dir = lang === "ar" ? "rtl" : "ltr";
  d.setAttribute("data-font", font);
})();
