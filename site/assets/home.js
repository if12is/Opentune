// The home page's live parts: the header, the releases list and every download button.
// Release data comes from releases.json (written next to this page when the site deploys);
// if that is missing or empty, GitHub's API is asked; if that fails too the page says so.
// Nothing here names a version: it all comes from the data.
(() => {
  const $ = (id) => document.getElementById(id);
  const REPO = "if12is/Opentune";
  const RELEASES_PAGE = "https://github.com/" + REPO + "/releases";
  const LATEST_PAGE = RELEASES_PAGE + "/latest";
  const PAGE = 8;

  const nav = $("nav");
  const onScroll = () => nav.classList.toggle("scrolled", scrollY > 8);
  addEventListener("scroll", onScroll, { passive: true });
  onScroll();

  // The phone tab bar marks the section in view. Sub-sections count towards their parent.
  const tabs = [...document.querySelectorAll("#tabbar a[data-sec]")];
  if (tabs.length && "IntersectionObserver" in window) {
    const PARENT = { screens: "features", install: "download" };
    const seen = new Set();
    const mark = (id) => tabs.forEach((a) => { if (a.dataset.sec === id) a.setAttribute("aria-current", "true"); else a.removeAttribute("aria-current"); });
    const io = new IntersectionObserver((entries) => {
      entries.forEach((e) => { const id = PARENT[e.target.id] || e.target.id; if (e.isIntersecting) seen.add(e.target.id); else seen.delete(e.target.id); });
      // The last section in page order that currently crosses the reading line wins.
      const order = [...document.querySelectorAll("main > section[id]")].map((s) => s.id);
      const cur = order.filter((id) => seen.has(id)).pop();
      mark(cur ? PARENT[cur] || cur : "");
    }, { rootMargin: "-35% 0px -60% 0px" });
    document.querySelectorAll("main > section[id]").forEach((s) => io.observe(s));
  }

  const esc = (s) => String(s).replace(/[&<>"']/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
  const safe = (u) => (/^https:\/\//.test(u || "") ? u : RELEASES_PAGE);
  const ltr = (s) => '<bdi dir="ltr">' + esc(s) + "</bdi>";
  const mb = (n) => (n >= 1048576 ? (n / 1048576).toFixed(1) + " MB" : Math.max(1, Math.round(n / 1024)) + " KB");
  const t = (k, v) => OT.t(k, v);
  const icon = (id, cls) => '<svg class="i ' + (cls || "") + '" aria-hidden="true"><use href="#' + id + '"/></svg>';
  const dateOf = (iso) => {
    const d = new Date(iso);
    return isNaN(d) ? "" : new Intl.DateTimeFormat(OT.locale(), { day: "numeric", month: "long", year: "numeric" }).format(d);
  };

  // GitHub's generated notes end each line with "by @someone in <link>"; only the change is kept.
  const cleanNote = (l) => l.replace(/^[-*•] /, "").replace(/\*\*/g, "").replace(/\(?https?:\/\/\S+\)?/g, "")
    .replace(/\s+by\s+@[\w-]+(\s+in)?\s*$/i, "").replace(/\s+in\s*$/i, "").trim();
  const notesOf = (rel) => {
    if (Array.isArray(rel.highlights) && rel.highlights.length) return rel.highlights.map(cleanNote).filter(Boolean);
    return String(rel.body || "").split("\n").map((l) => l.trim()).filter((l) => /^[-*•] /.test(l)).map(cleanNote).filter(Boolean).slice(0, 6);
  };

  /* Sorting a release's files into the download cards, by name only (no fixed list of builds). */
  const isApk = (a) => /\.apk$/i.test(a.name);
  const isTv = (a) => isApk(a) && /(^|[-_.])tv([-_.]|$)/i.test(a.name);
  const abiOf = (a) => { const m = a.name.match(/(arm64-v8a|armeabi-v7a|x86_64|universal|x86)/i); return m ? m[1].toLowerCase() : ""; };
  const phoneApks = (rel) => (rel.assets || []).filter((a) => isApk(a) && !isTv(a));
  const pick = (rel) => {
    const apks = phoneApks(rel);
    return { universal: apks.find((a) => abiOf(a) === "universal"), arm64: apks.find((a) => abiOf(a) === "arm64-v8a"), apks };
  };
  const OSES = [["windows", /\.(msi|exe)$/i, "i-desk"], ["mac", /\.dmg$/i, "i-desk"], ["linux", /\.(deb|rpm|appimage)$/i, "i-desk"]];

  const fileRow = (a, label, hint, main) =>
    '<a class="file' + (main ? " main" : "") + '" href="' + esc(safe(a.browser_download_url)) + '">' + icon("i-down") +
    "<b>" + label + "</b>" + (hint ? '<small dir="ltr" class="ltr">' + hint + "</small>" : "") + (a.size ? '<small class="ltr">' + mb(a.size) + "</small>" : "") + "</a>";
  const ghRow = (text) => '<a class="file" href="' + LATEST_PAGE + '">' + icon("i-ext", "flip") + "<b>" + text + "</b></a>";

  function paintDownloads(rel) {
    const files = rel ? rel.assets || [] : [];
    const { universal, arm64, apks } = pick(rel || {});
    const primary = universal || arm64 || apks[0];
    document.querySelectorAll("[data-latest-apk]").forEach((a) => { a.href = primary ? safe(primary.browser_download_url) : LATEST_PAGE; });
    const size = $("dl-size");
    size.hidden = !(primary && primary.size);
    if (!size.hidden) size.textContent = mb(primary.size);

    $("and-ver").innerHTML = rel ? t("dl.version", { v: ltr(rel.tag_name) }) : "";
    const abiRow = (a, main) => { const abi = abiOf(a); return fileRow(a, abi ? ltr(abi) : ltr(a.name), abi && OT.dict[OT.lang]["abi." + abi] ? t("abi." + abi) : "", main); };
    const shown = [arm64, universal].filter(Boolean);
    $("and-files").innerHTML = shown.length ? shown.map((a) => abiRow(a, a === universal)).join("") : (apks[0] ? abiRow(apks[0], true) : ghRow(t("dl.gh")));
    const rest = apks.filter((a) => !shown.includes(a) && !(shown.length === 0 && a === apks[0]));
    $("and-other").hidden = !rest.length;
    $("and-other-files").innerHTML = rest.map((a) => abiRow(a, false)).join("");

    const tv = files.filter(isTv);
    $("tv-files").innerHTML = tv.length ? tv.map((a) => fileRow(a, t("dl.tvfile"), "", true)).join("") : ghRow(t("dl.gh"));

    const desk = [];
    OSES.forEach(([os, re]) => files.filter((a) => re.test(a.name)).forEach((a) => desk.push(fileRow(a, t("os." + os), ltr(a.name.match(/\.[A-Za-z]+$/)[0]), false))));
    $("desk-files").innerHTML = desk.length ? desk.join("") : ghRow(t("dl.gh"));

    const sums = files.filter((a) => /^SHA256SUMS/i.test(a.name));
    $("sum-files").innerHTML = sums.length ? sums.map((a) => fileRow(a, t("dl.sums"), "", false)).join("") : ghRow(t("dl.gh"));
  }

  function paintStatus(rel) {
    const title = $("status-title"), sub = $("status-sub"), pill = $("status-pill");
    if (!rel) { title.innerHTML = t("status.none"); sub.innerHTML = t("status.noneDesc"); pill.hidden = true; $("status-bar").hidden = true; return; }
    title.innerHTML = t("status.latest");
    sub.innerHTML = dateOf(rel.published_at) ? t("status.date", { d: dateOf(rel.published_at) }) : "";
    pill.innerHTML = ltr(rel.tag_name);
    pill.hidden = false;
    $("status-bar").hidden = false;
  }

  let all = [], shownCount = PAGE, state = "loading";
  function paintReleases() {
    const box = $("rel-list"), more = $("rel-more");
    if (state !== "ok") {
      const msg = state === "empty" ? "<b>" + t("rel.empty.t") + "</b></p><p>" + t("rel.empty.d") : state === "error" ? t("rel.err") : t("rel.loading");
      box.innerHTML = '<div class="glass rel-state"><p>' + msg + '</p><a class="btn btn-sm" href="' + RELEASES_PAGE + '">' + t("rel.open") + "</a></div>";
      more.hidden = true;
      return;
    }
    box.innerHTML = all.slice(0, shownCount).map((rel, i) => {
      const notes = notesOf(rel);
      const files = rel.assets || [];
      const when = dateOf(rel.published_at);
      return '<article class="glass rel"><div class="rel-top"><h3>' + esc(rel.tag_name) + "</h3>" +
        (i === 0 ? '<span class="pill">' + t("rel.latest") + "</span>" : "") +
        (rel.name && rel.name !== rel.tag_name ? '<span class="pill plain" dir="auto">' + esc(rel.name) + "</span>" : "") +
        (when ? '<time datetime="' + esc(rel.published_at) + '">' + esc(when) + "</time>" : "") + "</div>" +
        (notes.length ? '<ul dir="auto">' + notes.map((n) => "<li>" + esc(n) + "</li>").join("") + "</ul>" : '<p class="none">' + t("rel.nonotes") + "</p>") +
        (files.length ? "<details" + (i === 0 ? " open" : "") + "><summary>" + t("rel.files", { n: files.length }) + '</summary><div class="files">' +
          files.map((a) => '<a class="file" href="' + esc(safe(a.browser_download_url)) + '">' + icon("i-down") + "<b>" + esc(a.name) + "</b>" + (a.size ? '<small class="ltr">' + mb(a.size) + "</small>" : "") + "</a>").join("") + "</div></details>" : "") +
        '<div class="rel-links"><a href="' + esc(safe(rel.html_url)) + '">' + t("rel.notes") + "</a></div></article>";
    }).join("");
    more.hidden = shownCount >= all.length;
  }

  function paintAll() {
    const latest = all.find((r) => !r.prerelease) || all[0] || null;
    paintDownloads(latest);
    paintStatus(latest);
    paintReleases();
  }
  document.addEventListener("ot:lang", paintAll);
  $("rel-more").addEventListener("click", () => { shownCount += PAGE; paintReleases(); });

  const published = (list) => (Array.isArray(list) ? list.filter((r) => r && !r.draft && r.tag_name) : []);
  const getJson = (url, opts) => fetch(url, opts).then((r) => (r.ok ? r.json() : Promise.reject(r.status)));
  const done = (list, ok) => { all = list; state = ok ? "ok" : "empty"; paintAll(); };
  getJson("releases.json", { cache: "no-cache" }).then(published).catch(() => [])
    .then((list) => list.length ? list : getJson("https://api.github.com/repos/" + REPO + "/releases?per_page=100").then(published))
    .then((list) => done(list, list.length > 0))
    .catch(() => { state = "error"; paintAll(); });
  paintAll();
})();
