package app;

import model.Student;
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

        System.out.println("\nВведите студента для подсчёта вхождений (N):");
        System.out.print("Номер группы: ");
        String group = scanner.nextLine().trim();
        System.out.print("Средний балл: ");
        double grade = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Номер зачётки: ");
        long recordBook = Long.parseLong(scanner.nextLine().trim());

        Student target = Student.builder()
            .groupNumber(group)
            .averageGrade(grade)
            .recordBookNumber(recordBook)
            .build();

        int count = MultiThreadCounter.countOccurrences(list, target);
        System.out.println("Количество вхождений N = " + count);
    }
}
