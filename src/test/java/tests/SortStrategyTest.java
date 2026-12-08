package tests;

import model.Student;
import model.StudentList;
import sorting.BubbleSort;
import sorting.InsertionSort;
import sorting.SortStrategy;

import java.util.Comparator;

import static tests.ManualAsserts.*;

/**
 * Ручные тесты для стратегий сортировки {@link BubbleSort} и {@link InsertionSort}.
 */
public class SortStrategyTest {

    public static void main(String[] args) {
        testBubbleSortBasic();
        testInsertionSortBasic();
        System.out.println("Все ручные тесты стратегий сортировки пройдены");
    }

    /** Проверяет базовую работу пузырьковой сортировки по среднему баллу */
    private static void testBubbleSortBasic() {
        StudentList list = buildMixedList();
        SortStrategy<Student> strategy = new BubbleSort<>(Comparator.comparingDouble(Student::getAverageGrade));

        strategy.sort(list);

        assertEquals(3.0, list.get(0).getAverageGrade(), "Первый элемент должен иметь минимальный балл");
        assertEquals(5.0, list.get(2).getAverageGrade(), "Последний элемент должен иметь максимальный балл");
    }

    /** Проверяет базовую работу сортировки вставками по номеру зачетки */
    private static void testInsertionSortBasic() {
        StudentList list = buildMixedList();
        SortStrategy<Student> strategy = new InsertionSort<>(Comparator.comparingLong(Student::getRecordBookNumber));

        strategy.sort(list);

        assertEquals(100111L, list.get(0).getRecordBookNumber(), "Первый элемент должен иметь минимальынй номер зачетки");
        assertEquals(300334L, list.get(2).getRecordBookNumber(), "Последний элемент должен иметь максимальный номер зачетки");
    }

    /*вспомогательные методы*/
    private static StudentList buildMixedList() {
        StudentList list = new StudentList();
        list.add(buildStudent("КБ-12", 5.0, "300334"));
        list.add(buildStudent("ИС-21", 4.5, "200122"));
        list.add(buildStudent("ПИ-101", 3.0, "100111"));
        return list;
    }

    private static Student buildStudent(String group, double grade, String recordBook) {
        return Student.builder()
            .groupNumber(group)
            .averageGrade(grade)
            .recordBookNumber(recordBook)
            .build();
    }
}
