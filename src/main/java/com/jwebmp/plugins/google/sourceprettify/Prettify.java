package com.jwebmp.plugins.google.sourceprettify;

import com.jwebmp.core.base.html.PreFormattedText;
import com.jwebmp.core.base.html.interfaces.GlobalChildren;
import com.jwebmp.core.plugins.ComponentInformation;

/**
 * Implements the Google Code Prettify JavaScript
 *
 * @param <J>
 * @author MMagon
 * @version 1.0
 * @since 2014 09 28
 */
@ComponentInformation(
        name = "google-code-prettify ",
        description = "An embeddable script that makes source-code snippets in HTML prettier.",
        url = "https://code.google.com/archive/p/google-code-prettify")
public class Prettify<J extends Prettify<J>> extends PreFormattedText<J> implements GlobalChildren {
    @SuppressWarnings("FieldCanBeLocal")
    private final PrettifyFeature feature = new PrettifyFeature(this);

    private SourceCodeLanguages sourceCodeLanguage = SourceCodeLanguages.Java;
    private SourceCodePrettifyThemes sourceCodePrettifyTheme = SourceCodePrettifyThemes.Default;

    private boolean showLineNums;

    /**
     * When true the text is written into the block as markup; by default it is escaped as plain text
     */
    private boolean rawHtml;

    /**
     * Constructs a new Source Code Prettify
     */
    public Prettify() {
        addFeature(feature);
    }

    /**
     * Marks the block for prettify. The {@code prettyprint} class selects the block, {@code lang-<code>} selects the language
     * and {@code linenums} switches the line numbers on. These classes are what code-prettify documents and honours in every
     * browser; the {@code <?prettify lang=...?>} processing instruction is not used because Chrome parses it into a
     * processing-instruction node whose data no longer carries the {@code prettify} keyword code-prettify looks for, so
     * a block configured only that way is never highlighted there.
     */
    @Override
    protected void init() {
        if (!isInitialized()) {
            addClass("prettyprint");
            addClass("lang-" + getSourceCodeLanguage().getCode());
            if (isShowLineNums()) {
                addClass("linenums");
            }
        }
        super.init();
    }

    /**
     * Renders the text of the block. By default the text is source code and is HTML escaped ({@code &}, {@code <} and
     * {@code >}) so that it is displayed as written; prettify reads it back as text. With {@link #setRawHtml(boolean)}
     * the text is written exactly as given.
     *
     * @param sb the builder to append to
     * @return the builder holding the rendered text
     */
    @Override
    protected StringBuilder getText(StringBuilder sb) {
        if (rawHtml) {
            return super.getText(sb);
        }
        String text = getText();
        if (text == null || isInlineClosingTag()) {
            return new StringBuilder();
        }
        return sb.append(escapeText(text));
    }

    /**
     * Escapes the characters that are significant in HTML text content
     *
     * @param text the text to escape
     * @return the escaped text
     */
    static String escapeText(String text) {
        StringBuilder out = new StringBuilder(text.length() + 16);
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '&' -> out.append("&amp;");
                case '<' -> out.append("&lt;");
                case '>' -> out.append("&gt;");
                default -> out.append(c);
            }
        }
        return out.toString();
    }

    /**
     * If the text is written into the block as raw HTML instead of being escaped
     *
     * @return true when the text is not escaped
     */
    public boolean isRawHtml() {
        return rawHtml;
    }

    /**
     * Chooses whether the text of the block is raw HTML. Default false: the text is source code and is escaped. Set
     * this only for trusted markup, such as pre-highlighted spans, because the text is then written unescaped.
     *
     * @param rawHtml true to write the text as given
     * @return this component
     */
    @SuppressWarnings("unchecked")
    public J setRawHtml(boolean rawHtml) {
        this.rawHtml = rawHtml;
        return (J) this;
    }

    /**
     * Gets the source code language in use
     *
     * @return the language rendered into the prettify instruction
     */
    public SourceCodeLanguages getSourceCodeLanguage() {
        return sourceCodeLanguage;
    }

    /**
     * Sets the programming language used to highlight the block
     *
     * @param sourceCodeLanguage the language to highlight
     * @return this component
     */
    @SuppressWarnings("unchecked")
    public J setSourceCodeLanguage(SourceCodeLanguages sourceCodeLanguage) {
        this.sourceCodeLanguage = sourceCodeLanguage;
        return (J) this;
    }

    /**
     * If line numbers must be shown
     *
     * @return true when line numbers are rendered
     */
    public boolean isShowLineNums() {
        return showLineNums;
    }

    /**
     * Showing the line numbers
     *
     * @param showLineNums true to show line numbers
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setShowLineNums(boolean showLineNums) {
        this.showLineNums = showLineNums;
        return (J) this;
    }

    /**
     * Returns the current theme in place. Default is {@link SourceCodePrettifyThemes#Default}
     *
     * @return the theme, or null when it was cleared
     */
    public SourceCodePrettifyThemes getSourceCodePrettifyTheme() {
        return sourceCodePrettifyTheme;
    }

    /**
     * Sets the displaying theme that this feature will use. A theme set earlier is replaced, so only the most
     * recent theme stylesheet is linked by this component.
     *
     * @param theme The theme to use; null adds no stylesheet
     * @return this component
     */
    @SuppressWarnings("unchecked")
    public final J setTheme(SourceCodePrettifyThemes theme) {
        if (sourceCodePrettifyTheme != null) {
            removeCssReference(sourceCodePrettifyTheme.getCssReference());
        }
        sourceCodePrettifyTheme = theme;
        if (sourceCodePrettifyTheme != null) {
            addCssReference(theme.getCssReference());
        }
        return (J) this;
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }

    @Override
    public boolean equals(Object o) {
        return super.equals(o);
    }
}
