package com.holybuckets.terraincontrol.core;

import com.holybuckets.foundation.HBUtil;
import com.holybuckets.foundation.event.EventRegistrar;
import com.holybuckets.foundation.event.custom.ServerTickEvent;
import com.holybuckets.foundation.event.custom.TickType;
import com.holybuckets.terraincontrol.worldgen.AetherSkyStructureGuard;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

public class AetherPlayerDimensionManager {

    public static final int SKYLANDS_HEIGHT = 300;
    public static final int CLIMB_PER_SAMPLE = 8;
    public static final int CLIMB_SAMPLES = 3;
    public static final int ARRIVAL_ABOVE_BOTTOM = 16;

    private static final Map<ServerPlayer, int[]> SKYLANDS_BOUND = new HashMap<>();

    public static void init(EventRegistrar reg) {
        reg.registerOnServerTick(TickType.ON_120_TICKS, AetherPlayerDimensionManager::on120Ticks);
        reg.registerOnServerTick(TickType.ON_20_TICKS, AetherPlayerDimensionManager::on20Ticks);
    }

    private static void on120Ticks(ServerTickEvent event)
    {
        Set<ServerPlayer> online = new HashSet<>(HBUtil.PlayerUtil.getAllPlayers());
        SKYLANDS_BOUND.keySet().removeIf(p -> !online.contains(p) || !isSkylandsBound(p));

        for (ServerPlayer player : online) {
            if (isSkylandsBound(player))
                SKYLANDS_BOUND.computeIfAbsent(player, p -> newHistory());
        }
    }

    private static void on20Ticks(ServerTickEvent event)
    {
        Iterator<Map.Entry<ServerPlayer, int[]>> it = SKYLANDS_BOUND.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<ServerPlayer, int[]> entry = it.next();
            ServerPlayer player = entry.getKey();
            if (player.isRemoved() || player.level().dimension() != Level.OVERWORLD) {
                it.remove();
                continue;
            }

            int[] history = entry.getValue();
            System.arraycopy(history, 1, history, 0, history.length - 1);
            history[history.length - 1] = player.getBlockY();

            if (isClimbing(history) && sendToSkylands(player))
                it.remove();
        }
    }

    private static boolean isSkylandsBound(ServerPlayer player) {
        return player.level().dimension() == Level.OVERWORLD && player.getBlockY() > SKYLANDS_HEIGHT;
    }

    private static int[] newHistory() {
        int[] history = new int[CLIMB_SAMPLES];
        Arrays.fill(history, Integer.MIN_VALUE);
        return history;
    }

    private static boolean isClimbing(int[] history) {
        if (history[0] == Integer.MIN_VALUE) return false;
        for (int i = 1; i < history.length; i++) {
            if (history[i] - history[i - 1] < CLIMB_PER_SAMPLE) return false;
        }
        return true;
    }

    private static boolean sendToSkylands(ServerPlayer player)
    {
        ServerLevel aether = player.server.getLevel(AetherSkyStructureGuard.AETHER);
        if (aether == null) return false;
        double y = aether.getMinBuildHeight() + ARRIVAL_ABOVE_BOTTOM;
        player.teleportTo(aether, player.getX(), y, player.getZ(), player.getYRot(), player.getXRot());
        return true;
    }

}
