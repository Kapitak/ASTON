package sorting.comparator;

import model.Student;
import java.util.Comparator;


public class RecordBookComparator implements Comparator<Student>{
    @Override
    public int compare(Student s1, Student s2) {
        return Long.compare(s1.getRecordBookNumber(),s2.getRecordBookNumber());
    }
}
