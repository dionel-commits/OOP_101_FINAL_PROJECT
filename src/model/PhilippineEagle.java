package model;

import exceptions.*;
import ui.*;
import data.*;

/** UNCOMMON pet. */
public class PhilippineEagle extends Pet {
    private static final long serialVersionUID = 1L;

    public PhilippineEagle() {
        super("Philippine Eagle", Rarity.UNCOMMON);
    }

    @Override
    public String makeSound() {
        return "Skreeee!";
    }

    @Override
    public String showAbility() {
        return "Sharp Eye: spots a missing semicolon from miles away.";
    }
}
