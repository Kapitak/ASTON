package tests;

import model.Student;
import util.MultiThreadCounter;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import static tests.ManualAsserts.assertEquals;

/**
 * Ручные тесты для {@link MultiThreadCounter}.
 * Проверяет корректность многопоточного подсчета, граничные условия
 * и работу с пулом потоков.
 */
public class MultiThreadCounterManualTest {

    public static void main(String[] args) {
        testCorrectnessVsSingleThread();
        testEmptyListReturnsZero();
        testNullListReturnsZero();
        testTargetNotFoundReturnsZero();
        testAllStudentsMatch();
        testListSmallerThanCores();
        testExecutorShutdown();

        System.out.println("Все ручные тесты MultiThreadCounter пройдены");
    }

    /** Сравнивает результат многопоточного подсчета с однопоточным */
    private static void testCorrectnessVsSingleThread() {
        Student target = buildStudent("ИС-21", 4.5, "123456");
        List<Student> students = buildTestList(100, target);
        int expected = countSingleThread(students, target);
        int actual = MultiThreadCounter.countOccurrences(students, target);

        assertEquals(expected, actual,
            "Многопоточный подсчёт должен совпадать с однопоточным");
    }

    /** Проверяет возврат 0 для пустого списка */
    private static void testEmptyListReturnsZero() {
        Student target = buildStudent("ИС-21", 4.5, "123456");
        assertEquals(0, MultiThreadCounter.countOccurrences(List.of(), target),
            "Пустой список должен возвращать 0");
    }

    /** Проверяет безопасную обработку null вместо списка */
    private static void testNullListReturnsZero() {
        Student target = buildStudent("ИС-21", 4.5, "123456");
        assertEquals(0, MultiThreadCounter.countOccurrences(null, target),
            "null список должен возвращать 0");
    }

    /** Проверяет возврат 0, если искомого студента нет в списке */
    private static void testTargetNotFoundReturnsZero() {
        Student target = buildStudent("ИС-21", 4.5, "123456");
        Student other = buildStudent("ПИ-101", 3.5, "999999");
        assertEquals(0, MultiThreadCounter.countOccurrences(List.of(other, other), target),
            "Если target нет в списке, результат должен быть 0");
    }

    /** Проверяет подсчет, когда все элементы списка совпадают с target */
    private static void testAllStudentsMatch() {
        Student target = buildStudent("ИС-21", 4.5, "123456");
        List<Student> students = List.of(target, target, target, target, target);
        assertEquals(5, MultiThreadCounter.countOccurrences(students, target),
            "Если все студенты совпадают, результат равен размеру списка");
    }

    /** Проверяет работу, когда размер списка меньше количества ядер (cores) */
    private static void testListSmallerThanCores() {
        Student target = buildStudent("ИС-21", 4.5, "123456");
        assertEquals(1, MultiThreadCounter.countOccurrences(List.of(target), target),
            "Список из 1 элемента при cores=2 должен вернуть 1");
    }

    /** Проверяет, что повторный вызов работает после внутреннего shutdown() executor'а */
    private static void testExecutorShutdown() {
        Student target = buildStudent("ИС-21", 4.5, "123456");
        List<Student> students = buildTestList(10, target);

        MultiThreadCounter.countOccurrences(students, target);
        int result = MultiThreadCounter.countOccurrences(students, target);

        assertEquals(2, result,
            "Повторный вызов должен работать корректно");
    }

    private static Student buildStudent(String group, double grade, String recordBook) {
        return Student.builder()
            .groupNumber(group)
            .averageGrade(grade)
            .recordBookNumber(recordBook)
            .build();
    }

    private static int countSingleThread(List<Student> students, Student target) {
        int count = 0;
        for (Student student : students) {
            if (student.equals(target)) {
                count++;
            }
        }
        return count;
    }

    /** Генерирует список размером n: каждый 5-й элемент — target, остальные случайные */
    private static List<Student> buildTestList(int n, Student target) {
        List<Student> list = new ArrayList<>();
        ThreadLocalRandom random = ThreadLocalRandom.current();

        for (int i = 0; i < n; i++) {
            if (i % 5 == 0) {
                list.add(target);
            } else {
                list.add(buildStudent(
                    "ИС-" + (100 + i),
                    random.nextDouble(2.0, 5.0),
                    String.valueOf(random.nextInt(200000, 200100))
                ));
            }
        }
        return list;
    }
}
