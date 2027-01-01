package br.com.maresindomitos.character;

import br.com.maresindomitos.MaresIndomitos;
import br.com.maresindomitos.entities.Corsario;
import br.com.maresindomitos.factions.Faction;
import br.com.maresindomitos.items.ModItems;
import br.com.maresindomitos.network.Net;
import br.com.maresindomitos.races.Race;
import net.minecraft.commands.Commands;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Toda a regra de personagem roda no servidor. */
public final class CharacterService {
    private static final Map<UUID, Long> COOLDOWNS = new HashMap<>();

    public static void register() {
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent e) -> refresh(e.getEntity()));
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerRespawnEvent e) -> refresh(e.getEntity()));
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerChangedDimensionEvent e) -> refresh(e.getEntity()));
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> COOLDOWNS.remove(e.getEntity().getUUID()));
        NeoForge.EVENT_BUS.addListener((PlayerEvent.StartTracking e) -> {
            if (e.getTarget() instanceof ServerPlayer target && e.getEntity() instanceof ServerPlayer viewer) {
                PacketDistributor.sendToPlayer(viewer, packet(target));
            }
        });
        NeoForge.EVENT_BUS.addListener(CharacterService::onDeath);
        NeoForge.EVENT_BUS.addListener(CharacterService::commands);
    }

    private static Net.Sync packet(ServerPlayer p) {
        PlayerData d = p.getData(ModAttachments.DATA);
        return new Net.Sync(p.getId(), d.race(), d.faction(), d.bounty());
    }

    private static void sync(ServerPlayer p) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(p, packet(p));
    }

    private static void refresh(net.minecraft.world.entity.player.Player player) {
        if (player instanceof ServerPlayer p) {
            applyStats(p);
            sync(p);
        }
    }

    public static void create(ServerPlayer p, int factionId) {
        Faction faction = Faction.byId(factionId);
        if (faction == null || p.getData(ModAttachments.DATA).created()) return;
        Race race = Race.fromRoll(p.getRandom().nextInt(100));
        long bounty = faction == Faction.PIRATA ? 1000 : 0;
        p.setData(ModAttachments.DATA, new PlayerData(race.ordinal(), factionId, bounty));
        applyStats(p);
        p.setHealth(p.getMaxHealth());
        switch (faction) {
            case PIRATA -> { give(p, ModItems.SABRE_DA_MARE.get(), 1); give(p, ModItems.DOBRAO.get(), 5); }
            case GUARDA -> { give(p, ModItems.SABRE_DA_MARE.get(), 1); give(p, ModItems.TONICO.get(), 4); }
            case CACADOR -> { give(p, ModItems.DOBRAO.get(), 20); give(p, ModItems.TONICO.get(), 1); }
        }
        sync(p);
        PacketDistributor.sendToPlayer(p, new Net.Roll(race.ordinal()));
    }

    private static void give(ServerPlayer p, Item item, int count) {
        ItemStack stack = new ItemStack(item, count);
        if (!p.getInventory().add(stack)) p.drop(stack, false);
    }

    private static void applyStats(ServerPlayer p) {
        Race race = Race.byId(p.getData(ModAttachments.DATA).race());
        modifier(p, Attributes.MAX_HEALTH, race == null ? 0 : race.health, AttributeModifier.Operation.ADD_VALUE);
        modifier(p, Attributes.MOVEMENT_SPEED, race == null ? 0 : race.speed, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        modifier(p, Attributes.ATTACK_DAMAGE, race == null ? 0 : race.damage, AttributeModifier.Operation.ADD_VALUE);
        modifier(p, Attributes.ARMOR, race == null ? 0 : race.armor, AttributeModifier.Operation.ADD_VALUE);
        modifier(p, Attributes.WATER_MOVEMENT_EFFICIENCY, race == Race.ABISSAL ? 0.8 : 0, AttributeModifier.Operation.ADD_VALUE);
        modifier(p, Attributes.OXYGEN_BONUS, race == Race.ABISSAL ? 10 : 0, AttributeModifier.Operation.ADD_VALUE);
        modifier(p, Attributes.SAFE_FALL_DISTANCE, race == Race.ALADO ? 12 : race == Race.FERINO ? 3 : 0,
                AttributeModifier.Operation.ADD_VALUE);
        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
    }

    private static void modifier(ServerPlayer p, Holder<Attribute> attribute, double value,
                                 AttributeModifier.Operation op) {
        var instance = p.getAttribute(attribute);
        if (instance == null) return;
        var id = MaresIndomitos.id("raca");
        instance.removeModifier(id);
        if (value != 0) instance.addPermanentModifier(new AttributeModifier(id, value, op));
    }

    public static void ability(ServerPlayer p) {
        Race race = Race.byId(p.getData(ModAttachments.DATA).race());
        if (race == null || p.isSpectator() || !p.isAlive()) return;
        long now = p.serverLevel().getServer().getTickCount();
        long ready = COOLDOWNS.getOrDefault(p.getUUID(), 0L);
        if (now < ready) {
            p.displayClientMessage(Component.translatable("msg.maresindomitos.cooldown", (ready - now + 19) / 20), true);
            return;
        }
        int seconds = switch (race) {
            case HUMANO -> {
                effect(p, MobEffects.DAMAGE_BOOST, 160, 0);
                effect(p, MobEffects.DAMAGE_RESISTANCE, 160, 0);
                burst(p, ParticleTypes.CRIT, 40);
                yield 30;
            }
            case FERINO -> {
                area(p, 4, 6, 0.3, ParticleTypes.ELECTRIC_SPARK);
                effect(p, MobEffects.MOVEMENT_SPEED, 100, 1);
                yield 15;
            }
            case ABISSAL -> {
                area(p, 5, p.isInWaterOrRain() ? 8 : 4, 1.4, ParticleTypes.SPLASH);
                yield 14;
            }
            case ALADO -> {
                var look = p.getLookAngle();
                p.setDeltaMovement(look.x * 0.9, 1.0, look.z * 0.9);
                p.hurtMarked = true;
                effect(p, MobEffects.SLOW_FALLING, 160, 0);
                burst(p, ParticleTypes.END_ROD, 30);
                yield 12;
            }
            case UMBRAL -> {
                effect(p, MobEffects.DAMAGE_BOOST, 120, 1);
                effect(p, MobEffects.NIGHT_VISION, 400, 0);
                burst(p, ParticleTypes.SOUL_FIRE_FLAME, 50);
                yield 40;
            }
        };
        COOLDOWNS.put(p.getUUID(), now + seconds * 20L);
    }

    private static void effect(ServerPlayer p, Holder<net.minecraft.world.effect.MobEffect> e, int ticks, int level) {
        p.addEffect(new MobEffectInstance(e, ticks, level));
    }

    private static void burst(ServerPlayer p, ParticleOptions particle, int count) {
        p.serverLevel().sendParticles(particle, p.getX(), p.getY() + 1, p.getZ(), count, 0.6, 0.8, 0.6, 0.1);
    }

    private static void area(ServerPlayer p, double radius, float damage, double push, ParticleOptions particle) {
        for (LivingEntity target : p.serverLevel().getEntitiesOfClass(LivingEntity.class,
                p.getBoundingBox().inflate(radius), e -> e != p && e.isAlive() && !p.isAlliedTo(e))) {
            if (target instanceof ServerPlayer other && !p.canHarmPlayer(other)) continue;
            if (target.hurt(p.damageSources().playerAttack(p), damage)) {
                target.knockback(push, p.getX() - target.getX(), p.getZ() - target.getZ());
            }
        }
        for (int i = 0; i < 48; i++) {
            double a = Math.PI * 2 * i / 48;
            p.serverLevel().sendParticles(particle, p.getX() + Math.cos(a) * radius * 0.8, p.getY() + 0.4,
                    p.getZ() + Math.sin(a) * radius * 0.8, 4, 0.2, 0.3, 0.2, 0.05);
        }
    }

    private static void onDeath(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer p) || event.getEntity() == p) return;
        PlayerData d = p.getData(ModAttachments.DATA);
        Faction faction = Faction.byId(d.faction());
        if (faction == null) return;
        long gain = 0;
        if (event.getEntity() instanceof Corsario) {
            if (faction == Faction.CACADOR) give(p, ModItems.DOBRAO.get(), 3);
            if (faction == Faction.GUARDA) give(p, ModItems.DOBRAO.get(), 1);
            if (faction == Faction.PIRATA) gain = 100;
        } else if (event.getEntity() instanceof Villager) {
            gain = 500;
        }
        if (gain > 0) {
            p.setData(ModAttachments.DATA, new PlayerData(d.race(), d.faction(), d.bounty() + gain));
            sync(p);
            p.displayClientMessage(Component.translatable("msg.maresindomitos.bounty", d.bounty() + gain), true);
        }
    }

    private static void commands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(MaresIndomitos.MODID)
                .requires(s -> s.hasPermission(2))
                .then(Commands.literal("resetar").executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    p.setData(ModAttachments.DATA, PlayerData.EMPTY);
                    COOLDOWNS.remove(p.getUUID());
                    applyStats(p);
                    sync(p);
                    return 1;
                })));
    }

    private CharacterService() {}
}
