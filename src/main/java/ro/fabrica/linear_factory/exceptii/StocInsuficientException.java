package ro.fabrica.linear_factory.exceptii;

public class StocInsuficientException extends RuntimeException {
    public StocInsuficientException(String message) {
        super(message);
    }
}
