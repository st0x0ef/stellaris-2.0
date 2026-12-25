package org.exodusstudio.stellaris.common.events;

import dev.architectury.event.EventResult;
import dev.architectury.event.events.client.ClientTooltipEvent;
import dev.architectury.event.events.common.BlockEvent;
import dev.architectury.event.events.common.EntityEvent;
import dev.architectury.event.events.common.LifecycleEvent;
import dev.architectury.event.events.common.PlayerEvent;
import dev.architectury.event.events.common.TickEvent;
import dev.architectury.networking.NetworkManager;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import org.apache.commons.io.FileUtils;
import org.exodusstudio.stellaris.Stellaris;
import org.exodusstudio.stellaris.common.antennas.Antenna;
import org.exodusstudio.stellaris.common.assistant.AssistantManager;
import org.exodusstudio.stellaris.common.antennas.AntennaSavedData;
import org.exodusstudio.stellaris.common.blocks.entities.AntennaBlockEntity;
import org.exodusstudio.stellaris.common.data.recipes.BlendingRecipe;
import org.exodusstudio.stellaris.common.data.recipes.ElectrolyzeRecipe;
import org.exodusstudio.stellaris.common.data.recipes.FuelRefineryRecipe;
import org.exodusstudio.stellaris.common.data.recipes.RocketStationRecipe;
import org.exodusstudio.stellaris.common.entities.mobs.heartofluna.HeartOfLunaCinematicManager;
import org.exodusstudio.stellaris.common.entities.mobs.heartofluna.HeartOfLunaMovementLock;
import org.exodusstudio.stellaris.common.items.space_suit.SpaceSuitBoots;
import org.exodusstudio.stellaris.common.items.space_suit.SpaceSuitHelmet;
import org.exodusstudio.stellaris.common.items.space_suit.SpaceSuitItem;
import org.exodusstudio.stellaris.common.keybinds.KeyVariables;
import org.exodusstudio.stellaris.common.entities.mobs.starcrawlerboss.StarCrawlerBossDeathManager;
import org.exodusstudio.stellaris.common.entities.mobs.starcrawlerboss.StarCrawlerBossIntroManager;
import org.exodusstudio.stellaris.common.modules.Modules;
import org.exodusstudio.stellaris.common.modules.space_suit.SpaceSuitModule;
import org.exodusstudio.stellaris.common.network.packets.BlenderSyncerPacket;
import org.exodusstudio.stellaris.common.network.packets.ElectrolyzerSyncerPacket;
import org.exodusstudio.stellaris.common.network.packets.FuelRefinerySyncerPacket;
import org.exodusstudio.stellaris.common.network.packets.RecipeSyncerPacket;
import org.exodusstudio.stellaris.common.radiation.MutationState;
import org.exodusstudio.stellaris.common.registries.BlocksRegistry;
import org.exodusstudio.stellaris.common.registries.DataComponentsRegistry;
import org.exodusstudio.stellaris.common.registries.EffectsRegistry;
import org.exodusstudio.stellaris.common.registries.RecipesRegistry;
import org.exodusstudio.stellaris.common.utils.ModuleUtils;
import org.exodusstudio.stellaris.common.utils.RadiationUtils;
import org.exodusstudio.stellaris.common.utils.Utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

public class Events {


    public static void init() {
        HeartOfLunaMovementLock.init();
        HeartOfLunaCinematicManager.init();
        LifecycleEvent.DATAPACK_SYNC.register(Stellaris::onDatapackSyncEvent);

        TickEvent.SERVER_POST.register(AssistantManager::tick);
        LifecycleEvent.SERVER_STOPPING.register(server -> {
            AssistantManager.clear();
            StarCrawlerBossIntroManager.clear(server);
            StarCrawlerBossDeathManager.clear(server);
        });

        TickEvent.PLAYER_POST.register(player -> {
            if (player instanceof ServerPlayer serverPlayer) {
                StarCrawlerBossIntroManager.tickPlayer(serverPlayer);
                StarCrawlerBossDeathManager.tickPlayer(serverPlayer);
            }
        });

        TickEvent.PLAYER_POST.register(player -> {

            ItemStack helmetStack = player.getItemBySlot(EquipmentSlot.HEAD);

            if (player instanceof ServerPlayer serverPlayer && !helmetStack.isEmpty()) {

                for(EquipmentSlot equipmentSlot : Utils.ARMOR_SLOTS) {
                    ItemStack partStack = player.getItemBySlot(equipmentSlot);
                    if(partStack.getItem() instanceof SpaceSuitItem) {
                        Modules<SpaceSuitModule> modules = ModuleUtils.getSpaceSuitModules(partStack);
                        for(SpaceSuitModule module : modules.getModules()) {
                            if (module instanceof SpaceSuitModule.TickableModule tickableModule) {
                                tickableModule.tick(partStack, serverPlayer, equipmentSlot);
                            }
                        }
                    }
                }
            }
        });


        EntityEvent.LIVING_HURT.register((entity, source, amount) ->
                (StarCrawlerBossIntroManager.shouldProtect(entity, source)
                        || StarCrawlerBossDeathManager.shouldProtect(entity,source))
                        ? EventResult.interruptFalse()
                        : EventResult.pass()
        );

        EntityEvent.LIVING_HURT.register((entity, source, amount) -> {

            if(source.getEntity() == null && source.getDirectEntity() == null) {
                return EventResult.pass();
            }

            Entity sourceEntity = source.getEntity() != null ? source.getEntity() : source.getDirectEntity();

            MutationState mutationState = RadiationUtils.getMutationStateForEntity(sourceEntity);

            int effectDuration = (int) mutationState.progress() * 20 * 10;

            entity.addEffect(new MobEffectInstance(EffectsRegistry.getHolder(EffectsRegistry.MUTATION), effectDuration, 0));

            return EventResult.pass();
        });

        EntityEvent.LIVING_DEATH.register((entity, source) -> {
            if (entity instanceof ServerPlayer serverPlayer) {
                StarCrawlerBossIntroManager.releasePlayer(
                        serverPlayer,
                        true
                );

                StarCrawlerBossDeathManager.releasePlayer(
                        serverPlayer,
                        true
                );
            }

            return EventResult.pass();
        });

        PlayerEvent.ATTACK_ENTITY.register((player, level, target, hand, hitResult) ->
                (StarCrawlerBossIntroManager.shouldBlockAttack(player)
                        || StarCrawlerBossDeathManager.shouldBlockAttack(
                        player
                ))
                        ? EventResult.interruptFalse()
                        : EventResult.pass()
        );

        PlayerEvent.PLAYER_QUIT.register(player -> {
                StarCrawlerBossIntroManager.releasePlayer(
                        player,
                        false
                );

                StarCrawlerBossDeathManager.releasePlayer(
                        player,
                        false
                );
        });

        PlayerEvent.PLAYER_RESPAWN.register((player, conqueredEnd, removalReason) -> {
                StarCrawlerBossIntroManager.releasePlayer(
                        player,
                        true
                );

                StarCrawlerBossDeathManager.releasePlayer(
                        player,
                        true
                );
        });

        PlayerEvent.CHANGE_DIMENSION.register((player, oldLevel, newLevel) -> {
                StarCrawlerBossIntroManager.releasePlayer(
                        player,
                        true
                );

                StarCrawlerBossDeathManager.releasePlayer(
                        player,
                        true
                );
        });

        TickEvent.PLAYER_POST.register(SpaceSuitBoots::tickJetFlight);
        PlayerEvent.PLAYER_QUIT.register(SpaceSuitBoots::clearJetFlight);
        PlayerEvent.PLAYER_QUIT.register(KeyVariables::clearPlayer);

        EntityEvent.ENTER_SECTION.register((entity, sectionX, sectionY, sectionZ, prevX, prevY, prevZ) -> {
            if (entity instanceof Player player && (sectionX != prevX || sectionZ != prevZ)) {
                ItemStack headStack = player.getItemBySlot(EquipmentSlot.HEAD);
                SpaceSuitHelmet.tickOilFinderEnergy(headStack);
                if (player instanceof ServerPlayer serverPlayer) {
                    SpaceSuitHelmet.loadOilAround(serverPlayer, sectionX, sectionZ);
                }
            }
        });

        PlayerEvent.PLAYER_JOIN.register(player -> {
            List<RocketStationRecipe> rocketRecipes = player.level()
                    .recipeAccess()
                    .getRecipes()
                    .stream()
                    .filter(holder -> holder.value().getType() == RecipesRegistry.ROCKET_STATION_TYPE.get())
                    .map(holder -> (RocketStationRecipe) holder.value())
                    .toList();
            NetworkManager.sendToPlayer(player, new RecipeSyncerPacket(rocketRecipes));

            List<FuelRefineryRecipe> fuelRecipes = player.level()
                    .recipeAccess()
                    .getRecipes()
                    .stream()
                    .filter(holder -> holder.value().getType() == RecipesRegistry.FUEL_REFINERY_TYPE.get())
                    .map(holder -> (FuelRefineryRecipe) holder.value())
                    .toList();
            NetworkManager.sendToPlayer(player, new FuelRefinerySyncerPacket(fuelRecipes));

            List<ElectrolyzeRecipe> electroRecipes = player.level()
                    .recipeAccess()
                    .getRecipes()
                    .stream()
                    .filter(holder -> holder.value().getType() == RecipesRegistry.ELECTROLYZE_RECIPE_TYPE.get())
                    .map(holder -> (ElectrolyzeRecipe) holder.value())
                    .toList();
            NetworkManager.sendToPlayer(player, new ElectrolyzerSyncerPacket(electroRecipes));

            List<BlendingRecipe> blendingRecipes = new ArrayList<>();
            for (RecipeHolder<?> holder : player.level().recipeAccess().getRecipes()) {
                if (holder.value() instanceof BlendingRecipe blending) {
                    blendingRecipes.add(blending);
                    continue;
                }

                // The blender runs shapeless recipes too, so list them under its category as well.
                if (holder.value() instanceof ShapelessRecipe shapeless && !shapeless.placementInfo().isImpossibleToPlace()) {
                    ItemStack result = shapeless.assemble(CraftingInput.EMPTY);

                    if (!result.isEmpty()) {
                        blendingRecipes.add(BlendingRecipe.display(shapeless.placementInfo().ingredients(),
                                ItemStackTemplate.fromNonEmptyStack(result)));
                    }
                }
            }
            NetworkManager.sendToPlayer(player, new BlenderSyncerPacket(blendingRecipes));
        });


        blockEvents();
        LootEvents.init();
    }

    public static void blockEvents() {
        BlockEvent.BREAK.register((level, pos, state, player, xp) -> {
            if (level.isClientSide()) {
                return EventResult.pass();
            }

            //In survival, we use the block mixin so we can set radiation level to the items
            //If it's in creative, we can remove it here because we don't need to drops
            if(player.isCreative()) {
                float blockRadLevel = RadiationUtils.getBlockRadiation(level, pos);
                if(blockRadLevel > 0) {
                    RadiationUtils.modifyBlockMap(level.getChunk(pos), pos, blockRadLevel, true);
                }
            }


            if(state.is(BlocksRegistry.ROCKET_LAUNCH_PAD.block().get()) || state.is(BlocksRegistry.ROCKET_LAUNCH_PAD_PROXY.get())) {
                if(Utils.checkIfAntennaIsNear(pos, level, 1) || Utils.checkIfRocketIsNear(pos, level, 1)) {
                    return EventResult.interruptFalse();
                }
            }

            if(level instanceof ServerLevel serverLevel) {
                MinecraftServer server = serverLevel.getServer();

                if(state.is(BlocksRegistry.ANTENNA.block().get()) ) {
                    AntennaBlockEntity antennaBlockEntity = (AntennaBlockEntity) level.getBlockEntity(pos);
                    if (antennaBlockEntity != null && antennaBlockEntity.launchPadId != null) {

                        AntennaSavedData antennaSavedData = AntennaSavedData.getSavedAntennas(server);
                        Antenna antenna = antennaSavedData.getAntenna(antennaBlockEntity.launchPadId);

                        if(!antennaSavedData.isPlayerOwner(antennaBlockEntity.launchPadId, player)) {
                            player.sendSystemMessage(Component.translatable("message.stellaris.antenna.no_break_permission").withStyle(ChatFormatting.GRAY));
                            return EventResult.interruptFalse();
                        }

                        antennaSavedData.removeAntenna(antennaBlockEntity.launchPadId);
                    }

                }

            }

            return EventResult.pass();
        });

        BlockEvent.PLACE.register((level, pos, state, player) -> {
            if (state.is(BlocksRegistry.ANTENNA.block().get())) {
                //if (level.getBlockState(pos.above()).is(BlocksRegistry.ROCKET_LAUNCH_PAD.block().get()) && level.getBlockState(pos.above()).getValue(RocketLaunchPadBlock.STAGE)) {
                //    return EventResult.pass();
                //}
                return EventResult.interruptFalse();
            }

            return EventResult.pass();
        });

        ClientTooltipEvent.ITEM.register((stack, lines, tooltipContext, flag) -> {
            if (stack.has(DataComponentsRegistry.RADIATION.get())) {

                MutableComponent radiationLevel = Component.literal(Float.toString(stack.get(DataComponentsRegistry.RADIATION.get())))
                        .withStyle(Utils.getColorForRadiationLevel(stack.get(DataComponentsRegistry.RADIATION.get())));

                MutableComponent radiationComponent = Component.translatable("tooltip.item.stellaris.radiation").withStyle(ChatFormatting.GRAY);
                MutableComponent sivertComponent = Component.literal("mSv").withStyle(ChatFormatting.GRAY);


                lines.add(radiationComponent.append(radiationLevel.append(sivertComponent)));
            }
        });

        LifecycleEvent.SERVER_STARTING.register((MinecraftServer server) -> {
            if (Stellaris.CONFIG.admin.regenDimension) {
                regenStellarisDim(server);
            }
        });

    }


    /**
     * Regenerates specified dimensions by deleting their region, data, poi, and entities folders.
     * Useful for development purposes to reset dimensions on server start.
     * @param server
     */
    public static void regenStellarisDim(MinecraftServer server) {
        List<ServerLevel> levelList = new ArrayList<>((Collection<ServerLevel>) server.getAllLevels());
        List<Identifier> dimensionsToRegen = List.of(Stellaris.CONFIG.admin.dimensionsToRegen);


        Stellaris.LOG.warn("---------- Dimension Regeneration Enabled ----------");
        Stellaris.LOG.warn("All theses dimensions will be regenerated on join");
        Stellaris.LOG.warn("This is used for development only");

        Stellaris.LOG.warn("Do disable this, go to the config.");
        Stellaris.LOG.warn("Dimensions Regenerated:");

        levelList.stream()
                .map(Level::dimension)
                .filter((level -> dimensionsToRegen.contains(level.identifier())))
                .forEach((level) -> {
                    Path dimensionPath = server.storageSource.getDimensionPath(level);
                    String[] folderToDelete = new String[]{"region", "data", "poi", "entities"};

                    Arrays.stream(folderToDelete)
                            .map(dimensionPath::resolve)
                            .map(Path::toFile)
                            .forEach((file) -> {
                                try {
                                    if (Files.exists(file.toPath())) {
                                        FileUtils.deleteDirectory(file);
                                        Stellaris.LOG.warn("    - {}", level.identifier());
                                    }
                                } catch(IOException e) {
                                    throw new RuntimeException(e);

                                }
                            });
                });
        Stellaris.LOG.warn("---------- Dimension Regeneration Enabled ----------");
    }

}
