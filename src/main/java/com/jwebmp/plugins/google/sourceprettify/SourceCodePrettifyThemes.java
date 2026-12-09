package com.jwebmp.plugins.google.sourceprettify;

import com.jwebmp.core.base.references.CSSReference;
import com.jwebmp.core.utilities.TextUtilities;

/**
 * The themes available to the source code engine.
 * <p>
 * Each constant points at a stylesheet that ships in the {@code code-prettify} npm package.
 *
 * @author GedMarc
 * @since 18 Dec 2014
 */
public enum SourceCodePrettifyThemes {
    Default("node_modules/code-prettify/loader/prettify.css"),
    Desert("node_modules/code-prettify/styles/desert.css"),
    Doxy("node_modules/code-prettify/styles/doxy.css"),
    Sons_Of_Obsidian("node_modules/code-prettify/styles/sons-of-obsidian.css"),
    /**
     * The {@code sons-of-obsidian-fixed-background.css} stylesheet this constant used to point at is not part of
     * the {@code code-prettify} 0.1.0 package, so the theme now resolves to {@link #Sons_Of_Obsidian}.
     *
     * @deprecated use {@link #Sons_Of_Obsidian}
     */
    @Deprecated
    Sons_Of_Obsidian_Fixed_BG("node_modules/code-prettify/styles/sons-of-obsidian.css"),
    Sunburst("node_modules/code-prettify/styles/sunburst.css");

    private final String cssReference;

    SourceCodePrettifyThemes(String cssReference) {
        this.cssReference = cssReference;
    }

    /**
     * Returns the location of the stylesheet, relative to the site root.
     *
     * @return the stylesheet path
     */
    public String getCssPath() {
        return cssReference;
    }

    /**
     * Returns the location of the theme CSS File
     *
     * @return The CSS Reference
     */
    @SuppressWarnings("deprecation")
    public CSSReference getCssReference() {
        // themes that share a stylesheet share a reference name, so they de-duplicate when both are used
        SourceCodePrettifyThemes canonical = this == Sons_Of_Obsidian_Fixed_BG ? Sons_Of_Obsidian : this;
        return new CSSReference("theme" + canonical.name() + "prettify", 1.0, cssReference)
                .setSpecifiedClassName("prettifytheme");
    }

    @Override
    public String toString() {
        return TextUtilities.cleanAttributeName(name());
    }
}
