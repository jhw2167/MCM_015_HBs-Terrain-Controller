package com.holybuckets.terraincontrol.core;

import com.holybuckets.foundation.HBUtil;
import com.holybuckets.terraincontrol.core.CustomCaveFeatureManager.CaveFeatureType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;

import java.util.*;

import static com.holybuckets.terraincontrol.core.CustomCaveFeatureManager.CAVE_NAMESPACE;

final class CaveFeatureConstants {

    private CaveFeatureConstants() {}

    static final float ANY_FEATURE_CHANCE = 0.33f;
    static final float SURFACE_FEATURE_CHANCE = 1;// 0.33f;
    static final float DEEP_FEATURE_CHANCE = 1; //0.33f;
    static final float ANCIENT_FEATURE_CHANCE = 1; //0.25f;
    static final float ORE_FEATURE_CHANCE = 1; //0.5f;
    static final float RUBBLE_FEATURE_CHANCE = 1; //0.6f;
    static final float MONSTER_ROOM_FEATURE_CHANCE = 1; //0.2f;

    static final Map<CaveFeatureType, Float> FEATURE_WEIGHTS = Map.of(
        CaveFeatureType.ANCIENT, ANCIENT_FEATURE_CHANCE,
        CaveFeatureType.ORE, ORE_FEATURE_CHANCE,
        CaveFeatureType.RUBBLE, RUBBLE_FEATURE_CHANCE,
        CaveFeatureType.MONSTER_ROOM, MONSTER_ROOM_FEATURE_CHANCE
    );

    static final List<CaveFeatureType> ALL_TYPES = List.of(CaveFeatureType.values());
    static final List<CaveFeatureType> ALL_SURFACE = List.of(CaveFeatureType.ANCIENT, CaveFeatureType.RUBBLE, CaveFeatureType.MONSTER_ROOM);
    static final Map<String, List<CaveFeatureType>> MARKER_FEATURE_NAMES = Map.of(
        "white", ALL_TYPES,
        "brown", ALL_SURFACE,
        "pink", ALL_SURFACE,
        "black", List.of(CaveFeatureType.ANCIENT, CaveFeatureType.ORE, CaveFeatureType.MONSTER_ROOM),
        "yellow", List.of(CaveFeatureType.ANCIENT),
        "orange", List.of(CaveFeatureType.RUBBLE),
        "red", List.of(CaveFeatureType.MONSTER_ROOM),
        "lime", List.of(CaveFeatureType.ORE)
    );
    static final Map<String, Float> MARKER_CHANCE_NAMES = Map.of(
        "white", ANY_FEATURE_CHANCE,
        "brown", SURFACE_FEATURE_CHANCE,
        "pink", SURFACE_FEATURE_CHANCE,
        "black", DEEP_FEATURE_CHANCE,
        "yellow", ANCIENT_FEATURE_CHANCE,
        "orange", RUBBLE_FEATURE_CHANCE,
        "red", MONSTER_ROOM_FEATURE_CHANCE,
        "lime", ORE_FEATURE_CHANCE
    );

    static final Map<CaveFeatureType, List<ResourceLocation>> FEATURE_TEMPLATES = Map.of(
        CaveFeatureType.ANCIENT, ids("features/ancient/", "ancient_altar", "ancient_camp", "ancient_cave_drawings",
            "ancient_den_1", "ancient_den_2", "ancient_scrap", "ancient_witch_camp"),
        CaveFeatureType.RUBBLE, ids("features/cave_rubble/", "badlands_rubble_1", "badlands_rubble_2", "burried_rubble_1",
            "burried_rubble_2", "cave_rubble_1", "cave_rubble_2", "cobweb_rubble_1", "cobweb_rubble_2", "desert_rubble_1",
            "desert_rubble_2", "hard_rubble_1", "hard_rubble_2", "jungle_rubble_1", "jungle_rubble_2", "spring_rubble_1",
            "spring_rubble_2", "wooden_rubble_1", "wooden_rubble_2"),
        CaveFeatureType.MONSTER_ROOM, ids("features/monster_room/", "monster_room_1", "monster_room_2", "monster_room_3",
            "monster_room_4"),
        CaveFeatureType.ORE, List.of()
    );

    static final Map<CaveFeatureType, Integer> FEATURE_SINK = Map.of(
        CaveFeatureType.ANCIENT, 1,
        CaveFeatureType.RUBBLE, 1,
        CaveFeatureType.MONSTER_ROOM, 0,
        CaveFeatureType.ORE, 1
    );

    static final Map<ResourceLocation, Rotation> FEATURE_FRONT_ROTATION = new HashMap<>();

    static final Map<Direction, Rotation> FACING_ROTATION = new EnumMap<>(Map.of(
        Direction.SOUTH, Rotation.NONE,
        Direction.WEST, Rotation.CLOCKWISE_90,
        Direction.NORTH, Rotation.CLOCKWISE_180,
        Direction.EAST, Rotation.COUNTERCLOCKWISE_90
    ));

    static final Map<CaveFeatureType, Float> FEATURE_CHEST_CHANCE = Map.of(
        CaveFeatureType.ANCIENT, 1f,
        CaveFeatureType.MONSTER_ROOM, 1f,
        CaveFeatureType.RUBBLE, 0.5f,
        CaveFeatureType.ORE, 0f
    );

    static final Map<CaveFeatureType, Vec3i> FEATURE_CHEST_BASE_OFFSET = Map.of(
        CaveFeatureType.ANCIENT, new Vec3i(2, 0, -2),
        CaveFeatureType.MONSTER_ROOM, new Vec3i(2, 1, -2),
        CaveFeatureType.RUBBLE, new Vec3i(1, 0, 1)
    );

    static final Map<CaveFeatureType, Map<Direction, Vec3i>> FEATURE_CHEST_OFFSET = buildChestOffsets();

    static final String ORE_FEATURE_SHAPE = "MOUND";
    static final HBUtil.TripleInt ORE_FEATURE_VOLUME = new HBUtil.TripleInt(5, 4, 5);
    static final float ORE_FEATURE_DENSITY = 0.7f;
    static final List<Block> ORE_FEATURE_BLOCKS = List.of(Blocks.COPPER_ORE, Blocks.IRON_ORE, Blocks.COAL_ORE);
    static final Map<Block, Block> DEEPSLATE_ORES = Map.of(
        Blocks.COPPER_ORE, Blocks.DEEPSLATE_COPPER_ORE,
        Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE,
        Blocks.COAL_ORE, Blocks.DEEPSLATE_COAL_ORE
    );

    static final Map<String, List<String>> FEATURE_BIOME_WHITELIST_NAMES = new HashMap<>();
    static final Map<String, List<String>> FEATURE_BIOME_BLACKLIST_NAMES = new HashMap<>();
    static {
        List<String> desertAndBadlands = List.of("#hbs_terrain_control:has_structure/rubble_badlands", "#hbs_terrain_control:has_structure/rubble_desert");
        FEATURE_BIOME_WHITELIST_NAMES.put(CAVE_NAMESPACE + ":features/cave_rubble/badlands_rubble_1", desertAndBadlands);
        FEATURE_BIOME_WHITELIST_NAMES.put(CAVE_NAMESPACE + ":features/cave_rubble/badlands_rubble_2", desertAndBadlands);
    }

    private static Map<CaveFeatureType, Map<Direction, Vec3i>> buildChestOffsets()
    {
        Map<CaveFeatureType, Map<Direction, Vec3i>> offsets = new EnumMap<>(CaveFeatureType.class);
        for (Map.Entry<CaveFeatureType, Vec3i> e : FEATURE_CHEST_BASE_OFFSET.entrySet())
        {
            BlockPos base = new BlockPos(e.getValue());
            Map<Direction, Vec3i> byFacing = new EnumMap<>(Direction.class);
            for (Map.Entry<Direction, Rotation> r : FACING_ROTATION.entrySet())
                byFacing.put(r.getKey(), base.rotate(r.getValue()));
            offsets.put(e.getKey(), Collections.unmodifiableMap(byFacing));
        }
        return Collections.unmodifiableMap(offsets);
    }

    private static List<ResourceLocation> ids(String prefix, String... names) {
        List<ResourceLocation> list = new ArrayList<>();
        for (String n : names) list.add(new ResourceLocation(CAVE_NAMESPACE, prefix + n));
        return List.copyOf(list);
    }

}
