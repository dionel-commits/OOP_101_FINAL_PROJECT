package model;

import exceptions.*;
import ui.*;
import data.*;

/** LEGENDARY pet. */
public class Qilin extends Pet {
    private static final long serialVersionUID = 1L;

    public Qilin() {
        super("Qilin", Rarity.LEGENDARY);
    }

    @Override
    public String makeSound() {
        return "Chiiime~";
    }

    @Override
    public String showAbility() {
        return "Blessing: brings good luck to every test you run.";
    }
}
