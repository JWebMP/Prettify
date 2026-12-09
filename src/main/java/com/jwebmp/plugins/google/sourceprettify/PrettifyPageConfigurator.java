package com.jwebmp.plugins.google.sourceprettify;

import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.base.angular.client.annotations.angularconfig.NgScript;
import com.jwebmp.core.base.angular.client.annotations.angularconfig.NgStyleSheet;
import com.jwebmp.core.plugins.PluginInformation;
import com.jwebmp.core.services.IPage;
import com.jwebmp.core.services.IPageConfigurator;

/**
 * @author GedMarc
 * @since 26 Feb 2017
 */
@PluginInformation(
        pluginName = "Google Code Prettify",
        pluginUniqueName = "google-code-prettify",
        pluginDescription = "An embeddable script that makes source-code snippets in HTML prettier.",
        pluginVersion = "0.1.0",
        pluginDependancyUniqueIDs = "",
        pluginCategories = "code, highlight, source",
        pluginSubtitle =
                "A Javascript module and CSS file that allows syntax highlighting of source code snippets in an html page.",
        pluginGitUrl = "https://github.com/JWebMP/Prettify",
        pluginSourceUrl = "https://github.com/googlearchive/code-prettify",
        pluginWikiUrl = "https://github.com/JWebMP/Prettify/wiki",
        pluginOriginalHomepage = "https://github.com/googlearchive/code-prettify",
        pluginDownloadUrl = "https://mvnrepository.com/artifact/com.jwebmp.plugins/prettify",
        pluginIconUrl = "",
        pluginIconImageUrl = "",
        pluginLastUpdatedDate = "2025/05/10",
        pluginGroupId = "com.jwebmp.plugins",
        pluginArtifactId = "prettify")
@TsDependency(value = "code-prettify", version = "^0.1.0")
@NgScript(value = "node_modules/code-prettify/loader/prettify.js", name = "Prettify", sortOrder = 100)
// Every language of SourceCodeLanguages that the prettify core does not handle itself ships as loader/lang-<code>.js and registers
// its handler with the core, so these scripts load after prettify.js. Without them a block of that language is not highlighted.
@NgScript(value = "node_modules/code-prettify/loader/lang-apollo.js", name = "Prettify language apollo", sortOrder = 110)
@NgScript(value = "node_modules/code-prettify/loader/lang-basic.js", name = "Prettify language basic", sortOrder = 110)
@NgScript(value = "node_modules/code-prettify/loader/lang-clj.js", name = "Prettify language clj", sortOrder = 110)
@NgScript(value = "node_modules/code-prettify/loader/lang-css.js", name = "Prettify language css", sortOrder = 110)
@NgScript(value = "node_modules/code-prettify/loader/lang-dart.js", name = "Prettify language dart", sortOrder = 110)
@NgScript(value = "node_modules/code-prettify/loader/lang-erlang.js", name = "Prettify language erlang", sortOrder = 110)
@NgScript(value = "node_modules/code-prettify/loader/lang-go.js", name = "Prettify language go", sortOrder = 110)
@NgScript(value = "node_modules/code-prettify/loader/lang-hs.js", name = "Prettify language hs", sortOrder = 110)
@NgScript(value = "node_modules/code-prettify/loader/lang-lisp.js", name = "Prettify language lisp", sortOrder = 110)
@NgScript(value = "node_modules/code-prettify/loader/lang-llvm.js", name = "Prettify language llvm", sortOrder = 110)
@NgScript(value = "node_modules/code-prettify/loader/lang-lua.js", name = "Prettify language lua", sortOrder = 110)
@NgScript(value = "node_modules/code-prettify/loader/lang-matlab.js", name = "Prettify language matlab", sortOrder = 110)
@NgScript(value = "node_modules/code-prettify/loader/lang-ml.js", name = "Prettify language ml", sortOrder = 110)
@NgScript(value = "node_modules/code-prettify/loader/lang-mumps.js", name = "Prettify language mumps", sortOrder = 110)
@NgScript(value = "node_modules/code-prettify/loader/lang-n.js", name = "Prettify language n", sortOrder = 110)
@NgScript(value = "node_modules/code-prettify/loader/lang-pascal.js", name = "Prettify language pascal", sortOrder = 110)
@NgScript(value = "node_modules/code-prettify/loader/lang-proto.js", name = "Prettify language proto", sortOrder = 110)
@NgScript(value = "node_modules/code-prettify/loader/lang-r.js", name = "Prettify language r", sortOrder = 110)
@NgScript(value = "node_modules/code-prettify/loader/lang-rd.js", name = "Prettify language rd", sortOrder = 110)
@NgScript(value = "node_modules/code-prettify/loader/lang-scala.js", name = "Prettify language scala", sortOrder = 110)
@NgScript(value = "node_modules/code-prettify/loader/lang-sql.js", name = "Prettify language sql", sortOrder = 110)
@NgScript(value = "node_modules/code-prettify/loader/lang-tcl.js", name = "Prettify language tcl", sortOrder = 110)
@NgScript(value = "node_modules/code-prettify/loader/lang-tex.js", name = "Prettify language tex", sortOrder = 110)
@NgScript(value = "node_modules/code-prettify/loader/lang-vb.js", name = "Prettify language vb", sortOrder = 110)
@NgScript(value = "node_modules/code-prettify/loader/lang-vhdl.js", name = "Prettify language vhdl", sortOrder = 110)
@NgScript(value = "node_modules/code-prettify/loader/lang-wiki.js", name = "Prettify language wiki", sortOrder = 110)
@NgScript(value = "node_modules/code-prettify/loader/lang-xq.js", name = "Prettify language xq", sortOrder = 110)
@NgScript(value = "node_modules/code-prettify/loader/lang-yaml.js", name = "Prettify language yaml", sortOrder = 110)
@NgStyleSheet("node_modules/code-prettify/loader/prettify.css")
@SuppressWarnings("unused")
public class PrettifyPageConfigurator implements IPageConfigurator<PrettifyPageConfigurator> {
    public PrettifyPageConfigurator() {
        // No config needed
    }

    @Override
    public IPage<?> configure(IPage<?> page) {
        return page;
    }

    @Override
    public boolean enabled() {
        return true;
    }
}
