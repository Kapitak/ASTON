package sorting.comparator;

import model.Student;

public interface Comparator<T> {
    int compare(Student s1, Student s2);//У нас есть несколько критериев
    // по которым нужно проводить сортировку,
    // создаем интерфейс и в каждом классе прописываем реализацию
}
