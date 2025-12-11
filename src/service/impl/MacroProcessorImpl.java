package service.impl;

import model.Macro;
import service.MacroProcessor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MacroProcessorImpl implements MacroProcessor {

    // Regex компілюється один раз (static final constant) для продуктивності
    private static final Pattern MACRO_PATTERN = Pattern.compile("([a-zA-Z_][a-zA-Z0-9_]*)\\s*\\(([^)]*)\\)");

    private final Map<String, Macro> macros = new HashMap<>();

    @Override
    public void defineMacro(String name, List<String> params, String body) {
        macros.put(name, new Macro(name, params, body));
    }

    @Override
    public String process(String text) {
        Matcher matcher = MACRO_PATTERN.matcher(text);
        StringBuilder sb = new StringBuilder();

        while (matcher.find()) {
            String expandedMacro = processSingleMatch(matcher);
            matcher.appendReplacement(sb, Matcher.quoteReplacement(expandedMacro));
        }

        matcher.appendTail(sb);
        return sb.toString();
    }

    private String processSingleMatch(Matcher matcher) {
        String macroName = matcher.group(1);
        String argsString = matcher.group(2);

        Macro macro = getMacroOrThrow(macroName);
        String[] args = parseArguments(argsString);

        validateArgumentCount(macro, args);

        return substituteParameters(macro, args);
    }

    private Macro getMacroOrThrow(String macroName) {
        if (!macros.containsKey(macroName)) {
            throw new RuntimeException("Макрос '" + macroName + "' не знайдено!");
        }
        return macros.get(macroName);
    }

    private String[] parseArguments(String argsString) {
        if (argsString.trim().isEmpty()) {
            return new String[0];
        }

        String[] args = argsString.split(",");
        for (int i = 0; i < args.length; i++) {
            args[i] = args[i].trim();
        }
        return args;
    }

    private void validateArgumentCount(Macro macro, String[] args) {
        int expectedCount = macro.getParams().size();
        int actualCount = args.length;

        if (actualCount != expectedCount) {
            throw new RuntimeException(
                    String.format("Макрос '%s' очікує %d параметрів, але отримано %d.",
                            macro.getName(), expectedCount, actualCount)
            );
        }
    }

    private String substituteParameters(Macro macro, String[] args) {
        String resultBody = macro.getBody();
        List<String> params = macro.getParams();

        for (int i = 0; i < params.size(); i++) {
            String paramPlaceholder = "{" + params.get(i) + "}";
            String argumentValue = args[i];

            resultBody = resultBody.replace(paramPlaceholder, argumentValue);
        }

        return resultBody;
    }
}