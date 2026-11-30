package com.vcraft.reborn.client.resource;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.NavigableSet;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

/** Small fallback for early menu backgrounds. Minecraft loads the actual asset pack. */
public final class BundledResources {
    private BundledResources() {}

    private static final class Index {
        static final NavigableSet<String> PATHS = load();

        private static NavigableSet<String> load() {
            TreeSet<String> paths = new TreeSet<>();
            try (InputStream stream = BundledResources.class.getResourceAsStream("/vcraft-resources.list")) {
                if (stream == null) throw new IOException("Bundled resource index is missing");
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                    for (String line; (line = reader.readLine()) != null;) {
                        if (!line.isEmpty()) paths.add(line);
                    }
                }
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            return Collections.unmodifiableNavigableSet(paths);
        }
    }

    public static boolean isReady() { return !Index.PATHS.isEmpty(); }

    public static Set<String> listResourcePaths(String prefix) {
        TreeSet<String> matches = new TreeSet<>();
        for (String path : Index.PATHS.tailSet(prefix, true)) {
            if (!path.startsWith(prefix)) break;
            matches.add(path);
        }
        return Collections.unmodifiableSet(matches);
    }

    public static Optional<byte[]> resourceBytes(String path) {
        String normalized = path.replace('\\', '/');
        while (normalized.startsWith("/")) normalized = normalized.substring(1);
        if (!Index.PATHS.contains(normalized)) return Optional.empty();
        try (InputStream stream = BundledResources.class.getResourceAsStream("/" + normalized)) {
            return stream == null ? Optional.empty() : Optional.of(stream.readAllBytes());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
