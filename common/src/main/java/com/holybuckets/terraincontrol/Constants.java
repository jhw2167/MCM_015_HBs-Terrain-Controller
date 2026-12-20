package com.holybuckets.terraincontrol;

import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Constants {

	public static final String MOD_ID = "hbs_terrain_control";
	public static final String MOD_NAME = "HBs Terrain Control";
	public static final Logger LOG = LoggerFactory.getLogger(MOD_NAME);

	public static final ResourceLocation VANILLA_PANORAMA = new ResourceLocation("textures/gui/title/background/panorama");
	public static final ResourceLocation FIERCE_PANORAMA = new ResourceLocation(MOD_ID, "textures/gui/title/background/something_fierce_panorama");
}