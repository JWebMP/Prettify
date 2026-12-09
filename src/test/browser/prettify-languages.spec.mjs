import test from 'node:test';
import assert from 'node:assert/strict';

const { openFixture, assertCleanLoad, closeBrowser } = await import(process.env.JWEBMP_BROWSER_HARNESS);
const dir = process.env.PLUGIN_DIR;
const NO_JW = { jwScript: false };

test.after(closeBrowser);

test('every language the enum offers loads its handler script and is prettified without error', async () => {
  const f = await openFixture(dir, 'prettify-languages', NO_JW);
  try {
    assertCleanLoad(f); // a lang script missing from the package would be a 404 here
    await f.page.waitForFunction(() => document.querySelectorAll('pre.prettyprint:not(.prettyprinted)').length === 0);
    const blocks = await f.page.evaluate(() => [...document.querySelectorAll('pre')].map((p) => ({ id: p.id, cls: p.className })));
    assert.ok(blocks.length >= 30, 'one block per language expected: ' + blocks.length);
    for (const b of blocks) assert.match(b.cls, /prettyprint lang-[a-z]+ prettyprinted/, b.id);
    const langScripts = f.site.requests.filter((r) => /\/loader\/lang-/.test(r.path));
    assert.ok(langScripts.length >= 25 && langScripts.every((r) => r.status === 200), JSON.stringify(langScripts));
  } finally { await f.close(); }
});

test('languages that need a loader script are really highlighted (keywords found per language)', async () => {
  const f = await openFixture(dir, 'prettify-languages', NO_JW);
  try {
    assertCleanLoad(f);
    await f.page.waitForFunction(() => document.querySelectorAll('pre.prettyprint:not(.prettyprinted)').length === 0);
    const expected = { Sql: 'SELECT', Lua: 'local', Scala: 'class', Pascal: 'begin', VB: 'Dim', Python: 'def' };
    for (const [language, keyword] of Object.entries(expected)) {
      const kwds = await f.page.locator('#l-' + language + ' .kwd').allTextContents();
      assert.ok(kwds.some((k) => k.toLowerCase() === keyword.toLowerCase()), language + ' keywords: ' + JSON.stringify(kwds));
    }
    // the go handler recognises comments (it has no keyword list)
    assert.deepEqual(await f.page.locator('#l-Go .com').allTextContents(), ['// note']);
  } finally { await f.close(); }
});

test('without the sql language script the sql block loses its keyword highlighting (regression guard)', async () => {
  const f = await openFixture(dir, 'prettify-languages', {
    ...NO_JW,
    extraRoutes: { '/node_modules/code-prettify/loader/lang-sql.js': (req, res) => { res.writeHead(404); res.end('gone'); return true; } },
  });
  try {
    await f.page.waitForFunction(() => document.querySelectorAll('pre.prettyprint:not(.prettyprinted)').length === 0);
    assert.equal(await f.page.locator('#l-Sql .kwd').count(), 0, 'sql keywords need loader/lang-sql.js');
    assert.ok(await f.page.locator('#l-Lua .kwd').count() > 0, 'other languages are unaffected');
  } finally { await f.close(); }
});
