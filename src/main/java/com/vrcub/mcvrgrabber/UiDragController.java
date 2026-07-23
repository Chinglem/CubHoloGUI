package com.vrcub.mcvrgrabber;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class UiDragController {
    private enum ControllerHand {
        RIGHT,
        LEFT
    }

    private enum FollowMode {
        NONE,
        CONTROLLER,
        HEAD
    }

    private static boolean dragging;
    private static boolean moveHoldActive;
    private static boolean headFollowEnabled;
    private static FollowMode followMode = FollowMode.NONE;
    private static ControllerHand activeControllerHand = ControllerHand.RIGHT;
    private static final Vector3f localOffset = new Vector3f();
    private static final Matrix4f localRotation = new Matrix4f();
    private static final Vector3f sharedGuiPos = new Vector3f();
    private static final Matrix4f sharedGuiRot = new Matrix4f();
    private static boolean sharedPoseCaptured;
    private static final Vector3f smoothedHeadPos = new Vector3f();
    private static final Quaternionf smoothedHeadRot = new Quaternionf();
    private static boolean headSmoothingInit;
    private static final float HEAD_SMOOTH_SECONDS = 2.0f;
    private static final float CONTROLLER_DEPTH_STEP_PER_TICK = 0.03f;
    private static final float MIN_CONTROLLER_DISTANCE = 0.20f;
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
            currentScreenKey = null;
            dragging = false;
            moveHoldActive = false;
            followMode = FollowMode.NONE;
            headSmoothingInit = false;
            return;
        }

        if (!VivecraftBridge.isVrRunning()) {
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
            currentScreenKey = screenKey;
            if (sharedPoseCaptured) {
                VivecraftBridge.setGuiPosRoom(new Vector3f(sharedGuiPos));
                VivecraftBridge.setGuiRotationRoom(new Matrix4f(sharedGuiRot));
                guiPos = new Vector3f(sharedGuiPos);
                guiRot = new Matrix4f(sharedGuiRot);
            }
            dragging = false;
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

        if (mode == FollowMode.CONTROLLER) {
            selectControllerHandByTrigger();
        }

        Vector3f sourcePos;
        Matrix4f sourceRot;
        if (mode == FollowMode.CONTROLLER) {
            sourcePos = activeControllerHand == ControllerHand.RIGHT ?
                VivecraftBridge.getRightControllerPosRoom() :
                VivecraftBridge.getLeftControllerPosRoom();
            sourceRot = activeControllerHand == ControllerHand.RIGHT ?
                VivecraftBridge.getRightControllerRotationRoom() :
                VivecraftBridge.getLeftControllerRotationRoom();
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

        if (mode == FollowMode.CONTROLLER && isActiveTriggerDown()) {
            float depthInput = activeControllerHand == ControllerHand.RIGHT ?
                VivecraftBridge.getRightDepthAdjustInput() :
                VivecraftBridge.getLeftDepthAdjustInput();
            if (Math.abs(depthInput) > 0.01f) {
                adjustControllerDistance(depthInput);
            }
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
            sharedGuiPos.set(smoothedHeadPos);
            sharedGuiRot.set(new Matrix4f().set(smoothedHeadRot));
            sharedPoseCaptured = true;
        } else {
            headSmoothingInit = false;
            VivecraftBridge.setGuiPosRoom(targetPos);
            VivecraftBridge.setGuiRotationRoom(targetRot);
            sharedGuiPos.set(targetPos);
            sharedGuiRot.set(targetRot);
            sharedPoseCaptured = true;
        }
    }

    static void setMoveHoldActive(boolean active) {
        if (moveHoldActive == active) {
            return;
        }
        moveHoldActive = active;
        dragging = false;
    }

    static boolean isHeadFollowEnabled() {
        return headFollowEnabled;
    }

    static void toggleHeadFollow() {
        headFollowEnabled = !headFollowEnabled;
        dragging = false;
        headSmoothingInit = false;
    }

    private static void selectControllerHandByTrigger() {
        boolean rightTrigger = VivecraftBridge.isRightTriggerDown();
        boolean leftTrigger = VivecraftBridge.isLeftTriggerDown();
        if (rightTrigger && !leftTrigger) {
            activeControllerHand = ControllerHand.RIGHT;
        } else if (leftTrigger && !rightTrigger) {
            activeControllerHand = ControllerHand.LEFT;
        }
    }

    private static boolean isActiveTriggerDown() {
        return activeControllerHand == ControllerHand.RIGHT ?
            VivecraftBridge.isRightTriggerDown() :
            VivecraftBridge.isLeftTriggerDown();
    }

    private static void adjustControllerDistance(float depthInput) {
        Vector3f direction = new Vector3f(localOffset);
        float currentDistance = direction.length();
        if (currentDistance < 0.0001f) {
            direction.set(0.0f, 0.0f, -1.0f);
            currentDistance = 1.0f;
        } else {
            direction.div(currentDistance);
        }
        float nextDistance = Math.max(MIN_CONTROLLER_DISTANCE, currentDistance + depthInput * CONTROLLER_DEPTH_STEP_PER_TICK);
        localOffset.set(direction.mul(nextDistance));
    }
}
