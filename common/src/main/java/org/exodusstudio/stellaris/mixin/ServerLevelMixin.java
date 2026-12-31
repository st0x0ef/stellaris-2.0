package org.exodusstudio.stellaris.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import org.exodusstudio.stellaris.common.world.attribute.EnvironmentAttributesRegistry;
import org.exodusstudio.stellaris.common.world.attribute.ThunderAttribute;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
public class ServerLevelMixin {

    @Inject(at = @At(value = "HEAD"), method = "tickChunk")
    public void stellaris$customThunder(LevelChunk chunk, int randomTickSpeed, CallbackInfo ci) {
        ServerLevel level = (ServerLevel) (Object) this;

        ThunderAttribute thunderAttribute = level.environmentAttributes().getValue(
                EnvironmentAttributesRegistry.CUSTOM_THUNDER.get(),
                chunk.getPos().getWorldPosition()
        );

        if(thunderAttribute != null) {
            thunderAttribute.tickChunk(level, chunk);
        }

    }


}
