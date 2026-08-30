package net.ndrei.villagermarket;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

import java.io.File;

public class Config {
    private static Configuration config;

    public static int defaultSearchRadius = 16;
    public static int maxVerticalSearchRadius = 64;
    public static boolean enableSorting = true;
    public static boolean showUnavailableTrades = true;

    public static void init(FMLPreInitializationEvent event) {
        File configFile = event.getSuggestedConfigurationFile();
        config = new Configuration(configFile);
        config.load();

        defaultSearchRadius = config.getInt(
            "defaultSearchRadius",
            Configuration.CATEGORY_GENERAL,
            16, 1, 128,
            "Default search radius when no village is found (in blocks)"
        );

        maxVerticalSearchRadius = config.getInt(
            "maxVerticalSearchRadius",
            Configuration.CATEGORY_GENERAL,
            64, 1, 256,
            "Maximum vertical search radius"
        );

        enableSorting = config.getBoolean(
            "enableSorting",
            Configuration.CATEGORY_GENERAL,
            true,
            "Enable advanced sorting options in the GUI"
        );

        showUnavailableTrades = config.getBoolean(
            "showUnavailableTrades",
            Configuration.CATEGORY_GENERAL,
            true,
            "Show trades that cannot be performed due to lack of items"
        );

        if (config.hasChanged()) {
            config.save();
        }
    }
}