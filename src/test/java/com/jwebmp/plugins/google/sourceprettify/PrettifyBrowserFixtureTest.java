package com.jwebmp.plugins.google.sourceprettify;

import com.jwebmp.core.Page;
import com.jwebmp.core.base.angular.client.annotations.angularconfig.NgScript;
import com.jwebmp.core.base.angular.client.annotations.angularconfig.NgStyleSheet;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.testing.BrowserFixture;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Writes the pages the headless-browser specs in {@code src/test/browser} drive in Chrome (run them with
 * {@code node ../../testlib/browser/run.mjs .} after this test). Every page is rendered by the real {@link Prettify}
 * component on a real {@link Page}; the head loads the scripts and stylesheets the configurator declares, from the
 * packages its {@code @TsDependency} annotation declares.
 */
class PrettifyBrowserFixtureTest {

    /** The configurator's global scripts as the asset manager emits them. */
    private static List<String> scripts() {
        List<NgScript> all = new ArrayList<>(Arrays.asList(PrettifyPageConfigurator.class.getAnnotationsByType(NgScript.class)));
        all.sort(Comparator.comparingInt(NgScript::sortOrder));
        return all.stream().map(NgScript::value).toList();
    }

    private static List<String> styles() {
        List<NgStyleSheet> all = new ArrayList<>(Arrays.asList(PrettifyPageConfigurator.class.getAnnotationsByType(NgStyleSheet.class)));
        all.sort(Comparator.comparingInt(NgStyleSheet::sortOrder));
        return all.stream().map(NgStyleSheet::value).toList();
    }

    private static Map<String, String> declaredDependencies() {
        Map<String, String> needed = new TreeMap<>();
        for (TsDependency d : PrettifyPageConfigurator.class.getAnnotationsByType(TsDependency.class)) {
            needed.put(d.value(), d.version());
        }
        for (String path : scripts()) {
            String pkg = path.substring("node_modules/".length()).split("/")[0];
            assertTrue(needed.containsKey(pkg), "no @TsDependency declares " + pkg + " which " + path + " is loaded from");
        }
        return needed;
    }

    private static Prettify<?> block(String id, String text) {
        Prettify<?> block = new Prettify<>();
        block.setID(id);
        block.setText(text);
        return block;
    }

    /** The page exactly as the server would serve it, with the head and script tags the Angular asset manager emits. */
    private static String served(Prettify<?>... blocks) {
        Page<?> page = new Page<>();
        page.getOptions().setDynamicRender(false);
        for (Prettify<?> block : blocks) {
            page.getBody().add(block);
        }
        StringBuilder head = new StringBuilder();
        for (String css : styles()) {
            head.append("<link rel=\"stylesheet\" href=\"/").append(css).append("\">\n");
        }
        for (String js : scripts()) {
            head.append("<script src=\"/").append(js).append("\"></script>\n");
        }
        String html = page.toString(true);
        assertTrue(html.contains("<html>") && html.contains("</body>"), html);
        // the asset manager's tags come first: the page script calls prettyPrint(), which the loader script defines. (The
        // core Page renders a head that only gains its children while rendering after the body, so it is not relied on.)
        return html.replaceFirst("<html>", "<html><head>" + java.util.regex.Matcher.quoteReplacement(head.toString()) + "</head>")
                .replace("</body>", "<script>" + page.renderJavascript() + "</script></body>");
    }

    @Test
    @DisplayName("Blocks in several languages, empty, hostile and very large input")
    void blocksFixture() {
        Prettify<?> java = block("java", "class A { int x = 1; } // note");
        Prettify<?> sql = block("sql", "SELECT name FROM users WHERE id = 1;\nSELECT 2;\nSELECT 3;");
        sql.setSourceCodeLanguage(SourceCodeLanguages.Sql).setShowLineNums(true);
        Prettify<?> sameWordsInJava = block("sqlinjava", "SELECT name FROM users WHERE id = 1;");
        Prettify<?> empty = block("empty", null);
        Prettify<?> hostile = block("hostile",
                "List<String> a = b && c; </pre><script>window.__prettifyXss = 1</script><img src=x onerror=\"window.__prettifyXss = 2\">");
        Prettify<?> big = new Prettify<>();
        big.setID("big");
        big.setText("int v = 0;\n".repeat(4000));
        Prettify<?> raw = block("raw", "<b id=\"rawbold\">kept as html</b>");
        raw.setRawHtml(true);
        String html = served(java, sql, sameWordsInJava, empty, hostile, big, raw);
        assertTrue(html.contains("class=\"prettyprint lang-sql linenums\""), html);
        BrowserFixture.write("prettify-blocks", html, declaredDependencies());
    }

    @Test
    @DisplayName("One block per language the enum offers")
    void languagesFixture() {
        Map<SourceCodeLanguages, String> samples = Map.of(
                SourceCodeLanguages.Sql, "SELECT a FROM b",
                SourceCodeLanguages.Go, "x := \"s\" // note",
                SourceCodeLanguages.Lua, "local x = 1 function f() end",
                SourceCodeLanguages.Scala, "class A extends B",
                SourceCodeLanguages.Pascal, "begin end.",
                SourceCodeLanguages.VB, "Dim x As Integer",
                SourceCodeLanguages.Python, "def f(): pass");
        List<Prettify<?>> blocks = new ArrayList<>();
        for (SourceCodeLanguages language : SourceCodeLanguages.values()) {
            Prettify<?> block = block("l-" + language.name(), samples.getOrDefault(language, "x"));
            block.setSourceCodeLanguage(language);
            blocks.add(block);
        }
        BrowserFixture.write("prettify-languages", served(blocks.toArray(new Prettify<?>[0])), declaredDependencies());
    }

    @Test
    @DisplayName("One block per theme, so every theme stylesheet is requested")
    void themesFixture() {
        List<Prettify<?>> blocks = new ArrayList<>();
        int i = 0;
        for (SourceCodePrettifyThemes theme : SourceCodePrettifyThemes.values()) {
            Prettify<?> block = block("t" + i++, "int a = 1;");
            block.setTheme(theme);
            blocks.add(block);
        }
        String html = served(blocks.toArray(new Prettify<?>[0]));
        assertEquals(SourceCodePrettifyThemes.values().length > 0, html.contains("prettifytheme"));
        assertFalse(html.isBlank());
        BrowserFixture.write("prettify-themes", html, declaredDependencies());
    }
}
