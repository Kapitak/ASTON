package util;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import model.Student;

public class MultiThreadCounter {

    public static int countOccurrences(List<Student> students, Student target) {

        if (students == null || students.isEmpty()) {
            return 0;
        }
        // число ядер
        int size = students.size();
        int cores = Math.min(Runtime.getRuntime().availableProcessors(), size);

        //размер чанка
        int chunkSize = size/cores;

        //лист тасков
        List<Callable<Integer>> tasks = new ArrayList<>();

        //теперь собрать таски
        for (int i = 0; i < cores; i++) {
            //задавать диапазон для каждого ядра
            int start = chunkSize*i;
            int end = (i == cores - 1)? size: start + chunkSize;

            tasks.add(() -> {
                int counter = 0;
                for (int j = start; j < end; j++) {
                    if (students.get(j).equals(target)) {
                        counter++;
                    }
                }
                return counter;
            });

        }
        //экзекьютор
        ExecutorService executor = Executors.newFixedThreadPool(cores);
        try {
            //лист фьючеров
            List<Future<Integer>> results = executor.invokeAll(tasks);
            int totalCount = 0;
            for (Future<Integer> coreRes: results) {
                totalCount += coreRes.get();
            }
            return totalCount;
        } catch (InterruptedException | ExecutionException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Ошибка при многопоточном подсчете", e);
        } finally {
            executor.shutdown();
        }
    }

}
