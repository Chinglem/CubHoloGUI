package com.vrcub.mcvrgrabber;

import com.mojang.logging.LogUtils;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import org.slf4j.Logger;

public class McVrGrabberClient implements ClientModInitializer {
    static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public void onInitializeClient() {
        LOGGER.info("[mcvrgrabber] client init");
        CubHoloGuiConfig.load();
        UiDragController.setModEnabled(CubHoloGuiConfig.isModEnabled());
        ClientTickEvents.END_CLIENT_TICK.register(UiDragController::tick);
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) ->
            UiEditModeButtonManager.attach(screen, scaledWidth, scaledHeight)
        );
    }
}
