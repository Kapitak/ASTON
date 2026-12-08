package sorting;


import java.util.Comparator;
import java.util.List;

public class InsertionSort<T> implements SortStrategy<T>{

    private final Comparator<T> comparator;

    public InsertionSort(Comparator<T> comparator) {
        this.comparator = comparator;
    }

    @Override
    public List<T> sort(List<T> coll) {

        if (coll == null || coll.size() <= 1) {
            return coll;
        }

        for (int i = 1; i < coll.size(); i++) {
            T current = coll.get(i);
            int j = i - 1;

            while (j >= 0 && comparator.compare(coll.get(j), current) > 0) {
                coll.set(j+1, coll.get(j));
                j--;
            }
            coll.set(j+1, current);
        }
        return coll;
    }
}
