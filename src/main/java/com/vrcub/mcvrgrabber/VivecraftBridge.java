package com.vrcub.mcvrgrabber;

import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

final class VivecraftBridge {
    private static final Class<?> CLASS_VR_STATE;
    private static final Class<?> CLASS_VIVECRAFT_MOD;
    private static final Class<?> CLASS_CONTROLLER_TYPE;
    private static final Class<?> CLASS_GUI_HANDLER;
    private static final Class<?> CLASS_CLIENT_DATA_HOLDER_VR;
    private static final Class<?> CLASS_MCVR;

    private static final Field FIELD_VR_RUNNING;
    private static final Field FIELD_INSTANCE;
    private static final Field FIELD_KEY_CLIMBEY_GRAB;
    private static final Field FIELD_KEY_VR_INTERACT;
    private static final Field FIELD_KEY_HOTBAR_NEXT;
    private static final Field FIELD_KEY_HOTBAR_PREV;
    private static final Field FIELD_GUI_POS_ROOM;
    private static final Field FIELD_GUI_ROTATION_ROOM;
    private static final Field FIELD_VRPLAYER;
    private static final Field FIELD_VRDATA_ROOM_PRE;
    private static final Field FIELD_VRDATA_HMD;

    private static final Method METHOD_IS_DOWN_HANDED;
    private static final Method METHOD_IS_DOWN_SIMPLE;
    private static final Method METHOD_GET_INSTANCE;
    private static final Method METHOD_GET_CONTROLLER;
    private static final Method METHOD_GET_POSITION_F;
    private static final Method METHOD_GET_MATRIX;
    private static final Method METHOD_MCVR_GET;
    private static final Method METHOD_GET_INPUT_ACTION_BY_KEY;
    private static final Method METHOD_ACTION_SET_CURRENT_HAND;
    private static final Method METHOD_ACTION_IS_BUTTON_PRESSED;
    private static final Method METHOD_ACTION_GET_AXIS2D;
    private static final Method METHOD_ACTION_GET_AXIS1D;

    private static final Object CONTROLLER_RIGHT;
    private static final Object CONTROLLER_LEFT;
    private static final String INIT_STATUS;

    static {
        Class<?> vrState = null;
        Class<?> vivecraftMod = null;
        Class<?> controllerType = null;
        Class<?> guiHandler = null;
        Class<?> clientDataHolderVr = null;
        Class<?> mcvR = null;

        Field vrRunning = null;
        Field instance = null;
        Field keyClimbeyGrab = null;
        Field keyVrInteract = null;
        Field keyHotbarNext = null;
        Field keyHotbarPrev = null;
        Field guiPosRoom = null;
        Field guiRotationRoom = null;
        Field vrPlayer = null;
        Field vrDataRoomPre = null;
        Field vrDataHmd = null;

        Method isDownHanded = null;
        Method isDownSimple = null;
        Method getInstance = null;
        Method getController = null;
        Method getPositionF = null;
        Method getMatrix = null;
        Method mcvRGet = null;
        Method getInputActionByKey = null;
        Method actionSetCurrentHand = null;
        Method actionIsButtonPressed = null;
        Method actionGetAxis2D = null;
        Method actionGetAxis1D = null;

        Object controllerRight = null;
        Object controllerLeft = null;

        List<String> initNotes = new ArrayList<>();

        try {
            vrState = Class.forName("org.vivecraft.client_vr.VRState");
            initNotes.add("VRState OK");
            vivecraftMod = Class.forName("org.vivecraft.client.VivecraftVRMod");
            initNotes.add("VivecraftVRMod OK");
            controllerType = Class.forName("org.vivecraft.client_vr.provider.ControllerType");
            initNotes.add("ControllerType OK");
            guiHandler = Class.forName("org.vivecraft.client_vr.gameplay.screenhandlers.GuiHandler");
            initNotes.add("GuiHandler OK");
            clientDataHolderVr = Class.forName("org.vivecraft.client_vr.ClientDataHolderVR");
            initNotes.add("ClientDataHolderVR OK");
            mcvR = Class.forName("org.vivecraft.client_vr.provider.MCVR");
            initNotes.add("MCVR OK");

            vrRunning = vrState.getField("VR_RUNNING");
            instance = vivecraftMod.getField("INSTANCE");
            keyClimbeyGrab = vivecraftMod.getField("keyClimbeyGrab");
            try {
                keyVrInteract = vivecraftMod.getField("keyVRInteract");
            } catch (Throwable ignored) {
                keyVrInteract = null;
            }
            try {
                keyHotbarNext = vivecraftMod.getField("keyHotbarNext");
                keyHotbarPrev = vivecraftMod.getField("keyHotbarPrev");
            } catch (Throwable ignored) {
                keyHotbarNext = null;
                keyHotbarPrev = null;
            }
            guiPosRoom = guiHandler.getField("GUI_POS_ROOM");
            guiRotationRoom = guiHandler.getField("GUI_ROTATION_ROOM");

            getInstance = clientDataHolderVr.getMethod("getInstance");
            vrPlayer = clientDataHolderVr.getField("vrPlayer");

            Class<?> vrPlayerClass = Class.forName("org.vivecraft.client_vr.gameplay.VRPlayer");
            vrDataRoomPre = vrPlayerClass.getField("vrdata_room_pre");

            Class<?> vrDataClass = Class.forName("org.vivecraft.client_vr.VRData");
            getController = vrDataClass.getMethod("getController", int.class);
            vrDataHmd = vrDataClass.getField("hmd");

            Class<?> vrDevicePoseClass = Class.forName("org.vivecraft.client_vr.VRData$VRDevicePose");
            getPositionF = vrDevicePoseClass.getMethod("getPositionF");
            getMatrix = vrDevicePoseClass.getMethod("getMatrix");
            mcvRGet = mcvR.getMethod("get");
            getInputActionByKey = mcvR.getMethod("getInputAction", Class.forName("net.minecraft.client.KeyMapping"));
            Class<?> actionClass = Class.forName("org.vivecraft.client_vr.provider.openvr_lwjgl.VRInputAction");
            actionSetCurrentHand = actionClass.getMethod("setCurrentHand", controllerType);
            actionIsButtonPressed = actionClass.getMethod("isButtonPressed");
            actionGetAxis2D = findOptionalMethod(actionClass, "getAxis2D");
            actionGetAxis1D = findOptionalMethod(actionClass, "getAxis1D");

            isDownHanded = keyClimbeyGrab.getType().getMethod("isDown", controllerType);
            isDownSimple = keyClimbeyGrab.getType().getMethod("isDown");
            controllerRight = Enum.valueOf((Class<Enum>) controllerType.asSubclass(Enum.class), "RIGHT");
            controllerLeft = Enum.valueOf((Class<Enum>) controllerType.asSubclass(Enum.class), "LEFT");
            initNotes.add("Grab key methods OK");
        } catch (Throwable ignored) {
            // Vivecraft is optional at compile/runtime for this mod.
            initNotes.add("Vivecraft reflection init failed: " + ignored.getClass().getSimpleName() + ": " + ignored.getMessage());
        }

        CLASS_VR_STATE = vrState;
        CLASS_VIVECRAFT_MOD = vivecraftMod;
        CLASS_CONTROLLER_TYPE = controllerType;
        CLASS_GUI_HANDLER = guiHandler;
        CLASS_CLIENT_DATA_HOLDER_VR = clientDataHolderVr;
        CLASS_MCVR = mcvR;

        FIELD_VR_RUNNING = vrRunning;
        FIELD_INSTANCE = instance;
        FIELD_KEY_CLIMBEY_GRAB = keyClimbeyGrab;
        FIELD_KEY_VR_INTERACT = keyVrInteract;
        FIELD_KEY_HOTBAR_NEXT = keyHotbarNext;
        FIELD_KEY_HOTBAR_PREV = keyHotbarPrev;
        FIELD_GUI_POS_ROOM = guiPosRoom;
        FIELD_GUI_ROTATION_ROOM = guiRotationRoom;
        FIELD_VRPLAYER = vrPlayer;
        FIELD_VRDATA_ROOM_PRE = vrDataRoomPre;
        FIELD_VRDATA_HMD = vrDataHmd;

        METHOD_IS_DOWN_HANDED = isDownHanded;
        METHOD_IS_DOWN_SIMPLE = isDownSimple;
        METHOD_GET_INSTANCE = getInstance;
        METHOD_GET_CONTROLLER = getController;
        METHOD_GET_POSITION_F = getPositionF;
        METHOD_GET_MATRIX = getMatrix;
        METHOD_MCVR_GET = mcvRGet;
        METHOD_GET_INPUT_ACTION_BY_KEY = getInputActionByKey;
        METHOD_ACTION_SET_CURRENT_HAND = actionSetCurrentHand;
        METHOD_ACTION_IS_BUTTON_PRESSED = actionIsButtonPressed;
        METHOD_ACTION_GET_AXIS2D = actionGetAxis2D;
        METHOD_ACTION_GET_AXIS1D = actionGetAxis1D;

        CONTROLLER_RIGHT = controllerRight;
        CONTROLLER_LEFT = controllerLeft;
        INIT_STATUS = String.join(" | ", initNotes);
    }

    private VivecraftBridge() {
    }

    static boolean isVrRunning() {
        if (CLASS_VR_STATE == null || FIELD_VR_RUNNING == null) {
            return false;
        }
        try {
            return FIELD_VR_RUNNING.getBoolean(null);
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean isRightGrabDown() {
        return isGrabDownForController(CONTROLLER_RIGHT);
    }

    static boolean isLeftGrabDown() {
        return isGrabDownForController(CONTROLLER_LEFT);
    }

    static boolean isAnyGrabDown() {
        return isRightGrabDown() || isLeftGrabDown();
    }

    static boolean isRightTriggerDown() {
        return isTriggerDownForController(CONTROLLER_RIGHT);
    }

    static boolean isLeftTriggerDown() {
        return isTriggerDownForController(CONTROLLER_LEFT);
    }

    static float getRightDepthAdjustInput() {
        return getDepthAdjustInputForController(CONTROLLER_RIGHT);
    }

    static float getLeftDepthAdjustInput() {
        return getDepthAdjustInputForController(CONTROLLER_LEFT);
    }

    static String getGrabDebugSnapshot() {
        if (FIELD_INSTANCE == null) {
            return "vivecraft-instance-unavailable";
        }
        try {
            Object vivecraftMod = FIELD_INSTANCE.get(null);
            if (vivecraftMod == null) {
                return "vivecraft-instance-null";
            }
            String right = describeControllerGrab(vivecraftMod, CONTROLLER_RIGHT);
            String left = describeControllerGrab(vivecraftMod, CONTROLLER_LEFT);
            return "right{" + right + "} left{" + left + "}";
        } catch (Throwable t) {
            return "grab-debug-error:" + t.getClass().getSimpleName();
        }
    }

    private static boolean isGrabDownForController(Object controller) {
        if (CLASS_VIVECRAFT_MOD == null || CLASS_CONTROLLER_TYPE == null || FIELD_INSTANCE == null ||
            FIELD_KEY_CLIMBEY_GRAB == null || METHOD_IS_DOWN_HANDED == null || controller == null) {
            return false;
        }

        try {
            Object vivecraftMod = FIELD_INSTANCE.get(null);
            if (isKeyDown(vivecraftMod, FIELD_KEY_CLIMBEY_GRAB, controller)) {
                return true;
            }
            if (isKeyDown(vivecraftMod, FIELD_KEY_VR_INTERACT, controller)) {
                return true;
            }
            if (isInputActionPressed(vivecraftMod, FIELD_KEY_CLIMBEY_GRAB, controller)) {
                return true;
            }
            if (isInputActionPressed(vivecraftMod, FIELD_KEY_VR_INTERACT, controller)) {
                return true;
            }
            // In some Vivecraft profiles Grab is effectively routed through the hotbar bindings.
            if (isInputActionPressed(vivecraftMod, FIELD_KEY_HOTBAR_NEXT, controller)) {
                return true;
            }
            return isInputActionPressed(vivecraftMod, FIELD_KEY_HOTBAR_PREV, controller);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isTriggerDownForController(Object controller) {
        if (CLASS_VIVECRAFT_MOD == null || FIELD_INSTANCE == null || controller == null) {
            return false;
        }
        try {
            Object vivecraftMod = FIELD_INSTANCE.get(null);
            if (vivecraftMod == null) {
                return false;
            }
            if (isKeyDown(vivecraftMod, FIELD_KEY_VR_INTERACT, controller)) {
                return true;
            }
            return isInputActionPressed(vivecraftMod, FIELD_KEY_VR_INTERACT, controller);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static float getDepthAdjustInputForController(Object controller) {
        if (CLASS_VIVECRAFT_MOD == null || FIELD_INSTANCE == null || controller == null) {
            return 0.0f;
        }
        try {
            Object vivecraftMod = FIELD_INSTANCE.get(null);
            if (vivecraftMod == null) {
                return 0.0f;
            }

            float axis = readAxisY(vivecraftMod, FIELD_KEY_HOTBAR_NEXT, controller);
            if (Math.abs(axis) > 0.01f) {
                return axis;
            }
            axis = -readAxisY(vivecraftMod, FIELD_KEY_HOTBAR_PREV, controller);
            if (Math.abs(axis) > 0.01f) {
                return axis;
            }

            float digital = 0.0f;
            if (isInputActionPressed(vivecraftMod, FIELD_KEY_HOTBAR_NEXT, controller)) {
                digital += 1.0f;
            }
            if (isInputActionPressed(vivecraftMod, FIELD_KEY_HOTBAR_PREV, controller)) {
                digital -= 1.0f;
            }
            return digital;
        } catch (Throwable ignored) {
            return 0.0f;
        }
    }

    static boolean isReady() {
        return CLASS_VR_STATE != null &&
            CLASS_VIVECRAFT_MOD != null &&
            CLASS_CONTROLLER_TYPE != null &&
            CLASS_GUI_HANDLER != null &&
            CLASS_CLIENT_DATA_HOLDER_VR != null &&
            FIELD_VR_RUNNING != null &&
            FIELD_INSTANCE != null &&
            FIELD_KEY_CLIMBEY_GRAB != null &&
            FIELD_GUI_POS_ROOM != null &&
            FIELD_GUI_ROTATION_ROOM != null &&
            FIELD_VRPLAYER != null &&
            FIELD_VRDATA_ROOM_PRE != null &&
            METHOD_IS_DOWN_HANDED != null &&
            METHOD_GET_INSTANCE != null &&
            METHOD_GET_CONTROLLER != null &&
            METHOD_GET_POSITION_F != null &&
            METHOD_GET_MATRIX != null &&
            CONTROLLER_RIGHT != null;
    }

    static String getInitStatus() {
        return INIT_STATUS;
    }

    static Vector3f getGuiPosRoom() {
        if (CLASS_GUI_HANDLER == null || FIELD_GUI_POS_ROOM == null) {
            return null;
        }
        try {
            Object value = FIELD_GUI_POS_ROOM.get(null);
            if (value instanceof Vector3fc vec) {
                return new Vector3f(vec);
            }
            return null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    static void setGuiPosRoom(Vector3f value) {
        if (CLASS_GUI_HANDLER == null || FIELD_GUI_POS_ROOM == null || value == null) {
            return;
        }
        try {
            FIELD_GUI_POS_ROOM.set(null, new Vector3f(value));
        } catch (Throwable ignored) {
        }
    }

    static Matrix4f getGuiRotationRoom() {
        if (CLASS_GUI_HANDLER == null || FIELD_GUI_ROTATION_ROOM == null) {
            return null;
        }
        try {
            Object value = FIELD_GUI_ROTATION_ROOM.get(null);
            if (value instanceof Matrix4fc matrix) {
                return new Matrix4f(matrix);
            }
            return null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    static void setGuiRotationRoom(Matrix4f value) {
        if (CLASS_GUI_HANDLER == null || FIELD_GUI_ROTATION_ROOM == null || value == null) {
            return;
        }
        try {
            FIELD_GUI_ROTATION_ROOM.set(null, new Matrix4f(value));
        } catch (Throwable ignored) {
        }
    }

    static Vector3f getRightControllerPosRoom() {
        return getControllerPosRoom(0);
    }

    static Vector3f getLeftControllerPosRoom() {
        return getControllerPosRoom(1);
    }

    static Vector3f getControllerPosRoom(int index) {
        Object pose = getControllerPose(index);
        if (pose == null || METHOD_GET_POSITION_F == null) {
            return null;
        }
        try {
            Object value = METHOD_GET_POSITION_F.invoke(pose);
            if (value instanceof Vector3fc vec) {
                return new Vector3f(vec);
            }
            return null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    static Matrix4f getRightControllerRotationRoom() {
        return getControllerRotationRoom(0);
    }

    static Matrix4f getLeftControllerRotationRoom() {
        return getControllerRotationRoom(1);
    }

    static Matrix4f getControllerRotationRoom(int index) {
        Object pose = getControllerPose(index);
        if (pose == null || METHOD_GET_MATRIX == null) {
            return null;
        }
        try {
            Object value = METHOD_GET_MATRIX.invoke(pose);
            if (value instanceof Matrix4fc matrix) {
                return new Matrix4f(matrix);
            }
            return null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    static Vector3f getHmdPosRoom() {
        Object pose = getHmdPose();
        if (pose == null || METHOD_GET_POSITION_F == null) {
            return null;
        }
        try {
            Object value = METHOD_GET_POSITION_F.invoke(pose);
            if (value instanceof Vector3fc vec) {
                return new Vector3f(vec);
            }
            return null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    static Matrix4f getHmdRotationRoom() {
        Object pose = getHmdPose();
        if (pose == null || METHOD_GET_MATRIX == null) {
            return null;
        }
        try {
            Object value = METHOD_GET_MATRIX.invoke(pose);
            if (value instanceof Matrix4fc matrix) {
                return new Matrix4f(matrix);
            }
            return null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object getControllerPose(int index) {
        if (CLASS_CLIENT_DATA_HOLDER_VR == null || METHOD_GET_INSTANCE == null || FIELD_VRPLAYER == null ||
            FIELD_VRDATA_ROOM_PRE == null || METHOD_GET_CONTROLLER == null) {
            return null;
        }

        try {
            Object dataHolder = METHOD_GET_INSTANCE.invoke(null);
            if (dataHolder == null) {
                return null;
            }
            Object vrPlayer = FIELD_VRPLAYER.get(dataHolder);
            if (vrPlayer == null) {
                return null;
            }
            Object vrDataRoomPre = FIELD_VRDATA_ROOM_PRE.get(vrPlayer);
            if (vrDataRoomPre == null) {
                return null;
            }
            return METHOD_GET_CONTROLLER.invoke(vrDataRoomPre, index);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object getHmdPose() {
        if (CLASS_CLIENT_DATA_HOLDER_VR == null || METHOD_GET_INSTANCE == null || FIELD_VRPLAYER == null ||
            FIELD_VRDATA_ROOM_PRE == null || FIELD_VRDATA_HMD == null) {
            return null;
        }

        try {
            Object dataHolder = METHOD_GET_INSTANCE.invoke(null);
            if (dataHolder == null) {
                return null;
            }
            Object vrPlayer = FIELD_VRPLAYER.get(dataHolder);
            if (vrPlayer == null) {
                return null;
            }
            Object vrDataRoomPre = FIELD_VRDATA_ROOM_PRE.get(vrPlayer);
            if (vrDataRoomPre == null) {
                return null;
            }
            return FIELD_VRDATA_HMD.get(vrDataRoomPre);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean isKeyDown(Object vivecraftMod, Field keyField, Object controller) {
        if (keyField == null) {
            return false;
        }
        try {
            Object keyBinding = keyField.get(vivecraftMod);
            if (keyBinding == null) {
                return false;
            }
            if (METHOD_IS_DOWN_HANDED != null) {
                Object handedResult = METHOD_IS_DOWN_HANDED.invoke(keyBinding, controller);
                if (handedResult instanceof Boolean b && b) {
                    return true;
                }
            }
            if (METHOD_IS_DOWN_SIMPLE != null) {
                Object simpleResult = METHOD_IS_DOWN_SIMPLE.invoke(keyBinding);
                return simpleResult instanceof Boolean b && b;
            }
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isInputActionPressed(Object vivecraftMod, Field keyField, Object controller) {
        if (CLASS_MCVR == null || METHOD_MCVR_GET == null || METHOD_GET_INPUT_ACTION_BY_KEY == null ||
            METHOD_ACTION_SET_CURRENT_HAND == null || METHOD_ACTION_IS_BUTTON_PRESSED == null || keyField == null) {
            return false;
        }
        try {
            Object action = resolveInputAction(vivecraftMod, keyField, controller);
            if (action == null) {
                return false;
            }
            Object pressed = METHOD_ACTION_IS_BUTTON_PRESSED.invoke(action);
            return pressed instanceof Boolean b && b;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static float readAxisY(Object vivecraftMod, Field keyField, Object controller) {
        if (METHOD_ACTION_GET_AXIS2D == null && METHOD_ACTION_GET_AXIS1D == null) {
            return 0.0f;
        }
        try {
            Object action = resolveInputAction(vivecraftMod, keyField, controller);
            if (action == null) {
                return 0.0f;
            }

            if (METHOD_ACTION_GET_AXIS2D != null) {
                Object axis2d = METHOD_ACTION_GET_AXIS2D.invoke(action);
                float y = extractAxisY(axis2d);
                if (!Float.isNaN(y)) {
                    return y;
                }
            }
            if (METHOD_ACTION_GET_AXIS1D != null) {
                Object axis1d = METHOD_ACTION_GET_AXIS1D.invoke(action);
                if (axis1d instanceof Number n) {
                    return n.floatValue();
                }
            }
            return 0.0f;
        } catch (Throwable ignored) {
            return 0.0f;
        }
    }

    private static Object resolveInputAction(Object vivecraftMod, Field keyField, Object controller) {
        if (CLASS_MCVR == null || METHOD_MCVR_GET == null || METHOD_GET_INPUT_ACTION_BY_KEY == null ||
            METHOD_ACTION_SET_CURRENT_HAND == null || keyField == null) {
            return null;
        }
        try {
            Object keyMapping = keyField.get(vivecraftMod);
            if (keyMapping == null) {
                return null;
            }
            Object mcvR = METHOD_MCVR_GET.invoke(null);
            if (mcvR == null) {
                return null;
            }
            Object action = METHOD_GET_INPUT_ACTION_BY_KEY.invoke(mcvR, keyMapping);
            if (action == null) {
                return null;
            }
            METHOD_ACTION_SET_CURRENT_HAND.invoke(action, controller);
            return action;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static float extractAxisY(Object axis2d) {
        if (axis2d == null) {
            return Float.NaN;
        }
        if (axis2d instanceof Number n) {
            return n.floatValue();
        }
        try {
            Method yMethod = findOptionalMethod(axis2d.getClass(), "y");
            if (yMethod != null) {
                Object yValue = yMethod.invoke(axis2d);
                if (yValue instanceof Number n) {
                    return n.floatValue();
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            Method getYMethod = findOptionalMethod(axis2d.getClass(), "getY");
            if (getYMethod != null) {
                Object yValue = getYMethod.invoke(axis2d);
                if (yValue instanceof Number n) {
                    return n.floatValue();
                }
            }
        } catch (Throwable ignored) {
        }
        return Float.NaN;
    }

    private static Method findOptionalMethod(Class<?> type, String name, Class<?>... parameterTypes) {
        try {
            return type.getMethod(name, parameterTypes);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String describeControllerGrab(Object vivecraftMod, Object controller) {
        boolean climbeyKey = isKeyDown(vivecraftMod, FIELD_KEY_CLIMBEY_GRAB, controller);
        boolean interactKey = isKeyDown(vivecraftMod, FIELD_KEY_VR_INTERACT, controller);
        boolean climbeyAction = isInputActionPressed(vivecraftMod, FIELD_KEY_CLIMBEY_GRAB, controller);
        boolean interactAction = isInputActionPressed(vivecraftMod, FIELD_KEY_VR_INTERACT, controller);
        boolean hotbarNextAction = isInputActionPressed(vivecraftMod, FIELD_KEY_HOTBAR_NEXT, controller);
        boolean hotbarPrevAction = isInputActionPressed(vivecraftMod, FIELD_KEY_HOTBAR_PREV, controller);
        boolean any = climbeyKey || interactKey || climbeyAction || interactAction || hotbarNextAction || hotbarPrevAction;
        return "any=" + any +
            ",climbeyKey=" + climbeyKey +
            ",interactKey=" + interactKey +
            ",climbeyAction=" + climbeyAction +
            ",interactAction=" + interactAction +
            ",hotbarNextAction=" + hotbarNextAction +
            ",hotbarPrevAction=" + hotbarPrevAction;
    }
}
