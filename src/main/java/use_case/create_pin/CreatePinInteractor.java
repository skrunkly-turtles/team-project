package use_case.create_pin;

import models.Book;
import models.Coordinate;
import models.Passage;
import models.Pin;
import use_case.pin_details.PinCreationDraft;
import use_case.pin_details.SelectedPassage;
import use_case.pin_image.PinImageStorage;
import use_case.session.CurrentUserSession;

/**
 * Validates a completed draft and saves it without depending on the library UI.
 */
public final class CreatePinInteractor implements CreatePinInputBoundary {
    private final CreatePinDataAccessInterface accounts;
    private final PinImageStorage images;
    private final CurrentUserSession session;
    private final CreatePinOutputBoundary output;

    /**
     * Connects account persistence, managed photos, authenticated identity and presentation.
     */
    public CreatePinInteractor(CreatePinDataAccessInterface accounts, PinImageStorage images,
                               CurrentUserSession session, CreatePinOutputBoundary output) {
        this.accounts = accounts;
        this.images = images;
        this.session = session;
        this.output = output;
    }

    /**
     * Saves only complete, valid drafts; ownership always comes from the current session.
     */
    @Override
    public void execute(PinCreationDraft draft) {
        String username = session.getCurrentUsername();
        boolean accountExists;
        try {
            accountExists = username != null && accounts.get(username) != null;
        } catch (IllegalStateException exception) {
            output.prepareFailureView("Could not connect to your account. Please try again.");
            return;
        }
        if (!accountExists) {
            output.prepareFailureView("Please sign in before creating a pin.");
            return;
        }
        if (draft == null || draft.location() == null) {
            output.prepareFailureView("Choose a location first.");
            return;
        }
        double latitude = draft.location().latitude();
        double longitude = draft.location().longitude();
        if (!Double.isFinite(latitude) || !Double.isFinite(longitude)
                || Math.abs(latitude) > 90 || Math.abs(longitude) > 180) {
            output.prepareFailureView("Choose a valid map location.");
            return;
        }
        SelectedPassage selected = draft.passage();
        if (selected == null) {
            output.prepareFailureView("Select a passage first.");
            return;
        }
        int words = selected.text().split("\\s+").length;
        if (words > 250) {
            output.prepareFailureView("The passage must contain at most 250 words.");
            return;
        }
        if (draft.visibility() == null) {
            output.prepareFailureView("Choose Public or Friends only.");
            return;
        }
        String storedImage = null;
        int pinId;
        try {
            if (draft.imagePath() != null && !draft.imagePath().isBlank()) {
                storedImage = images.store(draft.imagePath());
            }
            Pin pin = new Pin(0, username, new Coordinate(longitude, latitude),
                    new Passage(new Book(selected.bookTitle(), selected.author(), 0),
                        selected.text(), words),
                    draft.thoughts() == null ? "" : draft.thoughts().trim(),
                    draft.visibility().isPublic(), storedImage);
            pinId = accounts.addPin(username, pin);
        } catch (IllegalStateException exception) {
            if (storedImage != null) {
                images.discard(storedImage);
            }
            output.prepareFailureView(
                "Could not save the pin. Check the photo, if attached, and try again.");
            return;
        }
        output.prepareSuccessView(new CreatePinOutputData(username, pinId));
    }
}
