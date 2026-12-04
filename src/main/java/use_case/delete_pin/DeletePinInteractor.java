package use_case.delete_pin;

import models.Pin;
import models.User;
import use_case.session.CurrentUserSession;

/** Interactor that implements the delete pin use case. */
public final class DeletePinInteractor implements DeletePinInputBoundary {
    private final DeletePinUserDataAccessInterface accounts;
    private final DeletePinOutputBoundary presenter;
    private final CurrentUserSession session;
    private final use_case.pin_image.PinImageStorage images;

    /** Creates the interactor for the delete pin use case. */
    public DeletePinInteractor(DeletePinUserDataAccessInterface accounts,
                               DeletePinOutputBoundary presenter, CurrentUserSession session) {
        this(accounts, presenter, session, null);
    }

    /**
     * Connects optional managed-photo cleanup after a successful deletion.
     */
    public DeletePinInteractor(DeletePinUserDataAccessInterface accounts,
                               DeletePinOutputBoundary presenter, CurrentUserSession session,
                               use_case.pin_image.PinImageStorage images) {
        this.images = images;
        this.accounts = accounts;
        this.presenter = presenter;
        this.session = session;
    }

    /**
     * Checks ownership, then removes the pin from the user's account.
     */
    @Override
    public void execute(DeletePinInputData input) {
        String username = session.getCurrentUsername();
        if (username == null) {
            presenter.prepareFailureView("Please sign in to delete a pin.");
            return;
        }
        User current = accounts.get(username);
        if (current == null) {
            presenter.prepareFailureView("Your account could not be found.");
            return;
        }
        boolean owned = false;
        String imagePath = null;
        for (Pin pin : current.getPins()) {
            if (pin.getId() == input.pinId()) {
                owned = true;
                imagePath = pin.getImagePath();
            }
        }
        if (!owned) {
            presenter.prepareFailureView("You can only delete pins you created.");
            return;
        }
        try {
            accounts.deletePin(username, input.pinId());
            if (images != null) {
                images.discard(imagePath);
            }
            presenter.prepareSuccessView(new DeletePinOutputData(username, input.pinId()),
                    "Pin deleted.");
        } catch (IllegalStateException exception) {
            presenter.prepareFailureView("Could not delete pin. Please try again.");
        }
    }
}