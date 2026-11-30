package tests;

import model.Student;
import model.StudentList;

import java.util.List;
import java.util.stream.Collectors;

import static tests.ManualAsserts.*;

/**
 * Ручные тесты для кастомной коллекции {@link StudentList}.
 * <p>Проверяет базовые методы коллекции, реализацию {@link Iterable}
 * (цикл for-each) и поддержку {@link java.util.stream.Stream}.</p>
 */
public class StudentListManualTest {

    public static void main(String[] args) {
        testAddAndSize();
        testRemove();
        testIterable();
        testStream();
        testEmptyCollection();

        System.out.println("Все ручные тесты StudentList пройдены.");
    }

    /**
     * Проверяет добавление элементов и изменение размера коллекции.
     */
    private static void testAddAndSize() {
        StudentList list = new StudentList();
        assertEquals(0, list.size(), "Новая коллекция должна быть пустой");

        Student s1 = buildStudent("ИС-21", 4.5, "123456");
        Student s2 = buildStudent("ПИ-101", 3.5, "654321");

        list.add(s1);
        list.add(s2);

        assertEquals(2, list.size(), "После добавления двух элементов размер должен быть 2");
        assertTrue(list.contains(s1), "Коллекция должна содержать s1");
        assertTrue(list.contains(s2), "Коллекция должна содержать s2");
    }

    /**
     * Проверяет удаление элементов.
     */
    private static void testRemove() {
        StudentList list = new StudentList();
        Student s1 = buildStudent("ИС-21", 4.5, "123456");
        Student s2 = buildStudent("ПИ-101", 3.5, "654321");

        list.add(s1);
        list.add(s2);

        boolean removed = list.remove(s1);
        assertTrue(removed, "remove() должен вернуть true при успешном удалении");
        assertEquals(1, list.size(), "Размер должен уменьшиться на 1");
        assertFalse(list.contains(s1), "Коллекция больше не должна содержать s1");

        boolean removedAgain = list.remove(s1);
        assertFalse(removedAgain, "Повторное удаление должно вернуть false");
    }

    /**
     * Проверяет работу цикла for-each (интерфейс Iterable).
     */
    private static void testIterable() {
        StudentList list = new StudentList();
        Student s1 = buildStudent("ИС-21", 4.5, "111111");
        Student s2 = buildStudent("ПИ-101", 3.5, "222222");
        Student s3 = buildStudent("КБ-12", 5.0, "333333");

        list.add(s1);
        list.add(s2);
        list.add(s3);

        int count = 0;
        for (Student s : list) {
            assertNotNull(s, "Итератор не должен возвращать null");
            count++;
        }
        assertEquals(3, count, "Цикл for-each должен пройти по всем 3 элементам");
    }

    /**
     * Проверяет поддержку Stream API.
     */
    private static void testStream() {
        StudentList list = new StudentList();
        list.add(buildStudent("ИС-21", 4.5, "111111"));
        list.add(buildStudent("ПИ-101", 3.5, "222222"));
        list.add(buildStudent("ИС-21", 5.0, "333333"));

        List<Student> filtered = list.stream()
            .filter(s -> "ИС-21".equals(s.getGroupNumber()))
            .collect(Collectors.toList());

        assertEquals(2, filtered.size(), "Стрим должен отфильтровать 2 студентов из группы ИС-21");
    }

    /**
     * Проверяет методы isEmpty и clear (если есть) или поведение пустой коллекции.
     */
    private static void testEmptyCollection() {
        StudentList list = new StudentList();
        assertTrue(list.isEmpty(), "Новая коллекция должна быть пустой (isEmpty)");

        list.add(buildStudent("ИС-21", 4.5, "111111"));
        list.clear();
        assertEquals(0, list.size(), "После clear() размер должен быть 0");
    }

    private static Student buildStudent(String group, double grade, String recordBook) {
        return Student.builder()
            .groupNumber(group)
            .averageGrade(grade)
            .recordBookNumber(recordBook)
            .build();
    }
}
