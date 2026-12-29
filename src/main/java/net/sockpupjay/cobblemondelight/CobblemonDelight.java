package net.sockpupjay.cobblemondelight;

import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.sockpupjay.cobblemondelight.item.ModItems;
import net.sockpupjay.cobblemondelight.loot.ModLootModifiers;
import org.slf4j.Logger;

@Mod(CobblemonDelight.MOD_ID)
public class CobblemonDelight {
    public static final String MOD_ID = "cobblemondelight";
    public static final Logger LOGGER = LogUtils.getLogger();

    public CobblemonDelight(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);

        NeoForge.EVENT_BUS.register(this);
        ModItems.register(modEventBus);
        ModLootModifiers.register(modEventBus);

        modEventBus.addListener(this::addCreative);
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        LOGGER.info("HELLO FROM COMMON SETUP");

        if (Config.LOG_DIRT_BLOCK.getAsBoolean()) {
            LOGGER.info("DIRT BLOCK >> {}", BuiltInRegistries.BLOCK.getKey(Blocks.DIRT));
        }

        LOGGER.info("{}{}", Config.MAGIC_NUMBER_INTRODUCTION.get(), Config.MAGIC_NUMBER.getAsInt());

        Config.ITEM_STRINGS.get().forEach((item) -> LOGGER.info("ITEM >> {}", item));
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(ModItems.RAW_POKEBEEF);
            event.accept(ModItems.RAW_POKECHICKEN);
            event.accept(ModItems.RAW_POKEFISH);
            event.accept(ModItems.RAW_POKELAMB);
            event.accept(ModItems.RAW_POKEPORK);
            event.accept(ModItems.POKEBEEF);
            event.accept(ModItems.POKECHICKEN);
            event.accept(ModItems.POKEFISH);
            event.accept(ModItems.POKELAMB);
            event.accept(ModItems.POKEPORK);
            event.accept(ModItems.PLANTMATTER);
            event.accept(ModItems.BUGMATTER);
        }
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        LOGGER.info("HELLO from server starting");
    }
}
