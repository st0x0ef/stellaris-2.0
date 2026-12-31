package org.exodusstudio.stellaris.common.world.attribute;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.attribute.AttributeType;
import org.exodusstudio.stellaris.Stellaris;

public class AttributeTypeRegistry {

    public static final DeferredRegister<AttributeType<?>> ATTRIBUTE_TYPE = DeferredRegister.create(Stellaris.MOD_ID, Registries.ATTRIBUTE_TYPE);

    public static RegistrySupplier< AttributeType<ThunderAttribute>> THUNDER = ATTRIBUTE_TYPE.register("custom_thunder", () -> AttributeType.ofNotInterpolated(ThunderAttribute.CODEC));

}
