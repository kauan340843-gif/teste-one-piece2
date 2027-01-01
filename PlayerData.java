package br.com.maresindomitos.character;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record PlayerData(int race, int faction, long bounty) {
    public static final PlayerData EMPTY = new PlayerData(-1, -1, 0);

    public static final Codec<PlayerData> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.INT.fieldOf("race").forGetter(PlayerData::race),
            Codec.INT.fieldOf("faction").forGetter(PlayerData::faction),
            Codec.LONG.fieldOf("bounty").forGetter(PlayerData::bounty)
    ).apply(i, PlayerData::new));

    public boolean created() { return race >= 0; }
}
