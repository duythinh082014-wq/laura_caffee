package com.lauracoffee;

import com.lauracoffee.brew.BrewAnimationManager;
import com.lauracoffee.item.ModItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LauraCoffeeMod implements ModInitializer {
    public static final String MOD_ID = "lauracoffee";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModItems.register();
        ServerTickEvents.END_SERVER_TICK.register(BrewAnimationManager::tickServer);
        LOGGER.info("[LauraCoffee] Đã tải mod Laura Coffee cho Fabric 1.20.1!");
    }
}
