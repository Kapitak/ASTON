package model;

import exception.StudentValidationException;
import validation.StudentValidator;

import java.util.Objects;

/**
 * Иммутабельный класс 'Студент' с ручной реализацией паттерна Builder.
 * <p>Содержит три поля: номер группы, средний балл и номер зачётной
 * книжки. Все поля {@code final}; сеттеров нет, экземпляр создаётся
 * только через {@link Student.Builder}, который валидирует значения
 * до сохранения.</p>
 */
public final class Student {

    private final String groupNumber;
    private final double averageGrade;
    private final long recordBookNumber;

    /**
     * Приватный конструктор: создание объекта возможно только
     * через {@link Builder#build()}.
     * @param groupNumber      номер группы
     * @param averageGrade     средний балл
     * @param recordBookNumber номер зачётной книжки
     */
    private Student(String groupNumber, double averageGrade, long recordBookNumber) {
        this.groupNumber = groupNumber;
        this.averageGrade = averageGrade;
        this.recordBookNumber = recordBookNumber;
    }

    /**
     * Возвращает новый экземпляр {@link Builder} для пошагового создания
     * {@code Student}.
     * @return новый пустой билдер
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Возвращает номер группы.
     * @return номер группы
     */
    public String getGroupNumber() {
        return groupNumber;
    }

    /**
     * Возвращает средний балл.
     * @return средний балл
     */
    public double getAverageGrade() {
        return averageGrade;
    }

    /**
     * Возвращает номер зачётной книжки.
     * @return номер зачётной книжки
     */
    public long getRecordBookNumber() {
        return recordBookNumber;
    }

    /**
     * Возвращает строковое представление объекта для отладки и вывода
     * пользователю.
     * @return строка вида {@code Student{groupNumber='ИС-21', averageGrade=4.5, recordBookNumber=123456}}
     */
    @Override
    public String toString() {
        return "Student{" +
            "groupNumber='" + groupNumber + '\'' +
            ", averageGrade=" + averageGrade +
            ", recordBookNumber=" + recordBookNumber +
            '}';
    }

    /**
     * Сравнивает текущий объект с другим по всем трём полям.
     * @param o объект для сравнения
     * @return {@code true}, если все три поля совпадают, иначе {@code false}
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Student)) return false;
        Student student = (Student) o;
        return Double.compare(student.averageGrade, averageGrade) == 0
            && recordBookNumber == student.recordBookNumber
            && Objects.equals(groupNumber, student.groupNumber);
    }

    /**
     * Возвращает хеш-код, согласованный с {@link #equals(Object)}.
     * @return хеш-код на основе всех трёх полей
     */
    @Override
    public int hashCode() {
        return Objects.hash(groupNumber, averageGrade, recordBookNumber);
    }

    /**
     * Вложенный билдер для пошагового создания {@link Student}.
     * <p>Каждый сеттер валидирует значение через {@link StudentValidator}
     * и бросает {@link exception.StudentValidationException} сразу, не
     * дожидаясь {@link #build()}. {@link #build()} дополнительно проверяет
     * обязательность полей.</p>
     */
    public static class Builder {

        private String groupNumber;
        private Double averageGrade;
        private Long recordBookNumber;

        /**
         * Устанавливает номер группы, валидируя его через
         * {@link StudentValidator#validateGroupNumber(String)}.
         * @param groupNumber номер группы
         * @return текущий билдер для цепочки вызовов
         * @throws exception.StudentValidationException если номер некорректен
         */
        public Builder groupNumber(String groupNumber) {
            this.groupNumber = StudentValidator.validateGroupNumber(groupNumber);
            return this;
        }

        /**
         * Устанавливает средний балл, валидируя его через
         * {@link StudentValidator#validateAverageGrade(double)}.
         * @param averageGrade средний балл
         * @return текущий билдер для цепочки вызовов
         * @throws exception.StudentValidationException если балл вне диапазона
         */
        public Builder averageGrade(double averageGrade) {
            this.averageGrade = StudentValidator.validateAverageGrade(averageGrade);
            return this;
        }

        /**
         * Устанавливает номер зачётной книжки из строки, валидируя
         * через {@link StudentValidator#validateRecordBookNumber(String)}.
         * @param recordBookNumber строковый номер зачётной книжки
         * @return текущий билдер для цепочки вызовов
         * @throws exception.StudentValidationException если номер некорректен
         */
        public Builder recordBookNumber(String recordBookNumber) {
            this.recordBookNumber = StudentValidator.validateRecordBookNumber(recordBookNumber);
            return this;
        }

        /**
         * Устанавливает номер зачётной книжки как число, валидируя
         * через {@link StudentValidator#validateRecordBookNumber(long)}.
         * @param recordBookNumber числовой номер зачётной книжки
         * @return текущий билдер для цепочки вызовов
         * @throws exception.StudentValidationException если номер некорректен
         */
        public Builder recordBookNumber(long recordBookNumber) {
            this.recordBookNumber = StudentValidator.validateRecordBookNumber(recordBookNumber);
            return this;
        }

        /**
         * Создаёт экземпляр {@link Student} после проверки, что все
         * обязательные поля заданы.
         * @return готовый иммутабельный объект
         * @throws exception.StudentValidationException если хотя бы одно поле
         *                                              осталось {@code null}
         */
        public Student build() {
            if (groupNumber == null) {
                throw new StudentValidationException("Номер группы не задан");
            }
            if (averageGrade == null) {
                throw new StudentValidationException("Средний балл не задан");
            }
            if (recordBookNumber == null) {
                throw new StudentValidationException("Номер зачётной книжки не задан");
            }

            return new Student(groupNumber, averageGrade, recordBookNumber);
        }
    }
}
