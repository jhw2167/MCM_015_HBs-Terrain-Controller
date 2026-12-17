package com.holybuckets.terraincontrol.worldgen;

import com.holybuckets.foundation.GeneralConfig;
import com.holybuckets.foundation.HBUtil;
import java.util.Set;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;

public final class AetherSkyStructureGuard {

    public static final ResourceKey<Level> AETHER =
        ResourceKey.create(Registries.DIMENSION, new ResourceLocation("aether", "the_aether"));
    public static final Set<String> SKY_STRUCTURE_NAMESPACES = Set.of("skyarena", "skyvillages");
    public static final double ISLAND_MASK_LAND_THRESHOLD = 0.45;
    public static final double ISLAND_MASK_CLEARANCE = 0.6;

    private AetherSkyStructureGuard() {}

    public static boolean isTooCloseToLand(Structure structure, StructureStart start)
    {
        if (start == null || !start.isValid()) return false;
        ResourceLocation id = HBUtil.LevelUtil.toStructureResourceLocation(structure);
        if (id == null || !SKY_STRUCTURE_NAMESPACES.contains(id.getNamespace())) return false;

        if (GeneralConfig.OVERWORLD == null) return false;
        ServerLevel aether = GeneralConfig.OVERWORLD.getServer().getLevel(AETHER);
        if (aether == null) return false;

        ChunkPos pos = start.getChunkPos();
        DensityFunction islandMask = aether.getChunkSource().randomState().router().continents();
        double mask = islandMask.compute(
            new DensityFunction.SinglePointContext(pos.getMiddleBlockX(), 0, pos.getMiddleBlockZ()));
        return mask > ISLAND_MASK_LAND_THRESHOLD - ISLAND_MASK_CLEARANCE;
    }
}
