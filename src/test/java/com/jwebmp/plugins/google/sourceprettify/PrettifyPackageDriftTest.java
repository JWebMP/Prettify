package com.jwebmp.plugins.google.sourceprettify;

import com.jwebmp.core.base.angular.client.annotations.angularconfig.NgScript;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pins the language and theme constants to the files and language handlers that the code-prettify package really
 * ships. The fixture lists in {@code src/test/resources/code-prettify-0.1.0} were derived from
 * {@code npm pack code-prettify@0.1.0}; regenerate them together with the version in the page configurator.
 */
class PrettifyPackageDriftTest {
    private static final String PACKAGE_PREFIX = "node_modules/code-prettify/";

    private static Set<String> lines(String resource) throws IOException {
        try (InputStream in = PrettifyPackageDriftTest.class.getResourceAsStream("/code-prettify-0.1.0/" + resource)) {
            assertTrue(in != null, "missing fixture " + resource);
            return Arrays.stream(new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\\R"))
                    .map(String::trim)
                    .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                    .collect(Collectors.toCollection(LinkedHashSet::new));
        }
    }

    @Test
    void fixtureMatchesThePackageVersionTheConfiguratorRequests() {
        TsDependency dependency = PrettifyPageConfigurator.class.getAnnotationsByType(TsDependency.class)[0];
        assertEquals("^0.1.0", dependency.version(), "the fixture was derived from 0.1.0; regenerate it when this changes");
    }

    @Test
    void everyLanguageCodeIsABuiltInHandlerOrAShippedLanguageFile() throws IOException {
        Set<String> files = lines("files.txt");
        Set<String> builtIn = lines("builtin-language-codes.txt");
        for (SourceCodeLanguages language : SourceCodeLanguages.values()) {
            String code = language.getCode();
            boolean resolves = builtIn.contains(code) || files.contains("loader/lang-" + code + ".js");
            assertTrue(resolves, language + " renders lang=" + code + ", which code-prettify 0.1.0 does not handle");
        }
    }

    @Test
    void everyLanguageTheCoreDoesNotHandleHasItsLanguageScriptRegisteredOnThePage() throws IOException {
        Set<String> builtIn = lines("builtin-language-codes.txt");
        Set<String> registered = Arrays.stream(PrettifyPageConfigurator.class.getAnnotationsByType(NgScript.class))
                .map(NgScript::value).collect(Collectors.toSet());
        for (SourceCodeLanguages language : SourceCodeLanguages.values()) {
            if (!builtIn.contains(language.getCode())) {
                assertTrue(registered.contains(PACKAGE_PREFIX + "loader/lang-" + language.getCode() + ".js"),
                        language + " is not handled by the prettify core and its loader/lang-" + language.getCode()
                                + ".js is not registered, so a block of that language would not be highlighted");
            }
        }
    }

    @Test
    void languageCodesAreLowerCaseAndNeedNoEscaping() {
        for (SourceCodeLanguages language : SourceCodeLanguages.values()) {
            assertTrue(language.getCode().matches("[a-z]+"), language + " -> " + language.getCode());
        }
    }

    @Test
    void theMisspelledLivmIsADeprecatedAliasOfLlvm() throws NoSuchFieldException {
        assertEquals("llvm", SourceCodeLanguages.Llvm.getCode());
        assertEquals("llvm", SourceCodeLanguages.valueOf("Livm").getCode());
        assertTrue(SourceCodeLanguages.class.getField("Livm").isAnnotationPresent(Deprecated.class));
        assertFalse(SourceCodeLanguages.class.getField("Llvm").isAnnotationPresent(Deprecated.class));
    }

    @Test
    void everyThemeStylesheetIsShippedInThePackage() throws IOException {
        Set<String> files = lines("files.txt");
        for (SourceCodePrettifyThemes theme : SourceCodePrettifyThemes.values()) {
            String path = theme.getCssPath();
            assertTrue(path.startsWith(PACKAGE_PREFIX), theme + " -> " + path);
            assertTrue(files.contains(path.substring(PACKAGE_PREFIX.length())),
                    theme + " points at " + path + ", which code-prettify 0.1.0 does not ship");
        }
    }

    @Test
    void theCssReferenceUsesTheStylesheetPath() {
        for (SourceCodePrettifyThemes theme : SourceCodePrettifyThemes.values()) {
            assertEquals(theme.getCssPath(), theme.getCssReference().getLocalReference().replace("?", ""));
        }
    }

    @Test
    void theRemovedFixedBackgroundStylesheetIsNotShippedAndTheThemeIsRemapped() throws IOException, NoSuchFieldException {
        assertFalse(lines("files.txt").contains("styles/sons-of-obsidian-fixed-background.css"));
        assertEquals(SourceCodePrettifyThemes.Sons_Of_Obsidian.getCssPath(),
                SourceCodePrettifyThemes.Sons_Of_Obsidian_Fixed_BG.getCssPath());
        assertTrue(SourceCodePrettifyThemes.class.getField("Sons_Of_Obsidian_Fixed_BG").isAnnotationPresent(Deprecated.class));
        assertEquals(SourceCodePrettifyThemes.Sons_Of_Obsidian.getCssReference().getName(),
                SourceCodePrettifyThemes.Sons_Of_Obsidian_Fixed_BG.getCssReference().getName());
    }

    @Test
    void theConfiguratorScriptAndStylesheetAreShippedInThePackage() throws IOException {
        Set<String> files = lines("files.txt");
        assertTrue(files.contains("loader/prettify.js"));
        assertTrue(files.contains("loader/prettify.css"));
    }
}
