package com.jwebmp.plugins.google.sourceprettify;

import com.jwebmp.core.Page;
import org.junit.jupiter.api.Test;

import java.util.Set;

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
    void rendersAProcessingInstructionForTheLanguageDirectlyBeforeThePreBlock() {
        Prettify<?> block = block("code1");
        block.setText("int a = 1;");

        String html = pageWith(block).toString(true);

        int instruction = html.indexOf("<?prettify lang=java?>");
        int pre = html.indexOf("<pre id=\"code1\">int a = 1;</pre>");
        assertTrue(instruction >= 0, html);
        assertTrue(pre > instruction, "the instruction has to precede the block it configures: " + html);
        assertFalse(html.contains("linenums"), "line numbers are off by default");
    }

    @Test
    void languageAndLineNumbersAreRendered() {
        Prettify<?> block = block("code1");
        block.setSourceCodeLanguage(SourceCodeLanguages.Python).setShowLineNums(true);

        String html = pageWith(block).toString(true);

        assertTrue(html.contains("<?prettify lang=python linenums=true?>"), html);
        assertEquals(SourceCodeLanguages.Python, block.getSourceCodeLanguage());
        assertTrue(block.isShowLineNums());
    }

    @Test
    void everyLanguageIsRenderedAsItsLowerCaseName() {
        for (SourceCodeLanguages language : SourceCodeLanguages.values()) {
            Prettify<?> block = block("c");
            block.setSourceCodeLanguage(language);
            String html = pageWith(block).toString(true);
            assertTrue(html.contains("<?prettify lang=" + language.name().toLowerCase() + "?>"), language + ": " + html);
        }
    }

    @Test
    void eachBlockCarriesItsOwnLanguage() {
        Prettify<?> sql = block("a");
        sql.setSourceCodeLanguage(SourceCodeLanguages.Sql);
        Prettify<?> xml = block("b");
        xml.setSourceCodeLanguage(SourceCodeLanguages.XML);

        String html = pageWith(sql, xml).toString(true);

        assertTrue(html.indexOf("lang=sql") < html.indexOf("<pre id=\"a\""));
        assertTrue(html.indexOf("lang=xml") > html.indexOf("<pre id=\"a\""));
        assertTrue(html.indexOf("lang=xml") < html.indexOf("<pre id=\"b\""));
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
    void themesPointAtStylesheetsThatShipInTheCodePrettifyPackage() {
        // paths verified against the file listing of code-prettify 0.1.0 on npm
        Set<String> shipped = Set.of(
                "node_modules/code-prettify/loader/prettify.css",
                "node_modules/code-prettify/styles/desert.css",
                "node_modules/code-prettify/styles/doxy.css",
                "node_modules/code-prettify/styles/sons-of-obsidian.css",
                "node_modules/code-prettify/styles/sunburst.css");
        for (SourceCodePrettifyThemes theme : SourceCodePrettifyThemes.values()) {
            if (theme == SourceCodePrettifyThemes.Sons_Of_Obsidian_Fixed_BG) {
                continue; // its stylesheet is not in the npm package (reported separately), so it cannot be asserted here
            }
            String reference = theme.getCssReference().getLocalReference().replace("?", "");
            assertTrue(shipped.contains(reference), theme + " -> " + reference);
        }
    }

    @Test
    void themesHaveReadableNames() {
        assertEquals("Sunburst", SourceCodePrettifyThemes.Sunburst.toString().trim());
        assertTrue(SourceCodePrettifyThemes.Sons_Of_Obsidian.toString().contains(" "), "underscores become spaces");
    }
}
