// Add-ons guide: copy buttons, the contents following the section being read, and a
// test list that remembers its ticks in this browser (it works the same without storage).
(() => {
  for (const button of document.querySelectorAll(".copy")) {
    button.addEventListener("click", async () => {
      const code = button.closest(".endpoint, .code").querySelector("pre").innerText;
      try { await navigator.clipboard.writeText(code); } catch (e) { return; }
      button.textContent = OT.t("a.copied");
      button.setAttribute("data-done", "");
      setTimeout(() => { button.setAttribute("data-i18n", "a.copy"); button.textContent = OT.t("a.copy"); button.removeAttribute("data-done"); }, 1600);
    });
  }

  const links = new Map([...document.querySelectorAll(".toc a")].map((a) => [a.hash.slice(1), a]));
  const spy = new IntersectionObserver((entries) => {
    for (const entry of entries) {
      if (!entry.isIntersecting) continue;
      links.forEach((a) => a.removeAttribute("aria-current"));
      const link = links.get(entry.target.id);
      if (!link) continue;
      link.setAttribute("aria-current", "true");
      if (matchMedia("(max-width: 900px)").matches) {
        const bar = link.parentElement;
        bar.scrollTo({ left: link.offsetLeft - bar.clientWidth / 2 + link.clientWidth / 2, behavior: "smooth" });
      }
    }
  }, { rootMargin: "-30% 0px -60% 0px" });
  links.forEach((_, id) => { const s = document.getElementById(id); if (s) spy.observe(s); });

  const KEY = "opentune-addon-checklist";
  const boxes = [...document.querySelectorAll("#checklist input")];
  const progress = document.getElementById("progress");
  let saved = [];
  try { saved = JSON.parse(localStorage.getItem(KEY) || "[]"); } catch (e) {}
  boxes.forEach((box, i) => { box.checked = !!saved[i]; });
  const count = () => {
    const done = boxes.filter((b) => b.checked).length;
    progress.textContent = done === boxes.length ? OT.t("a.progress.done") : OT.t("a.progress.n", { a: done, b: boxes.length });
  };
  boxes.forEach((box) => box.addEventListener("change", () => {
    count();
    try { localStorage.setItem(KEY, JSON.stringify(boxes.map((b) => b.checked))); } catch (e) {}
  }));
  document.addEventListener("ot:lang", count);
  count();
})();
