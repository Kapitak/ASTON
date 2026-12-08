package tests;

import model.Student;
import model.StudentList;
import model.StudentFiller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

import static tests.ManualAsserts.*;

/**
 * Ручные тесты для {@link StudentFiller}.
 * Проверяет генерацию случайных данных, чтение из файла и ручной ввод.
 */
public class StudentFillerTest {

    private static final Path TEST_FILE = Path.of("test_filler_data.txt");

    public static void main(String[] args) throws IOException {
        testRandomValidSize();
        testRandomNegativeSize();
        testFromFileValidData();
        testFromFileSkipsInvalidLines();
        testFromFileNullPath();
        testManualValidInput();
        testManualSkipsInvalidInput();

        // Гарантированная очистка тестового файла
        Files.deleteIfExists(TEST_FILE);
        System.out.println();
        System.out.println("Все ручные тесты StudentFiller пройдены");
    }

    /** Проверяет генерацию корректного количества случайных студентов */
    private static void testRandomValidSize() {
        StudentList list = StudentFiller.random(10);
        assertEquals(10, list.size(), "Размер списка должен быть 10");

        Student s = list.get(0);
        assertTrue(s.getAverageGrade() >= 0.0 && s.getAverageGrade() <= 5.0,
            "Оценка должна быть в диапазоне от 0.0 до 5.0");
    }

    /** Проверяет выброс исключения при отрицательном размере */
    private static void testRandomNegativeSize() {
        assertThrows(IllegalArgumentException.class,
            () -> StudentFiller.random(-1),
            "Отрицательный размер должен вызывать IllegalArgumentException");
    }


    /** Проверяет чтение валидных данных из файла */
    private static void testFromFileValidData() throws IOException {
        Files.writeString(TEST_FILE, "ИС-21;4.5;123456\nПИ-101;3.0;654321");

        StudentList list = StudentFiller.fromFile(TEST_FILE);

        assertEquals(2, list.size(), "Должно быть прочитано 2 студента");
        assertEquals("ИС-21", list.get(0).getGroupNumber(), "Первый студент должен быть ИС-21");
    }

    /** Проверяет, что невалидные строки в файле игнорируются */
    private static void testFromFileSkipsInvalidLines() throws IOException {
        Files.writeString(TEST_FILE, "ИС-21;4.5;123456\nНЕВАЛИДНАЯ_СТРОКА\nБИ-12;5.0;999999");

        StudentList list = StudentFiller.fromFile(TEST_FILE);

        assertEquals(2, list.size(), "Должны быть прочитаны только 2 валидные строки");
    }

    /** Проверяет безопасную обработку null вместо пути к файлу */
    private static void testFromFileNullPath() {
        assertThrows(NullPointerException.class,
            () -> StudentFiller.fromFile(null),
            "пустой путь должен вызывать NullPointerException");
    }

    /** Проверяет чтение валидного ввода через Scanner */
    private static void testManualValidInput() {
        // Имитируем ввод пользователя: группа, балл, зачетка + переносы строк
        String input = "ИС-22\n4.0\n111111\n";
        Scanner scanner = new Scanner(input);

        StudentList list = StudentFiller.manual(1, scanner);

        assertEquals(1, list.size(), "Должен быть создан 1 студент");
        assertEquals("ИС-22", list.get(0).getGroupNumber(), "Номер группы должен совпадать");
    }

    /** Проверяет, что невалидный ввод пропускается и запрос повторяется */
    private static void testManualSkipsInvalidInput() {
        // Сначала невалидный балл ("abc"), затем валидный ввод
        String input = "ИС-22\nabc\n123456\nИС-2\n4.0\n123456\n";
        Scanner scanner = new Scanner(input);

        StudentList list = StudentFiller.manual(1, scanner);

        assertEquals(1, list.size(), "Должен быть создан 1 валидный студент после пропуска ошибки");
    }

}
