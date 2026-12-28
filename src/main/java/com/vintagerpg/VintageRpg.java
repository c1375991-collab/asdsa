package com.vintagerpg;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(VintageRpg.ID)
public class VintageRpg {
    public static final String ID = "vintagerpg";

    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, ID);
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, ID);

    public static final RegistryObject<Item> LAUNCHER = ITEMS.register("at_launcher",
            () -> new LauncherItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> ROCKET = ITEMS.register("rocket",
            () -> new Item(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<EntityType<RocketEntity>> ROCKET_ENTITY = ENTITIES.register("rocket",
            () -> EntityType.Builder.<RocketEntity>of(RocketEntity::new, MobCategory.MISC)
                    .sized(0.4F, 0.4F).clientTrackingRange(10).updateInterval(1).build("rocket"));

    public static final RegistryObject<SoundEvent> SHOOT = sound("shoot");
    public static final RegistryObject<SoundEvent> EXPLODE = sound("explode");
    public static final RegistryObject<SoundEvent> RELOAD_START = sound("reload_start");
    public static final RegistryObject<SoundEvent> RELOAD_INSERT = sound("reload_insert");
    public static final RegistryObject<SoundEvent> RELOAD_LOCK = sound("reload_lock");
    public static final RegistryObject<SoundEvent> EMPTY = sound("empty");

    public static final ForgeConfigSpec CONFIG;
    public static final ForgeConfigSpec.BooleanValue DESTROY_BLOCKS;
    public static final ForgeConfigSpec.DoubleValue POWER;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        DESTROY_BLOCKS = b.comment(
                "When enabled, rocket impacts break blocks on the server; all connected players see the same result."
        ).define("destroyBlocks", true);
        POWER = b.comment("Explosion power (TNT = 4)").defineInRange("explosionPower", 4.0, 1.0, 10.0);
        CONFIG = b.build();
    }

    private static RegistryObject<SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(ID, name)));
    }

    public VintageRpg() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        Network.register();
        ITEMS.register(bus);
        ENTITIES.register(bus);
        SOUNDS.register(bus);
        bus.addListener(this::addToTabs);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, CONFIG);
    }

    private void addToTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(LAUNCHER);
            event.accept(ROCKET);
        }
    }
}
