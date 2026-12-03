package io.odventure.extras.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import org.slf4j.Logger;

import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Bonus package persistence.
 *
 * <p>Design rules (learned the hard way):
 * <ul>
 *   <li>This file is meant to be hand-edited by pack authors. A malformed file must
 *       <b>never</b> be able to stop a world from loading, so every read path is
 *       defensive: each section is type-checked on its own, and any failure only
 *       quarantines the file and starts from an empty state.</li>
 *   <li>Writes are atomic (temp file + move) and the previous good file is kept as
 *       {@code bonus_data.json.bak}, so a crash mid-save cannot truncate the data.</li>
 *   <li>Claims and consumed keys are per world; the world directory name (not the
 *       display name) is used so two saves that share a display name stay isolated.</li>
 * </ul>
 */
public class BonusDataManager {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final String FILE_NAME = "bonus_data.json";

    private static final Map<String, BonusPackage> bonusPackages = new LinkedHashMap<>();
    private static final Map<String, List<String>> playerClaims = new HashMap<>();
    private static final Set<String> consumedKeys = new LinkedHashSet<>();

    private static Path dataFile;
    private static Path backupFile;

    // ------------------------------------------------------------------ load

    public static void load(MinecraftServer server) {
        // Per-world state is rebuilt from disk on every server start; a single JVM can
        // open several worlds in a row (single player), so never keep stale entries.
        playerClaims.clear();
        consumedKeys.clear();
        dataFile = null;
        backupFile = null;

        try {
            Path dataRoot = server.getServerDirectory().toPath()
                    .resolve(java.nio.file.Path.of(io.odventure.extras.config.OdventureConfig.bonusDataDirectory()));
            Path worldDir = resolveWorldDir(server, dataRoot);

            Files.createDirectories(worldDir);
            dataFile = worldDir.resolve(FILE_NAME);
            backupFile = worldDir.resolve(FILE_NAME + ".bak");
        } catch (Exception e) {
            LOGGER.error("[Odventure Extras] Could not prepare the bonus data directory; " +
                    "bonus packages keep working for this session but will not be saved: {}", e.toString());
            dataFile = null;
            return;
        }

        if (!Files.exists(dataFile)) {
            LOGGER.info("[Odventure Extras] No bonus data file at {}, starting fresh.", dataFile);
            return;
        }

        String content;
        try {
            content = Files.readString(dataFile, StandardCharsets.UTF_8);
        } catch (Exception e) {
            LOGGER.error("[Odventure Extras] bonus_data.json could not be read ({}). " +
                    "Starting with empty claim data; the file was left untouched.", e.toString());
            return;
        }

        try {
            parseData(content);
            LOGGER.info("[Odventure Extras] Loaded bonus data from {}", dataFile);
        } catch (Exception e) {
            quarantineUnreadableFile(e);
        }
    }

    /**
     * Picks the per-world folder.
     *
     * <p>The save folder name is preferred, but {@code getWorldPath} returns something
     * meaningless on an integrated server (it resolved to {@code .} once, which made every
     * world share one file), so the world's display name is the fallback. If the chosen
     * folder has no data yet, a file left behind under the display name or directly in the
     * {@code bonus_data} root is adopted instead.
     */
    private static Path resolveWorldDir(MinecraftServer server, Path dataRoot) {
        String saveFolder = null;
        try {
            Path levelDat = server.getWorldPath(LevelResource.LEVEL_DATA_FILE);
            if (levelDat != null && levelDat.getParent() != null && levelDat.getParent().getFileName() != null) {
                saveFolder = levelDat.getParent().getFileName().toString();
            }
        } catch (Exception ignored) {
            // fall through to the display name
        }
        if (!isUsableName(saveFolder)) {
            saveFolder = null;
        }

        String displayName = null;
        try {
            displayName = server.getWorldData().getLevelName();
        } catch (Exception ignored) {
            // ignore
        }
        if (!isUsableName(displayName)) {
            displayName = null;
        }

        Path primary = dataRoot.resolve(sanitize(saveFolder != null ? saveFolder : displayName));

        List<Path> legacy = new ArrayList<>();
        if (displayName != null) {
            legacy.add(dataRoot.resolve(sanitize(displayName)));
        }
        legacy.add(dataRoot); // the "bonus_data/./" location an earlier build wrote to

        for (Path candidate : legacy) {
            if (!candidate.equals(primary) && Files.exists(candidate.resolve(FILE_NAME))) {
                LOGGER.info("[Odventure Extras] Adopting existing bonus data from {} for this world.", candidate);
                return candidate;
            }
        }
        return primary;
    }

    private static boolean isUsableName(String name) {
        return name != null && !name.isBlank() && !name.equals(".") && !name.equals("..");
    }

    private static String sanitize(String name) {
        if (name == null || name.isBlank()) {
            return "unknown_world";
        }
        return name.replaceAll("[\\\\/:*?\"<>|]", "_");
    }

    // ----------------------------------------------------------------- parse

    private static void parseData(String content) throws Exception {
        JsonElement parsed;
        try {
            parsed = JsonParser.parseString(content);
        } catch (RuntimeException e) {
            throw new Exception("not valid JSON: " + e.getMessage(), e);
        }
        if (parsed == null || !parsed.isJsonObject()) {
            throw new Exception("the root element is not a JSON object");
        }

        JsonObject root = parsed.getAsJsonObject();

        readPackages(root.get("bonusPackages"));
        readClaims(root.get("playerClaims"));
        readConsumedKeys(root.get("consumedKeys"));
    }

    private static void readPackages(JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return;
        }
        if (!element.isJsonObject()) {
            LOGGER.warn("[Odventure Extras] bonus_data.json: 'bonusPackages' is not an object - ignored.");
            return;
        }
        JsonObject packages = element.getAsJsonObject();
        for (Map.Entry<String, JsonElement> entry : packages.entrySet()) {
            String name = entry.getKey();
            try {
                if (!entry.getValue().isJsonObject()) {
                    LOGGER.warn("[Odventure Extras] bonus_data.json: package '{}' is not an object - ignored.", name);
                    continue;
                }
                JsonObject obj = entry.getValue().getAsJsonObject();
                String modId = asString(obj.get("modId"));
                if (modId != null && !modId.isBlank()) {
                    BonusPackage modPackage = new BonusPackage(name, modId);
                    modPackage.setKey(asString(obj.get("key")));
                    if (!bonusPackages.containsKey(name)) {
                        bonusPackages.put(name, modPackage);
                    }
                    continue;
                }
                List<BonusPackage.ItemEntry> items = new ArrayList<>();
                JsonElement itemsElement = obj.get("items");
                if (itemsElement != null && itemsElement.isJsonArray()) {
                    for (JsonElement itemElement : itemsElement.getAsJsonArray()) {
                        if (!itemElement.isJsonObject()) {
                            continue;
                        }
                        JsonObject item = itemElement.getAsJsonObject();
                        String id = asString(item.get("id"));
                        if (id == null || id.isBlank()) {
                            continue;
                        }
                        int count = asInt(item.get("count"), 1);
                        if (count < 1) {
                            count = 1;
                        }
                        items.add(new BonusPackage.ItemEntry(id, count, asNbt(item.get("nbt"))));
                    }
                } else if (itemsElement != null && !itemsElement.isJsonNull()) {
                    LOGGER.warn("[Odventure Extras] bonus_data.json: 'items' of package '{}' is not an array - treated as empty.", name);
                }

                BonusPackage pkg = new BonusPackage(name, items);
                pkg.setKey(asString(obj.get("key")));

                if (bonusPackages.containsKey(name)) {
                    LOGGER.info("[Odventure Extras] Package '{}' from the data file is overridden by a KubeJS script.", name);
                    continue;
                }
                bonusPackages.put(name, pkg);
            } catch (Exception e) {
                LOGGER.warn("[Odventure Extras] bonus_data.json: package '{}' could not be read ({}) - skipped.",
                        name, e.toString());
            }
        }
    }

    private static void readClaims(JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return;
        }
        if (!element.isJsonObject()) {
            LOGGER.warn("[Odventure Extras] bonus_data.json: 'playerClaims' is not an object - ignored.");
            return;
        }
        JsonObject claims = element.getAsJsonObject();
        for (Map.Entry<String, JsonElement> entry : claims.entrySet()) {
            try {
                if (!entry.getValue().isJsonArray()) {
                    LOGGER.warn("[Odventure Extras] bonus_data.json: claims of '{}' are not an array - ignored.", entry.getKey());
                    continue;
                }
                List<String> names = new ArrayList<>();
                for (JsonElement claim : entry.getValue().getAsJsonArray()) {
                    String name = asString(claim);
                    if (name != null && !name.isBlank()) {
                        names.add(name);
                    }
                }
                playerClaims.put(entry.getKey(), names);
            } catch (Exception e) {
                LOGGER.warn("[Odventure Extras] bonus_data.json: claims of '{}' could not be read ({}) - skipped.",
                        entry.getKey(), e.toString());
            }
        }
    }

    private static void readConsumedKeys(JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return;
        }
        if (!element.isJsonArray()) {
            LOGGER.warn("[Odventure Extras] bonus_data.json: 'consumedKeys' is not an array - ignored.");
            return;
        }
        for (JsonElement key : element.getAsJsonArray()) {
            String value = asString(key);
            if (value != null && !value.isBlank()) {
                consumedKeys.add(value);
            }
        }
    }

    private static String asString(JsonElement element) {
        if (element == null || element.isJsonNull() || !element.isJsonPrimitive()) {
            return null;
        }
        try {
            return element.getAsString();
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static int asInt(JsonElement element, int fallback) {
        if (element == null || element.isJsonNull() || !element.isJsonPrimitive()) {
            return fallback;
        }
        try {
            return element.getAsInt();
        } catch (RuntimeException e) {
            return fallback;
        }
    }

    private static CompoundTag asNbt(JsonElement element) {
        String snbt = asString(element);
        if (snbt == null || snbt.isBlank()) {
            return null;
        }
        try {
            return TagParser.parseTag(snbt);
        } catch (Exception e) {
            LOGGER.warn("[Odventure Extras] bonus_data.json: an item NBT tag could not be read ({}) - the item is given without NBT.",
                    e.toString());
            return null;
        }
    }

    /** A hand-edited file we cannot understand must never block the server: keep it and carry on. */
    private static void quarantineUnreadableFile(Exception cause) {
        playerClaims.clear();
        consumedKeys.clear();
        LOGGER.error("[Odventure Extras] bonus_data.json could not be parsed ({}). " +
                "The world will keep loading; claims and consumed keys start empty.", cause.toString());
        try {
            if (dataFile != null && Files.exists(dataFile)) {
                String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
                Path unreadable = dataFile.resolveSibling("bonus_data.unreadable-" + stamp + ".json");
                Files.move(dataFile, unreadable, StandardCopyOption.REPLACE_EXISTING);
                LOGGER.error("[Odventure Extras] The unreadable file was kept as {} - fix it and rename it back to {} to restore your data.",
                        unreadable, FILE_NAME);
            }
        } catch (Exception e) {
            LOGGER.error("[Odventure Extras] The unreadable file could not be moved aside: {}", e.toString());
        }
    }

    // ------------------------------------------------------------------ save

    public static void save() {
        if (dataFile == null) {
            return;
        }
        try {
            JsonObject root = new JsonObject();

            JsonObject packages = new JsonObject();
            for (BonusPackage pkg : bonusPackages.values()) {
                JsonObject obj = new JsonObject();
                if (pkg.getKey() != null) {
                    obj.addProperty("key", pkg.getKey());
                }
                if (pkg.isModPackage() && pkg.getModId() != null) {
                    // Mod pools are expanded when they are claimed, so only the mod id is stored.
                    obj.addProperty("modId", pkg.getModId());
                } else {
                    JsonArray items = new JsonArray();
                    for (BonusPackage.ItemEntry item : pkg.getItems()) {
                        JsonObject itemObj = new JsonObject();
                        itemObj.addProperty("id", item.getItemId());
                        itemObj.addProperty("count", item.getCount());
                        if (item.getNbt() != null) {
                            itemObj.addProperty("nbt", item.getNbt().getAsString());
                        }
                        items.add(itemObj);
                    }
                    obj.add("items", items);
                }
                packages.add(pkg.getName(), obj);
            }
            root.add("bonusPackages", packages);

            JsonObject claims = new JsonObject();
            for (Map.Entry<String, List<String>> entry : playerClaims.entrySet()) {
                JsonArray array = new JsonArray();
                for (String name : entry.getValue()) {
                    array.add(name);
                }
                claims.add(entry.getKey(), array);
            }
            root.add("playerClaims", claims);

            JsonArray keys = new JsonArray();
            for (String key : consumedKeys) {
                keys.add(key);
            }
            root.add("consumedKeys", keys);

            String json = GSON.toJson(root);

            if (backupFile != null && Files.exists(dataFile)) {
                try {
                    Files.copy(dataFile, backupFile, StandardCopyOption.REPLACE_EXISTING);
                } catch (Exception e) {
                    LOGGER.warn("[Odventure Extras] Could not refresh the bonus data backup: {}", e.toString());
                }
            }

            Path temp = dataFile.resolveSibling(FILE_NAME + ".tmp");
            Files.writeString(temp, json, StandardCharsets.UTF_8);
            try {
                Files.move(temp, dataFile, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, dataFile, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (Exception e) {
            LOGGER.error("[Odventure Extras] Failed to save bonus data: {}", e.toString());
        }
    }

    // ------------------------------------------------------- package management

    public static void registerPackage(String name, List<BonusPackage.ItemEntry> items) {
        bonusPackages.put(name, new BonusPackage(name, items));
        save();
    }

    /** A mod reward pool: items are collected from the registry when it is claimed. */
    public static void registerModPackage(String name, String modId) {
        bonusPackages.put(name, new BonusPackage(name, modId));
        save();
    }

    public static BonusPackage getPackage(String name) {
        return bonusPackages.get(name);
    }

    public static boolean removePackage(String name) {
        BonusPackage pkg = bonusPackages.remove(name);
        if (pkg != null) {
            save();
            return true;
        }
        return false;
    }

    public static Set<String> getPackageNames() {
        return bonusPackages.keySet();
    }

    public static boolean hasPackage(String name) {
        return bonusPackages.containsKey(name);
    }

    public static boolean lockPackage(String name, String key) {
        BonusPackage pkg = bonusPackages.get(name);
        if (pkg == null) {
            return false;
        }
        pkg.setKey(key);
        save();
        return true;
    }

    // --------------------------------------------------------- claim tracking

    public static boolean hasPlayerClaimed(String playerId, String packageName) {
        List<String> claims = playerClaims.get(playerId);
        return claims != null && claims.contains(packageName);
    }

    public static void markPlayerClaimed(String playerId, String packageName) {
        playerClaims.computeIfAbsent(playerId, k -> new ArrayList<>()).add(packageName);
        save();
    }

    public static void resetPlayerClaim(String playerId, String packageName) {
        List<String> claims = playerClaims.get(playerId);
        if (claims != null && claims.remove(packageName)) {
            save();
        }
    }

    // ----------------------------------------------------------- key tracking

    public static boolean isKeyConsumed(String key) {
        return consumedKeys.contains(key);
    }

    public static void consumeKey(String key) {
        consumedKeys.add(key);
        save();
    }
}
