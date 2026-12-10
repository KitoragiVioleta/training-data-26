import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Клас DataFileHandler управляє роботою з файлами даних Short
 * з використанням лямбда-виразів і Stream API.
 */
public class DataFileHandler {
    /**
     * Завантажує масив об'єктів Short з файлу.
     * 
     * @param filePath Шлях до файлу з даними.
     * @return Масив об'єктів Short.
     */
    public static Short[] loadArrayFromFile(String filePath) {
        try (BufferedReader fileReader = new BufferedReader(new FileReader(filePath))) {
            return fileReader.lines()
                    // видаляємо можливі невидимі символи та BOM
                    .map(currentLine -> currentLine.trim().replaceAll("^\\uFEFF", ""))
                    // пропускаємо порожні рядки
                    .filter(currentLine -> !currentLine.isEmpty())
                    // перетворюємо рядок на значення Short (посилання на статичний метод)
                    .map(Short::valueOf)
                    // збираємо елементи потоку в масив (посилання на конструктор масиву)
                    .toArray(Short[]::new);
        } catch (IOException ioException) {
            throw new java.io.UncheckedIOException("Не вдалося прочитати " + filePath, ioException);
        }
    }

    /**
     * Зберігає масив об'єктів Short у файл.
     * 
     * @param valueArray Масив об'єктів Short.
     * @param filePath   Шлях до файлу для збереження.
     */
    public static void writeArrayToFile(Short[] valueArray, String filePath) {
        try (BufferedWriter fileWriter = new BufferedWriter(new FileWriter(filePath))) {
            // перетворюємо кожне значення на рядок і з'єднуємо рядки розділювачем;
            // String::valueOf, бо посилання Short::toString неоднозначне
            String content = Arrays.stream(valueArray)
                    .map(String::valueOf)
                    .collect(Collectors.joining(System.lineSeparator()));

            fileWriter.write(content);
            // для порожнього масиву файл лишається порожнім
            if (valueArray.length > 0) {
                fileWriter.newLine();
            }
        } catch (IOException ioException) {
            throw new java.io.UncheckedIOException("Не вдалося записати " + filePath, ioException);
        }
    }
}
