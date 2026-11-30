package model;

import exceptions.*;
import ui.*;
import data.*;

/** RARE pet. */
public class Unicorn extends Pet {
    private static final long serialVersionUID = 1L;

    public Unicorn() {
        super("Unicorn", Rarity.RARE);
    }

    @Override
    public String makeSound() {
        return "Neigh~";
    }

    @Override
    public String showAbility() {
        return "Rainbow Refactor: turns messy code into clean code.";
    }
}
