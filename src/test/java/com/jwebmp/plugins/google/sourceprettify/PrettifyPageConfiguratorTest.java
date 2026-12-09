package com.jwebmp.plugins.google.sourceprettify;

import com.jwebmp.core.Page;
import com.jwebmp.core.base.angular.client.annotations.angularconfig.NgScript;
import com.jwebmp.core.base.angular.client.annotations.angularconfig.NgStyleSheet;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.services.IPageConfigurator;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.module.ModuleDescriptor;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PrettifyPageConfiguratorTest {
    private static final Class<PrettifyPageConfigurator> TYPE = PrettifyPageConfigurator.class;

    @Test
    void contributesTheCodePrettifyPackageToThePackageJson() {
        TsDependency[] dependencies = TYPE.getAnnotationsByType(TsDependency.class);
        assertEquals(1, dependencies.length);
        assertEquals("code-prettify", dependencies[0].value());
        assertEquals("^0.1.0", dependencies[0].version());
    }

    @Test
    void loadsTheLoaderScriptAndDefaultStylesheetThatShipInThePackage() {
        NgScript[] scripts = TYPE.getAnnotationsByType(NgScript.class);
        NgScript core = Arrays.stream(scripts).filter(x -> x.value().equals("node_modules/code-prettify/loader/prettify.js")).findFirst().orElseThrow();
        for (NgScript script : scripts) {
            assertTrue(script == core || script.sortOrder() > core.sortOrder(),
                    script.value() + " registers a handler on the core script, so it has to load after it");
        }
        assertEquals("node_modules/code-prettify/loader/prettify.css", TYPE.getAnnotation(NgStyleSheet.class).value());
    }

    @Test
    void theDefaultThemeIsTheStylesheetTheConfiguratorAlwaysLoads() {
        assertEquals(
                TYPE.getAnnotation(NgStyleSheet.class).value(),
                SourceCodePrettifyThemes.Default.getCssReference().getLocalReference().replace("?", ""));
    }

    @Test
    void isEnabledAndLeavesThePageAlone() {
        PrettifyPageConfigurator configurator = new PrettifyPageConfigurator();
        Page<?> page = new Page<>();

        assertTrue(configurator.enabled());
        assertSame(page, configurator.configure(page));
    }

    @Test
    void isRegisteredForModuleAndClasspathDiscovery() throws IOException {
        Module module = TYPE.getModule();
        assertEquals("com.jwebmp.plugins.prettify", module.getName());
        ModuleDescriptor.Provides provides = module.getDescriptor().provides().stream()
                .filter(p -> p.service().equals(IPageConfigurator.class.getName()))
                .findFirst()
                .orElseThrow();
        assertEquals(List.of(TYPE.getName()), provides.providers());
        try (var in = TYPE.getResourceAsStream("/META-INF/services/" + IPageConfigurator.class.getName())) {
            assertNotNull(in);
            assertEquals(TYPE.getName(), new String(in.readAllBytes(), StandardCharsets.UTF_8).trim());
        }
    }

    @Test
    void theNpmPackageIsAttributedInTheNoticeFileWithItsLicence() throws IOException {
        String notice = Files.readString(Path.of("NOTICE"));
        assertTrue(notice.contains("  code-prettify - Apache-2.0 - "), notice);
    }
}
