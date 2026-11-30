package util;

import model.Student;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

public class StudentFileWriter {

    public static void appendToFile(Path path, List<Student> students) {
        if (students == null || students.isEmpty()) {
            return;
        }

        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardOpenOption.CREATE,
            StandardOpenOption.APPEND)) {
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
