package validation;

import exception.StudentValidationException;

import java.util.regex.Pattern;

/**
 * Набор статических методов для валидации полей {@code Student}.
 * <p>Класс не имеет состояния и не может быть унаследован; используется
 * как 'чистый' валидатор из {@code Student.Builder}, а также из любого
 * другого места, где нужно проверить значение до создания объекта.</p>
 */
public final class StudentValidator {

    private static final Pattern GROUP_NUMBER_PATTERN =
        Pattern.compile("^[A-ZА-ЯЁ]{2,4}-\\d{1,4}$");

    private static final Pattern RECORD_BOOK_PATTERN =
        Pattern.compile("^\\d{6,10}$");

    private static final double MIN_AVERAGE_GRADE = 0.0;
    private static final double MAX_AVERAGE_GRADE = 5.0;

    private StudentValidator() {
    }

    /**
     * Проверяет и нормализует номер группы.
     *
     * <p>Обрезает пробелы по краям и проверяет соответствие шаблону
     * '2–4 заглавные буквы, дефис, 1–4 цифры' (например, {@code ИС-21}).</p>
     *
     * @param value исходная строка с номером группы
     * @return нормализованный (обрезанный) номер группы
     * @throws StudentValidationException если {@code value} равен {@code null},
     *                                    пуст после {@code trim()} или не
     *                                    соответствует шаблону
     */
    public static String validateGroupNumber(String value) {
        if (value == null) {
            throw new StudentValidationException("Номер группы не может быть null");
        }

        String trimmed = value.trim();

        if (trimmed.isEmpty()) {
            throw new StudentValidationException("Номер группы не может быть пустым");
        }

        if (!GROUP_NUMBER_PATTERN.matcher(trimmed).matches()) {
            throw new StudentValidationException(
                "Номер группы должен иметь вид 'ИС-21': 2-4 заглавные буквы, дефис, 1-4 цифры. Получено: " + value
            );
        }

        return trimmed;
    }

    /**
     * Проверяет средний балл на конечность и попадание в диапазон
     * {@code [0.0; 5.0]}.
     * <p>Отклоняет {@code NaN} и бесконечности, а также значения вне допустимого диапазона.</p>
     * @param value средний балл
     * @return то же значение, если проверка успешна (удобно для цепочек)
     * @throws StudentValidationException если значение не конечное или выходит за границы
     */
    public static double validateAverageGrade(double value) {
        if (!Double.isFinite(value)) {
            throw new StudentValidationException(
                "Средний балл должен быть конечным числом. Получено: " + value
            );
        }

        if (value < MIN_AVERAGE_GRADE || value > MAX_AVERAGE_GRADE) {
            throw new StudentValidationException(
                "Средний балл должен быть в диапазоне ["
                    + MIN_AVERAGE_GRADE + "; " + MAX_AVERAGE_GRADE + "]. Получено: " + value
            );
        }

        return value;
    }

    /**
     * Проверяет и преобразует строковый номер зачётной книжки в {@code long}.
     * <p>Строка обрезается, должна состоять из 6–10 цифр, после чего
     * парсится в {@code long}. В случае успеха возвращается число.</p>
     * @param value строковый номер зачётной книжки
     * @return числовое значение номера зачётной книжки
     * @throws StudentValidationException если {@code value} равен {@code null}, пуст, не соответствует шаблону
     * или не парсится в {@code long}
     */
    public static long validateRecordBookNumber(String value) {
        if (value == null) {
            throw new StudentValidationException("Номер зачётной книжки не может быть null");
        }

        String trimmed = value.trim();

        if (trimmed.isEmpty()) {
            throw new StudentValidationException("Номер зачётной книжки не может быть пустым");
        }

        if (!RECORD_BOOK_PATTERN.matcher(trimmed).matches()) {
            throw new StudentValidationException(
                "Номер зачётной книжки должен состоять из 6-10 цифр. Получено: " + value
            );
        }

        try {
            return Long.parseLong(trimmed);
        } catch (NumberFormatException e) {
            throw new StudentValidationException(
                "Номер зачётной книжки не удалось преобразовать в число: " + value, e
            );
        }
    }

    /**
     * Проверяет числовой номер зачётной книжки на соответствие
     * шаблону 6–10 цифр.
     * <p>Используется, когда номер уже хранится как число (например,
     * после парсинга из файла).</p>
     * @param value номер зачётной книжки как число
     * @return то же значение при успешной проверке
     * @throws StudentValidationException если количество цифр вне диапазона
     */
    public static long validateRecordBookNumber(long value) {
        String stringValue = String.valueOf(value);

        if (!RECORD_BOOK_PATTERN.matcher(stringValue).matches()) {
            throw new StudentValidationException(
                "Номер зачётной книжки должен состоять из 6-10 цифр. Получено: " + value
            );
        }

        return value;
    }
}
