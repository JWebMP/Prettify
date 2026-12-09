import test from 'node:test';
import assert from 'node:assert/strict';

const { openFixture, assertCleanLoad, closeBrowser } = await import(process.env.JWEBMP_BROWSER_HARNESS);
const dir = process.env.PLUGIN_DIR;
// prettify is a plain script: it does not use the jw framework script (which needs jQuery, a plugin Prettify does not depend on)
const NO_JW = { jwScript: false };

test.after(closeBrowser);

const BLOCKS = 'prettify-blocks';

test('every block is prettified in Chrome and the page loads cleanly', async () => {
  const f = await openFixture(dir, BLOCKS, NO_JW);
  try {
    assertCleanLoad(f);
    // the Java block is tokenised: the keyword, the number and the comment each get their prettify class
    const java = f.page.locator('#java');
    await java.locator('.kwd').first().waitFor();
    assert.ok((await java.locator('.kwd').allTextContents()).includes('class'), 'class keyword expected');
    assert.ok((await java.locator('.lit').allTextContents()).includes('1'), 'numeric literal expected');
    assert.ok((await java.locator('.com').allTextContents()).some((t) => t.includes('note')), 'comment expected');
    assert.equal(await java.innerText(), 'class A { int x = 1; } // note', 'highlighting must not change the visible text');
    assert.match(await java.getAttribute('class'), /prettyprinted/);
  } finally { await f.close(); }
});

test('the language chosen in Java drives the highlighting (sql keywords are only keywords in a sql block)', async () => {
  const f = await openFixture(dir, BLOCKS, NO_JW);
  try {
    assertCleanLoad(f);
    await f.page.locator('#sql .kwd').first().waitFor();
    const sqlKeywords = (await f.page.locator('#sql .kwd').allTextContents()).map((t) => t.toUpperCase());
    assert.ok(sqlKeywords.includes('SELECT') && sqlKeywords.includes('FROM') && sqlKeywords.includes('WHERE'), JSON.stringify(sqlKeywords));
    // the same words in a java block are not keywords: the language switch is what changes the output
    await f.page.locator('#sqlinjava.prettyprinted').waitFor();
    assert.deepEqual(await f.page.locator('#sqlinjava .kwd').allTextContents(), [], 'SELECT/FROM/WHERE are not java keywords');
  } finally { await f.close(); }
});

test('line numbers appear only for the block that asked for them', async () => {
  const f = await openFixture(dir, BLOCKS, NO_JW);
  try {
    assertCleanLoad(f);
    await f.page.locator('#sql ol.linenums').waitFor();
    assert.equal(await f.page.locator('#sql ol.linenums > li').count(), 3, 'one numbered line per source line');
    assert.equal(await f.page.locator('#java ol.linenums').count(), 0, 'line numbers are off by default');
    assert.equal(await f.page.locator('#empty ol').count(), 0);
  } finally { await f.close(); }
});

test('an empty block renders without error and stays empty', async () => {
  const f = await openFixture(dir, BLOCKS, NO_JW);
  try {
    assertCleanLoad(f);
    await f.page.locator('#java .kwd').first().waitFor();
    assert.equal(await f.page.locator('#empty').count(), 1);
    assert.equal(await f.page.locator('#empty').innerText(), '');
    assert.equal(await f.page.locator('#empty *').count(), 0);
  } finally { await f.close(); }
});

test('hostile text is shown as text and never executes', async () => {
  const f = await openFixture(dir, BLOCKS, NO_JW);
  try {
    assertCleanLoad(f);
    await f.page.locator('#java .kwd').first().waitFor();
    const hostile = f.page.locator('#hostile');
    assert.equal(await hostile.locator('script, img').count(), 0, 'no element may be created from the payload');
    assert.equal(await f.page.evaluate(() => window.__prettifyXss), undefined, 'the payload script must not run');
    assert.equal(await hostile.innerText(),
      'List<String> a = b && c; </pre><script>window.__prettifyXss = 1</script><img src=x onerror="window.__prettifyXss = 2">');
    // the closing tag in the payload did not end the block early: nothing leaked after it
    assert.equal(await f.page.locator('body > script:not([src])').count(), 1, 'only the plugin page script may be inline');
  } finally { await f.close(); }
});

test('a very large block (4000 lines) highlights completely and promptly', async () => {
  const f = await openFixture(dir, BLOCKS, NO_JW);
  try {
    assertCleanLoad(f);
    const started = Date.now();
    await f.page.locator('#big.prettyprinted').waitFor({ timeout: 15000 });
    assert.ok(Date.now() - started < 15000);
    assert.equal(await f.page.locator('#big .kwd').count(), 4000, 'every line has its keyword');
    assert.equal(await f.page.locator('#big .lit').count(), 4000, 'and its literal');
    const lines = (await f.page.locator('#big').innerText()).split('\n').filter((l) => l.length);
    assert.equal(lines.length, 4000);
    assert.ok(lines.every((l) => l === 'int v = 0;'));
  } finally { await f.close(); }
});

test('raw html mode keeps the markup the caller supplied', async () => {
  const f = await openFixture(dir, BLOCKS, NO_JW);
  try {
    assertCleanLoad(f);
    await f.page.locator('#java .kwd').first().waitFor();
    assert.equal(await f.page.locator('#raw #rawbold').count(), 1, 'raw html is written through unescaped');
  } finally { await f.close(); }
});

test('running prettyPrint again does not double-wrap already highlighted blocks', async () => {
  const f = await openFixture(dir, BLOCKS, NO_JW);
  try {
    assertCleanLoad(f);
    await f.page.locator('#java .kwd').first().waitFor();
    const before = await f.page.evaluate(() => document.getElementById('java').innerHTML);
    await f.page.evaluate(() => window.prettyPrint());
    const after = await f.page.evaluate(() => document.getElementById('java').innerHTML);
    assert.equal(after, before);
    assert.deepEqual(f.pageErrors, []);
  } finally { await f.close(); }
});

test('without the prettify loader script the page fails loudly and nothing is highlighted (regression guard)', async () => {
  const f = await openFixture(dir, BLOCKS, {
    ...NO_JW, extraRoutes: { '/node_modules/code-prettify/loader/prettify.js': (req, res) => { res.writeHead(404); res.end('gone'); return true; } },
  });
  try {
    assert.ok(f.pageErrors.some((e) => /prettyPrint/.test(e)), 'a missing loader must surface as a page error: ' + JSON.stringify(f.pageErrors));
    assert.equal(await f.page.locator('#java .kwd').count(), 0);
    assert.equal(await f.page.locator('#java').innerText(), 'class A { int x = 1; } // note', 'the source stays readable without the script');
  } finally { await f.close(); }
});
