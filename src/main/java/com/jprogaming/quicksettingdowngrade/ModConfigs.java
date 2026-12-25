package com.jprogaming.quicksettingdowngrade;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Edits the config files of known graphics mods. A failure in one doesn't stop the others. */
final class ModConfigs {
    private ModConfigs() {}

    private interface Edit {
        boolean apply() throws IOException;
    }

    /** Returns the names of the mods whose configs were changed. */
    static List<String> lower(Path configDir, Predicate<String> isLoaded, Consumer<String> warn) {
        List<String> changed = new ArrayList<>();
        // Embeddium still reports itself as "rubidium" for compatibility, so check it first.
        if (isLoaded.test("embeddium")) {
            run("Embeddium", () -> sodiumStyle(configDir.resolve("embeddium-options.json")), changed, warn);
        } else if (isLoaded.test("rubidium")) {
            run("Rubidium", () -> sodiumStyle(configDir.resolve("rubidium-options.json")), changed, warn);
        }
        if (isLoaded.test("oculus")) {
            run("Oculus", () -> shadersOff(configDir.resolve("oculus.properties")), changed, warn);
        }
        if (isLoaded.test("distanthorizons")) {
            run("Distant Horizons", () -> distantHorizons(configDir.resolve("DistantHorizons.toml")), changed, warn);
        }
        return changed;
    }

    private static void run(String name, Edit edit, List<String> changed, Consumer<String> warn) {
        try {
            if (edit.apply()) changed.add(name);
            else warn.accept(name + ": config not found or unrecognised, left alone");
        } catch (IOException | RuntimeException e) {
            warn.accept(name + ": " + e);
        }
    }

    private static boolean sodiumStyle(Path file) throws IOException {
        JsonObject root = new JsonObject();
        if (Files.exists(file)) {
            root = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
        }
        JsonElement existing = root.get("quality");
        JsonObject quality = existing == null ? new JsonObject() : existing.getAsJsonObject();
        quality.addProperty("weather_quality", "FAST");
        quality.addProperty("leaves_quality", "FAST");
        quality.addProperty("enable_vignette", false);
        root.add("quality", quality);
        Files.writeString(file, new GsonBuilder().setPrettyPrinting().create().toJson(root));
        return true;
    }

    private static boolean shadersOff(Path file) throws IOException {
        Properties properties = new Properties();
        if (Files.exists(file)) {
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.ISO_8859_1)) {
                properties.load(reader);
            }
        }
        properties.setProperty("enableShaders", "false");
        try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.ISO_8859_1)) {
            properties.store(writer, null);
        }
        return true;
    }

    private static boolean distantHorizons(Path file) throws IOException {
        if (!Files.exists(file)) return false;
        String before = Files.readString(file);
        String after = setToml(before, "rendererMode", "\"DISABLED\"");
        after = setToml(after, "lodChunkRenderDistanceRadius", "32");
        if (after.equals(before)) return false;
        Files.writeString(file, after);
        return true;
    }

    /** Replaces the value of an existing key, keeping indentation and comments. */
    private static String setToml(String text, String key, String value) {
        Pattern line = Pattern.compile("(?m)^([ \\t]*" + Pattern.quote(key) + "[ \\t]*=[ \\t]*)[^\\r\\n]*");
        return line.matcher(text).replaceAll("$1" + Matcher.quoteReplacement(value));
    }
}
