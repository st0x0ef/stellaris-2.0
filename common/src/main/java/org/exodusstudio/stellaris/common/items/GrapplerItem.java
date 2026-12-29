package org.exodusstudio.stellaris.common.items;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.exodusstudio.stellaris.Stellaris;
import org.exodusstudio.stellaris.common.entities.projectiles.GrapplerHook;

import java.util.function.Consumer;

public class GrapplerItem extends Item {

    private static final int COOLDOWN = 10;
    private static final float HOOK_VELOCITY = 3.0F;

    public GrapplerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack grappler = player.getItemInHand(hand);
        if (hasActiveHook(level, player)) {
            return InteractionResult.FAIL;
        }

        if (level instanceof ServerLevel serverLevel) {
            Vec3 look = player.getLookAngle();
            Projectile.spawnProjectileUsingShoot((l, shooter, stack) -> new GrapplerHook(l, shooter), serverLevel, grappler, player, look.x, look.y, look.z, HOOK_VELOCITY, 0.0F);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.CROSSBOW_SHOOT, SoundSource.PLAYERS, 1.0F, 1.4F);
            player.awardStat(Stats.ITEM_USED.get(this));
        }

        player.getCooldowns().addCooldown(grappler, COOLDOWN);
        return InteractionResult.CONSUME;
    }

    public static boolean isHolding(Player player) {
        return player.getMainHandItem().getItem() instanceof GrapplerItem || player.getOffhandItem().getItem() instanceof GrapplerItem;
    }

    public static int getHoldingSide(Player player) {
        HumanoidArm arm = player.getMainHandItem().getItem() instanceof GrapplerItem ? player.getMainArm() : player.getMainArm().getOpposite();
        return arm == HumanoidArm.RIGHT ? 1 : -1;
    }

    public static Vec3 getMuzzlePosition(Player player, float partialTick) {
        float bodyRotation = Mth.lerp(partialTick, player.yBodyRotO, player.yBodyRot) * Mth.DEG_TO_RAD;
        double sin = Mth.sin(bodyRotation);
        double cos = Mth.cos(bodyRotation);
        double right = getHoldingSide(player) * 0.35D * player.getScale();
        double forward = 0.8D * player.getScale();
        double down = 0.45D * player.getScale() + (player.isCrouching() ? 0.1875D : 0.0D);
        return player.getEyePosition(partialTick).add(-cos * right - sin * forward, -down, -sin * right + cos * forward);
    }

    private static boolean hasActiveHook(Level level, Player player) {
        return !level.getEntitiesOfClass(GrapplerHook.class, player.getBoundingBox().inflate(Stellaris.CONFIG.grapplerConfig.grapplerMaxDistance), hook -> hook.getOwner() == player).isEmpty();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder, TooltipFlag flag) {
        tooltipAdder.accept(Component.translatable("tooltip.item.stellaris.grappler.block").withStyle(ChatFormatting.GRAY));
        tooltipAdder.accept(Component.translatable("tooltip.item.stellaris.grappler.mob").withStyle(ChatFormatting.GRAY));
        tooltipAdder.accept(Component.translatable("tooltip.item.stellaris.grappler.release", Component.keybind("key.sneak")).withStyle(ChatFormatting.GREEN));
    }
}
