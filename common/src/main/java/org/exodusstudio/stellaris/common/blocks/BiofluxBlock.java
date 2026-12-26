package org.exodusstudio.stellaris.common.blocks;

import dev.architectury.core.block.ArchitecturyLiquidBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;

import java.util.function.Supplier;

public class BiofluxBlock extends ArchitecturyLiquidBlock {

    private static final int NAUSEA_DURATION = 20 * 10;
    private static final int NAUSEA_REFRESH_THRESHOLD = 20 * 5;

    public BiofluxBlock(Supplier<? extends FlowingFluid> fluid, Properties properties) {
        super(fluid, properties);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier, boolean isPrecise) {
        super.entityInside(state, level, pos, entity, effectApplier, isPrecise);
        if (!level.isClientSide() && entity instanceof Player player) {
            MobEffectInstance nausea = player.getEffect(MobEffects.NAUSEA);
            if (nausea == null || nausea.endsWithin(NAUSEA_REFRESH_THRESHOLD)) {
                player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, NAUSEA_DURATION, 0));
            }
        }
    }
}
