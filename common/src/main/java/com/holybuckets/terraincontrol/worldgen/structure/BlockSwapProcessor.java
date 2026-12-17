package com.holybuckets.terraincontrol.worldgen.structure;

import com.mojang.serialization.Codec;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

public class BlockSwapProcessor extends StructureProcessor {

    public static final Codec<BlockSwapProcessor> CODEC = Codec.unboundedMap(
            BuiltInRegistries.BLOCK.byNameCodec(), BuiltInRegistries.BLOCK.byNameCodec())
        .fieldOf("swaps")
        .xmap(BlockSwapProcessor::new, processor -> processor.swaps)
        .codec();

    private final Map<Block, Block> swaps;

    public BlockSwapProcessor(Map<Block, Block> swaps) {
        this.swaps = swaps;
    }

    @Override
    public StructureTemplate.StructureBlockInfo processBlock(LevelReader level, BlockPos offset, BlockPos pos,
                                                             StructureTemplate.StructureBlockInfo original,
                                                             StructureTemplate.StructureBlockInfo current,
                                                             StructurePlaceSettings settings) {
        Block target = swaps.get(current.state().getBlock());
        if (target == null) return current;

        BlockState swapped = target.defaultBlockState();
        for (Property<?> property : current.state().getProperties())
            swapped = copyProperty(current.state(), swapped, property);
        return new StructureTemplate.StructureBlockInfo(current.pos(), swapped, current.nbt());
    }

    private static <T extends Comparable<T>> BlockState copyProperty(BlockState from, BlockState to, Property<T> property) {
        if (!to.hasProperty(property)) return to;
        return to.setValue(property, from.getValue(property));
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return ModStructures.BLOCK_SWAP;
    }
}
