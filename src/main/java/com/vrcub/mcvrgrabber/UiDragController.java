package com.vrcub.mcvrgrabber;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class UiDragController {
    private enum FollowMode {
        NONE,
        CONTROLLER,
        HEAD
    }

    private static boolean dragging;
    private static boolean moveHoldActive;
    private static boolean headFollowEnabled;
    private static boolean modEnabled = true;
    private static FollowMode followMode = FollowMode.NONE;
    private static final Vector3f localOffset = new Vector3f();
    private static final Matrix4f localRotation = new Matrix4f();
    private static final Vector3f originalGuiPos = new Vector3f();
    private static final Matrix4f originalGuiRot = new Matrix4f();
    private static boolean originalPoseCaptured;
    private static final Vector3f smoothedHeadPos = new Vector3f();
    private static final Quaternionf smoothedHeadRot = new Quaternionf();
    private static boolean headSmoothingInit;
    private static final float HEAD_SMOOTH_SECONDS = 2.0f;
    private static final float TICK_SECONDS = 0.05f;
    private static String currentScreenKey;
    private static boolean initLogged;

    private UiDragController() {
    }

    public static void tick(Minecraft client) {
        if (client == null) {
            return;
        }

        if (!initLogged) {
            McVrGrabberClient.LOGGER.info("[mcvrgrabber] Vivecraft bridge init: {}", VivecraftBridge.getInitStatus());
            initLogged = true;
        }

        Screen screen = client.gui.screen();
        if (screen == null) {
            restoreOriginalIfNeeded();
            clearScreenState();
            return;
        }

        if (!VivecraftBridge.isVrRunning()) {
            restoreOriginalIfNeeded();
            dragging = false;
            moveHoldActive = false;
            return;
        }

        Vector3f guiPos = VivecraftBridge.getGuiPosRoom();
        Matrix4f guiRot = VivecraftBridge.getGuiRotationRoom();
        if (guiPos == null || guiRot == null) {
            dragging = false;
            return;
        }

        String screenKey = screen.getClass().getName();
        if (!screenKey.equals(currentScreenKey)) {
            restoreOriginalIfNeeded();
            currentScreenKey = screenKey;
            originalGuiPos.set(guiPos);
            originalGuiRot.set(guiRot);
            originalPoseCaptured = true;
            dragging = false;
        }

        if (!modEnabled) {
            restoreOriginalIfNeeded();
            dragging = false;
            moveHoldActive = false;
            followMode = FollowMode.NONE;
            headSmoothingInit = false;
            return;
        }

        FollowMode mode = moveHoldActive ? FollowMode.CONTROLLER : (headFollowEnabled ? FollowMode.HEAD : FollowMode.NONE);
        if (mode == FollowMode.NONE) {
            dragging = false;
            followMode = FollowMode.NONE;
            headSmoothingInit = false;
            return;
        }

        if (mode != followMode) {
            dragging = false;
            headSmoothingInit = false;
            followMode = mode;
        }

        Vector3f sourcePos;
        Matrix4f sourceRot;
        if (mode == FollowMode.CONTROLLER) {
            sourcePos = VivecraftBridge.getRightControllerPosRoom();
            sourceRot = VivecraftBridge.getRightControllerRotationRoom();
        } else {
            sourcePos = VivecraftBridge.getHmdPosRoom();
            sourceRot = VivecraftBridge.getHmdRotationRoom();
        }
        if (sourcePos == null || sourceRot == null) {
            dragging = false;
            return;
        }

        if (!dragging) {
            Vector3f worldOffset = new Vector3f(guiPos).sub(sourcePos);
            Matrix4f controllerInverse = new Matrix4f(sourceRot).invert();
            controllerInverse.transformDirection(worldOffset, localOffset);
            controllerInverse.mul(guiRot, localRotation);
            dragging = true;
        }

        Matrix4f controllerRotNow = new Matrix4f(sourceRot);
        Vector3f worldOffsetNow = controllerRotNow.transformDirection(new Vector3f(localOffset));
        Vector3f targetPos = new Vector3f(sourcePos).add(worldOffsetNow);
        Matrix4f targetRot = controllerRotNow.mul(new Matrix4f(localRotation));

        if (mode == FollowMode.HEAD) {
            float alpha = 1.0f - (float) Math.exp(-TICK_SECONDS / HEAD_SMOOTH_SECONDS);
            Quaternionf targetQuat = new Quaternionf();
            targetRot.getUnnormalizedRotation(targetQuat);

            if (!headSmoothingInit) {
                smoothedHeadPos.set(guiPos);
                smoothedHeadRot.set(new Quaternionf().setFromUnnormalized(guiRot));
                headSmoothingInit = true;
            }
            smoothedHeadPos.lerp(targetPos, alpha);
            smoothedHeadRot.slerp(targetQuat, alpha);
            VivecraftBridge.setGuiPosRoom(new Vector3f(smoothedHeadPos));
            VivecraftBridge.setGuiRotationRoom(new Matrix4f().set(smoothedHeadRot));
        } else {
            headSmoothingInit = false;
            VivecraftBridge.setGuiPosRoom(targetPos);
            VivecraftBridge.setGuiRotationRoom(targetRot);
        }
    }

    static void setMoveHoldActive(boolean active) {
        if (!modEnabled) {
            moveHoldActive = false;
            dragging = false;
            return;
        }
        if (moveHoldActive == active) {
            return;
        }
        moveHoldActive = active;
        dragging = false;
    }

    static boolean isHeadFollowEnabled() {
        return headFollowEnabled;
    }

    public static boolean isModEnabled() {
        return modEnabled;
    }

    public static void setModEnabled(boolean enabled) {
        if (modEnabled == enabled) {
            return;
        }
        modEnabled = enabled;
        if (!enabled) {
            restoreOriginalIfNeeded();
            clearScreenState();
            return;
        }
        dragging = false;
        moveHoldActive = false;
        followMode = FollowMode.NONE;
        headSmoothingInit = false;
    }

    static void toggleHeadFollow() {
        if (!modEnabled) {
            return;
        }
        headFollowEnabled = !headFollowEnabled;
        dragging = false;
        headSmoothingInit = false;
    }

    static void onScreenRemoved(Screen screen) {
        if (screen == null || currentScreenKey == null) {
            return;
        }
        if (!screen.getClass().getName().equals(currentScreenKey)) {
            return;
        }
        restoreOriginalIfNeeded();
        clearScreenState();
    }

    private static void restoreOriginalIfNeeded() {
        if (!originalPoseCaptured) {
            return;
        }
        VivecraftBridge.setGuiPosRoom(new Vector3f(originalGuiPos));
        VivecraftBridge.setGuiRotationRoom(new Matrix4f(originalGuiRot));
        originalPoseCaptured = false;
    }

    private static void clearScreenState() {
        currentScreenKey = null;
        dragging = false;
        moveHoldActive = false;
        followMode = FollowMode.NONE;
        headSmoothingInit = false;
    }
}
