package exceptions;

import model.*;
import ui.*;
import data.*;

/** Thrown when the player cannot afford a treat in the shop. */
public class InsufficientFundsException extends Exception {
    private static final long serialVersionUID = 1L;

    public InsufficientFundsException(String message) {
        super(message);
    }
}
