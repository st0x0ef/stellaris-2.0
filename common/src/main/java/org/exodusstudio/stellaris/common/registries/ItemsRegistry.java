package org.exodusstudio.stellaris.common.registries;

import dev.architectury.core.item.ArchitecturyBucketItem;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.food.Foods;
import net.minecraft.world.item.*;
import net.minecraft.world.item.equipment.ArmorMaterials;
import org.exodusstudio.stellaris.common.components.GeigerCounterComponent;
import org.exodusstudio.stellaris.common.components.RadiationHolderComponent;
import org.exodusstudio.stellaris.common.data.space_station.SpaceStationRecipe;
import org.exodusstudio.stellaris.common.items.*;
import org.exodusstudio.stellaris.common.items.infection.ParasiteItem;
import org.exodusstudio.stellaris.common.items.infection.PathogenStorageCellItem;
import org.exodusstudio.stellaris.common.items.infection.VaccineItem;
import org.exodusstudio.stellaris.common.items.modules.rocket.*;
import org.exodusstudio.stellaris.common.items.modules.rover.RoverSpeedModuleItem;
import org.exodusstudio.stellaris.common.items.modules.rover.RoverTankModuleItem;
import org.exodusstudio.stellaris.common.items.modules.space_suit.*;
import org.exodusstudio.stellaris.common.items.space_suit.CreativeSpaceSuitHelmet;
import org.exodusstudio.stellaris.common.items.space_suit.SpaceSuitBoots;
import org.exodusstudio.stellaris.common.items.space_suit.SpaceSuitChestplate;
import org.exodusstudio.stellaris.common.items.space_suit.SpaceSuitHelmet;
import org.exodusstudio.stellaris.common.items.space_suit.SpaceSuitLeggings;
import org.exodusstudio.stellaris.common.items.tools.*;
import org.exodusstudio.stellaris.common.modules.space_suit.SpaceSuitModule;
import org.exodusstudio.stellaris.common.utils.IdentifierUtils;
import org.exodusstudio.stellaris.platform.RegistryPlatform;
import org.jetbrains.annotations.NotNull;

import java.util.function.Function;

import static org.exodusstudio.stellaris.Stellaris.MOD_ID;


@SuppressWarnings("all")
public final class ItemsRegistry {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(MOD_ID, Registries.ITEM);

    /** Basic Materials */
    public static final RegistrySupplier<Item> TITANIUM_INGOT = item("titanium_ingot");
    public static final RegistrySupplier<Item> TITANIUM_NUGGET = item("titanium_nugget");
    public static final RegistrySupplier<Item> RAW_TITANIUM = item("raw_titanium");

    public static final RegistrySupplier<Item> SILICON = item("silicon");

    public static final RegistrySupplier<Item> DESH_INGOT = item("desh_ingot");
    public static final RegistrySupplier<Item> RAW_DESH = item("raw_desh");

    public static final RegistrySupplier<Item> NOVITE_INGOT = item("novite_ingot");
    public static final RegistrySupplier<Item> RAW_NOVITE = item("raw_novite");

    public static final RegistrySupplier<Item> THARSITE_INGOT = item("tharsite_ingot");
    public static final RegistrySupplier<Item> RAW_THARSITE = item("raw_tharsite");

    /** Tools */
    public static final RegistrySupplier<CustomPickaxeItem> TITANIUM_PICKAXE = item("titanium_pickaxe", p -> new CustomPickaxeItem(p, ToolMaterialsRegistry.TITANIUM, 1.0F, -2.8F));
    public static final RegistrySupplier<CustomAxeItem> TITANIUM_AXE = item("titanium_axe", p -> new CustomAxeItem(p, ToolMaterialsRegistry.TITANIUM, 6.0F, -3.1F));
    public static final RegistrySupplier<CustomShovelItem> TITANIUM_SHOVEL = item("titanium_shovel", p -> new CustomShovelItem(p, ToolMaterialsRegistry.TITANIUM, 1.5F, -3.0F));
    public static final RegistrySupplier<CustomSwordItem> TITANIUM_SWORD = item("titanium_sword", p -> new CustomSwordItem(p, ToolMaterialsRegistry.TITANIUM, 3.0F, -2.4F));
    public static final RegistrySupplier<CustomHoeItem> TITANIUM_HOE = item("titanium_hoe", p -> new CustomHoeItem(p, ToolMaterialsRegistry.TITANIUM, -3.0F, 0.0F));


    /** Special Items */
    public static final RegistrySupplier<TabletItem> TABLET = item("tablet", TabletItem::new);
    public static final RegistrySupplier<OilFinderItem> OIL_FINDER = item("oil_finder", OilFinderItem::new);
    public static final RegistrySupplier<SDCardItem> SD_CARD = item("sd_card", (p) -> new SDCardItem(p, "stellaris:creative"));

    /** Rover */
    public static final RegistrySupplier<RoverItem> ROVER = item("rover", RoverItem::new);

    // Rover Modules
    public static final RegistrySupplier<RoverTankModuleItem> ROVER_TANK_MODULE = item("rover_tank_module", p -> new RoverTankModuleItem(p, 6000));
    public static final RegistrySupplier<RoverSpeedModuleItem> ROVER_SPEED_MODULE = item("rover_speed_module", p -> new RoverSpeedModuleItem(p, 1.5f));


    /** Rocket */
    public static final RegistrySupplier<RocketItem> ROCKET = item("rocket", new Item.Properties().arch$tab(CreativeTabsRegistry.STELLARIS_MAIN).stacksTo(1), RocketItem::new);
    public static final RegistrySupplier<CreativeRocketItem> CREATIVE_ROCKET = item("creative_rocket", creativeProperties().stacksTo(1), CreativeRocketItem::new);

    // Modules
    public static final RegistrySupplier<ShieldModule> SHIELD_MODULE = item("shield_module", ShieldModule::new);
    public static final RegistrySupplier<HydrogenFuelModuleItem> HYDROGEN_MOTOR = item("hydrogen_motor", HydrogenFuelModuleItem::new);
    public static final RegistrySupplier<AutopilotModuleItem> AUTOPILOT_MODULE = item("autopilot_module", AutopilotModuleItem::new);
    public static final RegistrySupplier<CargoModuleItem> CARGO_MODULE = item("cargo_module", CargoModuleItem::new);

    // Skins
    public static final RegistrySupplier<RocketSkinModuleItem> GALAXY_SKIN = item("skin_galaxy", p -> new RocketSkinModuleItem(p, "galaxy"));
    public static final RegistrySupplier<RocketSkinModuleItem> FROST_SKIN = item("skin_frost", p -> new RocketSkinModuleItem(p, "frost"));
    public static final RegistrySupplier<RocketSkinModuleItem> MILITARY_SKIN = item("skin_military", p -> new RocketSkinModuleItem(p, "military"));

    // Models
    public static final RegistrySupplier<RocketModelModuleItem<?>> TINY_ROCKET_MODEL = item("tiny_rocket_model", p -> new RocketModelModuleItem<>(p, "tiny", "tiny", 4.75f));
    public static final RegistrySupplier<RocketModelModuleItem<?>> SMALL_ROCKET_MODEL = item("small_rocket_model", p -> new RocketModelModuleItem<>(p, "small", "small", 4.25f));
    public static final RegistrySupplier<RocketModelModuleItem<?>> BIG_ROCKET_MODEL = item("big_rocket_model", p -> new RocketModelModuleItem<>(p, "big", "big", 3.75f));

    /** Space Suit Items */
    public static final RegistrySupplier<SpaceSuitHelmet> SPACE_SUIT_HELMET = item("space_suit_helmet", SpaceSuitHelmet::new);
    public static final RegistrySupplier<CreativeSpaceSuitHelmet> CREATIVE_SPACE_SUIT_HELMET = item("creative_space_suit_helmet", creativeProperties(), CreativeSpaceSuitHelmet::new);
    public static final RegistrySupplier<SpaceSuitChestplate> SPACE_SUIT_CHESTPLATE = item("space_suit_chestplate", SpaceSuitChestplate::new);
    public static final RegistrySupplier<SpaceSuitLeggings> SPACE_SUIT_LEGGINGS = item("space_suit_leggings", SpaceSuitLeggings::new);
    public static final RegistrySupplier<SpaceSuitBoots> SPACE_SUIT_BOOTS = item("space_suit_boots", SpaceSuitBoots::new);

    // Space Suit Modules
    // Oxygen Modules
    public static final RegistrySupplier<OxygenModuleItem> SPACE_SUIT_OXYGEN_MODULE_T1 = item("space_suit_oxygen_module_tier_1", p -> new OxygenModuleItem(p, 1200));
    public static final RegistrySupplier<OxygenModuleItem> SPACE_SUIT_OXYGEN_MODULE_T2 = item("space_suit_oxygen_module_tier_2", p -> new OxygenModuleItem(p, 3600));
    public static final RegistrySupplier<OxygenModuleItem> SPACE_SUIT_OXYGEN_MODULE_T3 = item("space_suit_oxygen_module_tier_3", p -> new OxygenModuleItem(p, 6000));

    // Oil Finder Modules
    public static final RegistrySupplier<OilFinderModuleItem> SPACE_SUIT_OIL_FINDER_MODULE_T1 = item("space_suit_oil_finder_module_tier_1", p -> new OilFinderModuleItem(p, 5));
    public static final RegistrySupplier<OilFinderModuleItem> SPACE_SUIT_OIL_FINDER_MODULE_T2 = item("space_suit_oil_finder_module_tier_2", p -> new OilFinderModuleItem(p, 3));
    public static final RegistrySupplier<OilFinderModuleItem> SPACE_SUIT_OIL_FINDER_MODULE_T3 = item("space_suit_oil_finder_module_tier_3", p -> new OilFinderModuleItem(p, 1));

    // Geiger Counter Modules
    public static final RegistrySupplier<GeigerCounterModuleItem> SPACE_SUIT_GEIGER_COUNTER_MODULE_T1 = item("space_suit_geiger_counter_module_tier_1", p -> new GeigerCounterModuleItem(p, 10));


    // Diesel Tank Modules
    public static final RegistrySupplier<TankModuleItem> SPACE_SUIT_DIESEL_TANK_MODULE_T1 = item("space_suit_diesel_tank_module_tier_1", p -> new DieselTankModuleItem(p, 1000));
    public static final RegistrySupplier<TankModuleItem> SPACE_SUIT_DIESEL_TANK_MODULE_T2 = item("space_suit_diesel_tank_module_tier_2", p -> new DieselTankModuleItem(p, 2000));
    public static final RegistrySupplier<TankModuleItem> SPACE_SUIT_DIESEL_TANK_MODULE_T3 = item("space_suit_diesel_tank_module_tier_3", p -> new DieselTankModuleItem(p, 3000));

    // Hydrogen Tank Modules
    public static final RegistrySupplier<TankModuleItem> SPACE_SUIT_HYDROGEN_TANK_MODULE_T1 = item("space_suit_hydrogen_tank_module_tier_1", p -> new HydrogenTankModuleItem(p, 1000));
    public static final RegistrySupplier<TankModuleItem> SPACE_SUIT_HYDROGEN_TANK_MODULE_T2 = item("space_suit_hydrogen_tank_module_tier_2", p -> new HydrogenTankModuleItem(p, 2000));
    public static final RegistrySupplier<TankModuleItem> SPACE_SUIT_HYDROGEN_TANK_MODULE_T3 = item("space_suit_hydrogen_tank_module_tier_3", p -> new HydrogenTankModuleItem(p, 3000));

    // Jet Modules
    public static final RegistrySupplier<JetModuleItem> SPACE_SUIT_JET_MODULE_T1 = item("space_suit_jet_module_tier_1", p -> new JetModuleItem(p, 8, 0.35));
    public static final RegistrySupplier<JetModuleItem> SPACE_SUIT_JET_MODULE_T2 = item("space_suit_jet_module_tier_2", p -> new JetModuleItem(p, 5, 0.5));
    public static final RegistrySupplier<JetModuleItem> SPACE_SUIT_JET_MODULE_T3 = item("space_suit_jet_module_tier_3", p -> new JetModuleItem(p, 3, 0.7));

    // Damage Protection Modules
    public static final RegistrySupplier<DamageProtectionModuleItem> SPACE_SUIT_DAMAGE_PROTECTION_MODULE_T1 = item("space_suit_damage_protection_module_tier_1", p -> new DamageProtectionModuleItem(p, ArmorMaterials.IRON, "iron"));
    public static final RegistrySupplier<DamageProtectionModuleItem> SPACE_SUIT_DAMAGE_PROTECTION_MODULE_T2 = item("space_suit_damage_protection_module_tier_2", p -> new DamageProtectionModuleItem(p, ArmorMaterials.DIAMOND, "diamond"));
    public static final RegistrySupplier<DamageProtectionModuleItem> SPACE_SUIT_DAMAGE_PROTECTION_MODULE_T3 = item("space_suit_damage_protection_module_tier_3", p -> new DamageProtectionModuleItem(p, ArmorMaterials.NETHERITE, "netherite"));

    public static final RegistrySupplier<NightVisionModuleItem> SPACE_SUIT_NIGHT_VISION_MODULE = item("space_suit_night_vision_module", NightVisionModuleItem::new);


    public static final RegistrySupplier<FriendsList> FRIENDS_LIST = item("friends_list", FriendsList::new);
    public static final RegistrySupplier<TooltipItem> SPACE_STATION_BLUEPRINT = item("space_station_blueprint", (p) -> new TooltipItem(p).addTooltip(SpaceStationRecipe::getComponent).addTooltip(SpaceStationRecipe::getUsageComponent));


    /** Cans */
    // Small cans
    public static final RegistrySupplier<CanItem> BLACK_CAN = item("black_can", (p) -> new CanItem(p, 10));
    public static final RegistrySupplier<CanItem> BLUE_CAN = item("blue_can", (p) -> new CanItem(p, 10));
    public static final RegistrySupplier<CanItem> BROWN_CAN = item("brown_can", (p) -> new CanItem(p, 10));
    public static final RegistrySupplier<CanItem> CYAN_CAN = item("cyan_can", (p) -> new CanItem(p, 10));
    public static final RegistrySupplier<CanItem> GRAY_CAN = item("gray_can", (p) -> new CanItem(p, 10));
    public static final RegistrySupplier<CanItem> GREEN_CAN = item("green_can", (p) -> new CanItem(p, 10));
    public static final RegistrySupplier<CanItem> LIGHT_BLUE_CAN = item("light_blue_can", (p) -> new CanItem(p, 10));
    public static final RegistrySupplier<CanItem> LIGHT_GRAY_CAN = item("light_gray_can", (p) -> new CanItem(p, 10));
    public static final RegistrySupplier<CanItem> LIME_CAN = item("lime_can", (p) -> new CanItem(p, 10));
    public static final RegistrySupplier<CanItem> MAGENTA_CAN = item("magenta_can", (p) -> new CanItem(p, 10));
    public static final RegistrySupplier<CanItem> ORANGE_CAN = item("orange_can", (p) -> new CanItem(p, 10));
    public static final RegistrySupplier<CanItem> PINK_CAN = item("pink_can", (p) -> new CanItem(p, 10));
    public static final RegistrySupplier<CanItem> PURPLE_CAN = item("purple_can", (p) -> new CanItem(p, 10));
    public static final RegistrySupplier<CanItem> RED_CAN = item("red_can", (p) -> new CanItem(p, 10));
    public static final RegistrySupplier<CanItem> WHITE_CAN = item("white_can", (p) -> new CanItem(p, 10));
    public static final RegistrySupplier<CanItem> YELLOW_CAN = item("yellow_can", (p) -> new CanItem(p, 10));

    // Big cans
    public static final RegistrySupplier<CanItem> BIG_BLACK_CAN = item("big_black_can", (p) -> new CanItem(p, 20));
    public static final RegistrySupplier<CanItem> BIG_BLUE_CAN = item("big_blue_can", (p) -> new CanItem(p, 20));
    public static final RegistrySupplier<CanItem> BIG_BROWN_CAN = item("big_brown_can", (p) -> new CanItem(p, 20));
    public static final RegistrySupplier<CanItem> BIG_CYAN_CAN = item("big_cyan_can", (p) -> new CanItem(p, 20));
    public static final RegistrySupplier<CanItem> BIG_GRAY_CAN = item("big_gray_can", (p) -> new CanItem(p, 20));
    public static final RegistrySupplier<CanItem> BIG_GREEN_CAN = item("big_green_can", (p) -> new CanItem(p, 20));
    public static final RegistrySupplier<CanItem> BIG_LIGHT_BLUE_CAN = item("big_light_blue_can", (p) -> new CanItem(p, 20));
    public static final RegistrySupplier<CanItem> BIG_LIGHT_GRAY_CAN = item("big_light_gray_can", (p) -> new CanItem(p, 20));
    public static final RegistrySupplier<CanItem> BIG_LIME_CAN = item("big_lime_can", (p) -> new CanItem(p, 20));
    public static final RegistrySupplier<CanItem> BIG_MAGENTA_CAN = item("big_magenta_can", (p) -> new CanItem(p, 20));
    public static final RegistrySupplier<CanItem> BIG_ORANGE_CAN = item("big_orange_can", (p) -> new CanItem(p, 20));
    public static final RegistrySupplier<CanItem> BIG_PINK_CAN = item("big_pink_can", (p) -> new CanItem(p, 20));
    public static final RegistrySupplier<CanItem> BIG_PURPLE_CAN = item("big_purple_can", (p) -> new CanItem(p, 20));
    public static final RegistrySupplier<CanItem> BIG_RED_CAN = item("big_red_can", (p) -> new CanItem(p, 20));
    public static final RegistrySupplier<CanItem> BIG_WHITE_CAN = item("big_white_can", (p) -> new CanItem(p, 20));
    public static final RegistrySupplier<CanItem> BIG_YELLOW_CAN = item("big_yellow_can", (p) -> new CanItem(p, 20));

    // Radiation Containers
    public static final RegistrySupplier<TooltipItem> SMALL_RADIATION_CONTAINER = item("radiation_containe_small", new Item.Properties().stacksTo(64)
            .component(DataComponentsRegistry.RADIATION_HOLDER.get(), new RadiationHolderComponent(1000.0f)),
            (p) -> new TooltipItem(p).addComponentTooltip(DataComponentsRegistry.RADIATION_HOLDER.get(), (s, v) ->
                Component.translatable("tooltip.item.stellaris.radiation_container", v.radiationContained(), v.maxRadiation()).withStyle(ChatFormatting.DARK_GRAY)
            ));

    public static final RegistrySupplier<Item> TEST_RADIATION_WASTE = item("test_radiation_waste",
            (p) -> new Item(p.component(DataComponentsRegistry.RADIATION.get(), 100f)));

    public static final RegistrySupplier<GeigerCounterItem> GEIGER_COUNTER_TIER_1 = item("geiger_counter_tier_1",
            (p) -> new GeigerCounterItem(p.component(DataComponentsRegistry.GEIGER_COUNTER.get(),
                    new GeigerCounterComponent(GeigerCounterComponent.Type.TOTAL_RADIATION, 5)), 10));

    public static final RegistrySupplier<SerumItem> SERUM = item("serum",
            (p) -> new SerumItem(0.3f, p));

    public static final RegistrySupplier<SerumItem> SUPER_SERUM = item("super_serum",
            (p) -> new SerumItem(1.0f, p));


    // Foods
    public static final RegistrySupplier<Item> MOON_BERRIES = item("moon_berries", (p) -> new Item(p.food(Foods.GLOW_BERRIES).useItemDescriptionPrefix()));

    // Fluids
    public static final RegistrySupplier<ArchitecturyBucketItem> HYDROGEN_BUCKET = item("hydrogen_bucket", properties -> new ArchitecturyBucketItem(FluidsRegistry.HYDROGEN_STILL, properties.stacksTo(1)));
    public static final RegistrySupplier<ArchitecturyBucketItem> OIL_BUCKET = item("oil_bucket", properties -> new ArchitecturyBucketItem(FluidsRegistry.OIL_STILL, properties.stacksTo(1)));
    public static final RegistrySupplier<ArchitecturyBucketItem> FUEL_BUCKET = item("fuel_bucket", properties -> new ArchitecturyBucketItem(FluidsRegistry.FUEL_STILL, properties.stacksTo(1)));
    public static final RegistrySupplier<ArchitecturyBucketItem> DIESEL_BUCKET = item("diesel_bucket", properties -> new ArchitecturyBucketItem(FluidsRegistry.DIESEL_STILL, properties.stacksTo(1)));
    public static final RegistrySupplier<ArchitecturyBucketItem> BLUE_LIQUID_BUCKET = item("blue_liquid_bucket", properties -> new ArchitecturyBucketItem(FluidsRegistry.BLUE_LIQUID_STILL, properties.stacksTo(1)));
    public static final RegistrySupplier<ArchitecturyBucketItem> ASTRUM_LIQUIDUS_BUCKET = item("astrum_liquidus_bucket", properties -> new ArchitecturyBucketItem(FluidsRegistry.ASTRUM_LIQUIDUS_STILL, properties.stacksTo(1)));
    public static final RegistrySupplier<FluidCellItem> FLUID_CELL = item("fluid_cell", properties -> new FluidCellItem(properties, 3000));

    // Crafting items
    public static final RegistrySupplier<Item> ENGINE_FAN = item("engine_fan");
    public static final RegistrySupplier<Item> ROCKET_ENGINE = item("rocket_engine");
    public static final RegistrySupplier<Item> ROCKET_FIN = item("rocket_fin");
    public static final RegistrySupplier<Item> ROCKET_NOSE_CONE = item("rocket_nose_cone");
    public static final RegistrySupplier<Item> LAUNCH_PAD_TOWERS = item("launch_pad_towers");

    // Moon lore items
    public static final RegistrySupplier<ParasiteItem> PARASITE = item("parasite", ParasiteItem::new);
    public static final RegistrySupplier<PathogenStorageCellItem> PATHOGEN_STORAGE_CELL = item("pathogen_storage_cell", PathogenStorageCellItem::new);
    public static final RegistrySupplier<VaccineItem> VACCINE = item("vaccine", VaccineItem::new);

    /** Mobs */
    public static final RegistrySupplier<SpawnEggItem> BLUE_FISH_SPAWN_EGG = item("blue_fish_spawn_egg", p -> new SpawnEggItem(p.spawnEgg(EntityTypesRegistry.BLUE_FISH.get())));
    public static final RegistrySupplier<SpawnEggItem> LUNAR_PARASITE_SPAWN_EGG = item("lunar_parasite_spawn_egg", p -> new SpawnEggItem(p.spawnEgg(EntityTypesRegistry.LUNAR_PARASITE.get())));
    public static final RegistrySupplier<SpawnEggItem> PARASITE_AFFECTED_VILLAGER_SPAWN_EGG = item("parasite_affected_villager_spawn_egg", p -> new SpawnEggItem(p.spawnEgg(EntityTypesRegistry.PARASITE_AFFECTED_VILLAGER.get())));
    public static final RegistrySupplier<SpawnEggItem> PARASITE_AFFECTED_VILLAGER_EVOLVED_SPAWN_EGG = item("parasite_affected_villager_evolved_spawn_egg", p -> new SpawnEggItem(p.spawnEgg(EntityTypesRegistry.PARASITE_AFFECTED_VILLAGER_EVOLVED.get())));
    public static final RegistrySupplier<SpawnEggItem> LUNA_SHADOW_SPAWN_EGG = item("luna_shadow_spawn_egg", p -> new SpawnEggItem(p.spawnEgg(EntityTypesRegistry.LUNA_SHADOW.get())));
    public static final RegistrySupplier<SpawnEggItem> STAR_CRAWLER_SPAWN_EGG = item("star_crawler_spawn_egg", p -> new SpawnEggItem(p.spawnEgg(EntityTypesRegistry.STAR_CRAWLER.get())));
    public static final RegistrySupplier<SpawnEggItem> HEART_OF_LUNA_SPAWN_EGG = item("heart_of_luna_spawn_egg", p -> new SpawnEggItem(p.spawnEgg(EntityTypesRegistry.HEART_OF_LUNA.get())));
    public static final RegistrySupplier<SpawnEggItem> STAR_CRAWLER_BOSS_SPAWN_EGG = item("star_crawler_boss_spawn_egg", p -> new SpawnEggItem(p.spawnEgg(EntityTypesRegistry.STAR_CRAWLER_BOSS.get())));
    public static final RegistrySupplier<SpawnEggItem> ALIEN_SPAWN_EGG = item("alien_spawn_egg", p -> new SpawnEggItem(p.spawnEgg(EntityTypesRegistry.ALIEN.get())));

    // Mob drops
    public static final RegistrySupplier<Item> BLUE_PLASMA = item("blue_plasma");
    public static final RegistrySupplier<Item> LUNAR_PARASITE_TOOTH = item("lunar_parasite_tooth");
    public static final RegistrySupplier<Item> LUNAR_CRAWLER_SPIKE_CLUSTER = item("lunar_crawler_spike_cluster");
    public static final RegistrySupplier<Item> NEURAL_FIBER = item("neural_fiber");
    public static final RegistrySupplier<Item> NEURAL_TISSUE = item("neural_tissue");

    /** Lunar Forest Items */
    public static final RegistrySupplier<Item> LUNAR_BOAT = item("lunar_boat", p -> new BoatItem((EntityType<? extends AbstractBoat>) EntityTypesRegistry.LUNAR_BOAT.get(), p));
    public static final RegistrySupplier<Item> LUNAR_CHEST_BOAT = item("lunar_chest_boat", p -> new BoatItem((EntityType<? extends AbstractBoat>) EntityTypesRegistry.LUNAR_CHEST_BOAT.get(), p));

    public static final RegistrySupplier<SignItem> LUNAR_SIGN = ItemsRegistry.item("lunar_sign", p -> new SignItem(BlocksRegistry.LUNAR_SIGN.get(), BlocksRegistry.LUNAR_WALL_SIGN.get(), p));
    public static final RegistrySupplier<HangingSignItem> LUNAR_HANGING_SIGN = ItemsRegistry.item("lunar_hanging_sign", p -> new HangingSignItem(BlocksRegistry.LUNAR_HANGING_SIGN.get(), BlocksRegistry.LUNAR_WALL_HANGING_SIGN.get(), p));

    public static Item.Properties creativeProperties() {
        return new Item.Properties()
                .arch$tab(CreativeTabsRegistry.STELLARIS_MAIN)
                .rarity(Rarity.EPIC)
                .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
    }

    /** Items that were removed or merged into another item: saved stacks load as the new item. */
    public static void registerAliases() {
        RegistryPlatform.addItemAlias(IdentifierUtils.id("rover_cargo_module"), IdentifierUtils.id("cargo_module"));
        RegistryPlatform.addItemAlias(IdentifierUtils.id("rover_hydrogen_motor"), IdentifierUtils.id("hydrogen_motor"));
    }

    public static RegistrySupplier<Item> item(String name) {
        return item(name, new Item.Properties().arch$tab(CreativeTabsRegistry.STELLARIS_MAIN));
    }

    public static <I extends Item> RegistrySupplier<I> item(String name, Function<Item.Properties, I> itemFunc) {
        return item(name, new Item.Properties().arch$tab(CreativeTabsRegistry.STELLARIS_MAIN), itemFunc);
    }

    public static @NotNull RegistrySupplier<Item> item(String name, Item.Properties properties) {
        Identifier id = IdentifierUtils.id(name);
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id);
        return ITEMS.register(id, () -> new Item(properties.setId(key)));
    }

    public static <I extends Item> @NotNull RegistrySupplier<I> item(String name, Item.Properties properties, Function<Item.Properties, I> itemFunc) {
        Identifier id = IdentifierUtils.id(name);
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id);
        return ITEMS.register(id, () -> itemFunc.apply(properties.setId(key)));
    }
}
