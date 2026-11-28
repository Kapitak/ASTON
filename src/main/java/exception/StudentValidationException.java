package exception;

/**
 * Исключение, сигнализирующее о том, что поле {@code Student}
 * не прошло валидацию.
 * <p>Наследуется от {@link IllegalArgumentException}, поэтому является
 * непроверяемым (unchecked): вызывающий код не обязан его ловить,
 * но в приложении и тестах оно перехватывается для вывода понятного
 * сообщения пользователю.</p>
 */
public class StudentValidationException extends IllegalArgumentException {
    /**
     * Создаёт исключение с описанием причины ошибки валидации.
     * @param message текст сообщения, который будет показан пользователю
     */
    public StudentValidationException(String message) {
        super(message);
    }
    /**
     * Создаёт исключение с описанием причины и исходной причиной
     * (например, {@link NumberFormatException}).
     * @param message текст сообщения
     * @param cause   исключение, ставшее причиной, может быть {@code null}
     */
    public StudentValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
