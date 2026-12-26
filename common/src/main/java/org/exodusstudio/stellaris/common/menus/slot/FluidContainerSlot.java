package org.exodusstudio.stellaris.common.menus.slot;

import com.fej1fun.potentials.capabilities.Capabilities;
import com.fej1fun.potentials.fluid.UniversalFluidStorage;
import dev.architectury.fluid.FluidStack;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.exodusstudio.stellaris.common.fluid.FluidUtil;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;


public class FluidContainerSlot extends Slot {

    private final @Nullable Supplier<Fluid> filledWith;

    public FluidContainerSlot(Container container, int slot, int x, int y) {
        this(container, slot, x, y, null);
    }

    public FluidContainerSlot(Container container, int slot, int x, int y, @Nullable Supplier<Fluid> filledWith) {
        super(container, slot, x, y);
        this.filledWith = filledWith;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return filledWith == null ? accepts(stack) : canBeFilled(stack, filledWith.get());
    }

    public static boolean accepts(ItemStack stack) {
        return Capabilities.Fluid.ITEM.getCapability(stack) != null;
    }

    public static boolean canBeFilled(ItemStack stack, Fluid fluid) {
        UniversalFluidStorage fluidStorage = FluidUtil.getItemFluidStorage(stack);
        if (fluidStorage == null) {
            return false;
        }

        for (int tank = 0; tank < fluidStorage.getTanks(); tank++) {
            FluidStack stored = fluidStorage.getFluidInTank(tank);
            if (stored.isEmpty() || (fluid == Fluids.EMPTY || stored.getFluid().isSame(fluid)) && stored.getAmount() < fluidStorage.getTankCapacity(tank)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }
}
