package app;

import model.Student;
import model.StudentList;
import sorting.BubbleSort;
import sorting.InsertionSort;
import sorting.comparator.AverageGradeComparator;
import sorting.comparator.GroupComparator;
import sorting.comparator.RecordBookComparator;

import java.util.Comparator;
import java.util.Scanner;
;

public class SortMenu {


    public static void chooseAndSort(StudentList students, Scanner scanner) {
        System.out.println("\n Выберите стратегию сортировки:");
        System.out.println("1 - По номеру группы (по возрастанию)");
        System.out.println("2 - По среднему баллу (по убыванию)");
        System.out.println("3 - По номеру зачётки (по возрастанию)");
        System.out.println("4 - По среднему баллу (по возрастанию)");
        System.out.println("0 - Назад в главное меню");

        int choice = readInt(scanner, "Ваш выбор: ", 0, 4);

        if (choice == 0) return;

        Comparator<Student> comparator;
        switch (choice) {
            case 1:
                comparator = new GroupComparator();//Comparator.comparing(Student::getGroupNumber);
                break;
            case 2:
                comparator = new AverageGradeComparator().reversed();  //Comparator.comparingDouble(Student::getAverageGrade).reversed();
                break;
            case 3:
                comparator = new RecordBookComparator();
                break;
            case 4:
                comparator = new AverageGradeComparator();//Comparator.comparingDouble(Student::getAverageGrade);
                break;
            default:
                throw new IllegalStateException("Недопустимый выбор");
        }

        boolean isNumeric = (choice == 3);
        chooseAndExecuteSort(students, scanner, comparator, isNumeric);

        System.out.println("Список отсортирован.");
    }

    private static void chooseAndExecuteSort(StudentList students, Scanner scanner, Comparator<Student> comparator, boolean isNumeric) {
        while (true) {
            System.out.println("\n=== ВЫБОР АЛГОРИТМА ===");
            System.out.println("1. BubbleSort");
            System.out.println("2. InsertionSort");
            if (isNumeric) {
                System.out.println("3. BubbleSort (только чётные)");
                System.out.println("4. InsertionSort (только чётные)");
            } else {
                System.out.println("Алгоритмы для чётных доступны только для числовых полей.");
            }
            System.out.println("0. Отмена (назад к выбору поля)");

            int maxAlgo = isNumeric ? 4 : 2;
            int algoChoice = readInt(scanner, "Ваш выбор: ", 0, maxAlgo);

            if (algoChoice == 0) return;
            if (algoChoice < 1 || algoChoice > maxAlgo) {
                System.out.println("Неверный выбор алгоритма.");
                continue;
            }

            executeSort(students, comparator, algoChoice);
            System.out.println("Сортировка выполнена.");
            return;
        }
    }
    private static void executeSort(StudentList students, Comparator<Student> comparator, int algoChoice) {
        switch (algoChoice) {
            case 1 -> new BubbleSort<>(comparator).sort(students);
            case 2 -> new InsertionSort<>(comparator).sort(students);
            case 3 -> ParitySortMenu.sortByParity(students, 1, comparator); // Bubble чет
            case 4 -> ParitySortMenu.sortByParity(students, 2, comparator); // Insertion чет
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
