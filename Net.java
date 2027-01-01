package br.com.maresindomitos.network;

import br.com.maresindomitos.MaresIndomitos;
import br.com.maresindomitos.character.CharacterService;
import br.com.maresindomitos.ui.ClientHandler;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class Net {
    /** servidor -> cliente: dados de um jogador */
    public record Sync(int entityId, int race, int faction, long bounty) implements CustomPacketPayload {
        public static final Type<Sync> TYPE = new Type<>(MaresIndomitos.id("sync"));
        public static final StreamCodec<ByteBuf, Sync> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Sync::entityId, ByteBufCodecs.VAR_INT, Sync::race,
                ByteBufCodecs.VAR_INT, Sync::faction, ByteBufCodecs.VAR_LONG, Sync::bounty, Sync::new);
        @Override public Type<Sync> type() { return TYPE; }
    }

    /** servidor -> cliente: resultado da roleta */
    public record Roll(int race) implements CustomPacketPayload {
        public static final Type<Roll> TYPE = new Type<>(MaresIndomitos.id("roll"));
        public static final StreamCodec<ByteBuf, Roll> CODEC =
                StreamCodec.composite(ByteBufCodecs.VAR_INT, Roll::race, Roll::new);
        @Override public Type<Roll> type() { return TYPE; }
    }

    /** cliente -> servidor: criar personagem (a raca e sorteada no servidor) */
    public record Create(int faction) implements CustomPacketPayload {
        public static final Type<Create> TYPE = new Type<>(MaresIndomitos.id("create"));
        public static final StreamCodec<ByteBuf, Create> CODEC =
                StreamCodec.composite(ByteBufCodecs.VAR_INT, Create::faction, Create::new);
        @Override public Type<Create> type() { return TYPE; }
    }

    /** cliente -> servidor: usar habilidade racial */
    public record Ability(int slot) implements CustomPacketPayload {
        public static final Type<Ability> TYPE = new Type<>(MaresIndomitos.id("ability"));
        public static final StreamCodec<ByteBuf, Ability> CODEC =
                StreamCodec.composite(ByteBufCodecs.VAR_INT, Ability::slot, Ability::new);
        @Override public Type<Ability> type() { return TYPE; }
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        var r = event.registrar("1");
        r.playToClient(Sync.TYPE, Sync.CODEC, (p, ctx) -> ClientHandler.sync(p));
        r.playToClient(Roll.TYPE, Roll.CODEC, (p, ctx) -> ClientHandler.roll(p.race()));
        r.playToServer(Create.TYPE, Create.CODEC, (p, ctx) -> {
            if (ctx.player() instanceof ServerPlayer sp) CharacterService.create(sp, p.faction());
        });
        r.playToServer(Ability.TYPE, Ability.CODEC, (p, ctx) -> {
            if (ctx.player() instanceof ServerPlayer sp) CharacterService.ability(sp);
        });
    }

    private Net() {}
}
