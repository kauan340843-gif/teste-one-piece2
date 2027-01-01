package br.com.maresindomitos.entities.client;

import br.com.maresindomitos.animations.CorsarioAnimations;
import br.com.maresindomitos.entities.Corsario;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;

public class CorsarioModel extends HierarchicalModel<Corsario> {
    private final ModelPart root;
    private final ModelPart head;

    public CorsarioModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(24, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                        .texOffs(54, 18).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.3F))
                        .texOffs(118, 18).addBox(-1.0F, -6.0F, 4.0F, 2.0F, 6.0F, 1.0F)
                        .texOffs(114, 30).addBox(-3.0F, -2.0F, -4.5F, 6.0F, 3.0F, 1.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(56, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F)
                        .texOffs(0, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 14.0F, 4.0F, new CubeDeformation(0.35F))
                        .texOffs(32, 30).addBox(-4.0F, 9.0F, -2.0F, 8.0F, 2.0F, 4.0F, new CubeDeformation(0.55F))
                        .texOffs(0, 37).addBox(-1.5F, 8.5F, -3.2F, 3.0F, 3.0F, 1.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                        .texOffs(80, 0).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 9.0F, 4.0F, new CubeDeformation(0.2F))
                        .texOffs(0, 30).addBox(-3.0F, 7.0F, -2.0F, 4.0F, 3.0F, 4.0F)
                        .texOffs(56, 30).addBox(-3.0F, 6.0F, -2.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.35F))
                        .texOffs(8, 37).addBox(-1.5F, 8.0F, -3.0F, 1.0F, 1.0F, 3.0F)
                        .texOffs(106, 30).addBox(-2.5F, 6.5F, -4.0F, 3.0F, 4.0F, 1.0F)
                        .texOffs(0, 18).addBox(-1.5F, 7.5F, -14.0F, 1.0F, 2.0F, 10.0F),
                PartPose.offset(-5.0F, 2.0F, 0.0F));

        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                        .texOffs(96, 0).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 9.0F, 4.0F, new CubeDeformation(0.2F))
                        .texOffs(16, 30).addBox(-1.0F, 7.0F, -2.0F, 4.0F, 3.0F, 4.0F)
                        .texOffs(72, 30).addBox(-1.0F, 6.0F, -2.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.35F))
                        .texOffs(88, 30).addBox(-1.0F, -2.5F, -2.0F, 5.0F, 2.0F, 4.0F, new CubeDeformation(0.4F)),
                PartPose.offset(5.0F, 2.0F, 0.0F));

        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                        .texOffs(22, 18).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                        .texOffs(86, 18).addBox(-2.0F, 8.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.25F)),
                PartPose.offset(-1.9F, 12.0F, 0.0F));

        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                        .texOffs(38, 18).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                        .texOffs(102, 18).addBox(-2.0F, 8.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.25F)),
                PartPose.offset(1.9F, 12.0F, 0.0F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(Corsario entity, float limbSwing, float limbSwingAmount, float age,
                          float headYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        head.yRot = headYaw * Mth.DEG_TO_RAD;
        head.xRot = headPitch * Mth.DEG_TO_RAD;
        animateWalk(CorsarioAnimations.WALK, limbSwing, limbSwingAmount, 1.6F, 2.5F);
        animate(entity.idleState, CorsarioAnimations.IDLE, age);
        animate(entity.attackState, CorsarioAnimations.ATTACK, age);
    }
}
