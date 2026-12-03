package io.odventure.extras.kubejs;

import com.mojang.logging.LogUtils;
import dev.latvian.mods.kubejs.typings.Info;
import io.odventure.extras.data.BonusDataManager;
import io.odventure.extras.data.BonusPackage;
import io.odventure.extras.data.BonusPackageBlacklist;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * KubeJS binding: {@code OdventureBonusPackage.create({...})}.
 *
 * <p>Supported keys:
 * <ul>
 *   <li>{@code name} (required) - package name used by {@code /bonuspackage view|give|reset}</li>
 *   <li>{@code items} - {@code [{ id, count, nbt }]}; {@code nbt} is an SNBT string</li>
 *   <li>{@code key} - optional one-time global key; this is the only way (besides
 *       {@code /bonuspackage lock}) to set one</li>
 * </ul>
 * A {@code dynamicReward} function is not supported: Java cannot safely call a script
 * function later from the server thread. Register several packages instead and hand them
 * out with {@code /bonuspackage give} or an event from a server script.
 */
@SuppressWarnings("unused")
public class OdventureBonusPackageAPI {

    private static final Logger LOGGER = LogUtils.getLogger();

    @Info("Create a bonus package")
    public static void create(Map<String, Object> args) {
        if (args == null) {
            LOGGER.error("[Odventure Extras] OdventureBonusPackage.create(...) was called without an argument object.");
            return;
        }

        Object nameRaw = args.get("name");
        if (!(nameRaw instanceof String name) || name.isBlank()) {
            LOGGER.error("[Odventure Extras] OdventureBonusPackage.create(...) needs a non-empty string 'name'.");
            return;
        }

        if (args.containsKey("dynamicReward")) {
            LOGGER.error("[Odventure Extras] Package '{}': 'dynamicReward' functions are not supported in 1.20.1. " +
                    "Register one package per outcome and grant it from a server script instead.", name);
        }

        List<BonusPackage.ItemEntry> items = new ArrayList<>();
        Object itemsRaw = args.get("items");
        if (itemsRaw instanceof List<?> list) {
            for (Object element : list) {
                if (!(element instanceof Map<?, ?> itemData)) {
                    LOGGER.warn("[Odventure Extras] Package '{}': an item entry is not an object - skipped.", name);
                    continue;
                }
                Object idRaw = itemData.get("id");
                if (!(idRaw instanceof String id) || id.isBlank()) {
                    LOGGER.warn("[Odventure Extras] Package '{}': an item entry has no 'id' - skipped.", name);
                    continue;
                }
                int count = itemData.get("count") instanceof Number n ? n.intValue() : 1;
                if (count < 1) {
                    count = 1;
                }
                items.add(new BonusPackage.ItemEntry(id.trim(), count, readNbt(name, itemData.get("nbt"))));
            }
        } else if (itemsRaw != null) {
            LOGGER.warn("[Odventure Extras] Package '{}': 'items' is not an array - the package is empty.", name);
        }

        BonusDataManager.registerPackage(name, items);

        Object keyRaw = args.get("key");
        if (keyRaw instanceof String key && !key.isBlank()) {
            BonusDataManager.lockPackage(name, key.trim());
        }

        LOGGER.info("[Odventure Extras] Registered KubeJS bonus package '{}' ({} item(s)).", name, items.size());
    }

    @Info("Exclude an item from every mod reward pool, e.g. blacklist('modid:item')")
    public static void blacklist(String itemId) {
        if (itemId == null || itemId.isBlank()) {
            LOGGER.warn("[Odventure Extras] OdventureBonusPackage.blacklist(...) needs an item id like 'modid:item'.");
            return;
        }
        BonusPackageBlacklist.exclude(itemId);
        LOGGER.info("[Odventure Extras] Mod reward pools will skip '{}'.", itemId.trim());
    }

    @Info("Remove an item from the mod reward pool blacklist")
    public static void allow(String itemId) {
        BonusPackageBlacklist.allow(itemId);
    }

    @Info("Clear the mod reward pool blacklist")
    public static void clearBlacklist() {
        BonusPackageBlacklist.clear();
    }

    /** @param raw an SNBT string such as {@code {Enchantments:[{id:"minecraft:sharpness",lvl:5s}]}} */
    private static CompoundTag readNbt(String packageName, Object raw) {
        if (raw == null) {
            return null;
        }
        if (raw instanceof CompoundTag tag) {
            return tag.copy();
        }
        if (raw instanceof String snbt && !snbt.isBlank()) {
            try {
                return TagParser.parseTag(snbt);
            } catch (Exception e) {
                LOGGER.error("[Odventure Extras] Package '{}': the item NBT is not valid SNBT ({}) - the item is given without NBT.",
                        packageName, e.toString());
                return null;
            }
        }
        LOGGER.warn("[Odventure Extras] Package '{}': 'nbt' must be an SNBT string - ignored.", packageName);
        return null;
    }
}
