package model;

import exceptions.*;
import ui.*;
import data.*;

/** COMMON pet. */
public class Monkey extends Pet {
    private static final long serialVersionUID = 1L;

    public Monkey() {
        super("Monkey", Rarity.COMMON);
    }

    @Override
    public String makeSound() {
        return "Ooh ooh! Ah ah!";
    }

    @Override
    public String showAbility() {
        return "Swing: hops from branch to branch to find a bug fast.";
    }
}
