package br.com.maresindomitos.character;

import br.com.maresindomitos.MaresIndomitos;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModAttachments {
    private static final DeferredRegister<AttachmentType<?>> TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MaresIndomitos.MODID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<PlayerData>> DATA = TYPES.register("personagem",
            () -> AttachmentType.builder(() -> PlayerData.EMPTY).serialize(PlayerData.CODEC).copyOnDeath().build());

    public static void register(IEventBus bus) { TYPES.register(bus); }

    private ModAttachments() {}
}
