import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import com.mobrebirthhotkey.common.ConfigToggleService;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;
import the_fireplace.mobrebirth.MobRebirth;
import the_fireplace.mobrebirth.common.ConfigValues;

public class ConfigToggleHarness {
    private static File configDir;
    private static int passed = 0;

    public static void main(String[] args) throws Exception {
        configDir = Files.createTempDirectory("mrhc-test").toFile();
        initMobRebirth();

        System.out.println("Initial ConfigValues.REBIRTHCHANCE=" + ConfigValues.REBIRTHCHANCE
            + " MULTIMOBCHANCE=" + ConfigValues.MULTIMOBCHANCE);
        check(ConfigValues.REBIRTHCHANCE == 0.25D, "initial runtime rebirthchance should be 0.25");
        check(ConfigValues.MULTIMOBCHANCE == 0.05D, "initial runtime multimobchance should be 0.05");

        // Test 1: first press of Rebirth hotkey -> 0.0, file saved, runtime value updated
        double v = ConfigToggleService.toggleRebirthChance();
        check(v == 0.0D, "test1 returned value should be 0.0");
        check(ConfigValues.REBIRTHCHANCE == 0.0D, "test1 ConfigValues.REBIRTHCHANCE should be 0.0");
        check(ConfigValues.MULTIMOBCHANCE == 0.05D, "test1 must not change MULTIMOBCHANCE");
        check(readAgeFromDisk("rebirthchance") == 0.0D, "test1 config file rebirthchance should be 0.0");
        System.out.println("[Test 1] rebirthchance -> 0.0, runtime=" + ConfigValues.REBIRTHCHANCE + ", file saved");

        // Test 2: second press -> 1.0
        v = ConfigToggleService.toggleRebirthChance();
        check(v == 1.0D, "test2 returned value should be 1.0");
        check(ConfigValues.REBIRTHCHANCE == 1.0D, "test2 ConfigValues.REBIRTHCHANCE should be 1.0");
        check(readAgeFromDisk("rebirthchance") == 1.0D, "test2 config file rebirthchance should be 1.0");
        System.out.println("[Test 2] rebirthchance -> 1.0, runtime=" + ConfigValues.REBIRTHCHANCE + ", file saved");

        // Test 3: Multi Mob key only touches multimobchance
        double m = ConfigToggleService.toggleMultiMobChance();
        check(m == 0.0D, "test3 returned value should be 0.0");
        check(ConfigValues.MULTIMOBCHANCE == 0.0D, "test3 ConfigValues.MULTIMOBCHANCE should be 0.0");
        check(ConfigValues.REBIRTHCHANCE == 1.0D, "test3 must not change REBIRTHCHANCE");
        check(readAgeFromDisk("multimobchance") == 0.0D, "test3 config file multimobchance should be 0.0");
        check(readAgeFromDisk("rebirthchance") == 1.0D, "test3 config file rebirthchance should stay 1.0");
        System.out.println("[Test 3] multimobchance -> 0.0, rebirthchance stays 1.0");

        // Test 4: alternating keys keeps independent toggle states
        // Next rebirth press should be 0.0 (its 3rd press); next multi press should be 1.0 (its 2nd press)
        check(ConfigToggleService.toggleRebirthChance() == 0.0D, "test4 rebirth 3rd press should be 0.0");
        check(ConfigToggleService.toggleMultiMobChance() == 1.0D, "test4 multi 2nd press should be 1.0");
        check(ConfigValues.REBIRTHCHANCE == 0.0D && ConfigValues.MULTIMOBCHANCE == 1.0D, "test4 mixed state 0.0 / 1.0");
        check(readAgeFromDisk("rebirthchance") == 0.0D && readAgeFromDisk("multimobchance") == 1.0D,
            "test4 file should have 0.0 and 1.0");
        check(ConfigToggleService.toggleMultiMobChance() == 0.0D, "test4 multi 3rd press should be 0.0");
        check(ConfigToggleService.toggleRebirthChance() == 1.0D, "test4 rebirth 4th press should be 1.0");
        check(ConfigValues.REBIRTHCHANCE == 1.0D && ConfigValues.MULTIMOBCHANCE == 0.0D, "test4 mixed state 1.0 / 0.0");
        System.out.println("[Test 4] alternating keys kept independent states");

        // Per-mob maps must stay untouched
        check(ConfigValues.REBIRTHCHANCEMAP.isEmpty(), "REBIRTHCHANCEMAP must remain untouched");
        check(ConfigValues.MULTIMOBCHANCEMAP.isEmpty(), "MULTIMOBCHANCEMAP must remain untouched");

        // Null safety: unloaded config must throw IllegalStateException, not NPE/crash
        Configuration savedChance = MobRebirth.chancecontrols;
        MobRebirth.chancecontrols = null;
        try {
            ConfigToggleService.toggleRebirthChance();
            check(false, "null config should throw IllegalStateException");
        } catch (IllegalStateException expected) {
            System.out.println("[Null check] missing config handled: " + expected.getMessage());
        }
        MobRebirth.chancecontrols = savedChance;

        System.out.println("chancecontrols.cfg contents:");
        System.out.println(new String(Files.readAllBytes(new File(configDir, "chancecontrols.cfg").toPath()), StandardCharsets.UTF_8));
        System.out.println("ALL " + passed + " CHECKS PASSED");
    }

    private static void initMobRebirth() throws Exception {
        java.lang.reflect.Field homeField = cpw.mods.fml.relauncher.FMLInjectionData.class.getDeclaredField("minecraftHome");
        homeField.setAccessible(true);
        homeField.set(null, configDir);
        MobRebirth.mobcontrols = new Configuration(new File(configDir, "mobcontrols.cfg"));
        MobRebirth.chancecontrols = new Configuration(new File(configDir, "chancecontrols.cfg"));
        MobRebirth.behaviorcontrols = new Configuration(new File(configDir, "behaviorcontrols.cfg"));
        MobRebirth.debugcontrols = new Configuration(new File(configDir, "debugcontrols.cfg"));
        MobRebirth.general = new Configuration(new File(configDir, "general.cfg"));

        MobRebirth.mobcontrols.load();
        MobRebirth.chancecontrols.load();
        MobRebirth.behaviorcontrols.load();
        MobRebirth.debugcontrols.load();
        MobRebirth.general.load();

        MobRebirth.ALLOWBOSSES_PROPERTY = MobRebirth.mobcontrols.get("general", "allowbosses", false);
        MobRebirth.ALLOWSLIMES_PROPERTY = MobRebirth.mobcontrols.get("general", "allowslimes", true);
        MobRebirth.ANIMALREBIRTH_PROPERTY = MobRebirth.mobcontrols.get("general", "animalrebirth", false);
        MobRebirth.REBIRTHCHANCE_PROPERTY = MobRebirth.chancecontrols.get("general", "rebirthchance", 0.25D);
        MobRebirth.MULTIMOBCHANCE_PROPERTY = MobRebirth.chancecontrols.get("general", "multimobchance", 0.05D);
        MobRebirth.DAMAGEFROMSUNLIGHT_PROPERTY = MobRebirth.behaviorcontrols.get("general", "damagefromsunlight", true);
        MobRebirth.DROPEGG_PROPERTY = MobRebirth.behaviorcontrols.get("general", "dropegg", false);
        MobRebirth.EXTRAMOBCOUNT_PROPERTY = MobRebirth.behaviorcontrols.get("general", "extramobcount", 0);
        MobRebirth.MULTIMOBMODE_PROPERTY = MobRebirth.behaviorcontrols.get("general", "multimobmode", "continuous");
        MobRebirth.REBIRTHFROMNONPLAYER_PROPERTY = MobRebirth.behaviorcontrols.get("general", "rebirthfromnonplayer", false);
        MobRebirth.VANILLAONLY_PROPERTY = MobRebirth.debugcontrols.get("general", "vanillaonly", false);
        MobRebirth.CUSTOMENTITIES_PROPERTY = MobRebirth.general.get("general", "customentities", ConfigValues.CUSTOMENTITIES_DEFAULT);
        MobRebirth.REBIRTHCHANCE_PROPERTY.setMaxValue(1.0D);
        MobRebirth.REBIRTHCHANCE_PROPERTY.setMinValue(0.0D);
        MobRebirth.MULTIMOBCHANCE_PROPERTY.setMaxValue(1.0D);
        MobRebirth.MULTIMOBCHANCE_PROPERTY.setMinValue(0.0D);
        MobRebirth.instance = new MobRebirth();
        MobRebirth.syncConfig();
    }

    private static double readAgeFromDisk(String key) {
        Configuration fresh = new Configuration(new File(configDir, "chancecontrols.cfg"));
        fresh.load();
        Property p = fresh.get("general", key, -1.0D);
        return p.getDouble();
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("FAILED: " + message);
        }
        passed++;
    }
}
