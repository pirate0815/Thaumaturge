package dev.overgrown.thaumaturge.spell.impl.potentia.render;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.overgrown.thaumaturge.client.render.LaserRenderer;
import dev.overgrown.thaumaturge.spell.impl.potentia.entity.SpellBoltEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import java.awt.*;

@Environment(EnvType.CLIENT)
public class SpellBoltRenderer extends EntityRenderer<SpellBoltEntity> {

    private static final LaserRenderer LASER_RENDERER = new LaserRenderer(
            Color.WHITE);

    public SpellBoltRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public ResourceLocation getTextureLocation(SpellBoltEntity entity) {return null;}

    @Override
    public void render(SpellBoltEntity entity, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light) {
        var caster = entity.getCaster();

        if (caster == null) {
            return;
        }

        var originPos = caster.getPosition(tickDelta).add(0, caster.getBbHeight() / 2.4F, 0);

        matrices.pushPose();
        var entityPos = new Vec3(entity.getX(), entity.getY(), entity.getZ());
        var targetPos = originPos.add(entityPos.subtract(originPos).normalize().scale(50));
        this.translateToOrigin(matrices, entityPos, originPos);
        int segments = 20;
        float lengthMultiplier = (float) (entityPos.distanceTo(originPos) / originPos.distanceTo(targetPos));
        var spread = 10 / 16F;

        var segmentPartVec = targetPos.subtract(originPos).scale(1F / segments);
        var startVec = originPos;
        var randomStart = RandomSource.create(entity.getId());
        var opacity = entity.getOpacity(tickDelta);

        for (int i = 0; i < segments; i++) {
            var startProgress = (1F / segments) * i;
            var endProgress = (1F / segments) * (i + 1);
            var currentProgress = lengthMultiplier <= startProgress ? 0F : (lengthMultiplier >= endProgress ? 1F : (lengthMultiplier - startProgress) / (endProgress - startProgress));

            if (currentProgress > 0F) {
                var end = i == segments - 1 ? targetPos : originPos.add(segmentPartVec.scale(i + 1)).add(randomizeVector(randomStart, spread));
                var offset = startVec.subtract(originPos);

                matrices.pushPose();
                matrices.translate(offset.x, offset.y, offset.z);
                LASER_RENDERER.opacity(opacity);
                LASER_RENDERER.length((float) (startVec.distanceTo(end) * currentProgress));
                LASER_RENDERER
                        .faceAndRender(matrices, vertexConsumers, startVec, end, 1, tickDelta);
                matrices.popPose();
                startVec = end;
            }
        }

        matrices.popPose();
    }

    private void translateToOrigin(PoseStack matrixStack, Vec3 entityPos, Vec3 origin) {
        var delta = origin.subtract(entityPos);
        matrixStack.translate(delta.x, delta.y, delta.z);
    }

    private static Vec3 randomizeVector(RandomSource random, float spread) {
        return new Vec3((random.nextFloat() - 0.5F) * 2F * spread, (random.nextFloat() - 0.5F) * 2F * spread, (random.nextFloat() - 0.5F) * 2F * spread);
    }
}