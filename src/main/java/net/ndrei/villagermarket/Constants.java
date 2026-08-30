package net.ndrei.villagermarket;

public final class Constants {
    private Constants() { }

    public static final String MOD_ID = "@MOD-ID@";
    public static final String MOD_NAME = "@MOD-NAME@";
    public static final String MOD_VERSION = "@MOD-VERSION@";
    public static final String MOD_MC_VERSION = "@MOD-MC-VERSION@";
    public static final String MOD_DEPENDENCIES = "required-after:forge@[@FORGE-VERSION@,);";
    public static final String MOD_SIGN_FINGERPRINT = "@FINGERPRINT@";

    public static final int DEFAULT_SEARCH_RADIUS = 16;

    public static final int MAX_VERTICAL_SEARCH_RADIUS = 64;

    public static final int GUI_ID = 5;

    public static final String NBT_KEY_LOAD = "LOAD";
    public static final String NBT_KEY_VILLAGERS = "villagers";
    public static final String NBT_KEY_PROFESSION = "profession";
    public static final String NBT_KEY_ENTITY_ID = "entityId";
    public static final String NBT_KEY_RECIPES = "recipes";
    public static final String NBT_KEY_USES = "uses";
    public static final String NBT_KEY_VILLAGER_ID = "villagerId";
    public static final String NBT_KEY_RECIPE_ID = "recipeId";
}