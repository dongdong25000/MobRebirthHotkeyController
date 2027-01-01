package com.mobrebirthhotkey;

import com.mobrebirthhotkey.common.CommonProxy;
import com.mobrebirthhotkey.common.ConfigToggleService;
import com.mobrebirthhotkey.common.ServerTaskQueue;
import com.mobrebirthhotkey.network.NetworkHandler;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.server.MinecraftServer;

@Mod(
    modid = MobRebirthHotkeyController.MODID,
    name = MobRebirthHotkeyController.NAME,
    version = MobRebirthHotkeyController.VERSION,
    dependencies = "required-after:mobrebirth"
)
public class MobRebirthHotkeyController {
    public static final String MODID = "mobrebirthhotkeycontroller";
    public static final String NAME = "Mob Rebirth Hotkey Controller";
    public static final String VERSION = "1.0.0";

    @SidedProxy(
        clientSide = "com.mobrebirthhotkey.client.ClientProxy",
        serverSide = "com.mobrebirthhotkey.common.CommonProxy"
    )
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        NetworkHandler.register();
        FMLCommonHandler.instance().bus().register(this);
        proxy.preInit(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
        if (server == null) {
            return;
        }
        Runnable task = ServerTaskQueue.poll();
        while (task != null) {
            ConfigToggleService.runSafely(task);
            task = ServerTaskQueue.poll();
        }
    }
}
