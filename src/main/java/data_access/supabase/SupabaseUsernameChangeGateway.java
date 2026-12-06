package data_access.supabase;

import java.util.Map;
import java.util.Objects;
import use_case.change_username.UsernameChangeGateway;

/**
 * Server-side rename keeps UUID relationships and pin owners intact.
 */
public final class SupabaseUsernameChangeGateway implements UsernameChangeGateway {
    private final SupabaseHttp http;
    private final SupabaseSession session;

    /** Creates the gateway for the Supabase username change feature. */
    public SupabaseUsernameChangeGateway(SupabaseHttp http, SupabaseSession session) {
        this.http = Objects.requireNonNull(http);
        this.session = Objects.requireNonNull(session);
    }

    @Override
    public void changeUsername(String oldName, String newName) {
        if (!oldName.equals(session.getCurrentUsername())) {
            throw new IllegalStateException("Not signed in as requested owner");
        }
        http.request("POST", "/rest/v1/rpc/change_my_username",
                Map.of("p_new_username", newName), session.token());
        // Does not touch Supabase tokens, email or user UUID.
        session.renameUsername(oldName, newName);
    }
}
