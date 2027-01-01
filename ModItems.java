package br.com.maresindomitos.items;

import br.com.maresindomitos.MaresIndomitos;
import br.com.maresindomitos.entities.ModEntities;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MaresIndomitos.MODID);
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MaresIndomitos.MODID);

    public static final DeferredItem<Item> DOBRAO = ITEMS.registerSimpleItem("dobrao");

    public static final DeferredItem<Item> TONICO = ITEMS.registerSimpleItem("tonico",
            new Item.Properties().stacksTo(16).food(new FoodProperties.Builder()
                    .alwaysEdible()
                    .effect(() -> new MobEffectInstance(MobEffects.HEAL, 1, 1), 1.0F)
                    .build()));

    public static final DeferredItem<SwordItem> SABRE_DA_MARE = sword("sabre_da_mare", Tiers.IRON, 3, -2.2F, Rarity.COMMON);
    public static final DeferredItem<SwordItem> LAMINA_RUBRA = sword("lamina_rubra", Tiers.DIAMOND, 4, -2.4F, Rarity.RARE);
    public static final DeferredItem<SwordItem> PRESA_DO_ABISMO = sword("presa_do_abismo", Tiers.NETHERITE, 6, -2.8F, Rarity.EPIC);

    public static final DeferredItem<DeferredSpawnEggItem> CORSARIO_EGG = ITEMS.register("corsario_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.CORSARIO, 0x7A1F24, 0xE0B04A, new Item.Properties()));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("principal",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.maresindomitos"))
                    .icon(() -> LAMINA_RUBRA.get().getDefaultInstance())
                    .displayItems((params, out) -> ITEMS.getEntries().forEach(e -> out.accept(e.get())))
                    .build());

    private static DeferredItem<SwordItem> sword(String name, Tier tier, int damage, float speed, Rarity rarity) {
        return ITEMS.register(name, () -> new SwordItem(tier, new Item.Properties()
                .rarity(rarity)
                .attributes(SwordItem.createAttributes(tier, damage, speed))));
    }

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
        TABS.register(bus);
    }

    private ModItems() {}
}
