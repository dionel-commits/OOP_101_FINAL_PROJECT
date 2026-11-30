package data;

import model.*;
import exceptions.*;
import ui.*;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/** Saves and loads player progress locally (one file per username). */
public final class SaveManager {
    private static final File SAVE_DIR = AppPaths.saves();

    private SaveManager() { }

    private static File fileFor(String username) {
        String safe = username.replaceAll("[^A-Za-z0-9_-]", "_");
        return new File(SAVE_DIR, safe + ".sav");
    }

    public static boolean exists(String username) {
        return fileFor(username).exists();
    }

    public static boolean save(Player player) {
        try {
            if (!SAVE_DIR.exists() && !SAVE_DIR.mkdirs()) {
                throw new IOException("could not create the saves folder");
            }
            try (ObjectOutputStream out =
                     new ObjectOutputStream(new FileOutputStream(fileFor(player.getUsername())))) {
                out.writeObject(player);
            }
            return true;
        } catch (IOException e) {
            System.out.println("  [!] Could not save your progress: " + e.getMessage());
            return false;
        }
    }

    /** @return the saved player, or null if the file is missing or damaged. */
    public static Player load(String username) {
        try (ObjectInputStream in =
                 new ObjectInputStream(new FileInputStream(fileFor(username)))) {
            return (Player) in.readObject();
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            System.out.println("  [!] Could not load the save file (" + e.getMessage() + "). Starting fresh.");
            return null;
        }
    }
}
