package app;

import model.Student;
import model.StudentList;

import java.util.Comparator;
import java.util.Scanner;

public class SortMenu {


    public static void chooseAndSort(StudentList list, Scanner scanner) {
        System.out.println("Выберите стратегию сортировки:");
        System.out.println("1 - По номеру группы (по возрастанию)");
        System.out.println("2 - По среднему баллу (по убыванию)");
        System.out.println("3 - По номеру зачётки (по возрастанию)");
        System.out.println("4 - По среднему баллу (по возрастанию)");

        int choice = readInt(scanner, "Ваш выбор: ", 1, 4);

        Comparator<Student> comparator;
        switch (choice) {
            case 1:
                comparator = Comparator.comparing(Student::getGroupNumber);
                break;
            case 2:
                comparator = Comparator.comparingDouble(Student::getAverageGrade).reversed();
                break;
            case 3:
                comparator = Comparator.comparingLong(Student::getRecordBookNumber);
                break;
            case 4:
                comparator = Comparator.comparingDouble(Student::getAverageGrade);
                break;
            default:
                throw new IllegalStateException("Недопустимый выбор");
        }

        list.sort(comparator);
        System.out.println("Список отсортирован.");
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
