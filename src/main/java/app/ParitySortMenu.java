package app;

import model.Student;
import model.StudentList;
import sorting.BubbleSort;
import sorting.InsertionSort;
import sorting.SortStrategy;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;
import java.util.function.Function;
import java.util.function.ToLongFunction;

public class ParitySortMenu {

    // 2. Перегруженный метод для тестов (без Scanner). По умолчанию использует пузырек (algo = 1)
    public static void sortByParity(StudentList list) {
        Comparator<Student> defaultCmp = new sorting.comparator.RecordBookComparator();
        sortByParity(list, 1, defaultCmp, s -> s.getRecordBookNumber());
    }

    // 3. Внутренний метод с самой логикой
    public static void sortByParity(StudentList list, int algo, Comparator<Student> comparator, Function<Student, Long> fieldExtractor) {
        if (list == null || list.size() <= 1 || comparator == null || fieldExtractor == null){ return;}
        int n = list.size();
        int[] evenIndices = new int[n];
        Student[] evenStudents = new Student[n];
        int evenCount = 0;

        for (int i = 0; i < n; i++) {
            Student s = list.get(i);
            Long value = fieldExtractor.apply(s);
            if (value != null && value % 2 == 0) {
                evenIndices[evenCount] = i;
                evenStudents[evenCount] = s;
                evenCount++;
            }
        }
        if (evenCount <= 1) {
            return;
        }
        Student[] toSort = Arrays.copyOf(evenStudents, evenCount);

        /*интеграция стратегии*/
        //Comparator<Student> naturalCmp = Comparator.comparingLong(Student::getRecordBookNumber);

        List<Student> studentsView = Arrays.asList(toSort);

        SortStrategy<Student> strategy;
        if (algo == 1) {
            strategy = new BubbleSort<>(comparator);
        } else {
            strategy = new InsertionSort<>(comparator);
        }

        strategy.sort(studentsView);

        for (int i = 0; i < evenCount; i++) {
            list.set(evenIndices[i], toSort[i]);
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
