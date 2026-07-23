package com.vrcub.mcvrgrabber;

import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

final class UiEditModeButtonManager {
    private static final int BUTTON_SIZE = 18;
    private static final int TOP = 6;
    private static final int BOTTOM_MARGIN = 6;
    private static final int MOVE_STRIP_WIDTH = 96;
    private static final int MOVE_STRIP_HEIGHT = 12;
    private static final int LEFT_MOUSE_BUTTON = 0;

    private UiEditModeButtonManager() {
    }

    static void attach(Screen screen, int scaledWidth, int scaledHeight) {
        if (screen == null || !VivecraftBridge.isVrRunning()) {
            return;
        }

        int moveX = (scaledWidth - MOVE_STRIP_WIDTH) / 2;
        int moveY = scaledHeight - MOVE_STRIP_HEIGHT - BOTTOM_MARGIN;
        int headX = scaledWidth - BUTTON_SIZE - 6;

        Button moveButton = Button.builder(Component.translatable("holoui.button.move.char"), clicked -> {
        }).bounds(moveX, moveY, MOVE_STRIP_WIDTH, MOVE_STRIP_HEIGHT).build();
        moveButton.setTooltip(Tooltip.create(Component.translatable("holoui.button.move.tooltip")));

        Button headButton = Button.builder(buildHeadButtonLabel(), clicked -> {
            UiDragController.toggleHeadFollow();
            clicked.setMessage(buildHeadButtonLabel());
            clicked.setTooltip(Tooltip.create(buildHeadTooltip()));
        }).bounds(headX, TOP, BUTTON_SIZE, BUTTON_SIZE).build();
        headButton.setTooltip(Tooltip.create(buildHeadTooltip()));

        Screens.getWidgets(screen).add(moveButton);
        Screens.getWidgets(screen).add(headButton);

        ScreenMouseEvents.afterMouseClick(screen).register((scr, event, handled) -> {
            if (event.button() == LEFT_MOUSE_BUTTON &&
                inButton(event.x(), event.y(), moveX, moveY, MOVE_STRIP_WIDTH, MOVE_STRIP_HEIGHT)) {
                UiDragController.setMoveHoldActive(true);
            }
            return handled;
        });
        ScreenMouseEvents.afterMouseRelease(screen).register((scr, event, handled) -> {
            if (event.button() == LEFT_MOUSE_BUTTON) {
                UiDragController.setMoveHoldActive(false);
            }
            return handled;
        });

    }

    private static Component buildHeadButtonLabel() {
        return UiDragController.isHeadFollowEnabled() ?
            Component.translatable("holoui.button.head_follow_on.char") :
            Component.translatable("holoui.button.head_follow_off.char");
    }

    private static Component buildHeadTooltip() {
        return UiDragController.isHeadFollowEnabled() ?
            Component.translatable("holoui.button.head_follow_on.tooltip") :
            Component.translatable("holoui.button.head_follow_off.tooltip");
    }

    private static boolean inButton(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }
}
