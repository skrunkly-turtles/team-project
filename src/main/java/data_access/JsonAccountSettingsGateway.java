package data_access;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import use_case.account_settings.AccountSettings;
import use_case.account_settings.AccountSettingsGateway;

/**
 * Independent local profile settings file; never rewrites data/users.json.
 */
public final class JsonAccountSettingsGateway implements AccountSettingsGateway {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static final Type TYPE = new TypeToken<Map<String, AccountSettings>>() {

    }.getType();

    private final Path file;

    /** Creates the gateway for the JSON account settings feature. */
    public JsonAccountSettingsGateway(Path file) {
        this.file = Objects.requireNonNull(file).toAbsolutePath();
    }

    @Override
    public synchronized AccountSettings load(String username) {
        return readAll().getOrDefault(username, AccountSettings.defaults());
    }

    @Override
    public synchronized void save(String username, AccountSettings settings) {
        Objects.requireNonNull(username);
        Objects.requireNonNull(settings);
        Map<String, AccountSettings> all = readAll();
        all.put(username, settings);
        Path temporary = null;
        try {
            Files.createDirectories(file.getParent());
            temporary = Files.createTempFile(file.getParent(), "account-settings-", ".tmp");
            Files.writeString(temporary, GSON.toJson(all, TYPE), StandardCharsets.UTF_8);
            try {
                Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Could not save account settings", exception);
        } finally {
            if (temporary != null) {
                try {
                    Files.deleteIfExists(temporary);
                } catch (IOException ignored) {
                    // Best-effort cleanup: nothing more can be done if deletion fails.
                }
            }
        }
    }

    /**
     * Atomically moves only this account's display settings when its username changes.
     */
    public synchronized void moveAccountSettings(String previous, String next) {
        Map<String, AccountSettings> all = readAll();
        if (!all.containsKey(previous)) {
            return;
        }
        if (all.containsKey(next)) {
            throw new IllegalStateException("Settings already exist for new username");
        }
        all.put(next, all.remove(previous));
        writeAll(all);
    }

    private void writeAll(Map<String, AccountSettings> all) {
        Path temporary = null;
        try {
            Files.createDirectories(file.getParent());
            temporary = Files.createTempFile(file.getParent(), "account-settings-", ".tmp");
            Files.writeString(temporary, GSON.toJson(all, TYPE), StandardCharsets.UTF_8);
            try {
                Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Could not rename account settings", exception);
        } finally {
            if (temporary != null) {
                try {
                    Files.deleteIfExists(temporary);
                } catch (IOException ignored) {
                    // Best-effort cleanup: nothing more can be done if deletion fails.
                }
            }
        }
    }

    private Map<String, AccountSettings> readAll() {
        if (!Files.exists(file)) {
            return new HashMap<>();
        }
        try {
            Map<String, AccountSettings> loaded = GSON.fromJson(
                    Files.readString(file, StandardCharsets.UTF_8), TYPE);
            return loaded == null ? new HashMap<>() : new HashMap<>(loaded);
        } catch (IOException | RuntimeException exception) {
            throw new IllegalStateException(
                "Could not read account settings; original file preserved", exception);
        }
    }
}
