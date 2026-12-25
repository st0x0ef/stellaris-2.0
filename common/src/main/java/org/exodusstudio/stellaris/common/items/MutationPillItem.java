package org.exodusstudio.stellaris.common.items;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import org.exodusstudio.stellaris.common.radiation.MutationState;
import org.exodusstudio.stellaris.common.registries.EffectsRegistry;
import org.exodusstudio.stellaris.common.utils.RadiationUtils;

import java.util.function.Consumer;

public class MutationPillItem extends Item {

    private float progressToRemove;

    public MutationPillItem(float progressToRemove, Properties properties) {
        super(properties);
        this.progressToRemove = progressToRemove;

        if(progressToRemove < 0.0f) {
            this.progressToRemove = 0.0f;
        }
        if(progressToRemove > 1.0f) {
            this.progressToRemove = 1.0f;
        }
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {

        removeProgress(player);
        player.getItemInHand(hand).shrink(1);

        return super.use(level, player, hand);
    }

    public InteractionResult interactLivingEntity(final ItemStack itemStack, final Player player, final LivingEntity target, final InteractionHand type) {

        removeProgress(target);
        itemStack.shrink(1);

        return InteractionResult.PASS;
    }


    public void removeProgress(Entity entity) {

        if(entity instanceof LivingEntity livingEntity) {
            if(livingEntity.hasEffect(EffectsRegistry.getHolder(EffectsRegistry.MUTATION))) {
                livingEntity.removeEffect(EffectsRegistry.getHolder(EffectsRegistry.MUTATION));
            }
        }

        MutationState mutationState = RadiationUtils.getMutationStateForEntity(entity);
        mutationState = mutationState.advance(-progressToRemove);
        entity.stellaris$saveDataAttachments(MutationState.ID, mutationState);
    }

    @Override
    public void appendHoverText(ItemStack itemStack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag tooltipFlag) {

        int percentage = (int)(progressToRemove * 100);

        builder.accept(Component.translatable("tooltip.item.stellaris.serum", percentage).withStyle(ChatFormatting.GRAY));
    }
}
