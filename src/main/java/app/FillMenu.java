package app;

import model.StudentFiller;
import model.StudentList;

import java.nio.file.Path;
import java.util.Scanner;

public class FillMenu {
  
    public static StudentList chooseFillMethod(Scanner scanner) {
        System.out.println("Выберите способ заполнения:");
        System.out.println("1 - Случайные студенты");
        System.out.println("2 - Из файла students.txt");
        System.out.println("3 - Ручной ввод");

        int choice = readInt(scanner, "Ваш выбор: ", 1, 3);

        switch (choice) {
            case 1: {
                int size = readInt(scanner, "Введите количество студентов: ", 0, Integer.MAX_VALUE);
                return StudentFiller.random(size);
            }
            case 2: {
                Path path = Path.of("students.txt");
                StudentList list = StudentFiller.fromFile(path);
                System.out.println("Загружено студентов из файла: " + list.size());
                return list;
            }
            case 3: {
                int size = readInt(scanner, "Введите количество студентов: ", 0, Integer.MAX_VALUE);
                return StudentFiller.manual(size, scanner);
            }
            default:
                throw new IllegalStateException("Недопустимый выбор");
        }
    }

    private static int readInt(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value < min || value > max) {
                    System.out.println("Число должно быть в диапазоне [" + min + "; " + max + "]");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: введите целое число.");
            }
        }
    }
}
