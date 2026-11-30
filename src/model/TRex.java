package model;

import exceptions.*;
import ui.*;
import data.*;

/** UNCOMMON pet. */
public class TRex extends Pet {
    private static final long serialVersionUID = 1L;

    public TRex() {
        super("T-Rex", Rarity.UNCOMMON);
    }

    @Override
    public String makeSound() {
        return "ROOOAAR!";
    }

    @Override
    public String showAbility() {
        return "Stomp: crushes the biggest bugs in a single step.";
    }
}
