package org.exodusstudio.stellaris.common.network.packets;

import dev.architectury.networking.NetworkManager;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import org.exodusstudio.stellaris.Stellaris;
import org.exodusstudio.stellaris.common.entities.vehicles.RocketEntity;
import org.exodusstudio.stellaris.common.items.BiofluxGunItem;
import org.exodusstudio.stellaris.common.items.modules.space_suit.NightVisionModuleItem;
import org.exodusstudio.stellaris.common.items.space_suit.SpaceSuitBoots;
import org.exodusstudio.stellaris.common.keybinds.KeyVariables;
import org.jetbrains.annotations.NotNull;

/**
 * Packet to handle key inputs from client to server.
 * This send the key identifier and a condition (pressed or released).
 *
 */
public class KeyHandlerPacket implements CustomPacketPayload {

    public final String key;
    public final boolean condition;

    public static CustomPacketPayload.Type<KeyHandlerPacket> TYPE = new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(Stellaris.MOD_ID, "key_handler"));


    public static final StreamCodec<RegistryFriendlyByteBuf, KeyHandlerPacket> STREAM_CODEC = new StreamCodec<>() {

        @Override
        public @NotNull KeyHandlerPacket decode(RegistryFriendlyByteBuf buf) {
            return new KeyHandlerPacket(buf);
        }

        @Override
        public void encode(RegistryFriendlyByteBuf buf, KeyHandlerPacket packet) {
            buf.writeUtf(packet.key);
            buf.writeBoolean(packet.condition);
        }
    };

    public KeyHandlerPacket(String key, boolean condition) {
        this.key = key;
        this.condition = condition;
    }

    public KeyHandlerPacket(RegistryFriendlyByteBuf buffer) {
        this.key = buffer.readUtf();
        this.condition = buffer.readBoolean();
    }

    public static void handle(KeyHandlerPacket packet, NetworkManager.PacketContext context) {
        context.queue(() -> {
            if (!(context.getPlayer() instanceof ServerPlayer player)) {
                return;
            }

            switch (packet.key) {
                case "start_rocket":
                    if (player.getVehicle() != null && player.getVehicle() instanceof RocketEntity rocketEntity) {
                        rocketEntity.startRocket();
                    }
                    break;
                case "switch_jet_mode":
                    SpaceSuitBoots.switchJetSuitMode(player, player.getItemBySlot(EquipmentSlot.FEET));
                    break;
                case "night_vision":
                    NightVisionModuleItem.switchNightVision(player);
                    break;
                case "switch_bioflux_shot_size":
                    BiofluxGunItem.switchShotSize(player);
                    break;
                default:
                    KeyVariables.setKeyVariable(packet.key, player.getUUID(), packet.condition);
                    break;
            }
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }


}
