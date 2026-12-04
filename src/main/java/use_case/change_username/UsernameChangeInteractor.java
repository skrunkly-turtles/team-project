package use_case.change_username;

import java.util.Objects;
import java.util.regex.Pattern;
import use_case.session.CurrentUserSession;

/**
 * Uses the same username syntax as the existing signup flows.
 */
public final class UsernameChangeInteractor implements UsernameChangeInputBoundary {
    private static final Pattern NAME = Pattern.compile("[A-Za-z][A-Za-z0-9_]{2,23}");
    private final CurrentUserSession session;
    private final UsernameChangeGateway gateway;
    private final UsernameChangeOutputBoundary output;

    /** Creates the interactor for the username change use case. */
    public UsernameChangeInteractor(CurrentUserSession session,
                                    UsernameChangeGateway gateway,
                                        UsernameChangeOutputBoundary output) {
        this.session = Objects.requireNonNull(session);
        this.gateway = Objects.requireNonNull(gateway);
        this.output = Objects.requireNonNull(output);
    }

    @Override
    public void changeUsername(String requested) {
        String old = session.getCurrentUsername();
        if (old == null) {
            output.failed("Please sign in first.");
        } else if (requested == null || !NAME.matcher(requested.trim()).matches()) {
            output.failed(
                "Username must be 3–24 characters, starting with a letter, with letters, numbers "
                    + "or underscores only.");
        } else if (old.equals(requested.trim())) {
            output.failed("Choose a different username.");
        } else {
            String next = requested.trim();
            try {
                gateway.changeUsername(old, next);
                if (next.equals(session.getCurrentUsername())) {
                    output.changed(next);
                }
            } catch (RuntimeException exception) {
                if (old.equals(session.getCurrentUsername())) {
                    output.failed("Could not change username. It may already be taken.");
                }
            }
        }
    }
}
