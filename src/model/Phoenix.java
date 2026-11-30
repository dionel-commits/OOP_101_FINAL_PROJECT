package model;

import exceptions.*;
import ui.*;
import data.*;

/** LEGENDARY pet. */
public class Phoenix extends Pet {
    private static final long serialVersionUID = 1L;

    public Phoenix() {
        super("Phoenix", Rarity.LEGENDARY);
    }

    @Override
    public String makeSound() {
        return "Kree!";
    }

    @Override
    public String showAbility() {
        return "Rebirth: restores a crashed program from its last save.";
    }
}
