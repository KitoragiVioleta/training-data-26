import java.util.Vector;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Клас BasicDataOperationsUsingList реалізує операції з колекціями типу Vector
 * для даних Short.
 * 
 * <p>
 * Методи класу:
 * </p>
 * <ul>
 * <li>{@link #executeDataOperations()} - Виконує комплекс операцій з
 * даними.</li>
 * <li>{@link #performArraySorting()} - Упорядковує масив елементів Short.</li>
 * <li>{@link #findInArray()} - Здійснює пошук елемента в масиві Short.</li>
 * <li>{@link #locateMinMaxInArray()} - Визначає найменше і найбільше значення в
 * масиві.</li>
 * <li>{@link #sortList()} - Сортує колекцію List з Short.</li>
 * <li>{@link #findInList()} - Пошук конкретного значення в списку.</li>
 * <li>{@link #locateMinMaxInList()} - Пошук мінімального і максимального
 * значення в списку.</li>
 * </ul>
 */
public class BasicDataOperationsUsingList {
    private boolean listSorted = false;
    private boolean arraySorted = false;
    private Short valueToSearch;
    private Short[] valueArray;
    private List<Short> valueList;

    /**
     * Конструктор, який iнiцiалiзує об'єкт з готовими даними.
     * 
     * @param valueToSearch Значення для пошуку
     * @param valueArray    Масив Short
     */
    BasicDataOperationsUsingList(Short valueToSearch, Short[] valueArray) {
        this.valueToSearch = valueToSearch;
        this.valueArray = valueArray.clone();
        this.valueList = new Vector<>(Arrays.asList(valueArray));
    }

    /**
     * Виконує комплексні операції з структурами даних.
     * 
     * Метод завантажує масив і список об'єктів Short,
     * здійснює сортування та пошукові операції.
     */
    public void executeDataOperations(Short lower, Short upper) {
        // спочатку працюємо з колекцією List
        System.out.println("List: до сортування");
        analyzeCondition(valueList, listSorted, lower, upper);
        findInList();
        locateMinMaxInList();

        sortList();
        System.out.println("List: після сортування");
        analyzeCondition(valueList, listSorted, lower, upper);

        findInList();
        locateMinMaxInList();

        // потім обробляємо масив Short
        System.out.println("Масив: до сортування");
        analyzeCondition(valueArray, arraySorted, lower, upper);
        findInArray();
        locateMinMaxInArray();

        performArraySorting();
        System.out.println("Масив: після сортування");
        analyzeCondition(valueArray, arraySorted, lower, upper);

        findInArray();
        locateMinMaxInArray();

        // зберігаємо до окремого файлу відсортований вміст Vector
        DataFileHandler.writeArrayToFile(valueList.toArray(new Short[0]),
                BasicDataOperations.SORTED_FILE_PREFIX + ".list.data");
    }

    /**
     * Упорядковує масив об'єктів Short за зростанням.
     * Фіксує та виводить тривалість операції сортування в наносекундах.
     */
    void performArraySorting() {
        long timeStart = System.nanoTime();

        // sorted() - проміжна операція, toArray() збирає елементи потоку в новий масив
        valueArray = Arrays.stream(valueArray)
                .sorted()
                .toArray(Short[]::new);
        arraySorted = true;

        PerformanceTracker.displayOperationTime(timeStart, "сортування масиву Short[]");
    }

    /**
     * Здійснює пошук конкретного значення в масиві Short.
     */
    void findInArray() {
        // назву операції будуємо до заміру, щоб склеювання рядка не потрапило у вимір
        String operationName = "пошук елемента '" + valueToSearch + "' в масивi Short[], "
                + (arraySorted ? "після сортування" : "до сортування");
        long timeStart = System.nanoTime();

        int position;
        if (arraySorted) {
            position = Arrays.binarySearch(valueArray, valueToSearch);
        } else {
            // потік індексів масиву: findFirst() зупиняє перебір на першому збігу
            position = IntStream.range(0, valueArray.length)
                    .filter(index -> valueArray[index].compareTo(valueToSearch) == 0)
                    .findFirst()
                    .orElse(-1);
        }

        PerformanceTracker.displayOperationTime(timeStart, operationName);

        if (position >= 0) {
            System.out.println("Елемент '" + valueToSearch + "' знайдено в масивi за позицією: " + position);
        } else {
            System.out.println("Елемент '" + valueToSearch + "' відсутній в масиві.");
        }
    }

    /**
     * Визначає найменше та найбільше значення в масиві Short.
     */
    void locateMinMaxInArray() {
        if (valueArray == null || valueArray.length == 0) {
            System.out.println("Масив є пустим або не ініціалізованим.");
            return;
        }

        // назву операції будуємо до заміру, щоб склеювання рядка не потрапило у вимір
        String operationName = "визначення мiнiмального i максимального значення в масивi Short[], "
                + (arraySorted ? "після сортування" : "до сортування");
        long timeStart = System.nanoTime();

        Short minValue;
        Short maxValue;

        if (arraySorted) {
            // у відсортованому масиві граничні значення лежать на його кінцях
            minValue = valueArray[0];
            maxValue = valueArray[valueArray.length - 1];
        } else {
            // min() і max() повертають Optional<Short>; масив не порожній, тому значення є
            minValue = Arrays.stream(valueArray)
                    .min(Short::compareTo)
                    .orElseThrow();
            maxValue = Arrays.stream(valueArray)
                    .max(Short::compareTo)
                    .orElseThrow();
        }

        PerformanceTracker.displayOperationTime(timeStart, operationName);

        System.out.println("Найменше значення в масивi: " + minValue);
        System.out.println("Найбільше значення в масивi: " + maxValue);
    }

    /**
     * Шукає конкретне значення в колекції Vector.
     */
    void findInList() {
        // назву операції будуємо до заміру, щоб склеювання рядка не потрапило у вимір
        String operationName = "пошук елемента '" + valueToSearch + "' в Vector<Short>, "
                + (listSorted ? "після сортування" : "до сортування");
        long timeStart = System.nanoTime();

        int position;
        if (listSorted) {
            position = Collections.binarySearch(valueList, valueToSearch);
        } else {
            // takeWhile() пропускає елементи до першого збігу, count() рахує їх:
            // кількість елементів перед шуканим і є його позицією
            long elementsBeforeMatch = valueList.stream()
                    .takeWhile(value -> value.compareTo(valueToSearch) != 0)
                    .count();
            position = elementsBeforeMatch < valueList.size() ? (int) elementsBeforeMatch : -1;
        }

        PerformanceTracker.displayOperationTime(timeStart, operationName);

        if (position >= 0) {
            System.out.println("Елемент '" + valueToSearch + "' знайдено в Vector за позицією: " + position);
        } else {
            System.out.println("Елемент '" + valueToSearch + "' відсутній в Vector.");
        }
    }

    /**
     * Визначає найменше і найбільше значення в колекції Vector.
     */
    void locateMinMaxInList() {
        if (valueList == null || valueList.isEmpty()) {
            System.out.println("Колекція Vector є пустою або не ініціалізованою.");
            return;
        }

        // назву операції будуємо до заміру, щоб склеювання рядка не потрапило у вимір
        String operationName = "визначення мiнiмального i максимального значення в Vector<Short>, "
                + (listSorted ? "після сортування" : "до сортування");
        long timeStart = System.nanoTime();

        Short minValue;
        Short maxValue;

        if (listSorted) {
            // у відсортованому списку граничні значення лежать на його кінцях
            minValue = valueList.get(0);
            maxValue = valueList.get(valueList.size() - 1);
        } else {
            // min() і max() повертають Optional<Short>; список не порожній, тому значення є
            minValue = valueList.stream()
                    .min(Short::compareTo)
                    .orElseThrow();
            maxValue = valueList.stream()
                    .max(Short::compareTo)
                    .orElseThrow();
        }

        PerformanceTracker.displayOperationTime(timeStart, operationName);

        System.out.println("Найменше значення в List: " + minValue);
        System.out.println("Найбільше значення в List: " + maxValue);
    }

    /**
     * Упорядковує колекцію List з об'єктами Short за зростанням.
     * Відстежує та виводить час виконання операції сортування.
     */
    void sortList() {
        long timeStart = System.nanoTime();

        // Collectors.toCollection(Vector::new) збирає відсортований потік у новий Vector
        valueList = valueList.stream()
                .sorted()
                .collect(Collectors.toCollection(Vector::new));
        listSorted = true;

        PerformanceTracker.displayOperationTime(timeStart, "сортування Vector<Short>");
    }

    // BEGIN CONDITION
    /** вибірка даних; sorted=true лише для даних, упорядкованих за зростанням. */
    public int analyzeCondition(Short[] values, boolean sorted, Short lower, Short upper) {
        if (lower.compareTo(upper) > 0)
            throw new IllegalArgumentException("Нижня межа перевищує верхню");
        String conditionDescription = "значення в інтервалі [" + lower + "; " + upper + "] включно";
        String phase = sorted ? "після сортування" : "до сортування";
        System.out.println("Масив: вибірка даних " + phase + ". Умова: " + conditionDescription);
        // назву операції будуємо до заміру, щоб склеювання рядка не потрапило у вимір
        String operationName = "вибірка даних: масив Short[], " + phase + ", умова: " + conditionDescription;
        long timeStart = System.nanoTime();
        Short[] matches;
        if (!sorted) {
            // Невпорядковані дані: filter() перевіряє кожне входження.
            matches = Arrays.stream(values)
                    .filter(value -> value.compareTo(lower) >= 0 && value.compareTo(upper) <= 0)
                    .toArray(Short[]::new);
        } else {
            // Впорядковані дані: dropWhile() відкидає початкові значення, менші за lower,
            // а takeWhile() зупиняє потік на першому значенні, більшому за upper,
            // тож решта масиву не переглядається.
            matches = Arrays.stream(values)
                    .dropWhile(value -> value < lower)
                    .takeWhile(value -> value <= upper)
                    .toArray(Short[]::new);
        }
        PerformanceTracker.displayOperationTime(timeStart, operationName);
        // Друк результатів не входить у виміряний час пошуку.
        Arrays.stream(matches).forEach(System.out::println);
        int count = matches.length;
        System.out.println(
                "У масиві знайдено " + count + " входжень (повтори враховано). Умова: " + conditionDescription + ".");
        return count;
    }

    /** вибірка даних; sorted=true лише для даних, упорядкованих за зростанням. */
    public int analyzeCondition(List<Short> values, boolean sorted, Short lower, Short upper) {
        if (lower.compareTo(upper) > 0)
            throw new IllegalArgumentException("Нижня межа перевищує верхню");
        String conditionDescription = "значення в інтервалі [" + lower + "; " + upper + "] включно";
        String phase = sorted ? "після сортування" : "до сортування";
        System.out.println("List: вибірка даних " + phase + ". Умова: " + conditionDescription);
        // назву операції будуємо до заміру, щоб склеювання рядка не потрапило у вимір
        String operationName = "вибірка даних: Vector<Short>, " + phase + ", умова: " + conditionDescription;
        long timeStart = System.nanoTime();
        List<Short> matches;
        if (!sorted) {
            // Невпорядковані дані: filter() перевіряє кожне входження.
            matches = values.stream()
                    .filter(value -> value.compareTo(lower) >= 0 && value.compareTo(upper) <= 0)
                    .toList();
        } else {
            // Впорядковані дані: dropWhile() відкидає початкові значення, менші за lower,
            // а takeWhile() зупиняє потік на першому значенні, більшому за upper,
            // тож решта списку не переглядається.
            matches = values.stream()
                    .dropWhile(value -> value < lower)
                    .takeWhile(value -> value <= upper)
                    .toList();
        }
        PerformanceTracker.displayOperationTime(timeStart, operationName);
        // Друк результатів не входить у виміряний час пошуку.
        matches.forEach(System.out::println);
        int count = matches.size();
        System.out.println(
                "У List знайдено " + count + " входжень (повтори враховано). Умова: " + conditionDescription + ".");
        return count;
    }
    // END CONDITION
}
