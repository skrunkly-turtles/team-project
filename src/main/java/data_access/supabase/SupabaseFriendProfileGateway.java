package data_access.supabase;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import models.Pin;
import use_case.friend_profile.FriendProfile;
import use_case.friend_profile.FriendProfileGateway;

/**
 * Friend-only SQL RPC, never exposes the owner-only settings row or logout preference.
 */
public final class SupabaseFriendProfileGateway implements FriendProfileGateway {
    private static final Gson GSON = new Gson();
    private final SupabaseHttp http;
    private final SupabaseSession session;

    /** Creates the gateway for the Supabase friend profile feature. */
    public SupabaseFriendProfileGateway(SupabaseHttp http, SupabaseSession session) {
        this.http = http;
        this.session = session;
    }

    @Override
    public FriendProfile loadFriend(String viewer, String friend) {
        if (!viewer.equals(session.getCurrentUsername())) {
            throw new IllegalStateException("Not signed into this account");
        }
        JsonObject data = http.request("POST", "/rest/v1/rpc/get_friend_profile",
                Map.of("p_username", friend), session.token()).getAsJsonObject();
        JsonArray records = data.getAsJsonArray("pins");
        List<Pin> pins = new ArrayList<>();
        if (records != null) {
            records.forEach(item -> pins.add(GSON.fromJson(item, Pin.class)));
        }
        return new FriendProfile(data.get("username").getAsString(),
                get(data, "display_name"), get(data, "bio"), get(data, "avatar_png"), pins);
    }

    private static String get(JsonObject data, String key) {
        return data.has(key) && !data.get(key).isJsonNull() ? data.get(key).getAsString() : "";
    }
}
