package tests;

import javax.imageio.IIOException;
import java.io.IOException;

public class AllTestsRunner {
    public static void main(String[] args) throws IOException {
        try {

            System.out.println("\n--- Запуск тестов Student ---");
            StudentManualTest.main(args);

            System.out.println("\n--- Запуск тестов StudentList ---");
            StudentListManualTest.main(args);

            System.out.println("\n--- Запуск тестов StudentFiller ---");
            StudentFillerTest.main(args);

            System.out.println("\n--- Запуск тестов StudentFileWriter ---");
            StudentFileWriterTest.main(args);

            System.out.println("\n--- Запуск тестов MultiThreadCounter ---");
            MultiThreadCounterManualTest.main(args);

            System.out.println("\n--- Запуск тестов SortingManualTest ---");
            SortingManualTest.main(args);

            System.out.println("\n--- Запуск тестов SortStrategyTest ---");
            SortStrategyTest.main(args);


            System.out.println("\n========================================");
            System.out.println("ВСЕ ТЕСТЫ ПРОЙДЕНЫ УСПЕШНО!");
        } catch (AssertionError e) {
            System.err.println("ТЕСТЫ УПАЛИ: " + e.getMessage());
        } catch (IIOException e) {
            System.out.println("ОШИБКА РАБОТЫ С ФАЙЛОМ " + e.getMessage());
        }
    }
}
