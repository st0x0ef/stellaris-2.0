package org.exodusstudio.stellaris.common.blocks.entities;

import com.fej1fun.potentials.components.FluidAmountMapDataComponent;
import com.fej1fun.potentials.providers.FluidProvider;
import dev.architectury.networking.NetworkManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.exodusstudio.stellaris.common.blocks.FluidTankBlock;
import org.exodusstudio.stellaris.common.blocks.entities.machines.base.TickingBlockEntity;
import org.exodusstudio.stellaris.common.fluid.FluidUtil;
import org.exodusstudio.stellaris.common.fluid.SingleFluidStorage;
import org.exodusstudio.stellaris.common.menus.FluidTankMenu;
import org.exodusstudio.stellaris.common.menus.slot.FluidContainerSlot;
import org.exodusstudio.stellaris.common.network.packets.SyncFluidPacketWithoutDirection;
import org.exodusstudio.stellaris.common.registries.BlockEntitiesRegistry;
import org.exodusstudio.stellaris.common.utils.Utils;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class FluidTankBlockEntity extends BaseContainerBlockEntity implements FluidProvider.BLOCK, TickingBlockEntity, WorldlyContainer {

    private static final int[] SLOTS = {0, 1};

    private final SingleFluidStorage fluidTank;
    protected NonNullList<ItemStack> items = NonNullList.withSize(2, ItemStack.EMPTY);

    public FluidTankBlockEntity(BlockPos pos, BlockState state) {
        this(pos, state, ((FluidTankBlock)state.getBlock()).capacity);
    }

    public FluidTankBlockEntity(BlockPos pos, BlockState state, long capacity) {
        super(BlockEntitiesRegistry.FLUID_TANK.get(), pos, state);
        fluidTank = new SingleFluidStorage(capacity) {
            @Override
            public void onChange() {
                setChanged();

                List<ServerPlayer> players = Utils.getPlayersTrackingBlock(level, getBlockPos());
                if (!players.isEmpty()) {
                    NetworkManager.sendToPlayers(players,
                            new SyncFluidPacketWithoutDirection(new FluidAmountMapDataComponent(List.of(getFluidInTank(0).getFluid()), List.of(getFluidValueInTank())), 0, getBlockPos()));
                }

            }
        };
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        fluidTank.save(output, "fluid_tank");
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        fluidTank.load(input, "fluid_tank");

    }

    @Override
    public @Nullable SingleFluidStorage getFluidTank(@Nullable Direction direction) {
        return fluidTank;
    }

    @Override
    public NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    public void tick(Level level, BlockState state) {
        boolean changed = false;
        //First - Insert slot
        if (!items.getFirst().isEmpty()) {
            FluidUtil.moveFluidFromItem(0, 0, 0, this, fluidTank, Long.MAX_VALUE);
            changed = true;
        }

        //Last - Extract slot
        if (!items.getLast().isEmpty()) {
            FluidUtil.moveFluidToItem(0, fluidTank, 1, 1, this, Long.MAX_VALUE);
            changed = true;
        }

        // Output to every side except the top (the top is the fill face).
        FluidUtil.distributeFluidNearby(level, getBlockPos(), fluidTank.getFluidInTank(0),
                List.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.DOWN));

        //Update render stage
        int initialRenderStage = Math.toIntExact((fluidTank.getFluidValueInTank() * 9) / fluidTank.getTankCapacity(0));
        if (initialRenderStage != state.getValue(FluidTankBlock.STAGE)) {
            BlockState newState = state.setValue(FluidTankBlock.STAGE, initialRenderStage);
            level.setBlock(getBlockPos(), newState, 3);
            changed = true;
        }

        if (changed) {
            setChanged();
        }
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("stellaris.screen.fluid_tank");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        if (inventory.player instanceof ServerPlayer serverPlayer) {
            NetworkManager.sendToPlayer(serverPlayer, new SyncFluidPacketWithoutDirection(
                    new FluidAmountMapDataComponent(List.of(fluidTank.getFluidInTank(0).getFluid()), List.of(fluidTank.getFluidValueInTank())),
                    0, getBlockPos()));
        }
        return new FluidTankMenu(containerId, inventory, this, this);
    }

    @Override
    public int getContainerSize() {
        return 2;
    }

    @Override
    public int[] getSlotsForFace(Direction direction) {
        return SLOTS;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return getItem(slot).isEmpty() && (slot == 1 ? FluidContainerSlot.canBeFilled(stack, fluidTank.getFluidInTank(0).getFluid()) : FluidContainerSlot.accepts(stack));
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction direction) {
        return canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction direction) {
        return slot == 0 ? FluidUtil.isItemFluidEmpty(stack) : FluidUtil.isItemFluidFull(stack);
    }

    public SingleFluidStorage getFluidTank() {
        return fluidTank;
    }

}
