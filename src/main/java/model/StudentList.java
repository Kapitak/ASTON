package model;

import java.util.*;

public class StudentList extends AbstractList<Student> {
    private int size;
    private Student[] data;
    // modCount наследуется из AbstractList и нужен для корректной работы Iterator/for-each
    public StudentList() {
        this(10);
    }
    public StudentList(int capacity) {
        if (capacity >= 0) {
            this.data = new Student[capacity];
        } else {
            throw new IllegalArgumentException("Недопустимая capacity: "+ capacity);
        }
        size = 0;
    }

    @Override
    public Student get(int index) {
        if (index >= size || index < 0) {
            throw new IndexOutOfBoundsException("Индекс " + index + " выходит за пределы массива длиной " + size);
        }
        return data[index];
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public Student set(int index, Student e) {
        if (e == null) throw new IllegalArgumentException("Нельзя установить null");
        if (index >= size || index < 0) {
            throw new IndexOutOfBoundsException("Индекс " + index + " выходит за пределы массива длиной " + size);
        }
        Student temp = data[index];
        data[index] = e;
        return temp;
    }

    @Override
    public boolean add(Student e) {
        if (e == null) throw new IllegalArgumentException("Нельзя добавить null");
        if (size == data.length) {
            data = Arrays.copyOf(data, data.length * 2);
        }
        data[size++] = e;
        modCount++;
        return true;
    }

    @Override
    public void add(int index, Student e) {
        if (e == null) throw new IllegalArgumentException("Нельзя добавить null");
        if (index > size || index < 0)
            throw new IndexOutOfBoundsException("Индекс " + index + " выходит за пределы массива длиной " + size);
        if (size == data.length) {
            data = Arrays.copyOf(data, data.length * 2);
        }
        // Сдвигаем элементы вправо, освобождая место по индексу
        System.arraycopy(data, index, data, index + 1,size - index);
        data[index] = e;
        size++;
        modCount++;
    }

    @Override
    public Student remove(int index) {
        if (index >= size || index < 0) {
            throw new IndexOutOfBoundsException("Индекс " + index + " выходит за пределы массива длиной " + size);
        }
        Student oldValue = (Student) data[index];
        final int newSize;
        if ((newSize = size - 1) > index)
            // Сдвигаем элементы влево после удаления
            System.arraycopy(data, index + 1, data, index, newSize - index);
        data[size = newSize] = null;
        modCount++;
        return oldValue;

    }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++) {
            data[i] = null;
        }
        size = 0;
        modCount++;
    }

}
