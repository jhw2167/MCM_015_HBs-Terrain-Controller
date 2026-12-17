package com.holybuckets.terraincontrol.worldgen.structure;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pools.JigsawJunction;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;

public class ThemedJigsawStructure extends Structure {

    public static final String PROCESSORS_KEY = "processors";
    public static final String NESTED_ELEMENTS_KEY = "elements";

    public static final Codec<ThemedJigsawStructure> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        settingsCodec(instance),
        StructureTemplatePool.CODEC.fieldOf("start_pool").forGetter(structure -> structure.startPool),
        ResourceLocation.CODEC.optionalFieldOf("start_jigsaw_name").forGetter(structure -> structure.startJigsawName),
        Codec.intRange(0, 20).fieldOf("size").forGetter(structure -> structure.maxDepth),
        HeightProvider.CODEC.fieldOf("start_height").forGetter(structure -> structure.startHeight),
        Codec.BOOL.fieldOf("use_expansion_hack").forGetter(structure -> structure.useExpansionHack),
        Heightmap.Types.CODEC.optionalFieldOf("project_start_to_heightmap").forGetter(structure -> structure.projectStartToHeightmap),
        Codec.intRange(1, 128).fieldOf("max_distance_from_center").forGetter(structure -> structure.maxDistanceFromCenter),
        StructureProcessorType.LIST_CODEC.fieldOf("theme_processors").forGetter(structure -> structure.themeProcessors)
    ).apply(instance, ThemedJigsawStructure::new));

    private final Holder<StructureTemplatePool> startPool;
    private final Optional<ResourceLocation> startJigsawName;
    private final int maxDepth;
    private final HeightProvider startHeight;
    private final boolean useExpansionHack;
    private final Optional<Heightmap.Types> projectStartToHeightmap;
    private final int maxDistanceFromCenter;
    private final Holder<StructureProcessorList> themeProcessors;

    public ThemedJigsawStructure(StructureSettings settings, Holder<StructureTemplatePool> startPool,
                                 Optional<ResourceLocation> startJigsawName, int maxDepth, HeightProvider startHeight,
                                 boolean useExpansionHack, Optional<Heightmap.Types> projectStartToHeightmap,
                                 int maxDistanceFromCenter, Holder<StructureProcessorList> themeProcessors) {
        super(settings);
        this.startPool = startPool;
        this.startJigsawName = startJigsawName;
        this.maxDepth = maxDepth;
        this.startHeight = startHeight;
        this.useExpansionHack = useExpansionHack;
        this.projectStartToHeightmap = projectStartToHeightmap;
        this.maxDistanceFromCenter = maxDistanceFromCenter;
        this.themeProcessors = themeProcessors;
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        ChunkPos chunkPos = context.chunkPos();
        int y = startHeight.sample(context.random(),
            new WorldGenerationContext(context.chunkGenerator(), context.heightAccessor()));
        BlockPos start = new BlockPos(chunkPos.getMinBlockX(), y, chunkPos.getMinBlockZ());

        Optional<GenerationStub> plain = JigsawPlacement.addPieces(context, startPool, startJigsawName, maxDepth,
            start, useExpansionHack, projectStartToHeightmap, maxDistanceFromCenter);

        return plain.map(stub -> new GenerationStub(stub.position(), builder -> {
            for (StructurePiece piece : stub.getPiecesBuilder().build().pieces())
                builder.addPiece(themedPiece(piece, context));
        }));
    }

    private StructurePiece themedPiece(StructurePiece piece, GenerationContext context) {
        if (!(piece instanceof PoolElementStructurePiece poolPiece)) return piece;

        StructurePoolElement element = themedElement(poolPiece.getElement(), context.registryAccess());
        PoolElementStructurePiece themed = new PoolElementStructurePiece(context.structureTemplateManager(), element,
            poolPiece.getPosition(), poolPiece.getGroundLevelDelta(), poolPiece.getRotation(), poolPiece.getBoundingBox());
        for (JigsawJunction junction : poolPiece.getJunctions())
            themed.addJunction(junction);
        return themed;
    }

    private StructurePoolElement themedElement(StructurePoolElement element, RegistryAccess registryAccess) {
        RegistryOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, registryAccess);
        JsonElement json = StructurePoolElement.CODEC.encodeStart(ops, element).result().orElse(null);
        if (json == null || !json.isJsonObject()) return element;
        if (!appendTheme(json.getAsJsonObject(), ops)) return element;
        return StructurePoolElement.CODEC.parse(ops, json).result().orElse(element);
    }

    private boolean appendTheme(JsonObject element, RegistryOps<JsonElement> ops) {
        boolean changed = false;
        if (element.has(NESTED_ELEMENTS_KEY) && element.get(NESTED_ELEMENTS_KEY).isJsonArray()) {
            for (JsonElement nested : element.getAsJsonArray(NESTED_ELEMENTS_KEY))
                if (nested.isJsonObject() && appendTheme(nested.getAsJsonObject(), ops)) changed = true;
        }
        if (!element.has(PROCESSORS_KEY)) return changed;

        Holder<StructureProcessorList> existing =
            StructureProcessorType.LIST_CODEC.parse(ops, element.get(PROCESSORS_KEY)).result().orElse(null);
        if (existing == null) return changed;

        List<StructureProcessor> combined = new ArrayList<>(existing.value().list());
        combined.addAll(themeProcessors.value().list());
        JsonElement encoded = StructureProcessorType.LIST_CODEC
            .encodeStart(ops, Holder.direct(new StructureProcessorList(combined))).result().orElse(null);
        if (encoded == null) return changed;

        element.add(PROCESSORS_KEY, encoded);
        return true;
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.THEMED_JIGSAW;
    }
}
