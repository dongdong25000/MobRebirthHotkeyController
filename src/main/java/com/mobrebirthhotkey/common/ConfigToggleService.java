package com.mobrebirthhotkey.common;

import org.apache.logging.log4j.Level;

import com.mobrebirthhotkey.network.MessageToggleConfig;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.FMLLog;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.common.config.Property;
import the_fireplace.mobrebirth.MobRebirth;
import the_fireplace.mobrebirth.common.ConfigValues;

public final class ConfigToggleService {
    private static final String PREFIX = "[Mob Rebirth] ";

    // Each hotkey owns its own toggle state; false means the next press sets the value to 0.0.
    private static boolean nextRebirthIsOne = false;
    private static boolean nextMultiMobIsOne = false;

    private ConfigToggleService() {
    }

    public static void runSafely(Runnable task) {
        try {
            task.run();
        } catch (RuntimeException e) {
            FMLLog.log(Level.WARN, e, "[Mob Rebirth Hotkey Controller] Failed to handle a config toggle request");
        }
    }

    public static void handleRequest(EntityPlayerMP player, int which) {
        if (player == null) {
            return;
        }
        if (!isAuthorized(player)) {
            sendMessage(player, PREFIX + "You do not have permission to change Mob Rebirth settings.");
            return;
        }
        if (which == MessageToggleConfig.CONFIG_REBIRTH_CHANCE) {
            try {
                double actual = toggleRebirthChance();
                sendMessage(player, PREFIX + "Rebirth Chance: " + formatPercent(actual));
            } catch (RuntimeException e) {
                FMLLog.log(Level.WARN, e, "[Mob Rebirth Hotkey Controller] Failed to toggle Rebirth Chance");
                sendMessage(player, PREFIX + "Rebirth Chance is not available.");
            }
        } else if (which == MessageToggleConfig.CONFIG_MULTIMOB_CHANCE) {
            try {
                double actual = toggleMultiMobChance();
                sendMessage(player, PREFIX + "Multi Mob Rebirth Chance: " + formatPercent(actual));
            } catch (RuntimeException e) {
                FMLLog.log(Level.WARN, e, "[Mob Rebirth Hotkey Controller] Failed to toggle Multi Mob Rebirth Chance");
                sendMessage(player, PREFIX + "Multi Mob Rebirth Chance is not available.");
            }
        }
    }

    public static double toggleRebirthChance() {
        double target = nextRebirthIsOne ? 1.0D : 0.0D;
        double actual = applyToggle(MessageToggleConfig.CONFIG_REBIRTH_CHANCE, target);
        nextRebirthIsOne = !nextRebirthIsOne;
        return actual;
    }

    public static double toggleMultiMobChance() {
        double target = nextMultiMobIsOne ? 1.0D : 0.0D;
        double actual = applyToggle(MessageToggleConfig.CONFIG_MULTIMOB_CHANCE, target);
        nextMultiMobIsOne = !nextMultiMobIsOne;
        return actual;
    }

    private static double applyToggle(int which, double target) {
        if (MobRebirth.chancecontrols == null) {
            throw new IllegalStateException("Mob Rebirth chance configuration is not loaded");
        }
        Property property;
        if (which == MessageToggleConfig.CONFIG_REBIRTH_CHANCE) {
            property = MobRebirth.REBIRTHCHANCE_PROPERTY;
        } else {
            property = MobRebirth.MULTIMOBCHANCE_PROPERTY;
        }
        if (property == null) {
            throw new IllegalStateException("Mob Rebirth chance property is missing");
        }

        property.set(target);
        MobRebirth.syncConfig();
        if (which == MessageToggleConfig.CONFIG_REBIRTH_CHANCE) {
            ConfigValues.REBIRTHCHANCE = target;
            MobRebirth.chancecontrols.save();
            return ConfigValues.REBIRTHCHANCE;
        }
        ConfigValues.MULTIMOBCHANCE = target;
        MobRebirth.chancecontrols.save();
        return ConfigValues.MULTIMOBCHANCE;
    }

    private static boolean isAuthorized(EntityPlayerMP player) {
        MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
        if (server == null) {
            return false;
        }
        if (!server.func_71262_S()) {
            // Integrated server: the singleplayer/LAN host is always allowed.
            String owner = server.func_71214_G();
            if (owner != null && owner.equalsIgnoreCase(player.func_70005_c_())) {
                return true;
            }
        }
        // Dedicated servers (and LAN guests): require operator permission level 2 or higher.
        return player.func_70003_b(2, "mobrebirthhotkeycontroller");
    }

    private static int formatPercent(double value) {
        return (int) Math.round(value * 100.0D);
    }

    private static void sendMessage(EntityPlayerMP player, String message) {
        if (player.field_71135_a != null) {
            player.func_145747_a(new ChatComponentText(message));
        }
    }
}
