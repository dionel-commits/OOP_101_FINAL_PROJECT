package model;

import exceptions.*;
import ui.*;
import data.*;

/** COMMON pet. */
public class Spider extends Pet {
    private static final long serialVersionUID = 1L;

    public Spider() {
        super("Spider", Rarity.COMMON);
    }

    @Override
    public String makeSound() {
        return "Tsss-tsss!";
    }

    @Override
    public String showAbility() {
        return "Web Trace: follows the call stack to the bug.";
    }
}
