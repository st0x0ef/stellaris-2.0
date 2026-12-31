package org.exodusstudio.stellaris.client.overlays;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.Holder;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import org.exodusstudio.stellaris.common.effects.SandStormEffect;
import org.exodusstudio.stellaris.common.registries.EffectsRegistry;

public class SandstormOverlay {

    private static int OVERLAY_TIME = 0;

    private static boolean hadEffectLastTick = false;

    private static final int BLUR_THRESHOLD = 10 * 20; //10 seconds



    public static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {

        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        Holder<MobEffect> sandStorm = EffectsRegistry.getHolder(EffectsRegistry.SANDSTORM);

        if (player.hasEffect(sandStorm)) {
            hadEffectLastTick = true;
            MobEffectInstance instance = player.getEffect(sandStorm);

            float alpha = instance.getBlendFactor(player, deltaTracker.getGameTimeDeltaPartialTick(true));
            OVERLAY_TIME += 1;
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SandStormEffect.SANDSTORM_OVERLAY, 0, 0, graphics.guiWidth(), graphics.guiHeight(), alpha);

        } else {
            hadEffectLastTick = false;
        }


        //If the overlay is being rendered for more than 10 seconds
        int alphaValue = Mth.clamp( (int) ((OVERLAY_TIME - BLUR_THRESHOLD) * 0.5f) , 0, 255);
        int color = ARGB.color(alphaValue, 192, 138, 98);
        graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(), color);

        if(!hadEffectLastTick && OVERLAY_TIME > 0) {
            OVERLAY_TIME -= 10;
        }
    }

}
