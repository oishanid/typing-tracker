/**
 * Exception thrown when a typing session has bad data, like negative WPM.
 * 
 * @author Oishani Dey
 */
public class BadDataException extends Exception {
    
    /**
     * Creates the exception with a message describing what went wrong.
     * 
     * @param message the explanation shown to the user
     */
    public BadDataException(String message) {
        super(message);
    }
}