package tests;

import model.Student;
import util.MultiThreadCounter;

import java.util.ArrayList;
import java.util.List;

import static tests.ManualAsserts.assertEquals;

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

    private static void testCorrectnessVsSingleThread() {
        Student target = buildStudent("ИС-21", 4.5, "123456");
        List<Student> students = buildTestList(100, target);
        int expected = countSingleThread(students, target);
        int actual = MultiThreadCounter.countOccurrences(students, target);

        assertEquals(expected, actual,
            "Многопоточный подсчёт должен совпадать с однопоточным эталоном");
    }

    private static void testEmptyListReturnsZero() {
        Student target = buildStudent("ИС-21", 4.5, "123456");
        assertEquals(0, MultiThreadCounter.countOccurrences(List.of(), target),
            "Пустой список должен возвращать 0");
    }

    private static void testNullListReturnsZero() {
        Student target = buildStudent("ИС-21", 4.5, "123456");
        assertEquals(0, MultiThreadCounter.countOccurrences(null, target),
            "null список должен возвращать 0");
    }

    private static void testTargetNotFoundReturnsZero() {
        Student target = buildStudent("ИС-21", 4.5, "123456");
        Student other = buildStudent("ПИ-101", 3.5, "999999");
        assertEquals(0, MultiThreadCounter.countOccurrences(List.of(other, other), target),
            "Если target нет в списке, результат должен быть 0");
    }

    private static void testAllStudentsMatch(){
        Student target = buildStudent("ИС-21", 4.5, "123456");
        List<Student> students = List.of(target, target, target, target, target );
        assertEquals(5, MultiThreadCounter.countOccurrences(students, target),
            "Если все студенты совпадают, результат равен размеру списка");
    }

    private static void testListSmallerThanCores() {
        Student target = buildStudent("ИС-21", 4.5, "123456");
        assertEquals(1, MultiThreadCounter.countOccurrences(List.of(target), target),
            "Список из 1 элемента при cores=2 должен вернуть 1");

    }

    private static void testExecutorShutdown() {
        Student target = buildStudent("ИС-21", 4.5, "123456");
        List<Student> students = buildTestList(10, target);
        MultiThreadCounter.countOccurrences(students, target);
        int result = MultiThreadCounter.countOccurrences(students, target);

        assertEquals(2, result,
            "Повторный вызов должен работать (executor.shutdown() был вызван)");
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
        for (Student student: students) {
            if (student.equals(target)) {
                count++;
            }
        }
        return count;
    }

    private static List<Student> buildTestList(int n, Student target) {
        List<Student> list = new ArrayList<>();
        for (int i =0; i< n; i++) {
            if (i % 5 == 0) {
                list.add(target);
            } else {
                list.add(buildStudent("ИС-" + (100+i), Math.ceil(3.0 + (4*Math.random()-2)), String.valueOf(200000+ (int)(Math.random()*100))));
            }
        }
        return list;
    }





}
