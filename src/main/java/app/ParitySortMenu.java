package app;

import model.Student;
import model.StudentList;

import java.util.Comparator;
import java.util.Scanner;

public class ParitySortMenu {

     // Сортирует список по чётности номера зачётки:
     // сначала чётные (по возрастанию), затем нечётные (по возрастанию).
    public static void sortByParity(StudentList list, Scanner scanner) {
        System.out.println("Сортировка по чётности номера зачётки:");
        System.out.println("1 - Сначала чётные, затем нечётные");
        System.out.println("2 - Сначала нечётные, затем чётные");

        int choice = readInt(scanner, "Ваш выбор: ", 1, 2);

        Comparator<Student> parityComparator = (s1, s2) -> {
            boolean even1 = s1.getRecordBookNumber() % 2 == 0;
            boolean even2 = s2.getRecordBookNumber() % 2 == 0;

            int parityCompare;
            if (choice == 1) {
                // чётные (true) идут первыми
                parityCompare = Boolean.compare(!even1, !even2);
            } else {
                // нечётные (false) идут первыми
                parityCompare = Boolean.compare(even1, even2);
            }

            if (parityCompare != 0) {
                return parityCompare;
            }
            return Long.compare(s1.getRecordBookNumber(), s2.getRecordBookNumber());
        };

        list.sort(parityComparator);
        System.out.println("Список отсортирован по чётности номера зачётки.");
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
