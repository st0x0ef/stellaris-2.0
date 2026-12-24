package org.exodusstudio.stellaris.common.fluid;

import com.fej1fun.potentials.fluid.BaseFluidStorage;
import dev.architectury.fluid.FluidStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public abstract class MultipleFluidStorage extends BaseFluidStorage {

    public MultipleFluidStorage(int tanks, long capacity, long maxFill, long maxDrain) {
        super(tanks, capacity, maxFill, maxDrain);
    }

    public MultipleFluidStorage(int tanks, long capacity) {
        super(tanks, capacity);
    }

    @Override
    public void setFluidInTank(int tank, FluidStack stack) {
        super.setFluidInTank(tank, stack);
        onChange(tank);
    }

    public void save(ValueOutput output, String name) {
        for (int i = 0; i < getTanks(); i++) {
            FluidStack stack = getFluidInTank(i);
            if (!stack.isEmpty()) {
                output.store(name + "-tank-" + i, FluidStack.CODEC, stack);
            }
        }
    }

    public void load(ValueInput input, String name) {
        for (int i = 0; i < getTanks(); i++) {
            final int tank = i;
            input.read(name + "-tank-" + i, FluidStack.CODEC).ifPresent(stack -> setFluidInTank(tank, stack));
        }
    }


    public boolean isEmpty() {
        for (FluidStack stack : this) {
            if (!stack.isEmpty()) {
                return false;
            }
        }

        return true;
    }

    protected abstract void onChange(int tank);
}
