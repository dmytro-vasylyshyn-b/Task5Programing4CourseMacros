package service;

import java.util.List;

public interface MacroProcessor {


    /**
     * Реєстрація нового макроса.
     */
    public void defineMacro(String name, List<String> params, String body);

    /**
     * Обробка тексту з макросами.
     */
    public String process(String text);

}
