package model;

import exceptions.*;
import ui.*;
import data.*;

/** MYTHICAL pet. */
public class Dragon extends Pet {
    private static final long serialVersionUID = 1L;

    public Dragon() {
        super("Dragon", Rarity.MYTHICAL);
    }

    @Override
    public String makeSound() {
        return "RAWWWR!";
    }

    @Override
    public String showAbility() {
        return "Dragon Fire: burns every compiler warning to ash.";
    }
}
