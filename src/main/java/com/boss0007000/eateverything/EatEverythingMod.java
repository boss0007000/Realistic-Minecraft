package com.boss0007000.eateverything;

import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/**
 * Eat Everything Mod - Makes every item in Minecraft edible.
 *
 * This mod uses Mixins to hook into the base Item class so that any item
 * which does not already have FoodProperties can be "eaten" by right-clicking
 * and holding. Eating a non-food item restores a small amount of hunger.
 *
 * Works for all vanilla items and for modded items that do not override
 * Item#use() with their own behaviour (e.g. most simple/ingredient items).
 */
@Mod(EatEverythingMod.MOD_ID)
public class EatEverythingMod {

    public static final String MOD_ID = "eateverything";
    private static final Logger LOGGER = LogUtils.getLogger();

    public EatEverythingMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        modEventBus.addListener(this::setup);
        MinecraftForge.EVENT_BUS.register(this);
        LOGGER.info("Eat Everything mod loaded! Every item is now edible.");
    }

    private void setup(final FMLCommonSetupEvent event) {
        LOGGER.info("Eat Everything setup complete.");
    }
}
