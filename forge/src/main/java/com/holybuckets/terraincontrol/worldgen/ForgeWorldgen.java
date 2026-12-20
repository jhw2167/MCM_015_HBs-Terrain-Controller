package com.holybuckets.terraincontrol.worldgen;

import com.holybuckets.terraincontrol.Constants;
import com.holybuckets.terraincontrol.worldgen.carver.ModCarvers;
import com.holybuckets.terraincontrol.worldgen.carver.PitCarverConfiguration;
import com.holybuckets.terraincontrol.worldgen.carver.WeightedCaveConfig;
import com.holybuckets.terraincontrol.worldgen.structure.BlockSwapProcessor;
import com.holybuckets.terraincontrol.worldgen.structure.ModStructures;
import com.holybuckets.terraincontrol.worldgen.structure.ThemedJigsawStructure;
import com.mojang.serialization.Codec;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.level.levelgen.carver.WorldCarver;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ForgeWorldgen {

    private static final DeferredRegister<WorldCarver<?>> CARVERS =
        DeferredRegister.create(ForgeRegistries.WORLD_CARVERS, TerrainControlWorldgen.MOD_ID);
    private static final DeferredRegister<Codec<? extends BiomeModifier>> BIOME_MODIFIERS =
        DeferredRegister.create(ForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, TerrainControlWorldgen.MOD_ID);
    private static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
        DeferredRegister.create(Registries.STRUCTURE_TYPE, TerrainControlWorldgen.MOD_ID);
    private static final DeferredRegister<StructureProcessorType<?>> STRUCTURE_PROCESSORS =
        DeferredRegister.create(Registries.STRUCTURE_PROCESSOR, TerrainControlWorldgen.MOD_ID);

    public static final RegistryObject<WorldCarver<WeightedCaveConfig>> WEIGHTED_CAVE =
        CARVERS.register(ModCarvers.WEIGHTED_CAVE_ID.getPath(), () -> ModCarvers.WEIGHTED_CAVE);
    public static final RegistryObject<WorldCarver<PitCarverConfiguration>> PIT =
        CARVERS.register(ModCarvers.PIT_ID.getPath(), () -> ModCarvers.PIT);
    public static final RegistryObject<Codec<AddCarversBiomeModifier>> ADD_CARVERS =
        BIOME_MODIFIERS.register("add_carvers", () -> AddCarversBiomeModifier.CODEC);
    public static final RegistryObject<StructureType<ThemedJigsawStructure>> THEMED_JIGSAW =
        STRUCTURE_TYPES.register(ModStructures.THEMED_JIGSAW_ID.getPath(), () -> ModStructures.THEMED_JIGSAW);
    public static final RegistryObject<StructureProcessorType<BlockSwapProcessor>> BLOCK_SWAP =
        STRUCTURE_PROCESSORS.register(ModStructures.BLOCK_SWAP_ID.getPath(), () -> ModStructures.BLOCK_SWAP);

    public static final List<ResourceLocation> REMOVED_OVERWORLD_REGIONS = List.of(
        new ResourceLocation("flying_stuff", "overworld"));

    private ForgeWorldgen() {
    }

    public static void register(IEventBus modBus) {
        CARVERS.register(modBus);
        BIOME_MODIFIERS.register(modBus);
        STRUCTURE_TYPES.register(modBus);
        STRUCTURE_PROCESSORS.register(modBus);
        modBus.addListener(ForgeWorldgen::onAddPackFinders);
        modBus.addListener(ForgeWorldgen::onLoadComplete);
    }

    private static void onLoadComplete(FMLLoadCompleteEvent event) {
        if (!ModList.get().isLoaded("terrablender")) {
            return;
        }
        event.enqueueWork(ForgeWorldgen::removeOverworldRegions);
    }

    private static void removeOverworldRegions() {
        try {
            Class<?> regionType = Class.forName("terrablender.api.RegionType");
            Object overworld = regionType.getField("OVERWORLD").get(null);
            var remove = Class.forName("terrablender.api.Regions")
                .getMethod("remove", regionType, ResourceLocation.class);
            for (ResourceLocation region : REMOVED_OVERWORLD_REGIONS) {
                remove.invoke(null, overworld, region);
                Constants.LOG.info("Removed TerraBlender overworld region {}", region);
            }
        } catch (ReflectiveOperationException e) {
            Constants.LOG.error("Failed to remove TerraBlender overworld regions", e);
        }
    }

    private static void onAddPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.SERVER_DATA) {
            return;
        }
        Path root = ModList.get().getModFileById(TerrainControlWorldgen.MOD_ID).getFile()
            .findResource(TerrainControlWorldgen.OVERRIDE_PACK_PATH);
        Pack.ResourcesSupplier resources = name -> new PathPackResources(name, root, true);
        Pack.Info info = Pack.readPackInfo(TerrainControlWorldgen.OVERRIDE_PACK_NAME, resources);
        if (info == null) {
            return;
        }
        Pack pack = Pack.create(
            "builtin/" + TerrainControlWorldgen.OVERRIDE_PACK_NAME,
            Component.literal("HBs Terrain Control Overrides"),
            true,
            resources,
            info,
            PackType.SERVER_DATA,
            Pack.Position.TOP,
            true,
            PackSource.BUILT_IN);
        event.addRepositorySource(consumer -> consumer.accept(pack));
    }
}
