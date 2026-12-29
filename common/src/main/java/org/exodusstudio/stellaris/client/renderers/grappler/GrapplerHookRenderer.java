package org.exodusstudio.stellaris.client.renderers.grappler;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.FishingHookRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.exodusstudio.stellaris.client.renderers.mobs.heartofluna.HeartOfLunaWorldEffects;
import org.exodusstudio.stellaris.common.entities.projectiles.GrapplerHook;
import org.exodusstudio.stellaris.common.items.GrapplerItem;

public class GrapplerHookRenderer extends EntityRenderer<GrapplerHook, FishingHookRenderState> {

    private static final int CORE_COLOR = 0xFFD8FF9C;
    private static final int GLOW_COLOR = 0x807AE84A;

    public GrapplerHookRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public FishingHookRenderState createRenderState() {
        return new FishingHookRenderState();
    }

    @Override
    public void extractRenderState(GrapplerHook hook, FishingHookRenderState state, float partialTick) {
        super.extractRenderState(hook, state, partialTick);
        state.lineOriginOffset = hook.getOwner() instanceof Player owner ? getMuzzlePosition(owner, partialTick).subtract(hook.getPosition(partialTick)) : Vec3.ZERO;
    }

    @Override
    public void submit(FishingHookRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        Vec3 muzzle = state.lineOriginOffset;
        double spin = state.ageInTicks * 0.1D;
        double scroll = -state.ageInTicks * 0.15D;
        collector.submitCustomGeometry(poseStack, RenderTypes.beaconBeam(BeaconRenderer.BEAM_LOCATION, false),
                (pose, buffer) -> HeartOfLunaWorldEffects.beam(pose, buffer, muzzle, Vec3.ZERO, 0.01D, 0.03D, spin, scroll, CORE_COLOR, 4));
        collector.submitCustomGeometry(poseStack, RenderTypes.beaconBeam(BeaconRenderer.BEAM_LOCATION, true),
                (pose, buffer) -> HeartOfLunaWorldEffects.beam(pose, buffer, muzzle, Vec3.ZERO, 0.025D, 0.08D, -spin, scroll, GLOW_COLOR, 6));
        super.submit(state, poseStack, collector, camera);
    }

    private static Vec3 getMuzzlePosition(Player owner, float partialTick) {
        Minecraft minecraft = Minecraft.getInstance();
        HumanoidArm arm = owner.getMainHandItem().getItem() instanceof GrapplerItem ? owner.getMainArm() : owner.getMainArm().getOpposite();
        int side = arm == HumanoidArm.RIGHT ? 1 : -1;

        if (owner == minecraft.player && minecraft.options.getCameraType().isFirstPerson()) {
            float fov = minecraft.options.fov().get();
            Vec3 offset = minecraft.gameRenderer.getMainCamera().getNearPlane(fov).getPointOnPlane(side * 0.59F, -0.46F).scale(960.0D / fov);
            return owner.getEyePosition(partialTick).add(offset);
        }

        float bodyRotation = Mth.lerp(partialTick, owner.yBodyRotO, owner.yBodyRot) * Mth.DEG_TO_RAD;
        double sin = Mth.sin(bodyRotation);
        double cos = Mth.cos(bodyRotation);
        double right = side * 0.35D * owner.getScale();
        double forward = 0.8D * owner.getScale();
        double down = 0.45D * owner.getScale() + (owner.isCrouching() ? 0.1875D : 0.0D);
        return owner.getEyePosition(partialTick).add(-cos * right - sin * forward, -down, -sin * right + cos * forward);
    }

    @Override
    protected boolean affectedByCulling(GrapplerHook hook) {
        return false;
    }
}
