package use_case.signup;

/**
 * Input collected from the signup screen. Email is only needed in online mode.
 */
public record SignupInputData(String username, String email, String password,
    String repeatedPassword) {
    /** Creates the input data for the signup use case. */
    public SignupInputData(String username, String password, String repeatedPassword) {
        this(username, null, password, repeatedPassword);
    }

}
