package view;

import interface_adapter.ViewManagerModel;
import interface_adapter.ViewModel;
import interface_adapter.ViewNames;
import interface_adapter.reader.LookUpBookController;
import interface_adapter.reader.LookUpBookPresenter;
import interface_adapter.reader.LookUpBookState;
import interface_adapter.reader.ReaderState;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import use_case.lookup_book.LookUpBookDataAccessInterface;
import use_case.lookup_book.LookUpBookInteractor;
import use_case.pin_details.SelectedPassage;
import use_case.select_location.SelectedLocation;

/**
 * Hosts the library's search and reader while retaining an unsaved map location.
 * Library components are reused from #37.
 */
public final class BookSelectionPanel extends JPanel {
    private final Supplier<LookUpBookDataAccessInterface> libraryFactory;
    private final JLabel locationLabel = new JLabel();
    private JPanel libraryCards;
    private final Consumer<SelectedPassage> onSelected;

    /**
     * Builds navigation around a separate library session for each new pin.
     *
     * @param libraryFactory creates independent library data access for a new draft
     * @param onBack         returns to the existing coordinate selection
     * @param onCancel       discards the pin draft
     */
    public BookSelectionPanel(Supplier<LookUpBookDataAccessInterface> libraryFactory,
                              Runnable onBack, Runnable onCancel) {
        this(libraryFactory, onBack, onCancel, selected -> {
        });
    }

    /**
     * Connects a selected library passage to the remaining creation steps.
     */
    public BookSelectionPanel(Supplier<LookUpBookDataAccessInterface> libraryFactory,
                              Runnable onBack, Runnable onCancel,
                              Consumer<SelectedPassage> onSelected) {
        super(new BorderLayout(8, 8));
        this.onSelected = Objects.requireNonNull(onSelected, "onSelected");
        this.libraryFactory = Objects.requireNonNull(libraryFactory, "libraryFactory");
        JPanel header = new JPanel(new BorderLayout());
        header.add(new JLabel("Choose a book and select a passage (up to 250 words)"),
            BorderLayout.NORTH);
        header.add(locationLabel, BorderLayout.CENTER);
        JPanel actions = new JPanel();
        JButton back = new JButton("Back to location");
        JButton cancel = new JButton("Cancel Add Pin");
        back.addActionListener(event -> onBack.run());
        cancel.addActionListener(event -> onCancel.run());
        actions.add(back);
        actions.add(cancel);
        header.add(actions, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);
    }

    /**
     * Opens the library, preserving its search and reader when revising coordinates.
     *
     * @param location latest confirmed location
     */
    public void open(SelectedLocation location) {
        Objects.requireNonNull(location, "location");
        if (libraryCards == null) {
            ViewModel<LookUpBookState> searchModel = new ViewModel<>(
                    new LookUpBookState(new ArrayList<>(), ""));
            ViewModel<ReaderState> readerModel = new ViewModel<>(new ReaderState());
            ViewManagerModel libraryNavigation = new ViewManagerModel();
            LookUpBookPresenter presenter = new LookUpBookPresenter(
                    searchModel, readerModel, libraryNavigation);
            LookUpBookDataAccessInterface library = libraryFactory.get();
            LookUpBookController controller = new LookUpBookController(
                    new LookUpBookInteractor(library, presenter));
            libraryCards = new ViewManager(libraryNavigation);
            var completion = passageSelectionHandler();
            var selectionPresenter =
                new interface_adapter.reader.SelectPassagePresenter(readerModel);
            var selectionOutput = new use_case.select_passage.SelectPassageOutputBoundary() {
                /** Passes only validated passages into the remaining Add Pin steps. */
                @Override
                public void prepareSuccessView(
                    use_case.select_passage.SelectPassageOutputData output) {
                    selectionPresenter.prepareSuccessView(output);
                    completion.accept(new SelectedPassage(
                            output.bookTitle(), output.bookAuthor(), output.passageText()));
                }

                /** Keeps the reader open when selection validation fails. */
                @Override
                public void prepareFailView(String error) {
                    selectionPresenter.prepareFailView(error);
                }
            };
            var selectController = new interface_adapter.reader.SelectPassageController(
                    new use_case.select_passage.SelectPassageInteractor(
                            new data_access.InMemoryPassageDataAccessObject(library),
                                selectionOutput));
            var searchController = new interface_adapter.reader.SearchInBookController(
                    new use_case.search_in_book.SearchInBookInteractor(
                            new interface_adapter.reader.SearchInBookPresenter(readerModel)));
            libraryCards.add(new LookUpBookView(controller, searchModel), ViewNames.LOOKUP_VIEW);
            libraryCards.add(
                new ReaderView(readerModel, libraryNavigation, searchController, selectController),
                    ViewNames.READER_VIEW);
            libraryNavigation.show(ViewNames.LOOKUP_VIEW);
            add(libraryCards, BorderLayout.CENTER);
        }
        locationLabel.setText(String.format(Locale.ROOT, "Location: %.5f, %.5f",
                location.latitude(), location.longitude()));
        // The parent CardLayout owns screen visibility; showing this panel here leaves the map
        // visible too.
        revalidate();
        repaint();
    }

    /**
     * Returns a result receiver bound to this draft's library session.
     * A result from an old or cancelled session is ignored, even after a new pin starts.
     *
     * @return the completion adapter for the active passage-selection session
     */
    public Consumer<SelectedPassage> passageSelectionHandler() {
        JPanel sessionCards = Objects.requireNonNull(libraryCards, "Open the library first.");
        return selected -> {
            Runnable deliver = () -> {
                if (libraryCards == sessionCards) {
                    onSelected.accept(Objects.requireNonNull(selected, "selected"));
                }
            };
            if (javax.swing.SwingUtilities.isEventDispatchThread()) {
                deliver.run();
            } else {
                javax.swing.SwingUtilities.invokeLater(deliver);
            }
        };
    }

    /**
     * Discards the library session so late responses cannot enter the next draft.
     */
    public void reset() {
        if (libraryCards != null) {
            remove(libraryCards);
            libraryCards = null;
        }
        locationLabel.setText("");
        revalidate();
        repaint();
    }
}
