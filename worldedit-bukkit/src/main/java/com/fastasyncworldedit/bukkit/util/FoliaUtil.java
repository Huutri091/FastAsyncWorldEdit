package com.fastasyncworldedit.bukkit.util;

/**
 * Utility class for detecting whether the server is running Folia.
 */
public final class FoliaUtil {

    private static final boolean IS_FOLIA;

    static {
        boolean folia;
        try {
            Class.forName("io.papermc.paper.threadedregions.RegionizedServer");
            folia = true;
        } catch (ClassNotFoundException e) {
            folia = false;
        }
        IS_FOLIA = folia;
    }

    private FoliaUtil() {
    }

    /**
     * Returns whether the server is running Folia.
     *
     * @return true if running on Folia
     */
    public static boolean isFolia() {
        return IS_FOLIA;
    }

}
