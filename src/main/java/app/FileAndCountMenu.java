package app;

import model.Student;
import exception.StudentValidationException;
import model.StudentList;
import util.MultiThreadCounter;
import util.StudentFileWriter;

import java.nio.file.Path;
import java.util.Scanner;

public class FileAndCountMenu {

    public static void writeAndCount(StudentList list, Scanner scanner) {
        /*Path outPath = Path.of("students_out.txt");
        StudentFileWriter.appendToFile(outPath, list);
        System.out.println("Список записан в файл: " + outPath.toAbsolutePath());*/
        if (list == null || list.isEmpty()) {
            System.out.println("Коллекция пуста — подсчёт невозможен.");
            return;
        }

        System.out.println("\nВведите студента для подсчёта вхождений (N):");
        try {
            String group = readNonEmpty(scanner, "Номер группы: ");
            double grade = readDouble(scanner, "Средний балл: ");
            long recordBook = readLong(scanner, "Номер зачётки: ");

            Student target = Student.builder()
                .groupNumber(group)
                .averageGrade(grade)
                .recordBookNumber(recordBook)
                .build();

            int count = MultiThreadCounter.countOccurrences(list, target);
            System.out.println("Количество вхождений N = " + count);
        } catch (StudentValidationException e) {
            System.out.println("Ошибка валидации N: " + e.getMessage());
        }
    }
    private static String readNonEmpty(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) return value;
            System.out.println("Значение не должно быть пустым.");
        }
    }

    private static double readDouble(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.println("Введите число.");
            }
        }
    }

    private static long readLong(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Long.parseLong(line);
            } catch (NumberFormatException e) {
                System.out.println("Введите целое число.");
            }
        }
    }

}
