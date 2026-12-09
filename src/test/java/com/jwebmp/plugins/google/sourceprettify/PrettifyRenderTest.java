package com.jwebmp.plugins.google.sourceprettify;

import com.jwebmp.core.Page;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Renders the component through a real page and asserts on the markup, stylesheets and script the page serves. */
class PrettifyRenderTest {
    private static Page<?> pageWith(Prettify<?>... blocks) {
        Page<?> page = new Page<>();
        page.getOptions().setDynamicRender(false);
        for (Prettify<?> block : blocks) {
            page.getBody().add(block);
        }
        return page;
    }

    private static Prettify<?> block(String id) {
        Prettify<?> block = new Prettify<>();
        block.setID(id);
        return block;
    }

    private static int count(String text, String part) {
        return text.split(java.util.regex.Pattern.quote(part), -1).length - 1;
    }

    @Test
    void marksTheBlockWithTheClassesPrettifyReads() {
        Prettify<?> block = block("code1");
        block.setText("int a = 1;");

        String html = pageWith(block).toString(true);

        assertTrue(html.contains("<pre class=\"prettyprint lang-java\" id=\"code1\">int a = 1;</pre>"), html);
        assertFalse(html.contains("linenums"), "line numbers are off by default");
    }

    @Test
    void noProcessingInstructionIsRenderedBecauseChromeDoesNotPassItToPrettify() {
        assertFalse(pageWith(block("code1")).toString(true).contains("<?prettify"));
    }

    @Test
    void languageAndLineNumbersAreRendered() {
        Prettify<?> block = block("code1");
        block.setSourceCodeLanguage(SourceCodeLanguages.Python).setShowLineNums(true);

        String html = pageWith(block).toString(true);

        assertTrue(html.contains("prettyprint"), html);
        assertTrue(html.contains("lang-python"), html);
        assertTrue(html.contains("linenums"), html);
        assertEquals(SourceCodeLanguages.Python, block.getSourceCodeLanguage());
        assertTrue(block.isShowLineNums());
    }

    @Test
    void everyLanguageIsRenderedAsItsPrettifyCode() {
        for (SourceCodeLanguages language : SourceCodeLanguages.values()) {
            Prettify<?> block = block("c");
            block.setSourceCodeLanguage(language);
            String html = pageWith(block).toString(true);
            assertTrue(html.contains("lang-" + language.getCode() + "\""), language + ": " + html);
        }
    }

    @Test
    void eachBlockCarriesItsOwnLanguage() {
        Prettify<?> sql = block("a");
        sql.setSourceCodeLanguage(SourceCodeLanguages.Sql);
        Prettify<?> xml = block("b");
        xml.setSourceCodeLanguage(SourceCodeLanguages.XML);

        String html = pageWith(sql, xml).toString(true);

        assertTrue(html.contains("<pre class=\"prettyprint lang-sql\" id=\"a\""), html);
        assertTrue(html.contains("<pre class=\"prettyprint lang-xml\" id=\"b\""), html);
    }

    @Test
    void aSelectedThemeIsLinkedAsAStylesheetOfTheThemeClass() {
        Prettify<?> block = block("code1");
        block.setTheme(SourceCodePrettifyThemes.Desert);

        String html = pageWith(block).toString(true);

        assertTrue(html.contains("class=\"prettifytheme\" href=\"node_modules/code-prettify/styles/desert.css"), html);
        assertEquals(SourceCodePrettifyThemes.Desert, block.getSourceCodePrettifyTheme());
    }

    @Test
    void withoutAThemeNoStylesheetIsAddedByTheComponent() {
        Prettify<?> block = block("code1");

        assertEquals(SourceCodePrettifyThemes.Default, block.getSourceCodePrettifyTheme());
        assertFalse(pageWith(block).toString(true).contains("prettifytheme"));
    }

    @Test
    void clearingTheThemeToNullDoesNotFailAndAddsNothing() {
        Prettify<?> block = block("code1");

        assertDoesNotThrow(() -> block.setTheme(null));

        assertNull(block.getSourceCodePrettifyTheme());
        assertFalse(pageWith(block).toString(true).contains("prettifytheme"));
    }

    @Test
    void everySetterReturnsTheComponentItself() {
        Prettify<?> block = block("code1");
        assertSame(block, block.setSourceCodeLanguage(SourceCodeLanguages.Go));
        assertSame(block, block.setShowLineNums(true));
        assertSame(block, block.setTheme(SourceCodePrettifyThemes.Doxy));
    }

    @Test
    void thePageRunsPrettyPrintOnceNoMatterHowManyBlocksItHolds() {
        String script = pageWith(block("a"), block("b"), block("c")).renderJavascript().toString();

        assertEquals(1, count(script, "prettyPrint();"), script);
    }

    @Test
    void aPageWithoutBlocksDoesNotRunPrettyPrint() {
        assertFalse(pageWith().renderJavascript().toString().contains("prettyPrint"));
    }

    @Test
    void themesHaveReadableNames() {
        assertEquals("Sunburst", SourceCodePrettifyThemes.Sunburst.toString().trim());
        assertTrue(SourceCodePrettifyThemes.Sons_Of_Obsidian.toString().contains(" "), "underscores become spaces");
    }

    @Test
    void settingAThemeTwiceReplacesTheEarlierStylesheet() {
        Prettify<?> block = block("code1");
        block.setTheme(SourceCodePrettifyThemes.Desert);
        block.setTheme(SourceCodePrettifyThemes.Sunburst);

        String html = pageWith(block).toString(true);

        assertTrue(html.contains("styles/sunburst.css"), html);
        assertFalse(html.contains("styles/desert.css"), "the earlier theme must not stay linked: " + html);
        assertEquals(SourceCodePrettifyThemes.Sunburst, block.getSourceCodePrettifyTheme());
        assertEquals(1, count(html, "prettifytheme"), html);
    }

    @Test
    void settingTheSameThemeTwiceLinksItOnce() {
        Prettify<?> block = block("code1");
        block.setTheme(SourceCodePrettifyThemes.Doxy).setTheme(SourceCodePrettifyThemes.Doxy);

        assertEquals(1, count(pageWith(block).toString(true), "styles/doxy.css"));
    }

    @Test
    void clearingTheThemeAfterSettingOneRemovesItsStylesheet() {
        Prettify<?> block = block("code1");
        block.setTheme(SourceCodePrettifyThemes.Desert);
        block.setTheme(null);

        assertFalse(pageWith(block).toString(true).contains("prettifytheme"));
    }

    @Test
    void theDeprecatedFixedBackgroundThemeLinksAStylesheetThatExists() {
        Prettify<?> block = block("code1");
        block.setTheme(SourceCodePrettifyThemes.Sons_Of_Obsidian_Fixed_BG);

        String html = pageWith(block).toString(true);

        assertTrue(html.contains("styles/sons-of-obsidian.css"), html);
        assertFalse(html.contains("fixed-background"), html);
    }

    @Test
    void theDeprecatedLivmLanguageRendersTheRealLlvmCode() {
        Prettify<?> block = block("code1");
        block.setSourceCodeLanguage(SourceCodeLanguages.Livm);

        assertTrue(pageWith(block).toString(true).contains("lang-llvm"));
    }

    @Test
    void textIsHtmlEscapedInsideThePreBlock() {
        Prettify<?> block = block("code1");
        block.setText("List<String> a = b && c > d; </pre><script>alert(1)</script>");

        String html = pageWith(block).toString(true);

        assertTrue(html.contains("<pre class=\"prettyprint lang-java\" id=\"code1\">List&lt;String&gt; a = b &amp;&amp; c &gt; d; "
                + "&lt;/pre&gt;&lt;script&gt;alert(1)&lt;/script&gt;</pre>"), html);
        assertFalse(html.contains("<script>alert(1)"), html);
        // the stored text stays the original source code
        assertEquals("List<String> a = b && c > d; </pre><script>alert(1)</script>", block.getText());
    }

    @Test
    void alreadyEscapedEntitiesAreEscapedAgainSoTheyDisplayAsWritten() {
        Prettify<?> block = block("code1");
        block.setText("a &lt; b");

        assertTrue(pageWith(block).toString(true).contains("<pre class=\"prettyprint lang-java\" id=\"code1\">a &amp;lt; b</pre>"));
    }

    @Test
    void rawHtmlOptionWritesTheTextUnescaped() {
        Prettify<?> block = block("code1");
        block.setText("<span class=\"kwd\">int</span> a;");
        assertFalse(block.isRawHtml());

        assertSame(block, block.setRawHtml(true));

        assertTrue(block.isRawHtml());
        assertTrue(pageWith(block).toString(true).contains("<pre class=\"prettyprint lang-java\" id=\"code1\"><span class=\"kwd\">int</span> a;</pre>"));
    }

    @Test
    void anEmptyBlockStillRenders() {
        Prettify<?> block = block("code1");

        String html = pageWith(block).toString(true);

        assertTrue(html.contains("<pre class=\"prettyprint lang-java\" id=\"code1\"></pre>"), html);
    }
}
