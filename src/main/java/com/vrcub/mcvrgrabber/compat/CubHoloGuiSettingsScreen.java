package com.vrcub.mcvrgrabber.compat;

import com.vrcub.mcvrgrabber.CubHoloGuiConfig;
import com.vrcub.mcvrgrabber.UiDragController;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public final class CubHoloGuiSettingsScreen extends Screen {
    private final Screen parent;

    public CubHoloGuiSettingsScreen(Screen parent) {
        super(Component.translatable("holoui.config.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2 - 100;
        int startY = this.height / 2 - 20;
        this.addRenderableWidget(Button.builder(buildModEnabledLabel(), clicked -> {
            boolean enabled = !UiDragController.isModEnabled();
            UiDragController.setModEnabled(enabled);
            CubHoloGuiConfig.setModEnabled(enabled);
            CubHoloGuiConfig.save();
            clicked.setMessage(buildModEnabledLabel());
        }).bounds(centerX, startY, 200, 20).build());

        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, clicked ->
            this.minecraft.setScreenAndShow(this.parent)
        ).bounds(centerX, startY + 28, 200, 20).build());
    }

    private Component buildModEnabledLabel() {
        return UiDragController.isModEnabled()
            ? Component.translatable("holoui.config.enabled_on")
            : Component.translatable("holoui.config.enabled_off");
    }
}
