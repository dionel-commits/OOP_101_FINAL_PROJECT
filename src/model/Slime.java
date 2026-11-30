package model;

import exceptions.*;
import ui.*;
import data.*;

/** COMMON pet. */
public class Slime extends Pet {
    private static final long serialVersionUID = 1L;

    public Slime() {
        super("Slime", Rarity.COMMON);
    }

    @Override
    public String makeSound() {
        return "Bloop bloop!";
    }

    @Override
    public String showAbility() {
        return "Split: wobbles into two jellies to cushion any fall.";
    }
}
