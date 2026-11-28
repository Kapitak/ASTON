package app;

import exception.StudentValidationException;
import model.Student;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Точка входа приложения. Реализует интерактивный цикл работы со
 * студентами: ручное заполнение коллекции, вывод и очистку.
 * <p>Выход из цикла возможен только по явному выбору пользователя
 * (пункт {@code 0}). Все вводимые данные проходят валидацию через
 * {@link model.Student.Builder}.</p>
 */
public class Main {

    private static final Scanner SCANNER = new Scanner(System.in);
    private static final int MIN_SIZE = 1;
    private static final int MAX_SIZE = 100;

    private static List<Student> students = new ArrayList<>();

    /**
     * Запускает главный цикл программы.
     * <p>На каждой итерации печатает меню, читает пункт и вызывает
     * соответствующий обработчик. Завершается только по выбору
     * пользователя (пункт {@code 0}).</p>
     *
     * @param args аргументы командной строки (не используются)
     */
    public static void main(String[] args) {
        boolean running = true;

        while (running) {
            printMenu();
            int choice = readInt("Ваш выбор: ");

            switch (choice) {
                case 1:
                    fillManually();
                    break;
                case 2:
                    printStudents();
                    break;
                case 3:
                    clearStudents();
                    break;
                case 0:
                    running = false;
                    System.out.println("Выход из программы.");
                    break;
                default:
                    System.out.println("Неверный пункт меню. Повторите ввод.");
            }
        }
    }

    /**
     * Печатает главное меню приложения.
     * <p>Содержит пункты 'заполнить вручную', 'показать всех',
     * 'очистить коллекцию' и 'выход'.</p>
     */
    private static void printMenu() {
        System.out.println();
        System.out.println("Student + Builder");
        System.out.println("1. Заполнить коллекцию вручную");
        System.out.println("2. Показать всех студентов");
        System.out.println("3. Очистить коллекцию");
        System.out.println("0. Выход\n");
    }

    /**
     * Реализует режим ручного заполнения коллекции студентами.
     * <p>Если коллекция уже непуста, сначала спрашивает подтверждение
     * замены. Затем запрашивает длину, читает ровно столько валидных
     * студентов (невалидные попытки не засчитываются) и в конце
     * атомарно заменяет текущую коллекцию на новую.</p>
     *
     * @throws StudentValidationException не пробрасывается наружу -
     *                                    перехватывается в {@link #readStudentSafely()}
     */
    private static void fillManually() {
        System.out.println();
        System.out.println("Ручное заполнение коллекции студентов.");

        if (!students.isEmpty() && !confirmOverwrite()) {
            System.out.println("Заполнение отменено, текущая коллекция сохранена.");
            return;
        }

        System.out.println("Правила:");
        System.out.println("  groupNumber - 2-4 заглавные буквы, дефис, 1-4 цифры (например, ИС-21)");
        System.out.println("  averageGrade - число от 0.0 до 5.0");
        System.out.println("  recordBookNumber - 6-10 цифр");

        int size = readSize();
        if (size == -1) {
            return;
        }

        List<Student> newStudents = new ArrayList<>();
        int created = 0;
        int attempt = 1;

        while (created < size) {
            System.out.println();
            System.out.println("Студент #" + (created + 1) + " из " + size
                + " (попытка " + attempt + "):");

            Student student = readStudentSafely();
            attempt++;

            if (student != null) {
                newStudents.add(student);
                created++;
                System.out.println("Добавлен: " + student);
            } else {
                System.out.println("Студент не создан, повторите ввод.");
            }
        }

        // Перезаписываем только после того, как новый набор полностью собран
        students = newStudents;

        System.out.println();
        System.out.println("Коллекция заполнена: " + students.size() + " студентов.");
    }

    /**
     * Спрашивает у пользователя подтверждение замены существующей
     * коллекции.
     * <p>Понимает ответы {@code y}, {@code yes}, {@code д}, {@code да}
     * без учёта регистра и пробелов по краям.</p>
     *
     * @return {@code true}, если пользователь подтвердил перезапись,
     *         {@code false} в противном случае
     */
    private static boolean confirmOverwrite() {
        System.out.println("В коллекции уже " + students.size() + " студентов.");
        System.out.println("Новое заполнение заменит текущую коллекцию.");
        String answer = readLine("Продолжить? (y/n): ").trim().toLowerCase();
        return answer.equals("y") || answer.equals("yes") || answer.equals("д") || answer.equals("да");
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

    /**
     * Читает данные одного студента и пытается создать объект через
     * {@link model.Student.Builder}.
     * <p>Ловит {@link NumberFormatException} (если средний балл не число)
     * и {@link StudentValidationException} (если поле не прошло
     * валидацию). При ошибке печатает сообщение и возвращает
     * {@code null}.</p>
     * @return созданный {@link Student} или {@code null}, если данные
     *         некорректны
     */
    private static Student readStudentSafely() {
        String groupNumber = readLine("  groupNumber: ");
        String averageGradeRaw = readLine("  averageGrade: ");
        String recordBookNumber = readLine("  recordBookNumber: ");

        try {
            double averageGrade = Double.parseDouble(averageGradeRaw.trim());

            return Student.builder()
                .groupNumber(groupNumber)
                .averageGrade(averageGrade)
                .recordBookNumber(recordBookNumber)
                .build();
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: averageGrade должен быть числом.");
        } catch (StudentValidationException e) {
            System.out.println("Ошибка валидации: " + e.getMessage());
        }
        return null;
    }

    /**
     * Печатает всех студентов текущей коллекции с порядковыми номерами.
     * <p>Если коллекция пуста, выводит соответствующее сообщение.</p>
     */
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
    private static void clearStudents() {
        students = new ArrayList<>();
        System.out.println("Коллекция очищена.");
    }

    /**
     * Читает целое число из консоли с повторным запросом при ошибке.
     * <p>Использует {@link Scanner#nextLine()} и {@link Integer#parseInt}
     * для корректной обработки ввода. При {@code null} (закрытый поток)
     * возвращает {@code 0}.</p>
     * @param prompt приглашение к вводу, выводимое перед чтением
     * @return введённое целое число
     */
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = SCANNER.nextLine();
            if (line == null) {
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
     * @return введённое целое число
     */
    private static String readLine(String prompt) {
        System.out.print(prompt);
        return SCANNER.nextLine();
    }
}
