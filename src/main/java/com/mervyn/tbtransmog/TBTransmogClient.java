package com.mervyn.tbtransmog;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Environment(EnvType.CLIENT)
public class TBTransmogClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("tbtransmog");

    @Override
    public void onInitializeClient() {
        LOGGER.info("Traveler's Backpack Transmog Compat loaded.");
    }
}
