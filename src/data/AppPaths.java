package data;

import java.io.File;

/**
 * Finds the project's assets/ folder no matter where the game is launched from
 * (VS Code, terminal, IDE, any working directory).
 */
public final class AppPaths {
    private static final File ROOT = findRoot();

    private AppPaths() { }

    /** The NestAndQuest folder (the one that contains assets/). */
    public static File root() { return ROOT; }

    /** The assets folder. */
    public static File assets() { return new File(ROOT, "assets"); }

    /** The saves folder (created on demand by SaveManager). */
    public static File saves() { return new File(ROOT, "saves"); }

    private static File findRoot() {
        File found = null;
        // 1) walk up from where the compiled classes live (out/, bin/, target/classes ...)
        try {
            File loc = new File(AppPaths.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            found = search(loc.getAbsoluteFile());
            if (found != null) return found;
        } catch (Exception e) { /* fall through */ }
        // 2) walk up from the current working directory
        found = search(new File("").getAbsoluteFile());
        if (found != null) return found;
        return new File("").getAbsoluteFile();
    }

    /** Looks in dir and its parents, and in dir's immediate subfolders, for an assets folder. */
    private static File search(File dir) {
        for (File d = dir; d != null; d = d.getParentFile()) {
            if (new File(d, "assets").isDirectory()) return d;
        }
        File[] kids = dir.listFiles();
        if (kids != null) {
            for (File k : kids) {
                if (k.isDirectory() && new File(k, "assets").isDirectory()) return k;
            }
        }
        return null;
    }
}
