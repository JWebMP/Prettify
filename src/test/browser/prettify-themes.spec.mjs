import test from 'node:test';
import assert from 'node:assert/strict';

const { openFixture, assertCleanLoad, closeBrowser } = await import(process.env.JWEBMP_BROWSER_HARNESS);
const dir = process.env.PLUGIN_DIR;
// prettify is a plain script: it does not use the jw framework script (which needs jQuery, a plugin Prettify does not depend on)
const NO_JW = { jwScript: false };

test.after(closeBrowser);

test('every theme the enum offers links a stylesheet that exists in the declared package and has rules', async () => {
  const f = await openFixture(dir, 'prettify-themes', NO_JW);
  try {
    assertCleanLoad(f); // a theme path that is not in code-prettify would be a 404 request failure here
    const sheets = await f.page.evaluate(() => [...document.querySelectorAll('link.prettifytheme')].map((l) => ({
      href: new URL(l.getAttribute('href'), location.href).pathname,
      rules: l.sheet ? l.sheet.cssRules.length : -1,
    })));
    assert.ok(sheets.length >= 5, 'one stylesheet per distinct theme expected: ' + JSON.stringify(sheets));
    for (const s of sheets) {
      assert.ok(s.rules > 0, s.href + ' did not load any rules');
      assert.ok(f.site.requests.some((r) => r.path === s.href && r.status === 200), s.href + ' was not served');
    }
    // distinct themes, not the same file five times
    assert.equal(new Set(sheets.map((s) => s.href)).size, sheets.length);
  } finally { await f.close(); }
});

test('the default stylesheet colours the highlighted tokens', async () => {
  const f = await openFixture(dir, 'prettify-themes', NO_JW);
  try {
    assertCleanLoad(f);
    await f.page.locator('#t0 .kwd').first().waitFor();
    const colours = await f.page.evaluate(() => ({
      kwd: getComputedStyle(document.querySelector('#t0 .kwd')).color,
      plain: getComputedStyle(document.querySelector('#t0 .pln')).color,
    }));
    assert.notEqual(colours.kwd, colours.plain, 'a keyword must be coloured differently from plain text: ' + JSON.stringify(colours));
  } finally { await f.close(); }
});
