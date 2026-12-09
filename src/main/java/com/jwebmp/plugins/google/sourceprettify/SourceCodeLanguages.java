package com.jwebmp.plugins.google.sourceprettify;

/**
 * The languages used for styling.
 * <p>
 * Every constant carries the language code that is written into the {@code <?prettify lang=...?>} instruction. The
 * code must be handled by the prettify build in use: either one of the handlers built into {@code prettify.js}
 * (html, xml, xsl, java, js, python, bash, ...) or a {@code lang-<code>.js} file that ships in the
 * {@code code-prettify} npm package.
 *
 * @author GedMarc
 * @since 27 Apr 2015
 */
public enum SourceCodeLanguages {
    Apollo("apollo"),
    Bash("bash"),
    Basic("basic"),
    CLJ("clj"),
    Dart("dart"),
    Erlang("erlang"),
    Go("go"),
    Lisp("lisp"),
    HS("hs"),
    JS("js"),
    /**
     * A misspelling of {@link #Llvm}, kept so that existing code still compiles. It renders the real {@code llvm}
     * code that prettify understands.
     *
     * @deprecated use {@link #Llvm}
     */
    @Deprecated
    Livm("llvm"),
    Llvm("llvm"),
    Lua("lua"),
    Matlab("matlab"),
    Ml("ml"),
    Mumps("mumps"),
    N("n"),
    Pascal("pascal"),
    Proto("proto"),
    R("r"),
    Rd("rd"),
    Scala("scala"),
    Sql("sql"),
    TCL("tcl"),
    Tex("tex"),
    VB("vb"),
    VHDL("vhdl"),
    Wiki("wiki"),
    Xq("xq"),
    Yaml("yaml"),
    CSS("css"),
    HTML("html"),
    Java("java"),
    Python("python"),
    XML("xml"),
    XSL("xsl");

    private final String code;

    SourceCodeLanguages(String code) {
        this.code = code;
    }

    /**
     * The language code that is rendered into the prettify instruction.
     *
     * @return the prettify language code, never null
     */
    public String getCode() {
        return code;
    }
}
