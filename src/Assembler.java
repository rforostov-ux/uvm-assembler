import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Преобразует CSV-программу в список команд учебной машины. */
public class Assembler {
    private static final int LOAD = 28;
    private static final int READ = 57;
    private static final int WRITE = 13;
    private static final int ABS = 14;

    private static final int MAX_REGISTER = 31;
    private static final int MAX_OFFSET = 511;
    private static final int MAX_ADDRESS = 1_048_575;
    private static final int MIN_CONSTANT = -16_777_216;
    private static final int MAX_CONSTANT = 16_777_215;

    /** Хранит поля одной команды. Поле D может отсутствовать. */
    public record Instruction(int a, int b, int c, Integer d) {
        /** Возвращает поля в формате контрольного примера. */
        @Override
        public String toString() {
            String fields = "A=" + a + ", B=" + b + ", C=" + c;
            if (d != null) {
                fields += ", D=" + d;
            }
            return fields;
        }
    }

    /** Читает CSV и добавляет каждую непустую строку в список команд. */
    public static List<Instruction> assemble(Path source) throws IOException {
        List<String> lines = Files.readAllLines(source);
        List<Instruction> instructions = new ArrayList<>();

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (!line.isBlank()) {
                try {
                    instructions.add(parseLine(line));
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException("Строка " + (i + 1) + ": " + e.getMessage(), e);
                }
            }
        }
        return instructions;
    }

    private static Instruction parseLine(String line) {
        String[] parts = line.split(",", -1);
        String name = parts[0].strip();

        return switch (name) {
            case "LOAD" -> parseLoad(parts);
            case "READ" -> parseRead(parts);
            case "WRITE" -> parseWrite(parts);
            case "ABS" -> parseAbs(parts);
            default -> throw new IllegalArgumentException("Неизвестная команда: " + name);
        };
    }

    private static Instruction parseLoad(String[] parts) {
        checkArgumentCount(parts, 2);
        int register = readNumber(parts[1], "B (регистр)", 0, MAX_REGISTER);
        int constant = readNumber(parts[2], "C (константа)", MIN_CONSTANT, MAX_CONSTANT);
        return new Instruction(LOAD, register, constant, null);
    }

    private static Instruction parseRead(String[] parts) {
        checkArgumentCount(parts, 3);
        int offset = readNumber(parts[1], "B (смещение)", 0, MAX_OFFSET);
        int destination = readNumber(parts[2], "C (регистр результата)", 0, MAX_REGISTER);
        int baseRegister = readNumber(parts[3], "D (базовый регистр)", 0, MAX_REGISTER);
        return new Instruction(READ, offset, destination, baseRegister);
    }

    private static Instruction parseWrite(String[] parts) {
        checkArgumentCount(parts, 3);
        int source = readNumber(parts[1], "B (регистр с данными)", 0, MAX_REGISTER);
        int baseRegister = readNumber(parts[2], "C (базовый регистр)", 0, MAX_REGISTER);
        int offset = readNumber(parts[3], "D (смещение)", 0, MAX_OFFSET);
        return new Instruction(WRITE, source, baseRegister, offset);
    }

    private static Instruction parseAbs(String[] parts) {
        checkArgumentCount(parts, 2);
        int address = readNumber(parts[1], "B (адрес памяти)", 0, MAX_ADDRESS);
        int destination = readNumber(parts[2], "C (регистр результата)", 0, MAX_REGISTER);
        return new Instruction(ABS, address, destination, null);
    }

    private static void checkArgumentCount(String[] parts, int expectedCount) {
        if (parts.length - 1 != expectedCount) {
            throw new IllegalArgumentException("Ожидалось аргументов: " + expectedCount);
        }
    }

    private static int readNumber(String text, String field, int min, int max) {
        int value;
        try {
            value = Integer.parseInt(text.strip());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Для поля " + field + " требуется целое число", e);
        }

        if (value < min || value > max) {
            throw new IllegalArgumentException("Поле " + field + " должно быть от " + min + " до " + max);
        }
        return value;
    }
}