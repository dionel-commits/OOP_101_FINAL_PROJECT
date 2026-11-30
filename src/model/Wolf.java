package model;

import exceptions.*;
import ui.*;
import data.*;

/** UNCOMMON pet. */
public class Wolf extends Pet {
    private static final long serialVersionUID = 1L;

    public Wolf() {
        super("Wolf", Rarity.UNCOMMON);
    }

    @Override
    public String makeSound() {
        return "Awooo!";
    }

    @Override
    public String showAbility() {
        return "Pack Hunt: loops through the code until every bug is found.";
    }
}
