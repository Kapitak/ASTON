package sorting;

import model.Student;
import sorting.comparator.AverageGradeComparator;
import sorting.comparator.GroupComparator;
import sorting.comparator.RecordBookComparator;

public class SortingTest {
    public void sortTest(){
        BubbleSort<Student> groupSort = new BubbleSort<>(new GroupComparator());
        BubbleSort<Student> gradeSort = new BubbleSort<>(new AverageGradeComparator());
        BubbleSort<Student> recordBookSort = new BubbleSort<>(new RecordBookComparator());
    }
}
