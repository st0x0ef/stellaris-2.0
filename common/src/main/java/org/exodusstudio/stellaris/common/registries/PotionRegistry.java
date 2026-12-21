package org.exodusstudio.stellaris.common.registries;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;
import org.exodusstudio.stellaris.Stellaris;
import org.exodusstudio.stellaris.common.utils.IdentifierUtils;

public class PotionRegistry {

    public static final DeferredRegister<Potion> POTION = DeferredRegister.create(Stellaris.MOD_ID, Registries.POTION);

    public static final RegistrySupplier<Potion> MUTATION_POTION = POTION.register(IdentifierUtils.id("mutation"), () -> new Potion("mutation", new MobEffectInstance(EffectsRegistry.getHolder(EffectsRegistry.MUTATION), 600, 0)));

}
