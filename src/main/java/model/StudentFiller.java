package model;

import exception.StudentValidationException;

import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.Scanner;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Способы заполнения коллекции {@link Student} заданной длины.
 * <p>Каждый метод возвращает {@link StudentList} ровно из {@code size}
 * валидных студентов. Невалидные данные отбрасываются: для файла - через
 * {@link Optional}, для ручного ввода - повторным запросом. Все три способа
 * реализованы через Stream API и собираются в кастомную коллекцию
 * {@link StudentList}.</p>
 * <p>Сообщения пользователю выводятся в переданный {@link PrintStream};
 * перегрузки без него используют {@link System#out}.</p>
 */
public final class StudentFiller {
    private static final String[] GROUP_PREFIXES = {"ИС", "ПИ", "ИВТ", "ПМ", "БИ", "ИБМТ"};
    private static final int MIN_GROUP_DIGITS = 1;
    private static final int MAX_GROUP_DIGITS = 4;
    private static final int MIN_GRADE_HUNDREDTHS = 0;
    private static final int MAX_GRADE_HUNDREDTHS = 500;
    private static final int MIN_RECORD_BOOK_DIGITS = 6;
    private static final int MAX_RECORD_BOOK_DIGITS = 10;

    /**
     * Приватный конструктор, экземпляры не создаются
     */
    private StudentFiller() {
    }

    /**
     * Заполняет коллекцию случайными студентами.
     * <p>Правила генерации: номер группы - 2–4 заглавные буквы, дефис,
     * 1–4 цифры; средний балл - от 0.0 до 5.0 включительно; номер зачётки - 6-10 цифр.</p>
     * @param size длина коллекции
     * @return кастомная коллекция из {@code size} случайных студентов
     * @throws IllegalArgumentException если {@code size < 0}
     */
    public static StudentList random(int size) {
        requireNonNegative(size, "size");
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        return IntStream.range(0, size)
            .mapToObj(i -> Student.builder()
                .groupNumber(randomGroupNumber(rnd))
                .averageGrade(randomAverageGrade(rnd))
                .recordBookNumber(randomRecordBookNumber(rnd))
                .build())
            .collect(Collectors.toCollection(StudentList::new));
    }

    /**
     * Заполняет коллекцию студентами из файла с явным потоком вывода.
     * @param path путь к файлу
     * @return кастомная коллекция
     * @throws UncheckedIOException если файл не удаётся прочитать
     * @throws IllegalStateException если в файле меньше {@code size} валидных строк
     * @throws IllegalArgumentException если {@code size < 0}
     */
    public static StudentList fromFile(Path path) {
        Objects.requireNonNull(path, "path");

        try (Stream<String> lines = Files.lines(path)) {
            return lines
                .filter(line -> !line.isBlank())
                .map(line -> parseStudentSafely(line, System.out))
                .flatMap(Optional::stream)
                .collect(Collectors.toCollection(StudentList::new));
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось прочитать файл: " + path, e);
        }
    }

    /**
    * Заполняет коллекцию ровно {@code size} валидными студентами из файла.
    * <p>Читает файл построчно, пропускает пустые и невалидные строки,
    * берёт первые {@code size} подходящих. Если подходящих меньше —
    * бросает {@link IllegalStateException}.</p>
    * @param path путь к файлу
     * @param size требуемое количество студентов
     * @return кастомная коллекция ровно из {@code size} студентов
     * @throws UncheckedIOException если файл не удаётся прочитать
     * @throws IllegalStateException если в файле меньше {@code size} валидных строк
     * @throws IllegalArgumentException если {@code size < 0}
     */
    public static StudentList fromFile(Path path, int size) {
        requireNonNegative(size, "size");
        Objects.requireNonNull(path, "path");

        try (Stream<String> lines = Files.lines(path)) {
            StudentList result = lines
                .filter(line -> !line.isBlank())
                .map(line -> parseStudentSafely(line, System.out))
                .flatMap(Optional::stream)
                .limit(size)
                .collect(Collectors.toCollection(StudentList::new));

            if (result.size() < size) {
                throw new IllegalStateException(
                    "В файле " + path + " только " + result.size()
                        + " валидных студентов, требуется " + size);
            }
            return result;
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось прочитать файл: " + path, e);
        }
    }

    /**
     * Заполняет коллекцию студентов через ручной ввод с консоли с явным потоком вывода.
     * <p>Ввод реализован через {@link Stream#generate(java.util.function.Supplier)},
     * поэтому невалидные попытки отбрасываются через
     * {@code flatMap(Optional::stream)}, а {@code limit(size)} гарантирует
     * ровно {@code size} элементов.</p>
     * @param size длина коллекции
     * @param scanner источник ввода
     * @return кастомная коллекция из {@code size} валидных студентов
     * @throws IllegalStateException если ввод прерван (EOF) до набора {@code size}
     * @throws IllegalArgumentException если {@code size < 0}
     */
    public static StudentList manual(int size, Scanner scanner) {
        requireNonNegative(size, "size");
        Objects.requireNonNull(scanner, "scanner");
        PrintStream out = System.out;
        out.println("Правила:");
        out.println("Номер группы - 2-4 заглавные буквы, дефис, 1-4 цифры (например, ИС-21)");
        out.println("Средний балл - число от 0.0 до 5.0");
        out.println("Номер зачётки - 6-10 цифр");
        out.println();

        try {
            return Stream.generate(() -> readStudentSafely(scanner, out))
                .flatMap(Optional::stream)
                .limit(size)
                .collect(Collectors.toCollection(StudentList::new));
        } catch (NoSuchElementException | IllegalStateException e) {
            throw new IllegalStateException(
                "Ввод прерван до заполнения " + size + " студентов", e);
        }
    }

    /**
     * Пытается собрать {@link Student} из трёх строковых полей.
     * <p>Обрезает пробелы у {@code groupNumber} и {@code recordBookNumber},
     * парсит {@code averageGradeRaw} в {@code double}. При любой ошибке
     * ({@link NumberFormatException} или {@link StudentValidationException})
     * печатает причину в {@code out} и возвращает {@link Optional#empty()}.</p>
     * @param groupNumber номер группы
     * @param averageGradeRaw средний балл в виде строки
     * @param recordBookNumber номер зачётки в виде строки
     * @param out поток для сообщений об ошибках
     * @return {@link Optional} с валидным студентом или пустой
     */
    private static Optional<Student> buildStudentSafely(
        String groupNumber,
        String averageGradeRaw,
        String recordBookNumber,
        PrintStream out) {
        try {
            double averageGrade = Double.parseDouble(averageGradeRaw.trim());
            return Optional.of(Student.builder()
                .groupNumber(groupNumber.trim())
                .averageGrade(averageGrade)
                .recordBookNumber(recordBookNumber.trim())
                .build());
        } catch (NumberFormatException e) {
            out.println("Ошибка: средний балл должен быть числом.");
        } catch (StudentValidationException e) {
            out.println("Ошибка валидации: " + e.getMessage());
        }
        return Optional.empty();
    }

    /**
     * Парсит одну строку файла и пытается построить {@link Student}.
     * <p>Ожидает ровно три поля, разделённых {@code ;}. Если полей не три -
     * печатает сообщение и возвращает {@link Optional#empty()}. Дальнейшая
     * валидация делегируется {@link #buildStudentSafely(String, String, String, PrintStream)}.</p>
     * @param line строка файла
     * @param out поток для сообщений об ошибках
     * @return {@link Optional} с валидным студентом или пустой
     */
    private static Optional<Student> parseStudentSafely(String line, PrintStream out) {
        String[] parts = line.split(";");
        if (parts.length != 3) {
            out.println("Пропущена строка (ожидалось 3 поля): " + line);
            return Optional.empty();
        }
        return buildStudentSafely(parts[0], parts[1], parts[2], out);
    }

    /**
     * Читает три поля одного студента из {@link Scanner} и пытается
     * построить {@link Student}.
     * <p>Выводит приглашения в {@code out}. Если ввод закончился (EOF),
     * {@link Scanner#nextLine()} бросит {@link NoSuchElementException} -
     * это обрабатывается выше, в {@link #manual(int, Scanner)}.</p>
     * @param scanner источник ввода
     * @param out поток для приглашений и сообщений об ошибках
     * @return {@link Optional} с валидным студентом или пустой
     */
    private static Optional<Student> readStudentSafely(Scanner scanner, PrintStream out) {
        out.print("\nНомер группы: ");
        String groupNumber = scanner.nextLine();
        out.print("Средний балл: ");
        String averageGradeRaw = scanner.nextLine();
        out.print("Номер зачётки: ");
        String recordBookNumber = scanner.nextLine();
        return buildStudentSafely(groupNumber, averageGradeRaw, recordBookNumber, out);
    }

    /**
     * Генерирует строку из цифр заданной длины без ведущих нулей.
     * <p>Длина выбирается равновероятно из диапазона
     * {@code [minDigits; maxDigits]}, первая цифра - 1..9, остальные - 0..9.
     * Возвращает именно строку, чтобы 10-значный номер зачётки не терял
     * ведущие нули (если бы они были) и не выходил за пределы {@code long}
     * при генерации.</p>
     * @param rnd источник случайности
     * @param minDigits минимальная длина (>= 1)
     * @param maxDigits максимальная длина (>= {@code minDigits})
     * @return строка из цифр длиной от {@code minDigits} до {@code maxDigits}
     */
    private static String randomNumber(ThreadLocalRandom rnd, int minDigits, int maxDigits) {
        int digits = minDigits + rnd.nextInt(maxDigits - minDigits + 1);
        StringBuilder sb = new StringBuilder(digits);
        sb.append(1 + rnd.nextInt(9));
        for (int i = 1; i < digits; i++) {
            sb.append(rnd.nextInt(10));
        }
        return sb.toString();
    }

    /**
     * Номер группы: случайный префикс из {@link #GROUP_PREFIXES},
     * дефис, 1–4 цифры.
     * @param rnd источник случайности
     * @return номер группы вида {@code ИС-21}
     */
    private static String randomGroupNumber(ThreadLocalRandom rnd) {
        String prefix = GROUP_PREFIXES[rnd.nextInt(GROUP_PREFIXES.length)];
        String digits = randomNumber(rnd, MIN_GROUP_DIGITS, MAX_GROUP_DIGITS);
        return prefix + "-" + digits;
    }

    /**
     * Средний балл: 0.00–5.00 включительно.
     * <p>Генерируется в целых «сотых», чтобы обе границы были достижимы
     * и не было сюрпризов {@code double}-арифметики.</p>
     * @param rnd источник случайности
     * @return значение в диапазоне {@code [0.00; 5.00]}
     */
    private static double randomAverageGrade(ThreadLocalRandom rnd) {
        int hundredths = rnd.nextInt(MIN_GRADE_HUNDREDTHS, MAX_GRADE_HUNDREDTHS + 1);
        return hundredths / 100.0;
    }

    /**
     * Номер зачётки: 6–10 цифр без ведущих нулей.
     * @param rnd источник случайности
     * @return строка из цифр длиной 6–10
     */
    private static String randomRecordBookNumber(ThreadLocalRandom rnd) {
        return randomNumber(rnd, MIN_RECORD_BOOK_DIGITS, MAX_RECORD_BOOK_DIGITS);
    }

    /**
     * Проверяет, что переданное значение неотрицательно.
     * @param value проверяемое значение
     * @param name  имя параметра для сообщения об ошибке
     * @throws IllegalArgumentException если {@code value < 0}
     */
    private static void requireNonNegative(int value, String name) {
        if (value < 0) {
            throw new IllegalArgumentException(
                name + " должен быть >= 0, получено: " + value);
        }
    }
}
