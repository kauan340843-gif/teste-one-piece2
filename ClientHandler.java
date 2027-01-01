package br.com.maresindomitos.ui;

import br.com.maresindomitos.character.ModAttachments;
import br.com.maresindomitos.character.PlayerData;
import br.com.maresindomitos.network.Net;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

public final class ClientHandler {
    private static boolean pendingOpen;

    public static void sync(Net.Sync s) {
        var mc = Minecraft.getInstance();
        if (mc.level == null || !(mc.level.getEntity(s.entityId()) instanceof Player player)) return;
        player.setData(ModAttachments.DATA, new PlayerData(s.race(), s.faction(), s.bounty()));
        if (player == mc.player) pendingOpen = s.race() < 0;
    }

    public static void roll(int race) {
        if (Minecraft.getInstance().screen instanceof CharacterScreen screen) screen.spin(race);
    }

    /** abre a criacao assim que nenhuma outra tela estiver aberta */
    public static void tick() {
        var mc = Minecraft.getInstance();
        if (pendingOpen && mc.player != null && mc.screen == null) {
            pendingOpen = false;
            mc.setScreen(new CharacterScreen());
        }
    }

    private ClientHandler() {}
}
