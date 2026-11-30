package sorting;

import java.util.List;

public interface SortStrategy<T> {
    List<T> sort(List<T> collection);//принимаем одну коллекцию и возвращаем другую

}
