package com.mobrebirthhotkey.network;

import com.mobrebirthhotkey.MobRebirthHotkeyController;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

public final class NetworkHandler {
    public static final SimpleNetworkWrapper CHANNEL =
        NetworkRegistry.INSTANCE.newSimpleChannel(MobRebirthHotkeyController.MODID);

    private static boolean registered = false;

    private NetworkHandler() {
    }

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        CHANNEL.registerMessage(MessageToggleConfig.Handler.class, MessageToggleConfig.class, 0, Side.SERVER);
    }

    public static void sendToggle(int which) {
        CHANNEL.sendToServer(new MessageToggleConfig(which));
    }
}
