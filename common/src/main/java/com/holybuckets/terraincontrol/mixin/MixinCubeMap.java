package com.holybuckets.terraincontrol.mixin;

import com.holybuckets.terraincontrol.Constants;
import net.minecraft.client.renderer.CubeMap;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CubeMap.class)
public class MixinCubeMap {

    @Shadow @Final private ResourceLocation[] images;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void hbs_terrain_control$useFiercePanorama(ResourceLocation base, CallbackInfo ci) {
        if (!Constants.VANILLA_PANORAMA.equals(base)) return;
        ResourceLocation fierce = Constants.FIERCE_PANORAMA;
        for (int i = 0; i < images.length; i++) {
            images[i] = new ResourceLocation(fierce.getNamespace(), fierce.getPath() + "_" + i + ".png");
        }
    }
}
