package use_case.signup;

/**
 * Non-sensitive result of successful account creation.
 */
public record SignupOutputData(String username) {
    /**
     * Creates an output value for the newly registered username.
     */
    public SignupOutputData {
    }

    /**
     * Returns the registered username.
     */
    @Override
    public String username() {
        return username;
    }
}
