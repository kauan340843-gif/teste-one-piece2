package br.com.maresindomitos.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class ModConfig_ {
    public enum Quality { BAIXO, MEDIO, ALTO, ULTRA }

    public static final ModConfigSpec SERVER_SPEC;
    public static final ModConfigSpec CLIENT_SPEC;
    public static final ModConfigSpec.DoubleValue CORSAIR_HEALTH;
    public static final ModConfigSpec.EnumValue<Quality> VFX_QUALITY;

    static {
        var server = new ModConfigSpec.Builder();
        CORSAIR_HEALTH = server.comment("Vida maxima dos Corsarios que surgirem a partir de agora")
                .defineInRange("corsairHealth", 30.0, 1.0, 1000.0);
        SERVER_SPEC = server.build();

        var client = new ModConfigSpec.Builder();
        VFX_QUALITY = client.comment("Qualidade dos efeitos (sera usada quando os VFX forem adicionados)")
                .defineEnum("vfxQuality", Quality.ALTO);
        CLIENT_SPEC = client.build();
    }

    private ModConfig_() {}
}
