package de.cech12.solarcooker.gametest;


import java.util.Set;

/**
 * Names of the loaders, for tests that intentionally expect different
 * behavior per loader and for {@link KnownIssues}.
 */
public final class Platforms {

    /** platform name of Fabric */
    public static final String FABRIC = "Fabric";
    /** platform name of Forge */
    public static final String FORGE = "Forge";
    /** platform name of NeoForge */
    public static final String NEOFORGE = "NeoForge";

    /** all platform names, for known issues of every loader */
    public static final Set<String> ALL = Set.of(FABRIC, FORGE, NEOFORGE);

    private Platforms() {}

    /**
     * Detects the running loader by its classes. IPlatformHelper#getPlatformName cannot be used here, because it is wrong
     * on NeoForge (see TESTING.md, KI-1).
     *
     * @return name of the running loader
     */
    public static String current() {
        return classExists("net.fabricmc.loader.api.FabricLoader") ? FABRIC : classExists("net.neoforged.fml.loading.FMLLoader") ? NEOFORGE : FORGE;
    }

    private static boolean classExists(String name) {
        try {
            Class.forName(name, false, Platforms.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException | LinkageError e) {
            return false;
        }
    }

    /** @return true if the tests run on Fabric */
    public static boolean isFabric() {
        return FABRIC.equals(current());
    }

}
