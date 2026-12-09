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

public class ParitySortMenu {

/*    public static void bubbleSort(Student[] array, Comparator<Student> cmp) {
        int n = array.length;
        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < n - 1 - i; j++) {
                if (cmp.compare(array[j], array[j + 1]) > 0) {
                    Student tmp = array[j];
                    array[j] = array[j + 1];
                    array[j + 1] = tmp;
                    swapped = true;
                }
            }
            if (!swapped) break;
        }
    }

    public static void insertionSort(Student[] array, Comparator<Student> cmp) {
        int n = array.length;
        for (int i = 1; i < n; i++) {
            Student key = array[i];
            int j = i - 1;
            while (j >= 0 && cmp.compare(array[j], key) > 0) {
                array[j + 1] = array[j];
                j--;
            }
            array[j + 1] = key;
        }
    }*/

    // 1. Метод для работы в программе (с выбором алгоритма)
/*    public static void sortByParity(StudentList list, Scanner scanner) {
        if (list == null || list.size() <= 1) return;

        System.out.println("Выберите алгоритм сортировки четных элементов:");
        System.out.println("1 - Пузырьковая");
        System.out.println("2 - Вставками");
        int algo = readInt(scanner, "Ваш выбор: ", 1, 2);

        // Вызываем основной метод и передаем выбранный алгоритм
        sortByParity(list, algo);

        System.out.println("Список отсортирован: четные по возрастанию, нечетные остались на местах.");
    }*/

    // 2. Перегруженный метод для тестов (без Scanner). По умолчанию использует пузырек (algo = 1)
    public static void sortByParity(StudentList list) {
        Comparator<Student> defaultCmp = Comparator.comparingLong(Student::getRecordBookNumber);
        sortByParity(list, 1, defaultCmp);
    }

    // 3. Внутренний метод с самой логикой
    public static void sortByParity(StudentList list, int algo, Comparator<Student> comparator) {
        if (list == null || list.size() <= 1) return;

        int[] evenIndices = new int[list.size()];
        Student[] evenStudents = new Student[list.size()];
        int evenCount = 0;

        for (int i = 0; i < list.size(); i++) {
            Student s = list.get(i);
            if (s.getRecordBookNumber() % 2 == 0) {
                evenIndices[evenCount] = i;
                evenStudents[evenCount] = s;
                evenCount++;
            }
        }

        Student[] toSort = new Student[evenCount];
        System.arraycopy(evenStudents, 0, toSort, 0, evenCount);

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
