package sorting;


import java.util.Comparator;
import java.util.List;

public class BubbleSort<T> implements SortStrategy<T> {
    private final Comparator<T> comparator;

    public BubbleSort(Comparator<T> comparator) {//Передаем способ сравнения без привязки к Student

        if (comparator == null) throw new IllegalArgumentException("comparator == null");
        this.comparator = comparator;
    }

    @Override
    public List<T> sort(List<T> collection) {
        //Меняю исходный List для снижения нагрузки на память
        T temp;
        for (int i = 0; i < collection.size() - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < collection.size() - 1 - i; j++) {
                if (comparator.compare(collection.get(j), collection.get(j + 1)) > 0) {
                    temp = collection.get(j);
                    collection.set(j, collection.get(j + 1));
                    collection.set(j + 1, temp);//После каждого прохода элемент будет в конце списка и проверять его бессмысленно
                    swapped = true;
                }
            }
            if (!swapped) break;
        }
        return collection;
    }

}
