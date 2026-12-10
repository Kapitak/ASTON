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
import java.util.function.Function;

public class SortMenu {

    private record FieldSortConfig(
        Comparator<Student> sortComparator,
        Comparator<Student> parityComparator,
        Function<Student, Long> extractor,
        boolean parityAvailable) {
    }
    public static void chooseAndSort(StudentList students, Scanner scanner) {
        System.out.println("\n Выберите стратегию сортировки:");
        System.out.println("1 - По номеру группы (по возрастанию)");
        System.out.println("2 - По среднему баллу (по убыванию)");
        System.out.println("3 - По номеру зачётки (по возрастанию)");
        System.out.println("4 - По среднему баллу (по возрастанию)");
        System.out.println("0 - Назад в главное меню");

        int choice = readInt(scanner, "Ваш выбор: ", 0, 4);

        if (choice == 0) return;

        FieldSortConfig config = switch (choice) {
            case 1 -> {
                yield new FieldSortConfig(
                new GroupComparator(),
                new GroupComparator(),
                s -> null,
                false);
            }
            case 2 -> {
               yield new FieldSortConfig(
                    new AverageGradeComparator().reversed(),
                    new AverageGradeComparator(),
                    s -> (long) s.getAverageGrade(),
                    true);
            }
            case 3 -> new FieldSortConfig(
                new RecordBookComparator(),
                new RecordBookComparator(),
                s -> s.getRecordBookNumber(),
                true);
            case 4 -> new FieldSortConfig(
                new AverageGradeComparator(),
                new AverageGradeComparator(),
                s -> (long) s.getAverageGrade(),
                true);
            default -> throw new IllegalStateException("Недопустимый выбор");
        };

        boolean parityAvailable = (choice == 3);
        chooseAndExecuteSort(students, scanner, config);
        System.out.println("Список отсортирован.");
    }

    private static void chooseAndExecuteSort(StudentList students, Scanner scanner,  FieldSortConfig config) {
        while (true) {
            System.out.println("\n=== ВЫБОР АЛГОРИТМА ===");
            System.out.println("1. BubbleSort");
            System.out.println("2. InsertionSort");
            if (config.parityAvailable()) {
                System.out.println("3. BubbleSort (только чётные)");
                System.out.println("4. InsertionSort (только чётные)");
            } else {
                System.out.println("Алгоритмы для чётных доступны только для числовых полей.");
            }
            System.out.println("0. Отмена (назад к выбору поля)");

            int maxAlgo = config.parityAvailable() ? 4 : 2;
            int algoChoice = readInt(scanner, "Ваш выбор: ", 0, maxAlgo);

            if (algoChoice == 0) return;
            if (algoChoice < 1 || algoChoice > maxAlgo) {
                System.out.println("Неверный выбор алгоритма.");
                continue;
            }

            executeSort(students, config, algoChoice);
            System.out.println("Сортировка выполнена.");
            return;
        }
    }
    private static void executeSort(StudentList students, FieldSortConfig config, int algoChoice) {
        switch (algoChoice) {
            case 1 -> new BubbleSort<>(config.sortComparator()).sort(students);
            case 2 -> new InsertionSort<>(config.sortComparator()).sort(students);
            case 3 -> ParitySortMenu.sortByParity(students, 1, config.parityComparator(), config.extractor()); // Bubble чет
            case 4 -> ParitySortMenu.sortByParity(students, 2, config.parityComparator(), config.extractor()); // Insertion чет
            default -> throw new IllegalStateException("Недопустимый алгоритм");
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
