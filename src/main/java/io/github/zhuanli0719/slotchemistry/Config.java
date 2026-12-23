package io.github.zhuanli0719.slotchemistry;

import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public final class Config {
    public boolean safeModeOnly;
    public int scanIntervalTicks = 20;
    public Map<String, Boolean> enabledReactions = new LinkedHashMap<>();
    public Config() {
        for (var r : ChemistryEngine.Rule.values()) enabledReactions.put(r.name(), true);
    }
    boolean allows(ChemistryEngine.Rule r, boolean creative) {
        return !((safeModeOnly || creative) && r.danger) && !Boolean.FALSE.equals(enabledReactions.get(r.name()));
    }
    static Config load(Path path) throws IOException {
        var gson = new GsonBuilder().setPrettyPrinting().create();
        if (Files.notExists(path)) {
            Files.createDirectories(path.getParent());
            Files.writeString(path, gson.toJson(new Config()));
        }
        var c = gson.fromJson(Files.readString(path), Config.class);
        if (c == null || c.enabledReactions == null || c.scanIntervalTicks < 1)
            throw new IOException("Invalid config: " + path);
        return c;
    }
}
