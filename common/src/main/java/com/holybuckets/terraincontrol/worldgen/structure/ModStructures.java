package com.holybuckets.terraincontrol.worldgen.structure;

import com.holybuckets.terraincontrol.worldgen.TerrainControlWorldgen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;

public final class ModStructures {

    public static final ResourceLocation THEMED_JIGSAW_ID = TerrainControlWorldgen.id("themed_jigsaw");
    public static final ResourceLocation BLOCK_SWAP_ID = TerrainControlWorldgen.id("block_swap");

    public static final StructureType<ThemedJigsawStructure> THEMED_JIGSAW = () -> ThemedJigsawStructure.CODEC;
    public static final StructureProcessorType<BlockSwapProcessor> BLOCK_SWAP = () -> BlockSwapProcessor.CODEC;

    private ModStructures() {
    }
}
