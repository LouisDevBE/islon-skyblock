package dev.ldhdev.islonIslands.schematic;

import com.sk89q.worldedit.extent.clipboard.Clipboard;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormat;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormats;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardReader;

import java.io.File;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class SchematicRegistry {
    private final Map<String, Clipboard> loadedSchematics = new HashMap<>();

    public void loadFromResources(String... names) {
        for (String name : names) {
            try (InputStream stream = getClass().getClassLoader().getResourceAsStream("schematics/" + name)) {
                if (stream == null) {
                    System.out.println("Stream null voor " + name);
                    continue;
                }

                ClipboardFormat format = null;
                if (name.endsWith(".schematic")) {
                    format = ClipboardFormats.findByAlias("schematic");
                } else if (name.endsWith(".schem")) {
                    format = ClipboardFormats.findByAlias("schem");
                }

                if (format == null) {
                    System.out.println("Geen formaat gevonden voor " + name);
                    continue;
                }

                ClipboardReader reader = format.getReader(stream);
                Clipboard clipboard = reader.read();

                String key = name.toLowerCase().replace(".schematic", "").replace(".schem", "");
                loadedSchematics.put(key, clipboard);

            } catch (Exception e) {
                System.out.println("❌ Fout bij laden van schematic " + name);
                e.printStackTrace();
            }
        }
    }



    public Clipboard get(String name) {
        return loadedSchematics.get(name.toLowerCase());
    }
}
