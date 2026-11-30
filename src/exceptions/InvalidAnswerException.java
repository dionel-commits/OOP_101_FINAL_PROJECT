package exceptions;

import model.*;
import ui.*;
import data.*;

/** Thrown when the player types something that is not a valid answer choice. */
public class InvalidAnswerException extends Exception {
    private static final long serialVersionUID = 1L;

    public InvalidAnswerException(String message) {
        super(message);
    }
}
