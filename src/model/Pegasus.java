package model;

import exceptions.*;
import ui.*;
import data.*;

/** LEGENDARY pet. */
public class Pegasus extends Pet {
    private static final long serialVersionUID = 1L;

    public Pegasus() {
        super("Pegasus", Rarity.LEGENDARY);
    }

    @Override
    public String makeSound() {
        return "Whinny!";
    }

    @Override
    public String showAbility() {
        return "Sky Deploy: ships bug-free code at lightning speed.";
    }
}
