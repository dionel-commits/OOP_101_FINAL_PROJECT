package model;

import exceptions.*;
import ui.*;
import data.*;

/** RARE pet. */
public class Cerberus extends Pet {
    private static final long serialVersionUID = 1L;

    public Cerberus() {
        super("Cerberus", Rarity.RARE);
    }

    @Override
    public String makeSound() {
        return "Grr-GRR-GRRR!";
    }

    @Override
    public String showAbility() {
        return "Triple Bite: catches three exceptions at once.";
    }
}
