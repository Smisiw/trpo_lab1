package exceptions;

public class WrongDataInputFormat extends RuntimeException {
    public WrongDataInputFormat(String message) {
        super(message);
    }
}
