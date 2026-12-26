package antan.veilglass.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Configs {
    private static final Logger LOGGER = LoggerFactory.getLogger("Veilglass");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static ServerConfig server = new ServerConfig();
    private static ClientConfig client = new ClientConfig();

    private Configs() {
    }

    public static ServerConfig server() {
        return server;
    }

    public static ClientConfig client() {
        return client;
    }

    public static void load(Path directory) {
        server = read(directory.resolve("veilglass-server.json"), ServerConfig.class, ServerConfig::new);
        server.validate();
        write(directory.resolve("veilglass-server.json"), server);
        client = read(directory.resolve("veilglass-client.json"), ClientConfig.class, ClientConfig::new);
        client.validate();
        write(directory.resolve("veilglass-client.json"), client);
    }

    static int[] levels(int[] values, int[] fallback, int min, int max) {
        if (values == null || values.length != fallback.length) {
            return fallback;
        }
        for (int i = 0; i < values.length; i++) {
            values[i] = Math.clamp(values[i], min, max);
        }
        return values;
    }

    private static <T> T read(Path file, Class<T> type, Supplier<T> fallback) {
        if (!Files.exists(file)) {
            return fallback.get();
        }
        try {
            T value = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), type);
            return value == null ? fallback.get() : value;
        } catch (IOException | JsonParseException exception) {
            LOGGER.error("Could not read {}, using defaults", file, exception);
            try {
                Files.copy(file, file.resolveSibling(file.getFileName() + ".broken"), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException copyFailure) {
                LOGGER.error("Could not back up {}", file, copyFailure);
            }
            return fallback.get();
        }
    }

    private static void write(Path file, Object value) {
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(value), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            LOGGER.error("Could not write {}", file, exception);
        }
    }
}
