package org.exodusstudio.stellaris.common.items;

import com.fej1fun.potentials.fluid.ItemFluidStorage;
import com.fej1fun.potentials.fluid.UniversalFluidItemStorage;
import com.fej1fun.potentials.providers.FluidProvider;
import dev.architectury.fluid.FluidStack;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import org.exodusstudio.stellaris.common.fluid.FluidUtil;
import org.exodusstudio.stellaris.common.registries.DataComponentsRegistry;
import org.exodusstudio.stellaris.common.registries.FluidsRegistry;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

public class FluidCellItem extends Item implements FluidProvider.ITEM {
    private final int capacity;

    public FluidCellItem(Properties properties, final int capacity) {
        super(properties);
        this.capacity = capacity;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide()) {
            ItemStack held = player.getItemInHand(hand);
            ItemStack stack = held.copyWithCount(1);
            UniversalFluidItemStorage cellFluidStorage = getFluidTank(stack);
            if (cellFluidStorage != null) {
                FluidStack fluidInCell = cellFluidStorage.getFluidInTank(0);
                if (!fluidInCell.isEmpty()) {
                    ItemStack target = isOxygen(fluidInCell)
                            ? player.getItemBySlot(EquipmentSlot.HEAD)
                            : player.getItemBySlot(EquipmentSlot.CHEST);

                    if (target.getItem() instanceof FluidProvider.ITEM fluidItem) {
                        UniversalFluidItemStorage suitFluidStorage = fluidItem.getFluidTank(target);
                        if (suitFluidStorage != null && suitFluidStorage.isFluidValid(0, fluidInCell)) {
                            if (!FluidUtil.moveFluid(cellFluidStorage, suitFluidStorage, fluidInCell.copy()).isEmpty()) {
                                if (held.getCount() == 1) {
                                    player.setItemInHand(hand, stack);
                                } else {
                                    held.shrink(1);
                                    if (!player.getInventory().add(stack)) {
                                        player.drop(stack, false);
                                    }
                                }
                            }
                            return InteractionResult.SUCCESS;
                        }
                    }
                }
            }
        }

        return super.use(level, player, hand);
    }

    private static boolean isOxygen(FluidStack fluidStack) {
        return fluidStack.getFluid().isSame(FluidsRegistry.OXYGEN_STILL.get())
                || fluidStack.getFluid().isSame(FluidsRegistry.OXYGEN_FLOWING.get());
    }

    public static long getStoredAmount(ItemStack stack, Fluid fluid) {
        if (!(stack.getItem() instanceof FluidCellItem)) {
            return 0;
        }

        FluidStack stored = FluidUtil.readStoredFluid(stack, DataComponentsRegistry.FLUID_LIST.get(), 0);
        return stored.getFluid().isSame(fluid) ? stored.getAmount() : 0;
    }

    public static long drainFromInventory(Player player, int slot, long amount) {
        Inventory inventory = player.getInventory();
        ItemStack cellStack = inventory.getItem(slot);
        ItemStack single = cellStack.copyWithCount(1);
        UniversalFluidItemStorage storage = ((FluidCellItem) single.getItem()).getFluidTank(single);
        if (storage == null) {
            return 0;
        }

        FluidStack stored = storage.getFluidInTank(0);
        long drainedAmount = storage.drain(stored.copyWithAmount(Math.min(amount, stored.getAmount())), false).getAmount();
        ItemStack drained = storage.getContainer().copy();
        if (cellStack.getCount() == 1) {
            inventory.setItem(slot, drained);
        } else {
            cellStack.shrink(1);
            if (!inventory.add(drained)) {
                player.drop(drained, false);
            }
        }
        return drainedAmount;
    }

    @Override
    public @Nullable UniversalFluidItemStorage getFluidTank(@NotNull ItemStack stack) {
        return new ItemFluidStorage(DataComponentsRegistry.FLUID_LIST.get(), stack, 1, capacity);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder, TooltipFlag flag) {
        FluidStack fluidStack = FluidUtil.readStoredFluid(stack, DataComponentsRegistry.FLUID_LIST.get(), 0);
        if (!fluidStack.isEmpty()) {
            tooltipAdder.accept(Component.translatable("tooltip.item.stellaris.fluid_cell.content",
                    fluidStack.getName(), fluidStack.getAmount(), capacity));
        } else {
            tooltipAdder.accept(Component.translatable("tooltip.item.stellaris.fluid_cell.empty",
                    Component.translatable("fluid.stellaris.empty"), capacity));
        }
    }
}
