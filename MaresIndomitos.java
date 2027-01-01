package br.com.maresindomitos;

import br.com.maresindomitos.character.CharacterService;
import br.com.maresindomitos.character.ModAttachments;
import br.com.maresindomitos.config.ModConfig_;
import br.com.maresindomitos.network.Net;
import br.com.maresindomitos.entities.ModEntities;
import br.com.maresindomitos.items.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(MaresIndomitos.MODID)
public final class MaresIndomitos {
    public static final String MODID = "maresindomitos";

    public MaresIndomitos(IEventBus bus, ModContainer container) {
        ModItems.register(bus);
        ModAttachments.register(bus);
        bus.addListener(Net::register);
        CharacterService.register();
        ModEntities.register(bus);
        container.registerConfig(ModConfig.Type.SERVER, ModConfig_.SERVER_SPEC);
        container.registerConfig(ModConfig.Type.CLIENT, ModConfig_.CLIENT_SPEC);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
