package tests;

import app.ParitySortMenu;
import model.Student;
import model.StudentList;

import static tests.ManualAsserts.*;

public class SortingManualTest {

    public static void main(String[] args) {
        testParitySorting();
        testParitySortingEmptyList();
        testParitySortingAllEven();
        System.out.println("Все ручные тесты сортировок пройдены.");
    }

    private static void testParitySorting() {
        StudentList list = new StudentList();

        Student s1 = buildStudent("ИС-21", 4.0, "123459");
        Student s2 = buildStudent("ПИ-22", 4.5, "123454");
        Student s3 = buildStudent("ИВТ-23", 5.0, "123457");
        Student s4 = buildStudent("ПМ-24", 3.5, "123452");

        list.add(s1);
        list.add(s2);
        list.add(s3);
        list.add(s4);

        System.out.println("--- ДО СОРТИРОВКИ ---");
        for (int i = 0; i < list.size(); i++) {
            System.out.println(i + ": " + list.get(i).getRecordBookNumber());
        }

        ParitySortMenu.sortByParity(list);

        System.out.println("--- ПОСЛЕ СОРТИРОВКИ ---");
        for (int i = 0; i < list.size(); i++) {
            System.out.println(i + ": " + list.get(i).getRecordBookNumber());
        }

        assertEquals(s1, list.get(0), "Нечетный элемент 1 должен остаться на индексе 0");
        assertEquals(s3, list.get(2), "Нечетный элемент 3 должен остаться на индексе 2");
        assertEquals(s4, list.get(1), "Четные элементы должны быть отсортированы");
        assertEquals(s2, list.get(3), "Четные элементы должны быть отсортированы");
    }

    private static void testParitySortingEmptyList() {
        StudentList list = new StudentList();

        ParitySortMenu.sortByParity(list);

        assertEquals(0, list.size(), "Сортировка пустого списка не должна ломать программу");
    }

    private static void testParitySortingAllEven() {
        StudentList list = new StudentList();
        Student s1 = buildStudent("ИС-21", 4.0, "123454");
        Student s2 = buildStudent("ПИ-22", 4.5, "123452");

        list.add(s1);
        list.add(s2);

        ParitySortMenu.sortByParity(list);

        assertEquals(s2, list.get(0), "Должны быть отсортированы по возрастанию");
        assertEquals(s1, list.get(1), "Должны быть отсортированы по возрастанию");
    }

    private static Student buildStudent(String group, double grade, String recordBook) {
        return Student.builder()
            .groupNumber(group)
            .averageGrade(grade)
            .recordBookNumber(recordBook)
            .build();
    }
}
