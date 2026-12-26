package org.exodusstudio.stellaris.common.items;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import org.exodusstudio.stellaris.common.entities.projectiles.BiofluxProjectile;
import org.exodusstudio.stellaris.common.registries.DataComponentsRegistry;
import org.exodusstudio.stellaris.common.registries.FluidsRegistry;

import java.util.List;
import java.util.function.Consumer;

public class BiofluxGunItem extends Item {

    public static final List<Integer> SHOT_SIZES = List.of(50, 100, 250, 500);

    private static final int DEFAULT_SHOT_SIZE = 100;
    private static final int COOLDOWN = 10;
    private static final float SHOT_VELOCITY = 1.5F;

    public BiofluxGunItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack gun = player.getItemInHand(hand);
        int amount = player.hasInfiniteMaterials() ? getShotSize(gun) : (int) Math.min(getShotSize(gun), getAvailableBioflux(player));

        if (amount <= 0) {
            if (!level.isClientSide()) {
                player.sendOverlayMessage(Component.translatable("message.stellaris.bioflux_gun.empty").withStyle(ChatFormatting.RED));
            }
            return InteractionResult.FAIL;
        }

        if (level instanceof ServerLevel serverLevel) {
            if (!player.hasInfiniteMaterials()) {
                consumeBioflux(player, amount);
            }

            Projectile.spawnProjectileFromRotation((l, shooter, stack) -> new BiofluxProjectile(l, shooter, amount), serverLevel, gun, player, 0.0F, SHOT_VELOCITY, 1.0F);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.LLAMA_SPIT, SoundSource.PLAYERS, 1.0F, 1.2F - amount / 1000.0F);
            player.awardStat(Stats.ITEM_USED.get(this));
        }

        player.getCooldowns().addCooldown(gun, COOLDOWN);
        return InteractionResult.SUCCESS;
    }

    public static int getShotSize(ItemStack gun) {
        int size = gun.getOrDefault(DataComponentsRegistry.BIOFLUX_SHOT_SIZE.get(), DEFAULT_SHOT_SIZE);
        return SHOT_SIZES.contains(size) ? size : DEFAULT_SHOT_SIZE;
    }

    public static void switchShotSize(Player player) {
        ItemStack gun = player.getMainHandItem().getItem() instanceof BiofluxGunItem ? player.getMainHandItem() : player.getOffhandItem();
        if (!(gun.getItem() instanceof BiofluxGunItem)) {
            return;
        }

        int next = SHOT_SIZES.get((SHOT_SIZES.indexOf(getShotSize(gun)) + 1) % SHOT_SIZES.size());
        gun.set(DataComponentsRegistry.BIOFLUX_SHOT_SIZE.get(), next);
        player.sendOverlayMessage(Component.translatable("message.stellaris.bioflux_gun.shot_size", next).withStyle(ChatFormatting.GREEN));
    }

    private static long getAvailableBioflux(Player player) {
        Inventory inventory = player.getInventory();
        long available = 0;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            available += FluidCellItem.getStoredAmount(stack, FluidsRegistry.BIOFLUX_STILL.get()) * stack.getCount();
        }
        return available;
    }

    private static void consumeBioflux(Player player, long amount) {
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize() && amount > 0; slot++) {
            while (amount > 0 && FluidCellItem.getStoredAmount(inventory.getItem(slot), FluidsRegistry.BIOFLUX_STILL.get()) > 0) {
                long drained = FluidCellItem.drainFromInventory(player, slot, amount);
                if (drained <= 0) {
                    break;
                }
                amount -= drained;
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder, TooltipFlag flag) {
        tooltipAdder.accept(Component.translatable("tooltip.item.stellaris.bioflux_gun.ammo").withStyle(ChatFormatting.GRAY));
        tooltipAdder.accept(Component.translatable("tooltip.item.stellaris.bioflux_gun.shot_size", getShotSize(stack)).withStyle(ChatFormatting.GREEN));
        tooltipAdder.accept(Component.translatable("tooltip.item.stellaris.bioflux_gun.switch", Component.keybind("key.stellaris.bioflux_shot_size")).withStyle(ChatFormatting.GRAY));
    }
}
