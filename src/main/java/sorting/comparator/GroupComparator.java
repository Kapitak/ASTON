package sorting.comparator;

import model.Student;
import java.util.Comparator;


public class GroupComparator implements Comparator<Student>{
    @Override
    public int compare(Student s1, Student s2) {
        return s1.getGroupNumber().compareTo(s2.getGroupNumber());
    }
}
