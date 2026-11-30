package exceptions;

import model.*;
import ui.*;
import data.*;

/** Thrown when the player tries to hatch an egg that does not exist. */
public class NoEggAvailableException extends Exception {
    private static final long serialVersionUID = 1L;

    public NoEggAvailableException(String message) {
        super(message);
    }
}
