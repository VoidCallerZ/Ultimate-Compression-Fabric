package com.voidcallerz.uc;

import com.voidcallerz.uc.registry.UCBlocks;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.GrassColor;
import net.minecraft.world.level.block.Block;

import java.util.Set;

/**
 * Client-side look of the blocks: transparency and biome tints, grouped the same
 * way as vanilla. Leaves that are in no tint group (cherry, azalea, pale oak,
 * poplar) already have coloured textures and must not be tinted.
 */
public class UCClientSetup {

    private static final Set<String> BIOME_TINTED = Set.of(
        "oak_leaves", "jungle_leaves", "acacia_leaves",
        "dark_oak_leaves", "mangrove_leaves"
    );
    private static final Set<String> EVERGREEN    = Set.of("spruce_leaves");
    private static final Set<String> BIRCH        = Set.of("birch_leaves");
    private static final Set<String> GRASS_TINTED = Set.of("grass_block");

    // Vanilla foliage colours. Written out because the FoliageColor names
    // changed between Minecraft versions while the values did not.
    private static final int FOLIAGE_DEFAULT   = -12012264;
    private static final int FOLIAGE_EVERGREEN = -10380959;
    private static final int FOLIAGE_BIRCH     = -8345771;
    private static final int FOLIAGE_MANGROVE  = -7158200;

    public static void registerClientSetup() {
        UCBlocks.ALL_BLOCKS.forEach((name, block) -> {
            String base = stripTier(name);
            registerRenderLayer(base, block);
            registerBlockTint(base, block);
            registerItemTint(base, block);
        });
    }

    /** Fabric ignores "render_type" in model files, so it has to be set here. */
    private static void registerRenderLayer(String base, Block block) {
        if (UCBlocks.LEAVES_MATERIALS.contains(base) || base.equals("grass_block")) {
            BlockRenderLayerMap.INSTANCE.putBlock(block, RenderType.cutoutMipped());
        } else if (base.equals("glass")) {
            BlockRenderLayerMap.INSTANCE.putBlock(block, RenderType.cutout());
        } else if (base.endsWith("_stained_glass") || base.equals("tinted_glass")
                || base.equals("slime_block") || base.equals("honey_block")) {
            BlockRenderLayerMap.INSTANCE.putBlock(block, RenderType.translucent());
        }
    }

    private static void registerBlockTint(String base, Block block) {
        if (BIOME_TINTED.contains(base)) {
            ColorProviderRegistry.BLOCK.register((state, level, pos, tint) ->
                    level != null && pos != null
                        ? BiomeColors.getAverageFoliageColor(level, pos)
                        : FOLIAGE_DEFAULT,
                block);
        } else if (EVERGREEN.contains(base)) {
            ColorProviderRegistry.BLOCK.register((state, level, pos, tint) -> FOLIAGE_EVERGREEN, block);
        } else if (BIRCH.contains(base)) {
            ColorProviderRegistry.BLOCK.register((state, level, pos, tint) -> FOLIAGE_BIRCH, block);
        } else if (GRASS_TINTED.contains(base)) {
            ColorProviderRegistry.BLOCK.register((state, level, pos, tint) ->
                    level != null && pos != null
                        ? BiomeColors.getAverageGrassColor(level, pos)
                        : GrassColor.getDefaultColor(),
                block);
        }
    }

    // Inventory colours. From 1.21.4 on these live in assets/uc/items/*.json instead.
    private static void registerItemTint(String base, Block block) {
        if (base.equals("mangrove_leaves")) {
            ColorProviderRegistry.ITEM.register((stack, tint) -> FOLIAGE_MANGROVE, block);
        } else if (BIOME_TINTED.contains(base)) {
            ColorProviderRegistry.ITEM.register((stack, tint) -> FOLIAGE_DEFAULT, block);
        } else if (EVERGREEN.contains(base)) {
            ColorProviderRegistry.ITEM.register((stack, tint) -> FOLIAGE_EVERGREEN, block);
        } else if (BIRCH.contains(base)) {
            ColorProviderRegistry.ITEM.register((stack, tint) -> FOLIAGE_BIRCH, block);
        } else if (GRASS_TINTED.contains(base)) {
            ColorProviderRegistry.ITEM.register((stack, tint) -> GrassColor.getDefaultColor(), block);
        }
    }

    private static String stripTier(String registryName) {
        for (String prefix : ModConstants.TIER_PREFIXES) {
            if (registryName.startsWith(prefix + "_")) {
                return registryName.substring(prefix.length() + 1);
            }
        }
        return registryName;
    }
}
