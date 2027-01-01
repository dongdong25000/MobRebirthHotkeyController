package com.mobrebirthhotkey.client;

import org.lwjgl.input.Keyboard;

import com.mobrebirthhotkey.network.MessageToggleConfig;
import com.mobrebirthhotkey.network.NetworkHandler;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;

@SideOnly(Side.CLIENT)
public class KeyHandler {
    public static final String KEY_CATEGORY = "Mob Rebirth Hotkey Controller";
    public static final KeyBinding KEY_REBIRTH_CHANCE =
        new KeyBinding("key.mobrebirthhotkeycontroller.rebirthchance", Keyboard.KEY_J, KEY_CATEGORY);
    public static final KeyBinding KEY_MULTIMOB_CHANCE =
        new KeyBinding("key.mobrebirthhotkeycontroller.multimobchance", Keyboard.KEY_K, KEY_CATEGORY);

    public static void register() {
        ClientRegistry.registerKeyBinding(KEY_REBIRTH_CHANCE);
        ClientRegistry.registerKeyBinding(KEY_MULTIMOB_CHANCE);
        FMLCommonHandler.instance().bus().register(new KeyHandler());
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        // isPressed() (func_151468_f) consumes one key-press event, so holding a key does not repeat it.
        boolean rebirthPressed = KEY_REBIRTH_CHANCE.func_151468_f();
        boolean multiMobPressed = KEY_MULTIMOB_CHANCE.func_151468_f();
        if (!rebirthPressed && !multiMobPressed) {
            return;
        }
        Minecraft mc = Minecraft.func_71410_x();
        if (mc == null || mc.field_71439_g == null || mc.field_71462_r != null) {
            return;
        }
        if (rebirthPressed) {
            NetworkHandler.sendToggle(MessageToggleConfig.CONFIG_REBIRTH_CHANCE);
        }
        if (multiMobPressed) {
            NetworkHandler.sendToggle(MessageToggleConfig.CONFIG_MULTIMOB_CHANCE);
        }
    }
}
