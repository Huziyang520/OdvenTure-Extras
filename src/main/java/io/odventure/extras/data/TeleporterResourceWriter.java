package io.odventure.extras.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Generates the item model of every script-defined teleporter.
 *
 * <p>A registered item without a model renders as the purple/black missing texture.
 * Scripts only describe a texture ({@code modelResource}), so the matching
 * {@code assets/<namespace>/models/item/<path>.json} is written here and published as a
 * required client resource pack by {@code OdventureExtras}.
 */
public final class TeleporterResourceWriter {

    public static final String PACK_ID = "odventure_extras_generated_resources";
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final int PACK_FORMAT = 15;

    private TeleporterResourceWriter() {
    }

    public static Path packRoot() {
        return FMLPaths.GAMEDIR.get()
                .resolve("config").resolve("odventureextras").resolve("generated_resources");
    }

    public static void ensurePackMeta() {
        try {
            Path root = packRoot();
            Files.createDirectories(root);
            writePackMeta(root);
        } catch (Exception e) {
            LOGGER.warn("[Odventure Extras] Could not prepare the generated resource pack folder: {}", e.toString());
        }
    }

    /** {@code texture} may be null, in which case {@code <namespace>:item/<path>} is assumed. */
    public static void writeModel(ResourceLocation itemId, ResourceLocation texture) {
        try {
            Path root = packRoot();
            Files.createDirectories(root);
            writePackMeta(root);

            ResourceLocation layer = texture != null
                    ? texture
                    : new ResourceLocation(itemId.getNamespace(), "item/" + itemId.getPath());

            JsonObject textures = new JsonObject();
            textures.addProperty("layer0", layer.toString());

            JsonObject model = new JsonObject();
            model.addProperty("parent", "minecraft:item/generated");
            model.add("textures", textures);

            Path file = root.resolve("assets")
                    .resolve(itemId.getNamespace())
                    .resolve("models").resolve("item")
                    .resolve(itemId.getPath() + ".json");
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(model), StandardCharsets.UTF_8);
        } catch (Exception e) {
            LOGGER.error("[Odventure Extras] Could not write the item model for '{}': {}", itemId, e.toString());
        }
    }

    private static void writePackMeta(Path root) throws Exception {
        JsonObject pack = new JsonObject();
        pack.addProperty("pack_format", PACK_FORMAT);
        pack.addProperty("description", "Odventure Extras - item models for script teleporters");
        JsonObject meta = new JsonObject();
        meta.add("pack", pack);
        Files.writeString(root.resolve("pack.mcmeta"), GSON.toJson(meta), StandardCharsets.UTF_8);
    }
}
