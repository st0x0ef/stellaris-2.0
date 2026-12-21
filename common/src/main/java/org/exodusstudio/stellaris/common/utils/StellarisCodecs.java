package org.exodusstudio.stellaris.common.utils;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Util;
import org.joml.Vector3f;

import java.util.List;

public class StellarisCodecs {

    public static final Codec<Vector3f> VECTOR3F = Codec.FLOAT.listOf()
            .comapFlatMap((input) -> Util.fixedSize(input, 3).map((d) -> new Vector3f(d.getFirst(), d.get(1),d.get(2))),
                    (vec) -> List.of(vec.x(), vec.y(), vec.z()));

    public static final StreamCodec<ByteBuf, Vector3f> VECTOR3F_STREAMCODEC = new StreamCodec<ByteBuf, Vector3f>() {
        public Vector3f decode(final ByteBuf input) {
            return FriendlyByteBuf.readVector3f(input);
        }

        public void encode(final ByteBuf output, final Vector3f value) {
            FriendlyByteBuf.writeVector3f(output, value);
        }
    };


}
