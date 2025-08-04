package dev.ldhdev.islonCommon.modules;

public class ExternalModulesUtil {

   /* public static void loadExternalModules(JavaPlugin plugin, String folder) {
        File modulesDir = new File(plugin.getDataFolder(), folder);
        if (!modulesDir.exists()) modulesDir.mkdirs();

        File[] files = modulesDir.listFiles((dir, name) -> name.endsWith(".jar"));
        if (files == null) return;

        for (File file : files) {
            try {
                URLClassLoader classLoader = new URLClassLoader(
                        new URL[]{file.toURI().toURL()},
                        plugin.getClass().getClassLoader()
                );

                try (JarFile jar = new JarFile(file)) {
                    Enumeration<JarEntry> entries = jar.entries();
                    while (entries.hasMoreElements()) {
                        JarEntry entry = entries.nextElement();
                        if (entry.getName().endsWith(".class")) {
                            String className = entry.getName()
                                    .replace("/", ".").replace(".class", "");
                            Class<?> clazz = classLoader.loadClass(className);
                            if (SkyblockModule.class.isAssignableFrom(clazz)) {
                                SkyblockModule module = (SkyblockModule) clazz.getDeclaredConstructor().newInstance();
                                IslonApi.registerModule(module);
                                break;
                            }
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }*/
}
