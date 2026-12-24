package org.exodusstudio.stellaris.client.renderers;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import org.exodusstudio.stellaris.common.radiation.Mutation;
import org.exodusstudio.stellaris.common.radiation.MutationState;
import org.joml.Vector3f;

public class MutationRenderer {

    public static void apply(MutationState state, HumanoidModel<?> model) {
        apply(state.current(), model);
    }

    public static void apply(Mutation mutation, HumanoidModel<?> model) {
        scale(model.head, mutation.headScale());
        scale(model.leftArm, mutation.leftArmScale());
        scale(model.rightArm, mutation.rightArmScale());
        scale(model.leftLeg, mutation.leftLegScale());
        scale(model.rightLeg, mutation.rightLegScale());
    }

    // Assignment (=), not *=, so nothing compounds frame after frame.
    private static void scale(ModelPart part, Vector3f s) {
        part.xScale = s.x;
        part.yScale = s.y;
        part.zScale = s.z;
    }
}
