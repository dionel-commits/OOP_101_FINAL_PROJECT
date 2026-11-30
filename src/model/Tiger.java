package model;

import exceptions.*;
import ui.*;
import data.*;

/** UNCOMMON pet. */
public class Tiger extends Pet {
    private static final long serialVersionUID = 1L;

    public Tiger() {
        super("Tiger", Rarity.UNCOMMON);
    }

    @Override
    public String makeSound() {
        return "Grrrowl!";
    }

    @Override
    public String showAbility() {
        return "Pounce: catches an infinite loop before it runs away.";
    }
}
