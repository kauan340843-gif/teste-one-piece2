package br.com.maresindomitos.factions;

import net.minecraft.network.chat.Component;

public enum Faction {
    PIRATA("pirata"), GUARDA("guarda"), CACADOR("cacador");

    public final String key;

    Faction(String key) { this.key = key; }

    public Component title() { return Component.translatable("faction.maresindomitos." + key); }

    public Component description() { return Component.translatable("faction.maresindomitos." + key + ".desc"); }

    public static Faction byId(int id) { return id >= 0 && id < values().length ? values()[id] : null; }
}
