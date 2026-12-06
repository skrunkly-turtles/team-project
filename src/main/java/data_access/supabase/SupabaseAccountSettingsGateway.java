package data_access.supabase;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import use_case.account_settings.AccountSettings;
import use_case.account_settings.AccountSettingsGateway;

/**
 * Uses an owner-only table and vetted RPC, separate from pins and friendships.
 */
public final class SupabaseAccountSettingsGateway implements AccountSettingsGateway {
    private final SupabaseHttp http;
    private final SupabaseSession session;

    /** Creates the gateway for the Supabase account settings feature. */
    public SupabaseAccountSettingsGateway(SupabaseHttp http, SupabaseSession session) {
        this.http = Objects.requireNonNull(http);
        this.session = Objects.requireNonNull(session);
    }

    @Override
    public AccountSettings load(String username) {
        requireOwner(username);
        JsonArray rows = http.request("GET", "/rest/v1/account_settings"
                + "?select=display_name,bio,avatar_png,confirm_logout&user_id=eq."
                + SupabaseHttp.encode(session.userId()), null, session.token()).getAsJsonArray();
        if (rows.isEmpty()) {
            return AccountSettings.defaults();
        }
        JsonObject row = rows.get(0).getAsJsonObject();
        return new AccountSettings(read(row, "display_name"), read(row, "bio"),
                read(row, "avatar_png"), row.get("confirm_logout").getAsBoolean());
    }

    @Override
    public void save(String username, AccountSettings settings) {
        requireOwner(username);
        Map<String, Object> arguments = new HashMap<>();
        arguments.put("p_display_name", settings.displayName());
        arguments.put("p_bio", settings.bio());
        arguments.put("p_avatar_png", settings.avatarPng());
        arguments.put("p_confirm_logout", settings.confirmLogout());
        http.request("POST", "/rest/v1/rpc/save_my_account_settings", arguments, session.token());
    }

    private void requireOwner(String username) {
        if (username == null || !username.equals(session.getCurrentUsername())) {
            throw new IllegalStateException("Only the current account may update settings");
        }
    }

    private static String read(JsonObject row, String field) {
        return row.has(field) && !row.get(field).isJsonNull() ? row.get(field).getAsString() : "";
    }
}
