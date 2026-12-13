package com.axsos.faheem.services;

import java.util.Map;
import java.util.regex.Pattern;

public final class AiTextService {
    public static final String FORMAT = """
            Write learner-facing text without Markdown or LaTeX. Use plain headings such as Step 1.
            Write equations directly using readable characters, for example v = f × λ.
            Use × for multiplication, / for division, and keep the original values and units.
            """;

    private static final Pattern COMMAND = Pattern.compile("\\\\([a-zA-Z]+)");
    private static final Map<String, String> SYMBOLS = Map.ofEntries(
            Map.entry("times", "×"), Map.entry("cdot", "·"), Map.entry("div", "÷"),
            Map.entry("lambda", "λ"), Map.entry("mu", "μ"), Map.entry("rho", "ρ"),
            Map.entry("alpha", "α"), Map.entry("beta", "β"), Map.entry("theta", "θ"),
            Map.entry("pi", "π"), Map.entry("Delta", "Δ"), Map.entry("Omega", "Ω"),
            Map.entry("pm", "±"), Map.entry("rightarrow", "→"), Map.entry("leq", "≤"),
            Map.entry("geq", "≥"), Map.entry("neq", "≠"), Map.entry("approx", "≈"));

    private AiTextService() {}

    public static String readable(String text) {
        if (text == null) return null;
        return COMMAND.matcher(text).replaceAll(match -> java.util.regex.Matcher.quoteReplacement(
                        SYMBOLS.getOrDefault(match.group(1), match.group())))
                .replaceAll("\\\\(?:left|right)(?=\\s*[()\\[\\]|])", "")
                .replaceAll("\\\\(?:d?frac|tfrac)\\s*\\{([^{}]+)}\\s*\\{([^{}]+)}", "($1)/($2)")
                .replaceAll("\\\\sqrt\\s*\\{([^{}]+)}", "√($1)")
                .replaceAll("\\\\(?:text|mathrm)\\s*\\{([^{}]+)}", "$1")
                .replaceAll("\\\\(?:\\(|\\)|\\[|\\])", "")
                .replaceAll("\\$\\$([^$]+)\\$\\$", "$1")
                .replaceAll("(?<!\\$)\\$([^$\\r\\n]+)\\$(?=$|[\\s.,;:!?)}\\]])", "$1")
                .replaceAll("(?m)^\\h{0,3}#{1,6}\\h+", "")
                .replaceAll("(?m)^\\h*[*+-]\\h+", "• ")
                .replaceAll("\\*\\*([^*\\r\\n]+)\\*\\*", "$1")
                .replaceAll("(?<![\\w*])\\*(\\S(?:[^*\\r\\n]*?\\S)?)\\*(?![\\w*])", "$1")
                .replaceAll("(?m)^\\h*`{3}[^\\r\\n]*\\R?", "")
                .replaceAll("`([^`\\r\\n]+)`", "$1")
                .strip();
    }
}
