package com.misanthropy.collections_of_optimizations.core;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.toml.TomlParser;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class EarlySwitch {

    private static final CommentedConfig FILE = load();

    private EarlySwitch() {
    }

    public static boolean read(String section, String name, boolean fallback) {
        if (FILE == null) {
            return fallback;
        }
        if (Boolean.FALSE.equals(FILE.get(List.of("general", "enabled")))) {
            return false;
        }
        return FILE.get(List.of(section, name)) instanceof Boolean value ? value : fallback;
    }

    private static CommentedConfig load() {
        Path file = FMLPaths.CONFIGDIR.get().resolve("collections_of_optimizations-common.toml");
        try (Reader reader = Files.newBufferedReader(file)) {
            return new TomlParser().parse(reader);
        } catch (Exception unreadable) {
            return null;
        }
    }
}
