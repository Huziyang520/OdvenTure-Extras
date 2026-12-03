package io.odventure.extras.data;

import net.minecraft.resources.ResourceLocation;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Item blacklist for mod reward pools, maintained from KubeJS
 * ({@code OdventureBonusPackage.blacklist("modid:item")}).
 *
 * <p>Kept in memory only: scripts declare the list on every startup, so the file on
 * disk never has to be edited by hand.
 */
public final class BonusPackageBlacklist {

    private static final Set<String> EXCLUDED = new LinkedHashSet<>();

    private BonusPackageBlacklist() {
    }

    public static void exclude(String itemId) {
        if (itemId != null && !itemId.isBlank()) {
            EXCLUDED.add(itemId.trim());
        }
    }

    public static void allow(String itemId) {
        if (itemId != null) {
            EXCLUDED.remove(itemId.trim());
        }
    }

    public static void clear() {
        EXCLUDED.clear();
    }

    public static boolean isExcluded(ResourceLocation itemId) {
        return itemId != null && EXCLUDED.contains(itemId.toString());
    }

    public static Set<String> entries() {
        return Collections.unmodifiableSet(EXCLUDED);
    }
}
