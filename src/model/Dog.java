package model;

import exceptions.*;
import ui.*;
import data.*;

/** COMMON pet. */
public class Dog extends Pet {
    private static final long serialVersionUID = 1L;

    public Dog() {
        super("Dog", Rarity.COMMON);
    }

    @Override
    public String makeSound() {
        return "Woof woof!";
    }

    @Override
    public String showAbility() {
        return "Fetch: brings back your lost variables.";
    }
}
