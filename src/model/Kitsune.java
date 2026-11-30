package model;

import exceptions.*;
import ui.*;
import data.*;

/** MYTHICAL pet. */
public class Kitsune extends Pet {
    private static final long serialVersionUID = 1L;

    public Kitsune() {
        super("Kitsune", Rarity.MYTHICAL);
    }

    @Override
    public String makeSound() {
        return "Kon kon!";
    }

    @Override
    public String showAbility() {
        return "Nine Tails: runs nine threads at once without a crash.";
    }
}
