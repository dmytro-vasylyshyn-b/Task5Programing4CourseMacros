import service.impl.MacroProcessorImpl;

import java.util.*;

public class MacroProcessorApp {

    static MacroProcessorImpl processor = new MacroProcessorImpl();

    public static void main(String[] args) {


        // MIN: шукає мінімум
        processor.defineMacro("MIN", Arrays.asList("x", "y"), "(( {x} ) < ( {y} ) ? ( {x} ) : ( {y} ))");

        // GREET: просте привітання
        processor.defineMacro("GREET", Arrays.asList("name", "day"), "Hello, {name}! Have a nice {day}.");

        // HTML_TAG: генерація тегу
        processor.defineMacro("TAG", Arrays.asList("tag", "content"), "<{tag}>{content}</{tag}>");


        String inputText = """
                Code generation example:
                int minVal = MIN(10, 20);
                String msg = "GREET(Ivan, Friday)";
                HTML: TAG(h1, Title of Page)
                """;

        System.out.println("--- Вхідний текст ---");
        System.out.println(inputText);

        try {
            String result = processor.process(inputText);
            System.out.println("--- Результат обробки ---");
            System.out.println(result);
        } catch (RuntimeException e) {
            System.err.println("Помилка під час обробки: " + e.getMessage());
        }

        System.out.println("\n--- Тест помилок ---");
        try {
            processor.process("Call unknown macro: UNKNOWN(1, 2)");
        } catch (RuntimeException e) {
            System.out.println("Очікувана помилка 1: " + e.getMessage());
        }

        try {
            processor.process("Wrong args count: MIN(10)");
        } catch (RuntimeException e) {
            System.out.println("Очікувана помилка 2: " + e.getMessage());
        }
    }
}