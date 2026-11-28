package tests;

import exception.StudentValidationException;
import model.Student;

/**
 * Ручные тесты для класса {@link Student} и его {@link Student.Builder}.
 * <p>Классические тестовые библиотеки не используются: проверки
 * реализованы собственными методами {@code assertEquals},
 * {@code assertTrue} и {@code assertThrows}, бросающими
 * {@link AssertionError} при провале. Запуск — вручную через
 * {@code main}.</p>
 */
public class StudentManualTest {
    /**
     * Точка входа ручных тестов: последовательно запускает все
     * группы проверок и печатает сообщение об успехе.
     * <p>При первом провале выполнение прерывается {@link AssertionError}
     * с указанием, какой именно кейс сломался.</p>
     * @param args аргументы командной строки (не используются)
     */
    public static void main(String[] args) {
        testValidBuilder();
        testGroupNumberValidation();
        testAverageGradeValidation();
        testRecordBookNumberValidation();
        testBuildWithoutRequiredFields();
        testEqualsAndToString();

        System.out.println("Все ручные тесты Student пройдены.");
    }
    /**
     * Проверяет корректное создание {@link Student} через Builder,
     * включая trim строк и граничные значения.
     * <p>Покрывает: обрезку пробелов в {@code groupNumber} и
     * {@code recordBookNumber}, сохранение {@code averageGrade},
     * допустимость {@code averageGrade = 5.0} и 10-значного
     * {@code recordBookNumber}.</p>
     */
    private static void testValidBuilder() {
        Student student = Student.builder()
            .groupNumber(" ИС-21 ")
            .averageGrade(4.5)
            .recordBookNumber(" 123456 ")
            .build();

        assertEquals("ИС-21", student.getGroupNumber(),
            "groupNumber должен обрезаться через trim()");
        assertEquals(4.5, student.getAverageGrade(),
            "averageGrade должен сохраниться");
        assertEquals(123456L, student.getRecordBookNumber(),
            "recordBookNumber должен сохраниться как long");

        Student boundaryStudent = Student.builder()
            .groupNumber("ПИ-101")
            .averageGrade(5.0)
            .recordBookNumber("9999999999")
            .build();

        assertEquals(5.0, boundaryStudent.getAverageGrade(),
            "Граница averageGrade = 5.0 должна быть допустима");
        assertEquals(9999999999L, boundaryStudent.getRecordBookNumber(),
            "10-значный recordBookNumber должен быть допустим");
    }
    /**
     * Проверяет отказ валидатора на некорректных номерах группы.
     * <p>Покрывает: {@code null}, пустую строку, отсутствие дефиса,
     * строчные буквы, слишком много цифр.</p>
     */
    private static void testGroupNumberValidation() {
        assertThrows(StudentValidationException.class, () -> {
            Student.builder().groupNumber(null);
        }, "groupNumber = null должен быть запрещён");

        assertThrows(StudentValidationException.class, () -> {
            Student.builder().groupNumber("   ");
        }, "Пустой groupNumber должен быть запрещён");

        assertThrows(StudentValidationException.class, () -> {
            Student.builder().groupNumber("ИС21");
        }, "groupNumber без дефиса должен быть запрещён");

        assertThrows(StudentValidationException.class, () -> {
            Student.builder().groupNumber("иС-21");
        }, "groupNumber строчными буквами должен быть запрещён");

        assertThrows(StudentValidationException.class, () -> {
            Student.builder().groupNumber("ИС-12345");
        }, "Слишком много цифр в groupNumber должно быть запрещено");
    }
    /**
     * Проверяет отказ валидатора на некорректных значениях среднего балла.
     * <p>Покрывает: отрицательное значение, значение больше 5,
     * {@code NaN} и {@code Infinity}.</p>
     */
    private static void testAverageGradeValidation() {
        assertThrows(StudentValidationException.class, () -> {
            Student.builder().averageGrade(-0.1);
        }, "averageGrade < 0 должен быть запрещён");

        assertThrows(StudentValidationException.class, () -> {
            Student.builder().averageGrade(5.1);
        }, "averageGrade > 5 должен быть запрещён");

        assertThrows(StudentValidationException.class, () -> {
            Student.builder().averageGrade(Double.NaN);
        }, "averageGrade = NaN должен быть запрещён");

        assertThrows(StudentValidationException.class, () -> {
            Student.builder().averageGrade(Double.POSITIVE_INFINITY);
        }, "averageGrade = Infinity должен быть запрещён");
    }
    /**
     * Проверяет отказ валидатора на некорректных номерах зачётной книжки.
     * <p>Покрывает: {@code null}, пустую строку, 5 и 11 цифр,
     * наличие буквы.</p>
     */
    private static void testRecordBookNumberValidation() {
        assertThrows(StudentValidationException.class, () -> {
            Student.builder().recordBookNumber((String) null);
        }, "recordBookNumber = null должен быть запрещён");

        assertThrows(StudentValidationException.class, () -> {
            Student.builder().recordBookNumber("");
        }, "Пустой recordBookNumber должен быть запрещён");

        assertThrows(StudentValidationException.class, () -> {
            Student.builder().recordBookNumber("12345");
        }, "recordBookNumber из 5 цифр должен быть запрещён");

        assertThrows(StudentValidationException.class, () -> {
            Student.builder().recordBookNumber("12345678901");
        }, "recordBookNumber из 11 цифр должен быть запрещён");

        assertThrows(StudentValidationException.class, () -> {
            Student.builder().recordBookNumber("12A456");
        }, "recordBookNumber с буквой должен быть запрещён");
    }
    /**
     * Проверяет, что {@link Student.Builder#build()} падает, если не
     * заданы обязательные поля.
     * <p>Покрывает: пустой билдер, отсутствие {@code averageGrade},
     * отсутствие {@code recordBookNumber}.</p>
     */
    private static void testBuildWithoutRequiredFields() {
        assertThrows(StudentValidationException.class, () -> {
            Student.builder().build();
        }, "build() без полей должен выбрасывать исключение");

        assertThrows(StudentValidationException.class, () -> {
            Student.builder()
                .groupNumber("ИС-21")
                .build();
        }, "build() без averageGrade должен выбрасывать исключение");

        assertThrows(StudentValidationException.class, () -> {
            Student.builder()
                .groupNumber("ИС-21")
                .averageGrade(4.5)
                .build();
        }, "build() без recordBookNumber должен выбрасывать исключение");
    }
    /**
     * Проверяет согласованность {@code equals} и {@code toString}.
     * <p>Два {@link Student}, созданные с одинаковыми полями, должны
     * быть равны; {@code toString} должен содержать значения полей.</p>
     */
    private static void testEqualsAndToString() {
        Student first = Student.builder()
            .groupNumber("ИС-21")
            .averageGrade(4.5)
            .recordBookNumber("123456")
            .build();

        Student second = Student.builder()
            .groupNumber("ИС-21")
            .averageGrade(4.5)
            .recordBookNumber("123456")
            .build();

        assertEquals(first, second, "Одинаковые Student должны быть equals");

        assertTrue(first.toString().contains("ИС-21"),
            "toString() должен содержать номер группы");
        assertTrue(first.toString().contains("123456"),
            "toString() должен содержать номер зачётки");
    }
    /**
     * Проверяет равенство двух объектов с учётом {@code null}.
     * @param expected ожидаемое значение
     * @param actual   фактическое значение
     * @param message  сообщение, выводимое при провале
     * @throws AssertionError если значения не равны
     */
    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(
                message + ". Ожидалось: " + expected + ", получено: " + actual
            );
        }
    }
    /**
     * Проверяет равенство двух {@code double} через
     * {@link Double#compare(double, double)}.
     * @param expected ожидаемое значение
     * @param actual   фактическое значение
     * @param message  сообщение при провале
     * @throws AssertionError если значения не равны
     */
    private static void assertEquals(double expected, double actual, String message) {
        if (Double.compare(expected, actual) != 0) {
            throw new AssertionError(
                message + ". Ожидалось: " + expected + ", получено: " + actual
            );
        }
    }
    /**
     * Проверяет равенство двух {@code long}.
     * @param expected ожидаемое значение
     * @param actual   фактическое значение
     * @param message  сообщение при провале
     * @throws AssertionError если значения не равны
     */
    private static void assertEquals(long expected, long actual, String message) {
        if (expected != actual) {
            throw new AssertionError(
                message + ". Ожидалось: " + expected + ", получено: " + actual
            );
        }
    }
    /**
     * Проверяет, что условие истинно.
     * @param condition проверяемое условие
     * @param message   сообщение при провале
     * @throws AssertionError если условие ложно
     */
    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
    /**
     * Проверяет, что переданное действие бросает исключение ожидаемого
     * типа.
     * <p>Если действие завершилось без исключения или было брошено
     * исключение другого типа — бросается {@link AssertionError}.</p>
     * @param expectedType ожидаемый класс исключения
     * @param action       действие, которое должно бросить исключение
     * @param message      сообщение при провале
     * @throws AssertionError если исключение не было брошено или его тип
     *                        не совпадает с ожидаемым
     */
    private static void assertThrows(
        Class<? extends Throwable> expectedType,
        Runnable action,
        String message
    ) {
        try {
            action.run();
        } catch (Throwable actualException) {
            if (expectedType.isInstance(actualException)) {
                return;
            }
            throw new AssertionError(
                message + ". Ожидалось исключение "
                    + expectedType.getName()
                    + ", получено "
                    + actualException.getClass().getName(),
                actualException
            );
        }

        throw new AssertionError(
            message + ". Ожидалось исключение "
                + expectedType.getName()
                + ", но ничего не было выброшено"
        );
    }
}
