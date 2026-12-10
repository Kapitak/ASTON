package app;

import model.StudentFiller;
import model.StudentList;
import util.StudentFileWriter;

import java.nio.file.Path;
import java.util.Scanner;

/**
 * Точка входа приложения. Реализует интерактивный цикл работы со
 * студентами:  заполнение коллекции, вывод, выбор сортировки, очистку.
 * <p>Выход из цикла возможен только по явному выбору пользователя
 * (пункт {@code 0}). Все вводимые данные проходят валидацию через
 * {@link model.Student.Builder}.</p>
 */
public class Main {

    private static final Scanner SCANNER = new Scanner(System.in);
    private static final int MIN_SIZE = 1;
    private static final int MAX_SIZE = 100;

    private static StudentList  students = new StudentList();

    /**
     * Запускает главный цикл программы.
     * <p>На каждой итерации печатает меню, читает пункт и вызывает
     * соответствующий обработчик. Завершается только по выбору
     * пользователя (пункт {@code 0}).</p>
     * @param args аргументы командной строки (не используются)
     */
    public static void main(String[] args) {
        boolean running = true;

        while (running) {
            printMenu();
            int choice = readInt("Ваш выбор: ");

            switch (choice) {
                case 1 -> handleFilling();
                case 2 -> handleSorting();
                case 3 -> printStudents();
                case 4 -> handleMultiThreadCount();
                case 5 -> clearStudents();
                case 6 -> handleWriteToFile();
                case 0 -> {
                    running = false;
                    System.out.println("Выход из программы.");
                }
                default -> System.out.println("Неверный пункт меню. Повторите ввод.");
            }
        }
    }

    /** Источник данных для заполнения коллекции. */
    private enum Source { MANUAL, RANDOM, FILE }

    /**
     * Печатает главное меню приложения.
     * <p>Содержит пункты 'заполнить вручную', 'показать всех',
     * 'очистить коллекцию' и 'выход'.</p>
     */
    // ================== главное меню =========================
    private static void printMenu() {
        System.out.println("\n=== ГЛАВНОЕ МЕНЮ ===");
        System.out.println("Текущий размер коллекции: " + students.size());
        System.out.println("1. Заполнить коллекцию");
        System.out.println("2. Сортировка");
        System.out.println("3. Показать коллекцию");
        System.out.println("4. Многопоточный подсчет N");
        System.out.println("5. Очистить коллекцию");
        System.out.println("6. Запись в файл (добавление)");
        System.out.println("0. Выход");
    }

    /**
     * Заполняет коллекцию выбранным способом.
     * <p>Сначала спрашивает длину, затем в зависимости от {@code source}
     * вызывает соответствующий метод {@link StudentFiller}. В случае
     * ошибки (например, файл не найден или в нём меньше валидных строк,
     * чем запрошено) печатает сообщение и оставляет коллекцию нетронутой.</p>
     */

    //==================== заполнение ==============================
    private static void handleFilling() {
        while(true) {
            System.out.println("\n ==== Заполнение коллекции ===");
            System.out.println("1 - Вручную");
            System.out.println("2 - Из файла");
            System.out.println("3 - Генератор (случайные)");
            System.out.println("0 - Назад");

            int choice = readInt("Ваш выбор:");

            switch (choice) {
                case 1 -> fill(Source.MANUAL);
                case 2 -> fill(Source.FILE);
                case 3 -> fill(Source.RANDOM);
                case 0 -> {
                    return;
                }
                default -> System.out.println("Неверный пункт меню.");
            }
        }
    }
    private static void fill(Source source) {
        StudentList created;
        try {
            created = switch (source) {
                case MANUAL -> {
                    int size = readSize();
                    yield size == -1 ? null : StudentFiller.manual(size, SCANNER);
                }
                case RANDOM -> {
                    int size = readSize();
                    yield size == -1 ? null : StudentFiller.random(size);
                }
                case FILE -> {
                    int requested = readInt("Длина: ");

                    if (requested == -1) {
                        System.out.println("Заполнение отменено.");
                        yield null;
                    }
                    if (requested < 0 || requested > MAX_SIZE) {
                        System.out.println("Недопустимая длина.");
                        yield null;
                    }

                    String path = readLine("Путь к файлу: ").trim();
                    if (path.isEmpty()) {
                        System.out.println("Путь не задан, заполнение отменено.");
                        yield null;
                    }
                    yield requested == 0
                        ? StudentFiller.fromFile(Path.of(path))
                        : StudentFiller.fromFile(Path.of(path), requested);
                }
            };
        } catch (RuntimeException e) {
            System.out.println("Ошибка заполнения: " + e.getMessage());
            return;
        }
        if (created == null) {
            return;
        }
        students = created;
        System.out.println("Коллекция заполнена: " + students.size() + " студентов.");
    }
    /**
     * Запрашивает у пользователя длину коллекции в допустимом диапазоне.
     * <p>Повторяет запрос, пока не введено число в диапазоне
     * {@code [MIN_SIZE; MAX_SIZE]}. Ввод {@code 0} трактуется
     * как отмена.</p>
     * @return длина коллекции или {@code -1}, если пользователь отменил ввод
     */
    private static int readSize() {
        while (true) {
            System.out.println();
            System.out.println("Длина коллекции (" + MIN_SIZE + ".." + MAX_SIZE + "), 0 - отмена:");
            int size = readInt("Длина: ");

            if (size == 0) {
                System.out.println("Заполнение отменено.");
                return -1;
            }
            if (size < MIN_SIZE || size > MAX_SIZE) {
                System.out.println("Недопустимая длина. Введите от "
                    + MIN_SIZE + " до " + MAX_SIZE + ".");
                continue;
            }
            return size;
        }
    }

    // =====================  сортировки ==================
    public static void handleSorting() {
        if (students.isEmpty()) {
            System.out.println("Коллекция пуста. Сначала заполните её.");
            return;
        }

        SortMenu.chooseAndSort(students, SCANNER);
    }

    /**
     * Печатает всех студентов текущей коллекции с порядковыми номерами.
     * <p>Если коллекция пуста, выводит соответствующее сообщение.</p>
     */
    // =================== показать коллекцию ================
    private static void printStudents() {
        System.out.println();
        if (students.isEmpty()) {
            System.out.println("Коллекция пуста.");
            return;
        }
        System.out.println("Студенты (" + students.size() + "):");
        for (int i = 0; i < students.size(); i++) {
            System.out.printf("%4d. %s%n", i + 1, students.get(i));
        }
    }

    /**
     * Очищает текущую коллекцию студентов, заменяя её новым пустым
     * списком.
     * <p>После вызова {@code students.isEmpty() == true}.</p>
     */
    // ================== очистить коллекцию ================
    private static void clearStudents() {
        students = new StudentList();
        System.out.println("Коллекция очищена.");
    }

    // ================== многопоточность ====================
    private static void handleMultiThreadCount() {
        if (students.isEmpty()) {
            System.out.println("Коллекция пуста. Сначала заполните её.");
            return;
        }
        System.out.println("Реализация многопоточного подсчета");
        FileAndCountMenu.writeAndCount(students, SCANNER);
    }

    // =================== запись в файл =====================
    private static void handleWriteToFile() {
        if (students.isEmpty()) {
            System.out.println("Коллекция пустая");
            return;
        }
        String path = readLine("Путь к файлу для записи: ").trim();
        if (path.isEmpty()) {
            System.out.println("Путь не задан, запись отменена.");
            return;
        }
        System.out.println("\nРежим записи:");
        System.out.println("1 - Добавить в конец файла (append)");
        System.out.println("2 - Перезаписать файл (overwrite)");
        System.out.println("0 - Отмена");

        int mode = readInt("Ваш выбор: ");
        if (mode == 0) {
            System.out.println("Запись отменена.");
            return;
        }
        if (mode != 1 && mode != 2) {
            System.out.println("Неверный пункт, запись отменена.");
            return;
        }
        try {
            if (mode == 1) {
                StudentFileWriter.appendToFile(Path.of(path), students);
                System.out.println("Коллекция добавлена в файл: " + path);
            } else {
                StudentFileWriter.overwriteFile(Path.of(path), students);
                System.out.println("Файл перезаписан: " + path);
            }
        } catch (RuntimeException e) {
            System.out.println("Ошибка записи: " + e.getMessage());
        }
    }


    /**
     * Читает целое число из консоли с повторным запросом при ошибке.
     * @param prompt приглашение к вводу, выводимое перед чтением
     * @return введённое целое число
     */
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line;
            try {
                line = SCANNER.nextLine();
            } catch (java.util.NoSuchElementException e) {
                return 0;
            }
            try {
                return Integer.parseInt(line.trim());
            } catch (NumberFormatException e) {
                System.out.println("Введите целое число.");
            }
        }
    }
    /**
     * Читает целое число из консоли с повторным запросом при ошибке.
     * <p>Использует {@link Scanner#nextLine()} и {@link Integer#parseInt}
     * для корректной обработки ввода. При {@code null} (закрытый поток)
     * возвращает {@code 0}.</p>
     * @param prompt приглашение к вводу, выводимое перед чтением
     * @return введённая строка
     */
    private static String readLine(String prompt) {
        System.out.print(prompt);
        return SCANNER.nextLine();
    }
}
