package br.com.maresindomitos.entities.client;

import br.com.maresindomitos.MaresIndomitos;
import br.com.maresindomitos.entities.Corsario;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class CorsarioRenderer extends MobRenderer<Corsario, CorsarioModel> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(MaresIndomitos.id("corsario"), "main");
    private static final ResourceLocation TEXTURE = MaresIndomitos.id("textures/entity/corsario.png");

    public CorsarioRenderer(EntityRendererProvider.Context context) {
        super(context, new CorsarioModel(context.bakeLayer(LAYER)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(Corsario entity) {
        return TEXTURE;
    }
}
