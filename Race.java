package br.com.maresindomitos.races;

import net.minecraft.network.chat.Component;

public enum Race {
    // chance, vida extra, velocidade, dano, armadura
    HUMANO("humano", 40, 2, 0.00, 1.0, 1, 0xFFC9A66B),
    FERINO("ferino", 22, 0, 0.18, 0.5, 0, 0xFFE0A030),
    ABISSAL("abissal", 20, 4, 0.00, 1.5, 1, 0xFF2E8B9A),
    ALADO("alado", 12, -2, 0.08, 0.5, 0, 0xFFE8E4F5),
    UMBRAL("umbral", 6, -2, 0.05, 2.5, 0, 0xFF6A2E8A);

    public final String key;
    public final int chance;
    public final double health, speed, damage, armor;
    public final int color;

    Race(String key, int chance, double health, double speed, double damage, double armor, int color) {
        this.key = key; this.chance = chance; this.health = health; this.speed = speed;
        this.damage = damage; this.armor = armor; this.color = color;
    }

    public Component title() { return Component.translatable("race.maresindomitos." + key); }

    public static Race byId(int id) { return id >= 0 && id < values().length ? values()[id] : null; }

    /** roll: 0..99 */
    public static Race fromRoll(int roll) {
        for (Race race : values()) {
            roll -= race.chance;
            if (roll < 0) return race;
        }
        return HUMANO;
    }
}
