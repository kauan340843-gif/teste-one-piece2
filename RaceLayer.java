package br.com.maresindomitos.races.client;

import br.com.maresindomitos.MaresIndomitos;
import br.com.maresindomitos.character.ModAttachments;
import br.com.maresindomitos.races.Race;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;

/** Tracos 3D de cada raca no corpo do jogador. */
public class RaceLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private final ModelPart root = createLayer().bakeRoot();

    public RaceLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    private static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("ears", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5F, -11, -1, 3, 3, 1).texOffs(0, 0).addBox(-4, -12, -1, 1, 1, 1)
                .texOffs(0, 0).addBox(1.5F, -11, -1, 3, 3, 1).texOffs(0, 0).addBox(3, -12, -1, 1, 1, 1), PartPose.ZERO);
        root.addOrReplaceChild("fins", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6, -6, -1, 2, 4, 1).texOffs(0, 0).addBox(4, -6, -1, 2, 4, 1)
                .texOffs(0, 0).addBox(-0.5F, -11, -2, 1, 3, 5), PartPose.ZERO);
        root.addOrReplaceChild("horns", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4, -10, -3, 2, 2, 2).texOffs(0, 0).addBox(-4.5F, -12, -3, 1, 2, 1)
                .texOffs(0, 0).addBox(2, -10, -3, 2, 2, 2).texOffs(0, 0).addBox(3.5F, -12, -3, 1, 2, 1), PartPose.ZERO);
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1, 0, 0, 2, 2, 8), PartPose.offsetAndRotation(0, 10, 2, -0.5F, 0, 0));
        root.addOrReplaceChild("right_wing", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-12, -3, 0, 12, 3, 1).texOffs(0, 0).addBox(-11, 0, 0, 9, 3, 1)
                .texOffs(0, 0).addBox(-10, 3, 0, 5, 3, 1), PartPose.offset(-1, 3, 2.5F));
        root.addOrReplaceChild("left_wing", CubeListBuilder.create()
                .texOffs(0, 0).addBox(0, -3, 0, 12, 3, 1).texOffs(0, 0).addBox(2, 0, 0, 9, 3, 1)
                .texOffs(0, 0).addBox(5, 3, 0, 5, 3, 1), PartPose.offset(1, 3, 2.5F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick, float age, float yaw, float pitch) {
        Race race = Race.byId(player.getData(ModAttachments.DATA).race());
        if (race == null || race == Race.HUMANO || player.isInvisible()) return;
        var vc = buffers.getBuffer(RenderType.entityCutoutNoCull(
                MaresIndomitos.id("textures/entity/race/" + race.key + ".png")));

        pose.pushPose();
        getParentModel().head.translateAndRotate(pose);
        String headPart = race == Race.FERINO ? "ears" : race == Race.ABISSAL ? "fins"
                : race == Race.UMBRAL ? "horns" : null;
        if (headPart != null) root.getChild(headPart).render(pose, vc, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();

        pose.pushPose();
        getParentModel().body.translateAndRotate(pose);
        if (race == Race.FERINO || race == Race.UMBRAL) {
            ModelPart tail = root.getChild("tail");
            tail.yRot = Mth.sin(age * 0.12F) * 0.4F;
            tail.render(pose, vc, light, OverlayTexture.NO_OVERLAY);
        }
        if (race == Race.ALADO) {
            float flap = 0.5F + Mth.sin(age * (player.onGround() ? 0.08F : 0.5F)) * (player.onGround() ? 0.12F : 0.5F);
            ModelPart right = root.getChild("right_wing"), left = root.getChild("left_wing");
            right.yRot = flap;
            left.yRot = -flap;
            right.render(pose, vc, light, OverlayTexture.NO_OVERLAY);
            left.render(pose, vc, light, OverlayTexture.NO_OVERLAY);
        }
        pose.popPose();
    }
}
