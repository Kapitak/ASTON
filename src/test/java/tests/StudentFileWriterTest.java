package tests;

import static tests.ManualAsserts.*;

import model.Student;
import util.StudentFileWriter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Ручные тесты для {@link StudentFileWriter}.
 * Проверяет запись, форматирование и работу с файловой системой.
 */
public class StudentFileWriterTest {

    private static final Path TEST_FILE = Path.of("teststudent.txt");

    public static void main(String[] args) throws IOException {
        testAppendToFile();
        testMultipleStudentsInOneCall();
        testEmptyListDoesNothing();
        testFileCreatedIfNotExists();
        testFormatUsesSemicolonSeparator();
        clearFile();
        System.out.println("Все тесты StudentFileWriter пройдены");
    }

    /** Удаляет тестовый файл, если он существует */
    private static void clearFile() throws IOException {
        Files.deleteIfExists(TEST_FILE);
    }

    /** Проверяет, что данные добавляются в конец существующего файла */
    private static void testAppendToFile() throws IOException {
        clearFile();
        Files.writeString(TEST_FILE, "строка;строка\n");

        Student s = buildStudent("ИС-22", 3.8, "678390");
        StudentFileWriter.appendToFile(TEST_FILE, List.of(s));

        List<String> lines = Files.readAllLines(TEST_FILE);
        assertEquals(2, lines.size(), "Должно быть две строки");
        assertEquals("строка;строка", lines.get(0), "Первая строка сохранена");
        assertEquals("ИС-22;3.8;678390", lines.get(1), "Новая строка добавлена");
    }

    /** Проверяет запись нескольких студентов за один вызов */
    private static void testMultipleStudentsInOneCall() throws IOException {
        clearFile();

        List<Student> students = Arrays.asList(
            buildStudent("ИС-21", 4.5, "111111"),
            buildStudent("ПИ-22", 3.2, "222222"),
            buildStudent("КБ-23", 5.0, "333333")
        );
        StudentFileWriter.appendToFile(TEST_FILE, students);

        List<String> lines = Files.readAllLines(TEST_FILE);
        assertEquals(3, lines.size(), "Должно быть три строки");
        assertEquals("ИС-21;4.5;111111", lines.get(0), "Первый студент");
        assertEquals("ПИ-22;3.2;222222", lines.get(1), "Второй студент");
        assertEquals("КБ-23;5.0;333333", lines.get(2), "Третий студент");
    }

    /** Проверяет, что пустой список не меняет содержимое файла */
    private static void testEmptyListDoesNothing() throws IOException {
        clearFile();
        Files.writeString(TEST_FILE, "пустой файл\n");

        StudentFileWriter.appendToFile(TEST_FILE, Collections.emptyList());

        List<String> lines = Files.readAllLines(TEST_FILE);
        assertEquals(1, lines.size(), "Файл не должен измениться");
        assertEquals("пустой файл", lines.getFirst(), "Содержимое сохранено");
    }

    /** Проверяет автоматическое создание файла при первом вызове */
    private static void testFileCreatedIfNotExists() throws IOException {
        clearFile();

        assertFalse(Files.exists(TEST_FILE), "Файл не должен существовать до вызова");

        Student s = buildStudent("ИС-21", 4.0, "999999");
        StudentFileWriter.appendToFile(TEST_FILE, List.of(s));

        assertTrue(Files.exists(TEST_FILE), "Файл должен быть создан");
        List<String> lines = Files.readAllLines(TEST_FILE);
        assertEquals(1, lines.size(), "Должна быть одна строка");
    }

    /** Проверяет точный формат записи: разделитель ';' и порядок полей */
    private static void testFormatUsesSemicolonSeparator() throws IOException {
        clearFile();

        Student s = buildStudent("ГР-10", 2.75, "555555");
        StudentFileWriter.appendToFile(TEST_FILE, List.of(s));

        String content = Files.readString(TEST_FILE).trim();
        assertTrue(content.contains(";"), "Разделитель должен быть ';'");
        assertEquals("ГР-10;2.75;555555", content, "Точный формат строки");
    }

    private static Student buildStudent(String group, double grade, String recordBook) {
        return Student.builder()
            .groupNumber(group)
            .averageGrade(grade)
            .recordBookNumber(recordBook)
            .build();
    }
}
