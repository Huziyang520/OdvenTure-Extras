package io.odventure.extras.guide;

import guideme.Guide;
import io.odventure.extras.OdventureExtras;
import net.minecraft.resources.ResourceLocation;

/**
 * The in-game guide book content ({@code assets/odventure_extras/guides/odventure_extras/guide}).
 *
 * <p>Only touched when GuideME is installed; the pages are plain Markdown and can be
 * overridden by a resource pack.
 */
public final class OdventureGuide {

    public static final ResourceLocation ID = new ResourceLocation(OdventureExtras.MODID, "guide");

    private OdventureGuide() {
    }

    public static void register() {
        Guide.builder(ID)
                .defaultLanguage("en_us")
                .build();
    }
}
