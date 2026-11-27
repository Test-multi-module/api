package net.testproj.auth.exceptions;

import lombok.Getter;

@Getter
public class AccountAlreadyExistsException extends RuntimeException {
    public static final String CODE = "account_exists";
    private static final String SIGN_IN_ACTION = "sign_in_with_existing_method";
    private static final String VERIFY_EMAIL_ACTION = "complete_email_verification";

    private final String nextAction;

    public AccountAlreadyExistsException(boolean emailVerified) {
        super(emailVerified
                ? "An account with this email already exists. Sign in with the existing method."
                : "An account with this email already exists. Complete email verification first.");
        this.nextAction = emailVerified ? SIGN_IN_ACTION : VERIFY_EMAIL_ACTION;
    }

}
