package org.voximir.vbfreelook.input;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.voximir.vbfreelook.VBFreelook;
import org.voximir.vbfreelook.config.SettingsGuiFactory;
import org.voximir.vbfreelook.freelook.FreelookState;

public final class InputHandler {
    private static final String KEY_TRANSLATION_PREFIX = "key." + VBFreelook.MOD_ID + ".";

    public static KeyMapping FREELOOK_KEY;
    public static KeyMapping SETTINGS_KEY;

    private static boolean wasFreelookKeyDown = false;

    private InputHandler() {
    }

    public static void registerKeys() {
        FREELOOK_KEY = registerKey("freelook", InputConstants.KEY_LALT, KeyCategories.VBFREELOOK_CATEGORY);
        SETTINGS_KEY = registerKey("settings", InputConstants.KEY_F12, KeyCategories.VBFREELOOK_CATEGORY);
    }

    public static void registerEvents() {
        ClientTickEvents.END_CLIENT_TICK.register(InputHandler::handleFreelookKey);
        ClientTickEvents.END_CLIENT_TICK.register(InputHandler::handleSettingsKey);
    }

    private static void handleFreelookKey(Minecraft client) {
        boolean isFreelookKeyDown = FREELOOK_KEY.isDown();

        if (client.player == null || isFreelookKeyDown == wasFreelookKeyDown) {
            return;
        }

        wasFreelookKeyDown = isFreelookKeyDown;

        if (isFreelookKeyDown) {
            FreelookState.handleKeyPressed(client);
        } else {
            FreelookState.handleKeyReleased(client);
        }
    }

    private static void handleSettingsKey(Minecraft client) {
        while (SETTINGS_KEY.consumeClick()) {
            client.setScreenAndShow(SettingsGuiFactory.createSettingsGui(client.gui.screen()));
        }
    }

    private static KeyMapping registerKey(String id, int code, KeyMapping.Category category) {
        InputConstants.Type type;
        //? if <=26.2 {
        type = InputConstants.Type.KEYSYM;
        //?} else {
        /*type = InputConstants.Type.KEYBOARD;
        *///?}
        return KeyMappingHelper.registerKeyMapping(
                new KeyMapping(KEY_TRANSLATION_PREFIX + id, type, code, category)
        );
    }
}
