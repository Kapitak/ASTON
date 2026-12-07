package tests;

public class ManualAsserts {

    private ManualAsserts() {
    }
    /**
     * Проверяет равенство двух объектов с использованием {@link Object#equals(Object)}.
     * Безопасно обрабатывает ситуацию, когда {@code expected} равен {@code null}.
     *
     * @param expected ожидаемое значение
     * @param actual   фактическое значение
     * @param message  сообщение при провале
     * @throws AssertionError если значения не равны
     */
    public static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(
                message + ". Ожидалось: " + expected + ", получено: " + actual
            );
        }
    }
    /**
     * Проверяет равенство двух {@code double} через
     * {@link Double#compare(double, double)}.
     * @param expected ожидаемое значение
     * @param actual   фактическое значение
     * @param message  сообщение при провале
     * @throws AssertionError если значения не равны
     */
    public static void assertEquals(double expected, double actual, String message) {
        if (Double.compare(expected, actual) != 0) {
            throw new AssertionError(
                message + ". Ожидалось: " + expected + ", получено: " + actual
            );
        }
    }
    /**
     * Проверяет равенство двух {@code long}.
     * @param expected ожидаемое значение
     * @param actual   фактическое значение
     * @param message  сообщение при провале
     * @throws AssertionError если значения не равны
     */
    public static void assertEquals(long expected, long actual, String message) {
        if (expected != actual) {
            throw new AssertionError(
                message + ". Ожидалось: " + expected + ", получено: " + actual
            );
        }
    }
    /**
     * Проверяет, что условие истинно.
     * @param condition проверяемое условие
     * @param message   сообщение при провале
     * @throws AssertionError если условие ложно
     */
    public static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
    /**
     * Проверяет, что условие ложно ({@code false}).
     * @param condition проверяемое условие
     * @param message   сообщение при провале
     * @throws AssertionError если условие истинно
     */
    public static void assertFalse(boolean condition, String message) {
        if (condition) {
            throw new AssertionError(message);
        }
    }
    /**
     * Проверяет, что переданный объект равен {@code null}.
     * @param actual  фактическое значение
     * @param message сообщение при провале
     * @throws AssertionError если объект не равен {@code null}
     */
    public static void assertNull(Object actual, String message) {
        if (actual != null) {
            throw new AssertionError(
                message + ". Ожидался null, получено: " + actual);
        }
    }

    /**
     * Проверяет, что переданный объект не равен {@code null}.
     * @param actual  фактическое значение
     * @param message сообщение при провале
     * @throws AssertionError если объект равен {@code null}
     */
    public static void assertNotNull(Object actual, String message) {
        if (actual == null) {
            throw new AssertionError(message + ". Ожидался не-null объект");
        }
    }


    /**
     * Проверяет, что переданное действие бросает исключение ожидаемого
     * типа.
     * <p>Если действие завершилось без исключения или было брошено
     * исключение другого типа — бросается {@link AssertionError}.</p>
     * @param expectedType ожидаемый класс исключения
     * @param action       действие, которое должно бросить исключение
     * @param message      сообщение при провале
     * @throws AssertionError если исключение не было брошено или его тип
     *                        не совпадает с ожидаемым
     */
    public static void assertThrows(
        Class<? extends Throwable> expectedType,
        Runnable action,
        String message
    ) {
        try {
            action.run();
        } catch (Throwable actualException) {
            if (expectedType.isInstance(actualException)) {
                return;
            }
            throw new AssertionError(
                message + ". Ожидалось исключение "
                    + expectedType.getName()
                    + ", получено "
                    + actualException.getClass().getName(),
                actualException
            );
        }

        throw new AssertionError(
            message + ". Ожидалось исключение "
                + expectedType.getName()
                + ", но ничего не было выброшено"
        );
    }


}
