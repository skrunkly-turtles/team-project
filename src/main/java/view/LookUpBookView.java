package view;

import interface_adapter.ViewModel;
import interface_adapter.reader.LookUpBookController;
import interface_adapter.reader.LookUpBookState;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;

public class LookUpBookView extends JPanel implements PropertyChangeListener {
    static { Theme.install(); }

    LookUpBookController controller;
    private final ViewModel<LookUpBookState> viewModel;
    private final JTextField searchField = Theme.field(new JTextField(20));
    private final JButton searchButton = Theme.primary(new JButton("Search"));
    private final JButton openButton = new JButton("Open");
    private final DefaultListModel<String> listModel = new DefaultListModel<>();
    private final JList<String> list = Theme.list(new JList<>(listModel));
    private final JLabel statusLabel = Theme.asMuted(new JLabel(" "));


    public LookUpBookView(LookUpBookController controller, ViewModel<LookUpBookState> viewModel) {
        this.controller = controller;
        this.viewModel = viewModel;
        viewModel.addPropertyChangeListener(this);

        Theme.page(this);
        setLayout(new BorderLayout(0, 14));
        setBorder(BorderFactory.createEmptyBorder(22, 28, 16, 28));

        JPanel heading = new JPanel(new BorderLayout(0, 2));
        heading.setOpaque(false);
        heading.add(Theme.brand(), BorderLayout.NORTH);
        heading.add(Theme.title("Find a book"), BorderLayout.CENTER);
        heading.add(Theme.asMuted(new JLabel("Search the library, then open a book to read it and select a passage.")),
                BorderLayout.SOUTH);

        JPanel searchRow = new JPanel(new BorderLayout(10, 0));
        searchRow.setOpaque(false);
        JPanel buttons = new JPanel(new GridLayout(1, 0, 8, 0));
        buttons.setOpaque(false);
        buttons.add(searchButton);
        buttons.add(openButton);
        searchRow.add(searchField, BorderLayout.CENTER);
        searchRow.add(buttons, BorderLayout.EAST);

        JPanel top = new JPanel(new BorderLayout(0, 16));
        top.setOpaque(false);
        top.add(heading, BorderLayout.NORTH);
        top.add(searchRow, BorderLayout.CENTER);

        searchButton.addActionListener(event -> search());
        searchField.addActionListener(event -> search());
        openButton.addActionListener(event -> open());

        for(String book: viewModel.getState().getResults()) {
            listModel.addElement(book);
        }

        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2) {
                    open();   // double-click opens the book
                }
            }
        });

        add(top, BorderLayout.NORTH);
        add(Theme.scroll(new JScrollPane(list)), BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        // May be called from a background thread, so update the screen on the Swing thread.
        SwingUtilities.invokeLater(() -> {
            listModel.clear();
            listModel.addAll(viewModel.getState().getResults());
            showStatus(viewModel.getState().getError());
        });
    }

    private void search() {
        String query = searchField.getText();
        showStatus("Searching...");
        new Thread(() -> controller.execute(query)).start();   // background thread for API call
    }

    private void open() {
        int index = list.getSelectedIndex();
        List<String> ids = viewModel.getState().getBookIds();
        if (index < 0 || index >= ids.size()) {
            showStatus("Select a book first");
            return;
        }
        String bookId = ids.get(index);
        showStatus("Opening book...");
        new Thread(() -> controller.openBook(bookId)).start();
    }

    /** Shows progress in grey and any problem in red. */
    private void showStatus(String message) {
        boolean progress = message != null && message.endsWith("...");
        Theme.showStatus(statusLabel, message, progress ? null : Boolean.FALSE);
        statusLabel.setHorizontalAlignment(SwingConstants.LEFT);
    }
}
