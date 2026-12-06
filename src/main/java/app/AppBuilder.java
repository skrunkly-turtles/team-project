package app;

import data_access.AvatarPngEncoder;
import data_access.InMemoryCurrentUserSession;
import data_access.InMemoryPassageDataAccessObject;
import data_access.JsonAccountSettingsGateway;
import data_access.JsonFriendProfileGateway;
import data_access.JsonUserDataAccessObject;
import data_access.JsonUserStore;
import data_access.JsonUsernameChangeGateway;
import data_access.LibraryApiDataAccessObject;
import data_access.LocalPinImageStore;
import data_access.Pbkdf2PasswordHasher;
import data_access.UserStore;
import data_access.supabase.RecoveryCallbackServer;
import data_access.supabase.SupabaseAccountSettingsGateway;
import data_access.supabase.SupabaseAuthClient;
import data_access.supabase.SupabaseConfig;
import data_access.supabase.SupabaseFriendProfileGateway;
import data_access.supabase.SupabaseHttp;
import data_access.supabase.SupabasePasswordRecoveryGateway;
import data_access.supabase.SupabasePinImageStore;
import data_access.supabase.SupabaseSession;
import data_access.supabase.SupabaseUserDataAccessObject;
import data_access.supabase.SupabaseUsernameChangeGateway;
import data_access.supabase.online.OnlineAddFriendInteractor;
import data_access.supabase.online.OnlineChangePasswordInteractor;
import data_access.supabase.online.OnlineLoginInteractor;
import data_access.supabase.online.OnlineLogoutInteractor;
import data_access.supabase.online.OnlineProfileInteractor;
import data_access.supabase.online.OnlineSignupInteractor;
import entity.CommonUserFactory;
import interface_adapter.ViewManagerModel;
import interface_adapter.ViewModel;
import interface_adapter.ViewNames;
import interface_adapter.account_settings.AccountSettingsController;
import interface_adapter.account_settings.AccountSettingsPresenter;
import interface_adapter.account_settings.AccountSettingsViewModel;
import interface_adapter.add_friend.AddFriendController;
import interface_adapter.add_friend.AddFriendPresenter;
import interface_adapter.change_password.ChangePasswordController;
import interface_adapter.change_password.ChangePasswordPresenter;
import interface_adapter.change_password.ChangePasswordViewModel;
import interface_adapter.change_username.UsernameChangeController;
import interface_adapter.change_username.UsernameChangePresenter;
import interface_adapter.change_username.UsernameChangeViewModel;
import interface_adapter.create_pin.CreatePinController;
import interface_adapter.create_pin.CreatePinPresenter;
import interface_adapter.create_pin.CreatePinViewModel;
import interface_adapter.delete_pin.DeletePinController;
import interface_adapter.delete_pin.DeletePinPresenter;
import interface_adapter.delete_pin.DeletePinViewModel;
import interface_adapter.edit_pin.EditPinController;
import interface_adapter.edit_pin.EditPinPresenter;
import interface_adapter.edit_pin.EditPinViewModel;
import interface_adapter.friend_profile.FriendProfileController;
import interface_adapter.friend_profile.FriendProfilePresenter;
import interface_adapter.friend_profile.FriendProfileViewModel;
import interface_adapter.home.HomeViewModel;
import interface_adapter.login.LoginController;
import interface_adapter.login.LoginPresenter;
import interface_adapter.login.LoginViewModel;
import interface_adapter.logout.LogoutController;
import interface_adapter.logout.LogoutPresenter;
import interface_adapter.map.LocationSelectionController;
import interface_adapter.map.LocationSelectionPresenter;
import interface_adapter.map.LocationSelectionViewModel;
import interface_adapter.map.MapController;
import interface_adapter.map.MapPresenter;
import interface_adapter.map.MapViewModel;
import interface_adapter.map.PinDetailsController;
import interface_adapter.map.PinDetailsPresenter;
import interface_adapter.map.PinDetailsViewModel;
import interface_adapter.password_recovery.PasswordRecoveryController;
import interface_adapter.password_recovery.PasswordRecoveryPresenter;
import interface_adapter.password_recovery.PasswordRecoveryViewModel;
import interface_adapter.profile.ProfileController;
import interface_adapter.profile.ProfilePresenter;
import interface_adapter.profile.ProfileViewModel;
import interface_adapter.read_pins.ReadPinsController;
import interface_adapter.read_pins.ReadPinsPresenter;
import interface_adapter.read_pins.ReadPinsViewModel;
import interface_adapter.reader.LookUpBookController;
import interface_adapter.reader.LookUpBookPresenter;
import interface_adapter.reader.LookUpBookState;
import interface_adapter.reader.ReaderState;
import interface_adapter.reader.SearchInBookController;
import interface_adapter.reader.SearchInBookPresenter;
import interface_adapter.reader.SelectPassageController;
import interface_adapter.reader.SelectPassagePresenter;
import interface_adapter.remove_friend.RemoveFriendController;
import interface_adapter.remove_friend.RemoveFriendPresenter;
import interface_adapter.respond_friend.RespondFriendController;
import interface_adapter.respond_friend.RespondFriendPresenter;
import interface_adapter.signup.SignupController;
import interface_adapter.signup.SignupPresenter;
import interface_adapter.signup.SignupViewModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import org.jxmapviewer.viewer.DefaultTileFactory;
import use_case.account_settings.AccountSettingsGateway;
import use_case.account_settings.AccountSettingsInteractor;
import use_case.add_friend.AddFriendInputBoundary;
import use_case.add_friend.AddFriendInteractor;
import use_case.change_password.ChangePasswordInputBoundary;
import use_case.change_password.ChangePasswordInteractor;
import use_case.change_username.UsernameChangeGateway;
import use_case.change_username.UsernameChangeInteractor;
import use_case.create_pin.CreatePinInteractor;
import use_case.delete_pin.DeletePinInteractor;
import use_case.display_map.DisplayMapInteractor;
import use_case.edit_pin.EditPinInteractor;
import use_case.friend_profile.FriendProfileGateway;
import use_case.friend_profile.FriendProfileInteractor;
import use_case.login.LoginInputBoundary;
import use_case.login.LoginInteractor;
import use_case.logout.LogoutInputBoundary;
import use_case.logout.LogoutInteractor;
import use_case.lookup_book.LookUpBookDataAccessInterface;
import use_case.lookup_book.LookUpBookInteractor;
import use_case.password_recovery.PasswordRecoveryInputBoundary;
import use_case.password_recovery.PasswordRecoveryInteractor;
import use_case.pin_details.PinDetailsInteractor;
import use_case.pin_details.PinDetailsOutputData;
import use_case.profile.ProfileInputBoundary;
import use_case.profile.ProfileInteractor;
import use_case.read_pins.ReadPinsInteractor;
import use_case.remove_friend.RemoveFriendInteractor;
import use_case.respond_friend.RespondFriendInteractor;
import use_case.search_in_book.SearchInBookInteractor;
import use_case.select_location.SelectLocationInteractor;
import use_case.select_location.SelectLocationOutputData.Stage;
import use_case.select_location.SelectedLocation;
import use_case.select_passage.SelectPassageInteractor;
import use_case.session.CurrentUserSession;
import use_case.signup.SignupInputBoundary;
import use_case.signup.SignupInteractor;
import view.AccountSettingsView;
import view.BookSelectionPanel;
import view.ChangePasswordView;
import view.ChangeUsernameView;
import view.EditProfileView;
import view.FriendProfileView;
import view.HomeSidebar;
import view.HomeView;
import view.LocalImagePreview;
import view.LoginView;
import view.LookUpBookView;
import view.MapPanel;
import view.MapPinActions;
import view.MapboxTileFactoryInfo;
import view.PasswordRecoveryView;
import view.PasswordResetPopup;
import view.PinDetailsPanel;
import view.PinView;
import view.ProfileView;
import view.ReaderView;
import view.SignupView;
import view.ViewManager;

/**
 * Composition root: wires use cases to their concrete adapters and Swing screens.
 *
 * <p>Assembles the shared account and map flows. Independent profile pin/friend
 * components remain injectable.
 */
public final class AppBuilder {
    private Path accountFile = Path.of("data", "users.json");
    private RecoveryCallbackServer passwordRecoveryReceiver;
    private JComponent friendsComponent;
    private JComponent pinsComponent;
    private String mapboxToken = System.getenv("MAPBOX_ACCESS_TOKEN");
    private Consumer<SelectedLocation> onLocationSelected;
    private Runnable onFilterPins;
    private Supplier<LookUpBookDataAccessInterface> libraryFactory =
        LibraryApiDataAccessObject::new;

    /**
     * Supplies the library provider, allowing offline integration checks.
     *
     * @param factory creates an independent library session
     * @return this builder
     */
    public AppBuilder libraryFactory(Supplier<LookUpBookDataAccessInterface> factory) {
        libraryFactory = Objects.requireNonNull(factory, "factory");
        return this;
    }

    /**
     * Connects the shared filtering action to the sidebar.
     *
     * @param action callback supplied by the filtering feature
     * @return this builder
     */
    public AppBuilder onFilterPins(Runnable action) {
        onFilterPins = Objects.requireNonNull(action, "action");
        return this;
    }

    /**
     * Connects confirmed coordinates to the next creation step.
     *
     * @param action passage-navigation callback; no pin is saved here
     * @return this builder
     */
    public AppBuilder onLocationSelected(Consumer<SelectedLocation> action) {
        onLocationSelected = Objects.requireNonNull(action, "action");
        return this;
    }

    private static final int MAX_PASSAGE_WORDS = 250;

    /**
     * Configures map imagery; null displays local setup instructions.
     *
     * @param token public Mapbox token, or null
     * @return this builder
     */
    public AppBuilder mapboxToken(String token) {
        mapboxToken = token;
        return this;
    }

    /**
     * Overrides the local account path, useful for integration tests or demonstrations.
     *
     * @param file file used for account persistence
     * @return this builder
     */
    public AppBuilder accountFile(Path file) {
        accountFile = Objects.requireNonNull(file, "file");
        return this;
    }

    /**
     * Accepts Katelyn's independent friends widget without depending on its classes.
     *
     * @param component friend-management panel supplied by another team member
     * @return this builder
     */
    public AppBuilder friendsComponent(JComponent component) {
        friendsComponent = component;
        return this;
    }

    /**
     * Accepts Katelyn's independent pin widget without depending on its classes.
     *
     * @param component saved-pins panel supplied by another team member
     * @return this builder
     */
    public AppBuilder pinsComponent(JComponent component) {
        pinsComponent = component;
        return this;
    }

    /**
     * Assembles the account screens and map without creating a native window.
     *
     * @return the assembled navigation component
     */
    public ViewManager buildContent() {
        boolean online = "supabase".equalsIgnoreCase(
                System.getenv().getOrDefault("PERSISTENCE_MODE", "json"));
        UserStore accounts;
        AccountSettingsGateway accountSettings;
        UsernameChangeGateway usernameChange;
        FriendProfileGateway friendProfiles;
        CurrentUserSession session;
        SupabaseAuthClient remoteAuth = null;
        SupabaseSession remoteSession = null;
        data_access.supabase.SupabasePinImageStore remoteImages = null;
        if (online) {
            SupabaseHttp http = new SupabaseHttp(SupabaseConfig.fromEnvironment());
            remoteAuth = new SupabaseAuthClient(http);
            remoteSession = new SupabaseSession(remoteAuth);
            accounts = new SupabaseUserDataAccessObject(http, remoteSession);
            accountSettings = new SupabaseAccountSettingsGateway(http, remoteSession);
            usernameChange = new SupabaseUsernameChangeGateway(http, remoteSession);
            friendProfiles = new SupabaseFriendProfileGateway(http, remoteSession);
            session = remoteSession;
            remoteImages = new data_access.supabase.SupabasePinImageStore(http, remoteSession);
        } else {
            JsonUserDataAccessObject localUsers = new JsonUserDataAccessObject(accountFile);
            accounts = new JsonUserStore(localUsers);
            JsonAccountSettingsGateway localSettings = new JsonAccountSettingsGateway(
                    accountFile.toAbsolutePath().resolveSibling("account-settings.json"));
            accountSettings = localSettings;
            session = new InMemoryCurrentUserSession();
            usernameChange = new JsonUsernameChangeGateway(localUsers, localSettings,
                    (InMemoryCurrentUserSession) session);
            friendProfiles = new JsonFriendProfileGateway(accounts, accountSettings);
        }
        use_case.pin_image.PinImageStorage imageStore = online ? remoteImages
                : new LocalPinImageStore(accountFile.toAbsolutePath().resolveSibling("pin-images"));
        var onlineImages = remoteImages;
        java.util.function.Function<String,
            java.awt.image.BufferedImage> photoReader = reference -> {
            try {
                return onlineImages == null ? view.LocalImagePreview.read(Path.of(reference))
                        : view.LocalImagePreview.read(onlineImages.read(reference));
            } catch (java.io.IOException exception) {
                throw new IllegalStateException("Photo unavailable", exception);
            }
        };
        Pbkdf2PasswordHasher hasher = new Pbkdf2PasswordHasher();
        ViewManagerModel navigator = new ViewManagerModel();
        SignupViewModel signupModel = new SignupViewModel();
        LoginViewModel loginModel = new LoginViewModel();
        HomeViewModel homeModel = new HomeViewModel();
        ProfileViewModel profileModel = new ProfileViewModel();
        ChangePasswordViewModel changeModel = new ChangePasswordViewModel();
        AccountSettingsViewModel accountSettingsModel = new AccountSettingsViewModel();
        UsernameChangeViewModel usernameChangeModel = new UsernameChangeViewModel();
        FriendProfileViewModel friendProfileModel = new FriendProfileViewModel();

        ViewModel<LookUpBookState> bookSearchViewModel =
            new ViewModel<>(new LookUpBookState(new ArrayList<>(), ""));
        ViewModel<ReaderState> bookReaderViewModel = new ViewModel<>(new ReaderState());

        SignupPresenter signupPresenter = new SignupPresenter(signupModel, loginModel, navigator);
        LoginPresenter loginPresenter = new LoginPresenter(loginModel, homeModel, navigator);
        ProfilePresenter profilePresenter =
            new ProfilePresenter(profileModel, loginModel, navigator);
        LogoutPresenter logoutPresenter = new LogoutPresenter(loginModel, homeModel,
                profileModel, changeModel, navigator);
        ChangePasswordPresenter changePresenter = new ChangePasswordPresenter(
                changeModel, profileModel, navigator);


        LookUpBookPresenter lookupPresenter = new LookUpBookPresenter(
                bookSearchViewModel, bookReaderViewModel, navigator);
        SearchInBookPresenter searchPresenter = new SearchInBookPresenter(bookReaderViewModel);
        SelectPassagePresenter selectPresenter = new SelectPassagePresenter(bookReaderViewModel);
        LibraryApiDataAccessObject library = new LibraryApiDataAccessObject();
        InMemoryPassageDataAccessObject passages = new InMemoryPassageDataAccessObject(library);

        SignupInputBoundary signup = online
                ? new OnlineSignupInteractor(remoteAuth, signupPresenter)
                : new SignupInteractor(accounts, signupPresenter, new CommonUserFactory(), hasher);
        LoginInputBoundary login = online
                ? new OnlineLoginInteractor(remoteAuth, remoteSession,
                (SupabaseUserDataAccessObject) accounts, loginPresenter)
                : new LoginInteractor(accounts, loginPresenter, hasher, session);
        LogoutInputBoundary logout = online
                ? new OnlineLogoutInteractor(remoteAuth, remoteSession, logoutPresenter)
                : new LogoutInteractor(session, logoutPresenter);
        ProfileInputBoundary profile = online
                ? new OnlineProfileInteractor(remoteSession, accounts, profilePresenter)
                : new ProfileInteractor(session, accounts, profilePresenter);
        ChangePasswordInputBoundary changePassword = online
                ? new OnlineChangePasswordInteractor(remoteAuth, remoteSession, changePresenter)
                : new ChangePasswordInteractor(accounts, changePresenter, hasher, session);

        final SignupController signupController = new SignupController(signup, navigator);
        final LoginController loginController = new LoginController(login, navigator);
        LogoutController logoutController = new LogoutController(logout);
        ProfileController profileController = new ProfileController(profile, navigator);


        final ChangePasswordController changeController = new ChangePasswordController(
                changePassword, navigator);
        AccountSettingsController accountSettingsController = new AccountSettingsController(
                new AccountSettingsInteractor(accountSettings, new AvatarPngEncoder(), session,
                        new AccountSettingsPresenter(accountSettingsModel, session)), navigator,
                            accountSettingsModel);
        final UsernameChangeController usernameChangeController = new UsernameChangeController(
                new UsernameChangeInteractor(session, usernameChange,
                        new UsernameChangePresenter(usernameChangeModel)), navigator);
        FriendProfileController friendProfileController = new FriendProfileController(
                new FriendProfileInteractor(session, accounts, friendProfiles,
                        new FriendProfilePresenter(friendProfileModel, navigator, session)),
                            navigator);
        AddFriendPresenter addFriendPresenter = new AddFriendPresenter(profileModel);


        AddFriendInputBoundary addFriend = online
                ? new OnlineAddFriendInteractor((SupabaseUserDataAccessObject) accounts,
                remoteSession, addFriendPresenter)
                : new AddFriendInteractor(accounts, addFriendPresenter, session);
        AddFriendController addFriendController = new AddFriendController(addFriend);
        final LookUpBookController lookUpController = new LookUpBookController(
                new LookUpBookInteractor(library, lookupPresenter));
        final SearchInBookController searchController = new SearchInBookController(
                new SearchInBookInteractor(searchPresenter));
        final SelectPassageController selectController = new SelectPassageController(
                new SelectPassageInteractor(passages, selectPresenter));


        ReadPinsViewModel readPinsModel = new ReadPinsViewModel();
        final ReadPinsController readPinsController = new ReadPinsController(
                new ReadPinsInteractor(accounts, new ReadPinsPresenter(readPinsModel), session));
        EditPinViewModel editPinModel = new EditPinViewModel();
        final EditPinController editPinController = new EditPinController(new EditPinInteractor(
                accounts, new EditPinPresenter(editPinModel), session, MAX_PASSAGE_WORDS));
        DeletePinViewModel deletePinModel = new DeletePinViewModel();
        final DeletePinController deletePinController = new DeletePinController(
                new DeletePinInteractor(accounts, new DeletePinPresenter(deletePinModel), session,
                    imageStore));
        RemoveFriendPresenter removeFriendPresenter = new RemoveFriendPresenter(profileModel);
        RemoveFriendController removeFriendController = new RemoveFriendController(
                new RemoveFriendInteractor(removeFriendPresenter, session, accounts));
        RespondFriendPresenter respondFriendPresenter = new RespondFriendPresenter(profileModel);
        RespondFriendController respondFriendController =
            new RespondFriendController(new RespondFriendInteractor(accounts,
                respondFriendPresenter, session));


        ProfileView profileView =
            new ProfileView(profileController, logoutController, profileModel, addFriendController,
                removeFriendController, respondFriendController);
        profileView.attachAccountSettings(accountSettingsController, accountSettingsModel);
        profileView.attachFriendProfiles(friendProfileController);
        if (friendsComponent != null) {
            profileView.setFriendsComponent(friendsComponent);
        }
        PinView profilePins = new PinView(readPinsController, readPinsModel,
                profileModel, editPinController, editPinModel, deletePinController, deletePinModel);
        profilePins.setPhotoReader(photoReader);
        profileView.setPinsComponent(profilePins);

        ViewManager viewManager = new ViewManager(navigator);
        viewManager.add(new LoginView(loginController, loginModel, online), "login");
        viewManager.add(new SignupView(signupController, signupModel, online), "signup");
        if (online) {
            PasswordRecoveryViewModel recoveryModel = new PasswordRecoveryViewModel();
            PasswordRecoveryInputBoundary recovery = new PasswordRecoveryInteractor(
                    new SupabasePasswordRecoveryGateway(remoteAuth),
                    new PasswordRecoveryPresenter(recoveryModel));
            passwordRecoveryReceiver = new RecoveryCallbackServer(
                    RecoveryCallbackServer.DEFAULT_PORT, remoteAuth::emailForToken);
            PasswordRecoveryController recoveryController = new PasswordRecoveryController(
                    recovery, navigator, passwordRecoveryReceiver);
            passwordRecoveryReceiver.setOnRecovered((email, token) ->
                    javax.swing.SwingUtilities.invokeLater(() -> PasswordResetPopup.show(
                            viewManager, email, token, recoveryController, recoveryModel)));
            viewManager.add(new PasswordRecoveryView(recoveryController, recoveryModel),
                    "password-recovery");
        }
        MapViewModel mapModel = new MapViewModel();
        final MapController mapController = new MapController(
                new DisplayMapInteractor(new MapPresenter(mapModel)));
        DefaultTileFactory tileFactory = null;
        if (mapboxToken != null && !mapboxToken.isBlank()) {
            tileFactory = new DefaultTileFactory(new MapboxTileFactoryInfo(mapboxToken));
            tileFactory.setThreadPoolSize(4);
        }
        final MapPanel mapPanel = new MapPanel(tileFactory, mapModel);
        PinDetailsViewModel detailsModel = new PinDetailsViewModel();
        PinDetailsController detailsController = new PinDetailsController(
                new PinDetailsInteractor(new PinDetailsPresenter(detailsModel)));
        CreatePinViewModel createModel = new CreatePinViewModel();
        CreatePinController createController = new CreatePinController(new CreatePinInteractor(
                accounts, imageStore, session, new CreatePinPresenter(createModel,
                online ? javax.swing.SwingUtilities::invokeLater : Runnable::run)));
        PinDetailsPanel[] form = new PinDetailsPanel[1];
        PinDetailsPanel detailsPanel =
            new PinDetailsPanel(detailsController, detailsModel, draft -> {
            if (!online) {
                createController.execute(draft);
                return;
            }
            form[0].setSaving(true);
            new javax.swing.SwingWorker<Void, Void>() {
                /** Sends online pin/photo requests without blocking the event thread. */
                protected Void doInBackground() {
                    createController.execute(draft);
                    return null;
                }

                /** Restores controls even when an unexpected transport error occurs. */
                protected void done() {
                    form[0].setSaving(false);
                    try {
                        get();
                    } catch (Exception exception) {
                        form[0].showSaveMessage("Could not save the pin. Please try again.");
                    }
                }
            }.execute();
        });
        form[0] = detailsPanel;
        LocationSelectionViewModel selectionModel = new LocationSelectionViewModel();
        BookSelectionPanel[] bookStep = new BookSelectionPanel[1];
        LocationSelectionController selectionController = new LocationSelectionController(
                new SelectLocationInteractor(
                    new LocationSelectionPresenter(selectionModel, location -> {
                    if (onLocationSelected == null) {
                        bookStep[0].open(location);
                        navigator.setState("pin-book");
                    } else {
                        onLocationSelected.accept(location);
                    }
                })));
        bookStep[0] = new BookSelectionPanel(libraryFactory,
                () -> {
                    selectionController.resume();
                    navigator.setState("home");
                },
                () -> {
                    selectionController.cancel();
                    navigator.setState("home");
                },
                selected -> {
                    if (selectionModel.getState().stage() == Stage.CONFIRMED) {
                        detailsController.open(selectionModel.getState().location(), selected);
                        navigator.setState("home");
                    }
                });
        viewManager.add(bookStep[0], "pin-book");
        mapPanel.enableLocationSelection(selectionController, selectionModel);
        detailsModel.addPropertyChangeListener(event -> {
            if (detailsModel.getState().stage() == PinDetailsOutputData.Stage.BACK) {
                navigator.setState("pin-book");
            } else if (detailsModel.getState().stage() == PinDetailsOutputData.Stage.CANCELLED
                    && selectionModel.getState().stage() != Stage.INACTIVE) {
                selectionController.cancel();
            }
        });
        selectionModel.addPropertyChangeListener(event -> {
            if (selectionModel.getState().stage() == Stage.INACTIVE) {
                detailsController.cancel();
                bookStep[0].reset();
            }
        });
        homeModel.addPropertyChangeListener(event -> {
            if (homeModel.getState().username() == null) {
                selectionController.cancel();
            }
        });
        JLabel navigationStatus = new JLabel(" ");
        createModel.addPropertyChangeListener(event -> {
            if (createModel.getState().pinId() != null) {
                selectionController.cancel();
                readPinsController.execute();
                navigator.setState("home");
                navigationStatus.setText(createModel.getState().message());
            } else {
                detailsPanel.showSaveMessage(createModel.getState().message());
            }
        });
        MapPinActions pinActions = new MapPinActions(mapPanel, session::getCurrentUsername,
                editPinController, editPinModel, deletePinController, navigationStatus::setText);
        pinActions.setPhotoReader(photoReader);
        ReadPinsViewModel filteredMapPins = new ReadPinsViewModel();
        use_case.filter_pins.PinFilter[] selectedFilter = {use_case.filter_pins.PinFilter.ALL};
        Runnable refreshMapFilter = () -> {
            String username = session.getCurrentUsername();
            entity.User current = username == null ? null : accounts.get(username);
            java.util.Set<String> friends = current == null ? java.util.Set.of()
                    : new java.util.HashSet<>(current.getFriends());
            filteredMapPins.setState(new interface_adapter.read_pins.ReadPinsState(
                    selectedFilter[0].select(readPinsModel.getState().pins(), username, friends),
                    readPinsModel.getState().message()));
        };
        readPinsModel.addPropertyChangeListener(event -> refreshMapFilter.run());
        mapPanel.enableSavedPins(filteredMapPins,
                () -> selectionModel.getState().stage() != Stage.INACTIVE,
                pins -> pinActions.choose(mapPanel, pins));
        homeModel.addPropertyChangeListener(event -> readPinsController.execute());
        navigator.addPropertyChangeListener(event -> {
            if ("home".equals(event.getNewValue()) && session.getCurrentUsername() != null) {
                readPinsController.execute();
            }
        });
        editPinModel.addPropertyChangeListener(event -> {
            if (editPinModel.getState().success()) {
                readPinsController.execute();
            }
            navigationStatus.setText(editPinModel.getState().message());
        });
        deletePinModel.addPropertyChangeListener(event -> {
            if (deletePinModel.getState().success()) {
                readPinsController.execute();
            }
            navigationStatus.setText(deletePinModel.getState().message());
        });
        HomeSidebar sidebar = new HomeSidebar(selectionController::start,
                () -> {
                    if (onFilterPins != null) {
                        onFilterPins.run();
                    }
                }, profileController::execute, () -> {
            if (!accountSettingsController.shouldConfirmLogout()
                    || java.awt.GraphicsEnvironment.isHeadless()
                    || javax.swing.JOptionPane.showConfirmDialog(viewManager,
                    "Log out of your account?", "Confirm logout",
                    javax.swing.JOptionPane.YES_NO_OPTION)
                    == javax.swing.JOptionPane.YES_OPTION) {
                logoutController.execute();
            }
        });
        sidebar.onPinFilterChanged(filter -> {
            selectedFilter[0] = filter;
            refreshMapFilter.run();
        });
        homeModel.addPropertyChangeListener(event -> {
            sidebar.resetPinFilter();
            refreshMapFilter.run();
        });
        boolean mapUnavailable = tileFactory == null;
        sidebar.setCreationActive(mapUnavailable);
        selectionModel.addPropertyChangeListener(event -> sidebar.setCreationActive(
                mapUnavailable || selectionModel.getState().stage() != Stage.INACTIVE));
        homeModel.addPropertyChangeListener(event -> {
            if (homeModel.getState().username() == null) {
                navigationStatus.setText(" ");
            }
        });
        HomeView homeView = new HomeView(mapPanel, mapController, sidebar, homeModel);
        homeView.add(navigationStatus, BorderLayout.SOUTH);
        homeView.add(detailsPanel, BorderLayout.EAST);
        viewManager.add(homeView, "home");
        viewManager.add(profileView, "profile");
        viewManager.add(new AccountSettingsView(accountSettingsController,
                logoutController, accountSettingsModel, usernameChangeController),
                    "account-settings");
        viewManager.add(new ChangeUsernameView(usernameChangeController,
                usernameChangeModel, profileController), "change-username");
        viewManager.add(new FriendProfileView(friendProfileController,
                friendProfileModel), "friend-profile");
        usernameChangeModel.addPropertyChangeListener(event -> {
            if (((interface_adapter.change_username.UsernameChangeState) event.getNewValue())
                .success()) {
                homeModel.setState(
                    new interface_adapter.home.HomeState(session.getCurrentUsername()));
            }
        });
        viewManager.add(new EditProfileView(accountSettingsController,
                accountSettingsModel), "edit-profile");
        navigator.addPropertyChangeListener(event -> {
            String destination = (String) event.getNewValue();
            if ("login".equals(destination)) {
                accountSettingsModel.clear();
            } else if ("home".equals(destination)
                    || "profile".equals(destination)
                    || "account-settings".equals(destination)
                    || "edit-profile".equals(destination)
                    || "change-username".equals(destination)) {
                accountSettingsController.load();
            }
        });
        viewManager.add(new ChangePasswordView(changeController, changeModel),
                "change-password");

        viewManager.add(new LookUpBookView(lookUpController, bookSearchViewModel),
                ViewNames.LOOKUP_VIEW);
        viewManager.add(
            new ReaderView(bookReaderViewModel, navigator, searchController, selectController),
                ViewNames.READER_VIEW);


        viewManager.setPreferredSize(new Dimension(1000, 700));
        return viewManager;
    }

    /**
     * Builds the desktop window containing the account and map flows.
     *
     * @return configured application window
     */
    public JFrame build() {
        JFrame frame = new JFrame("Passage Map | Accounts and Profile");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(buildContent());
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent event) {
                if (passwordRecoveryReceiver != null) {
                    passwordRecoveryReceiver.close();
                }
            }
        });
        frame.setMinimumSize(new Dimension(780, 490));
        frame.pack();
        frame.setLocationRelativeTo(null);
        return frame;
    }
}
