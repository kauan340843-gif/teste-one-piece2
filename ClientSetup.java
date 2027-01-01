package br.com.maresindomitos;

import br.com.maresindomitos.entities.ModEntities;
import br.com.maresindomitos.network.Net;
import br.com.maresindomitos.races.client.RaceLayer;
import br.com.maresindomitos.ui.CharacterScreen;
import br.com.maresindomitos.ui.ClientHandler;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;
import br.com.maresindomitos.entities.client.CorsarioModel;
import br.com.maresindomitos.entities.client.CorsarioRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@Mod(value = MaresIndomitos.MODID, dist = Dist.CLIENT)
public final class ClientSetup {
    public ClientSetup(IEventBus bus) {
        KeyMapping ability = key("habilidade", GLFW.GLFW_KEY_R);
        KeyMapping sheet = key("ficha", GLFW.GLFW_KEY_K);
        bus.addListener((RegisterKeyMappingsEvent e) -> {
            e.register(ability);
            e.register(sheet);
        });
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> {
            ClientHandler.tick();
            while (ability.consumeClick()) PacketDistributor.sendToServer(new Net.Ability(0));
            while (sheet.consumeClick()) {
                if (Minecraft.getInstance().screen == null) Minecraft.getInstance().setScreen(new CharacterScreen());
            }
        });
        bus.addListener((EntityRenderersEvent.AddLayers e) -> {
            for (var skin : e.getSkins()) {
                if (e.getSkin(skin) instanceof PlayerRenderer renderer) renderer.addLayer(new RaceLayer(renderer));
            }
        });
        bus.addListener((EntityRenderersEvent.RegisterLayerDefinitions e) ->
                e.registerLayerDefinition(CorsarioRenderer.LAYER, CorsarioModel::createLayer));
        bus.addListener((EntityRenderersEvent.RegisterRenderers e) ->
                e.registerEntityRenderer(ModEntities.CORSARIO.get(), CorsarioRenderer::new));
    }

    private static KeyMapping key(String name, int code) {
        return new KeyMapping("key.maresindomitos." + name, code, "key.categories.maresindomitos");
    }
}
