package util;

import model.Student;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

/**
 * Утилита для сохранения списка студентов в файл.
 * Данные записываются в текстовом формате с разделителем ';'.
 */
public class StudentFileWriter {
    public enum WriteMode {
        APPEND, OVERWRITE
    }
    /**
     * Перезаписывает файл данными о студентах.
     * Если файл не существует, он будет создан.
     * @param path     путь к файлу
     * @param students список студентов
     */
    public static void overwriteFile(Path path, List<Student> students) {
        write(path, students, WriteMode.OVERWRITE);
    }
    /**
     * Добавляет информацию о студентах в конец указанного файла.
     * Если файл не существует, он будет создан.
     * @param path     путь к файлу
     * @param students список студентов
     */
    public static void appendToFile(Path path, List<Student> students) {
        write(path, students, WriteMode.APPEND);
    }

    /**
     * Записывает студентов в файл в выбранном режиме.
     * @param path     путь к файлу
     * @param students список студентов
     * @param mode     режим записи
     * @throws UncheckedIOException при ошибке ввода-вывода
     */
    public static void write(Path path, List<Student> students, WriteMode mode) {
        if (students == null || students.isEmpty()) {
            return;
        }
        if (mode == null) {
            throw new IllegalArgumentException("Режим записи не задан");
        }

        StandardOpenOption[] options = (mode == WriteMode.APPEND)
            ? new StandardOpenOption[]{StandardOpenOption.CREATE, StandardOpenOption.APPEND}
            : new StandardOpenOption[]{StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING};

        try (BufferedWriter writer = Files.newBufferedWriter(path, options)) {
            for (Student s : students) {
                writer.write(formatStudent(s));
                writer.newLine();
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось записать в файл: " + path, e);
        }
    }

    private static String formatStudent(Student s) {
        return s.getGroupNumber() + ";" + s.getAverageGrade() + ";" + s.getRecordBookNumber();
    }

}
