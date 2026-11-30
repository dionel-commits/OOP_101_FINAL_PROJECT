package model;

import exceptions.*;
import ui.*;
import data.*;

/** RARE pet. */
public class Griffin extends Pet {
    private static final long serialVersionUID = 1L;

    public Griffin() {
        super("Griffin", Rarity.RARE);
    }

    @Override
    public String makeSound() {
        return "Screech-roar!";
    }

    @Override
    public String showAbility() {
        return "Guardian: protects your code from null pointers.";
    }
}
