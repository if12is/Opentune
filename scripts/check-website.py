"""Browser regressions for the website in site/, run against local files and fixtures.

Covers every page in Arabic (rtl) and English (ltr) at phone and desktop widths: no horizontal
overflow, the right font actually loaded, no untranslated or missing strings, the language and
font controls, the releases states (sample data, none yet, load failure) and local links.
Nothing leaves the machine: every request is answered by a fixture or refused.
"""
import json
import re
from pathlib import Path
from urllib.parse import urlparse
from playwright.sync_api import sync_playwright

ROOT = Path(__file__).resolve().parents[1] / 'site'
OUT = Path('website-reports')
OUT.mkdir(exist_ok=True)
HOST = 'http://opentune.test'
STATE = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopq'[:43]
PAGES = ['', 'privacy/', 'addons/', 'together/#code=K7QXM2PA9DTE', 'pair/#' + 'A' * 60, f'spotify/callback/?state={STATE}&code=abc']
FONTS = {'plex': 'IBM Plex Sans Arabic', 'readex': 'Readex Pro', 'tajawal': 'Tajawal', 'kufi': 'Noto Kufi Arabic'}
MIME = {'.html': 'text/html', '.js': 'text/javascript', '.css': 'text/css', '.json': 'application/json', '.png': 'image/png', '.jpg': 'image/jpeg',
        '.webp': 'image/webp', '.svg': 'image/svg+xml', '.ico': 'image/x-icon', '.woff2': 'font/woff2', '.webmanifest': 'application/manifest+json', '.xml': 'application/xml'}
SAMPLE = [
    {'tag_name': 'v2.0.0', 'name': 'v2.0.0', 'published_at': '2026-11-20T10:00:00Z', 'html_url': 'https://github.com/if12is/Opentune/releases/tag/v2.0.0',
     'highlights': ['One', 'Two'], 'assets': [
         {'name': 'OpenTune-Arabic-v2.0.0-arm64-v8a.apk', 'size': 31457280, 'browser_download_url': 'https://github.com/if12is/Opentune/releases/download/v2.0.0/OpenTune-Arabic-v2.0.0-arm64-v8a.apk'},
         {'name': 'OpenTune-Arabic-v2.0.0-universal.apk', 'size': 62914560, 'browser_download_url': 'https://github.com/if12is/Opentune/releases/download/v2.0.0/OpenTune-Arabic-v2.0.0-universal.apk'},
         {'name': 'OpenTune-Arabic-v2.0.0-x86_64.apk', 'size': 1048576, 'browser_download_url': 'https://github.com/if12is/Opentune/releases/download/v2.0.0/x86_64.apk'},
         {'name': 'OpenTune-Arabic-TV-v2.0.0.apk', 'size': 30000000, 'browser_download_url': 'https://github.com/if12is/Opentune/releases/download/v2.0.0/tv.apk'},
         {'name': 'OpenTune-Arabic-2.0.0-x64.msi', 'size': 80000000, 'browser_download_url': 'https://github.com/if12is/Opentune/releases/download/v2.0.0/win.msi'},
         {'name': 'OpenTune-Arabic-2.0.0.dmg', 'size': 90000000, 'browser_download_url': 'https://github.com/if12is/Opentune/releases/download/v2.0.0/mac.dmg'},
         {'name': 'OpenTune-Arabic-2.0.0.AppImage', 'size': 95000000, 'browser_download_url': 'https://github.com/if12is/Opentune/releases/download/v2.0.0/linux.AppImage'},
         {'name': 'SHA256SUMS.txt', 'size': 900, 'browser_download_url': 'https://github.com/if12is/Opentune/releases/download/v2.0.0/SHA256SUMS.txt'}]},
] + [{'tag_name': f'v1.{i}.0', 'name': f'v1.{i}.0', 'published_at': f'2026-0{i}-01T10:00:00Z', 'html_url': f'https://github.com/if12is/Opentune/releases/tag/v1.{i}.0', 'assets': []} for i in range(9, 0, -1)]

mode = 'sample'
external = []


def route(request):
    url = urlparse(request.request.url)
    if url.netloc == 'opentune.test':
        if url.path == '/releases.json':
            if mode == 'sample':
                request.fulfill(json=SAMPLE)
            elif mode == 'empty':
                request.fulfill(json=[])
            else:
                request.fulfill(status=404, body='')
            return
        path = ROOT / url.path.lstrip('/')
        if path.is_dir():
            path = path / 'index.html'
        if path.is_file():
            request.fulfill(body=path.read_bytes(), content_type=MIME.get(path.suffix, 'text/plain'))
        else:
            request.fulfill(status=404, body='')
    elif url.netloc == 'api.github.com':
        if mode == 'failed':
            request.abort()
        else:
            request.fulfill(json=[])
    else:
        external.append(request.request.url)
        request.abort()


LAYOUT_JS = '''() => {
  const iw = document.documentElement.clientWidth, bad = [];
  document.querySelectorAll('body *').forEach(el => {
    if (el.closest('.shots, .toc, pre, svg, .phones, [hidden], .skip')) return;
    const r = el.getBoundingClientRect();
    if (r.width && r.height && (r.right > iw + 1 || r.left < -1)) bad.push(el.tagName + '.' + el.className + ' ' + Math.round(r.left) + '..' + Math.round(r.right));
  });
  return { bad: bad.slice(0, 6), scroll: document.documentElement.scrollWidth, client: iw, scale: visualViewport.scale };
}'''


def fresh(browser, width, height=800, lang=None, mobile=None):
    context = browser.new_context(viewport={'width': width, 'height': height}, is_mobile=width < 768 if mobile is None else mobile,
                                  has_touch=width < 768, reduced_motion='reduce', locale='en-US')
    context.route('**/*', route)
    page = context.new_page()
    page.errors = []
    page.on('pageerror', lambda e: page.errors.append(str(e)))
    page.on('console', lambda m: page.errors.append(m.text) if m.type in ('error', 'warning') and 'net::ERR_FAILED' not in m.text and 'Failed to load resource' not in m.text else None)
    return context, page


def open_page(page, path, lang):
    page.goto('about:blank')
    base, _, frag = path.partition('#')
    base, _, query = base.partition('?')
    url = f'{HOST}/{base}?' + (query + '&' if query else '') + f'lang={lang}' + ('#' + frag if frag else '')
    page.goto(url)
    page.wait_for_load_state('load')
    page.evaluate('document.fonts.ready')
    page.wait_for_timeout(150)


def check_layout(page, label):
    info = page.evaluate(LAYOUT_JS)
    assert info['scroll'] <= info['client'] + 1, (label, 'horizontal scroll', info)
    assert not info['bad'], (label, 'elements outside the viewport', info['bad'])
    assert abs(info['scale'] - 1) < .02, (label, info)


def strip_bdi(text):
    return re.sub(r'</?bdi[^>]*>', '', text).strip()


def static_arabic(path):
    """data-i18n key -> the Arabic text written in the page's own HTML."""
    html = (ROOT / (path.partition('#')[0].partition('?')[0] or '') / 'index.html').read_text()
    return {m[2]: m[4] for m in re.findall(r'<(\w+)\b([^>]*?)\bdata-i18n="([^"]+)"([^>]*)>(.*?)</\1>', html, re.S)}


with sync_playwright() as p:
    browser = p.chromium.launch()

    # 1. Every page, both languages, phone and desktop.
    for width in (320, 360, 390, 768, 1440):
        for path in PAGES:
            if width in (320, 390, 768) and path:
                continue
            for lang in ('ar', 'en'):
                context, page = fresh(browser, width)
                open_page(page, path, lang)
                label = f'{path or "home"} {lang} {width}'
                html = page.evaluate('({lang: document.documentElement.lang, dir: document.documentElement.dir})')
                assert html == {'lang': lang, 'dir': 'rtl' if lang == 'ar' else 'ltr'}, (label, html)
                check_layout(page, label)
                # Fonts: Arabic mode uses the chosen Arabic family; English mode uses Outfit.
                want = 'IBM Plex Sans Arabic' if lang == 'ar' else 'Outfit'
                loaded = page.evaluate('[...document.fonts].filter(f => f.status === "loaded").map(f => f.family.replace(/"/g, ""))')
                assert want in loaded, (label, 'font not loaded', loaded)
                family = page.evaluate('getComputedStyle(document.body).fontFamily')
                assert family.replace('"', '').startswith(want), (label, family)
                # Strings: both languages define the same keys, every key used exists, and the page's own
                # Arabic matches the dictionary (so the page reads the same without scripts).
                dicts = page.evaluate('OT.dict')
                assert set(dicts['ar']) == set(dicts['en']), (label, sorted(set(dicts['ar']) ^ set(dicts['en'])))
                used = page.evaluate('[...document.querySelectorAll("[data-i18n]")].map(e => e.dataset.i18n)')
                assert not [k for k in used if k not in dicts[lang]], (label, 'missing keys')
                assert all(v.strip() for v in dicts[lang].values()), (label, 'empty strings')
                if lang == 'ar' and not path.startswith(('together', 'pair', 'spotify')):
                    for key, text in static_arabic(path).items():
                        if key in dicts['ar'] and key not in ('lang.toggle',):
                            assert strip_bdi(text) == strip_bdi(dicts['ar'][key]), (label, key, text[:60])
                assert not page.errors, (label, page.errors)
                if width in (360, 1440):
                    page.screenshot(path=str(OUT / f'{(path.split("/")[0] or "home")}-{lang}-{width}.png'), full_page=True)
                context.close()

    # 2. Language toggle, ?lang=, remembered choice, and Arabic fonts.
    context, page = fresh(browser, 1440, 900)
    open_page(page, '', 'ar')
    page.click('#lang-toggle')
    assert page.evaluate('[document.documentElement.lang, document.documentElement.dir, localStorage.getItem("ot-lang")]') == ['en', 'ltr', 'en']
    assert page.locator('#font-wrap').is_hidden()
    page.goto(f'{HOST}/privacy/')
    assert page.evaluate('document.documentElement.lang') == 'en', 'choice must carry to other pages'
    page.goto(f'{HOST}/?lang=ar')
    assert page.evaluate('[document.documentElement.lang, document.documentElement.dir]') == ['ar', 'rtl']
    for slug, name in FONTS.items():
        page.select_option('#font-sel', slug)
        page.evaluate('document.fonts.ready')
        page.wait_for_timeout(250)
        page.evaluate('document.fonts.load(`700 20px "%s"`, "عربي")' % name)
        assert page.evaluate('document.documentElement.dataset.font') == slug
        assert page.evaluate('getComputedStyle(document.querySelector("h1")).fontFamily').replace('"', '').startswith(name), slug
        assert page.evaluate('[...document.fonts].some(f => f.family.replace(/"/g, "") === %s && f.status === "loaded")' % json.dumps(name)), (slug, 'not loaded')
        check_layout(page, 'font ' + slug)
        page.screenshot(path=str(OUT / f'font-{slug}.png'))
    page.reload()
    assert page.evaluate('document.documentElement.dataset.font') == 'kufi', 'font choice must be remembered'
    assert not page.errors, page.errors
    context.close()
    # Blocked storage must not break the page.
    context = browser.new_context(viewport={'width': 360, 'height': 800})
    context.route('**/*', route)
    page = context.new_page()
    page.add_init_script('Object.defineProperty(window, "localStorage", {get() { throw new Error("blocked"); }})')
    page.goto(HOST + '/')
    assert page.evaluate('document.documentElement.lang') == 'ar'
    page.click('#lang-toggle')
    assert page.evaluate('document.documentElement.lang') == 'en'
    context.close()

    # 3. Releases: sample data, none yet, and a failure on every source.
    for mode_name in ('sample', 'empty', 'failed'):
        mode = mode_name
        for lang in ('ar', 'en'):
            context, page = fresh(browser, 1440, 900)
            open_page(page, '', lang)
            page.wait_for_timeout(300)
            cards = page.locator('#rel-list .rel').count()
            primary = page.locator('a[data-latest-apk]').first.get_attribute('href')
            if mode_name == 'sample':
                assert cards == 8, cards  # first page of the list
                assert page.locator('#rel-more').is_visible()
                page.click('#rel-more')
                assert page.locator('#rel-list .rel').count() == 10
                assert primary.endswith('universal.apk'), primary
                assert page.locator('#and-files .file').count() == 2
                assert page.locator('#and-other-files .file').count() == 1
                assert page.locator('#tv-files .file').count() == 1
                assert page.locator('#desk-files .file').count() == 3
                assert page.locator('#sum-files .file').count() == 1
                assert 'v2.0.0' in page.locator('#status-pill').inner_text()
                assert page.locator('#rel-list .rel').first.locator('.pill').first.inner_text() in ('Latest', 'الأحدث')
            else:
                assert cards == 0
                assert page.locator('#rel-list .rel-state a').get_attribute('href') == 'https://github.com/if12is/Opentune/releases'
                assert primary == 'https://github.com/if12is/Opentune/releases/latest', primary
                assert page.locator('#rel-more').is_hidden()
                assert page.locator('#and-files .file').count() == 1
            check_layout(page, f'releases {mode_name} {lang}')
            assert not page.errors, (mode_name, page.errors)
            page.screenshot(path=str(OUT / f'releases-{mode_name}-{lang}.png'), full_page=True)
            context.close()
    mode = 'sample'

    # 4. Links, metadata and what the pages are allowed to reach.
    context, page = fresh(browser, 1440, 900)
    for path in PAGES[:3]:
        open_page(page, path, 'ar')
        ids = set(page.evaluate('[...document.querySelectorAll("[id]")].map(e => e.id)'))
        for href in page.evaluate('[...document.querySelectorAll("a[href]")].map(a => a.getAttribute("href"))'):
            if href.startswith('#'):
                assert href[1:] in ids, (path, href)
            elif href.startswith('http'):
                host = urlparse(href)
                assert host.netloc in ('github.com',), (path, href)
                assert host.path.startswith(('/if12is/Opentune', '/ImranR98/Obtainium')), (path, href)
            elif not href.startswith(('opentune:', 'intent:', 'mailto:')):
                target = (ROOT / path.partition('#')[0] / href.partition('#')[0].partition('?')[0]).resolve()
                if 'player' not in target.parts:  # the web player is built by CI
                    assert target.exists() or (target / 'index.html').exists(), (path, href)
    open_page(page, '', 'ar')
    meta = page.evaluate('({canonical: document.querySelector("link[rel=canonical]").href, og: document.querySelector("meta[property=\\"og:image\\"]").content, desc: document.querySelector("meta[name=description]").content, title: document.title})')
    assert meta['canonical'] == 'https://if12is.github.io/Opentune/' and meta['og'].startswith('https://if12is.github.io/Opentune/img/')
    assert 100 <= len(meta['desc']) <= 170, len(meta['desc'])
    open_page(page, '', 'en')
    assert 'Arabic' in page.title()
    assert not external, external
    context.close()

    # 5. Pages that hand off to the app.
    context, page = fresh(browser, 360)
    context.close()
    context = browser.new_context(user_agent='Android Chrome', viewport={'width': 360, 'height': 800})
    context.route('**/*', route)
    page = context.new_page()
    page.goto(f'{HOST}/together/#code=K7QXM2PA9DTE')
    assert page.locator('#open').get_attribute('href') == 'intent://together/K7QXM2PA9DTE#Intent;scheme=opentune;package=com.opentune.arabic;end'
    for fragment in ('', '#code=bad', '#code=%3Cscript%3E'):
        page.goto('about:blank')
        page.goto(f'{HOST}/together/?lang=en{fragment}')
        assert page.locator('#open').is_hidden()
        assert 'invalid' in page.locator('#message').inner_text()
        page.click('#lang-toggle')
        assert 'غير صالحة' in page.locator('#message').inner_text()
    page.goto(f'{HOST}/pair/#{"A" * 60}')
    assert page.locator('#open').get_attribute('href').startswith('opentune://pair/#')
    assert page.url == f'{HOST}/pair/', 'the pairing code must be cleared from the address bar'
    browser.close()
print('Website checks passed: 6 pages x ar/en, 4 Arabic fonts, language toggle, release states, links and layout.')
