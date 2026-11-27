import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class Main {
    private static final int REQUIRED_ARGUMENTS = 2;
    private static final int TEST_ARGUMENTS = 3;
    private static final String TEST_FLAG = "--test";

    /** Читает параметры запуска и при необходимости выводит поля команд. */
    public static void main(String[] args) {
        if (!validArguments(args)) {
            System.err.println("Запуск: run.bat <исходник.csv> <результат.bin> [--test]");
            System.exit(2);
            return;
        }

        try {
            Path source = Path.of(args[0]);
            Path output = Path.of(args[1]);
            List<Assembler.Instruction> instructions = Assembler.assemble(source);

            if (args.length == TEST_ARGUMENTS) {
                for (Assembler.Instruction instruction : instructions) {
                    System.out.println(instruction);
                }
            } else {
                System.out.println("Программа разобрана. Выходной файл для этапа 2: " + output);
            }
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Ошибка: " + e.getMessage());
            System.exit(1);
        }
    }

    private static boolean validArguments(String[] args) {
        return args.length == REQUIRED_ARGUMENTS
                || (args.length == TEST_ARGUMENTS && TEST_FLAG.equals(args[2]));
    }
}