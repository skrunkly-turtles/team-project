package app;

import data_access.InMemoryPassageDataAccessObject;
import data_access.JsonUserDataAccessObject;
import data_access.LibraryApiDataAccessObject;
import data_access.JsonUserStore;
import data_access.UserStore;
import data_access.supabase.SupabaseAuthClient;
import data_access.supabase.SupabaseConfig;
import data_access.supabase.SupabaseHttp;
import data_access.supabase.SupabaseSession;
import data_access.supabase.SupabaseUserDataAccessObject;
import use_case.add_friend.AddFriendInputBoundary;
import use_case.change_password.ChangePasswordInputBoundary;
import use_case.login.LoginInputBoundary;
import use_case.logout.LogoutInputBoundary;
import use_case.profile.ProfileInputBoundary;
import use_case.session.CurrentUserSession;
import use_case.signup.SignupInputBoundary;
import use_case.online.OnlineAddFriendInteractor;
import use_case.online.OnlineChangePasswordInteractor;
import use_case.online.OnlineLoginInteractor;
import use_case.online.OnlineLogoutInteractor;
import use_case.online.OnlineProfileInteractor;
import use_case.online.OnlineSignupInteractor;
import data_access.InMemoryCurrentUserSession;
import data_access.Pbkdf2PasswordHasher;
import interface_adapter.ViewManagerModel;
import interface_adapter.ViewModel;
import interface_adapter.change_password.ChangePasswordController;
import interface_adapter.change_password.ChangePasswordPresenter;
import interface_adapter.change_password.ChangePasswordViewModel;
import interface_adapter.delete_pin.DeletePinController;
import interface_adapter.delete_pin.DeletePinPresenter;
import interface_adapter.delete_pin.DeletePinViewModel;
import interface_adapter.edit_pin.EditPinController;
import interface_adapter.edit_pin.EditPinPresenter;
import interface_adapter.edit_pin.EditPinViewModel;
import interface_adapter.home.HomeViewModel;
import interface_adapter.map.MapController;
import interface_adapter.map.LocationSelectionController;
import interface_adapter.map.LocationSelectionPresenter;
import interface_adapter.map.LocationSelectionViewModel;
import use_case.select_location.SelectLocationInteractor;
import use_case.select_location.SelectedLocation;
import java.util.function.Consumer;
import interface_adapter.map.MapPresenter;
import interface_adapter.map.MapViewModel;
import interface_adapter.reader.*;
import use_case.delete_pin.DeletePinInteractor;
import interface_adapter.remove_friend.RemoveFriendController;
import interface_adapter.remove_friend.RemoveFriendPresenter;
import use_case.display_map.DisplayMapInteractor;
import use_case.lookup.LookUpBookInteractor;
import use_case.lookup.SearchInBookInteractor;
import use_case.select_passage.SelectPassageInteractor;
import org.jxmapviewer.viewer.DefaultTileFactory;
import view.*;
import use_case.edit_pin.EditPinInteractor;
import use_case.read_pins.ReadPinsInteractor;
import use_case.remove_friend.RemoveFriendInteractor;
import interface_adapter.respond_friend.RespondFriendController;
import interface_adapter.respond_friend.RespondFriendPresenter;
import use_case.respond_friend.RespondFriendInteractor;
import interface_adapter.login.LoginController;
import interface_adapter.login.LoginPresenter;
import interface_adapter.login.LoginViewModel;
import interface_adapter.logout.LogoutController;
import interface_adapter.logout.LogoutPresenter;
import interface_adapter.profile.ProfileController;
import interface_adapter.profile.ProfilePresenter;
import interface_adapter.profile.ProfileViewModel;
import interface_adapter.signup.SignupController;
import interface_adapter.signup.SignupPresenter;
import interface_adapter.signup.SignupViewModel;
import interface_adapter.add_friend.AddFriendController;
import interface_adapter.add_friend.AddFriendPresenter;
import interface_adapter.read_pins.ReadPinsController;
import interface_adapter.read_pins.ReadPinsPresenter;
import interface_adapter.read_pins.ReadPinsViewModel;
import java.awt.Dimension;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Objects;
import javax.swing.JComponent;
import javax.swing.JFrame;
import models.CommonUserFactory;
import use_case.change_password.ChangePasswordInteractor;
import use_case.login.LoginInteractor;
import use_case.logout.LogoutInteractor;
import use_case.profile.ProfileInteractor;
import use_case.signup.SignupInteractor;
import use_case.add_friend.AddFriendInteractor;

/**
 * Composition root: wires use cases to their concrete adapters and Swing screens.
 *
 * <p>Assembles the shared account and map flows. Independent profile pin/friend
 * components remain injectable.
 */
public final class AppBuilder {
  private Path accountFile = Path.of("data", "users.json");
  private JComponent friendsComponent;
  private JComponent pinsComponent;
  private String mapboxToken = System.getenv("MAPBOX_ACCESS_TOKEN");
  private Consumer<SelectedLocation> onLocationSelected = location -> { };

  /**
   * Connects confirmed coordinates to the next creation step.
   * @param action passage-navigation callback; no pin is saved here
   * @return this builder
   */
  public AppBuilder onLocationSelected(Consumer<SelectedLocation> action) {
    onLocationSelected = Objects.requireNonNull(action, "action");
    return this;
  }

  private final int MAX_PASSAGE_WORDS = 250;

  /**
   * Configures map imagery; null displays local setup instructions.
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
   * @return the assembled navigation component
   */
  public ViewManager buildContent() {
    boolean online = "supabase".equalsIgnoreCase(
        System.getenv().getOrDefault("PERSISTENCE_MODE", "json"));
    UserStore accounts;
    CurrentUserSession session;
    SupabaseAuthClient remoteAuth = null;
    SupabaseSession remoteSession = null;
    if (online) {
      SupabaseHttp http = new SupabaseHttp(SupabaseConfig.fromEnvironment());
      remoteAuth = new SupabaseAuthClient(http);
      remoteSession = new SupabaseSession(remoteAuth);
      accounts = new SupabaseUserDataAccessObject(http, remoteSession);
      session = remoteSession;
    } else {
      accounts = new JsonUserStore(new JsonUserDataAccessObject(accountFile));
      session = new InMemoryCurrentUserSession();
    }
    Pbkdf2PasswordHasher hasher = new Pbkdf2PasswordHasher();
    ViewManagerModel navigator = new ViewManagerModel();
    SignupViewModel signupModel = new SignupViewModel();
    LoginViewModel loginModel = new LoginViewModel();
    HomeViewModel homeModel = new HomeViewModel();
    ProfileViewModel profileModel = new ProfileViewModel();
    ChangePasswordViewModel changeModel = new ChangePasswordViewModel();

    ViewModel<LookUpBookState> bookSearchViewModel = new ViewModel<>(new LookUpBookState(new ArrayList<>(), ""));
    ViewModel<ReaderState> bookReaderViewModel = new ViewModel<>(new ReaderState());

    SignupPresenter signupPresenter = new SignupPresenter(signupModel, loginModel, navigator);
    LoginPresenter loginPresenter = new LoginPresenter(loginModel, homeModel, navigator);
    ProfilePresenter profilePresenter = new ProfilePresenter(profileModel, loginModel, navigator);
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

    SignupController signupController = new SignupController(signup, navigator);
    LoginController loginController = new LoginController(login, navigator);
    LogoutController logoutController = new LogoutController(logout);
    ProfileController profileController = new ProfileController(profile, navigator);
    
    
    ChangePasswordController changeController = new ChangePasswordController(
        changePassword, navigator);
    AddFriendPresenter addFriendPresenter = new AddFriendPresenter(profileModel);

    
    AddFriendInputBoundary addFriend = online
        ? new OnlineAddFriendInteractor((SupabaseUserDataAccessObject) accounts,
            remoteSession, addFriendPresenter)
        : new AddFriendInteractor(accounts, addFriendPresenter, session);
    AddFriendController addFriendController = new AddFriendController(addFriend);
    LookUpBookController lookUpController = new LookUpBookController(
        new LookUpBookInteractor(library, lookupPresenter));
    SearchInBookController searchController = new SearchInBookController(
        new SearchInBookInteractor(searchPresenter));
    SelectPassageController selectController = new SelectPassageController(
        new SelectPassageInteractor(passages, selectPresenter));
  
  
  
    ReadPinsViewModel readPinsModel = new ReadPinsViewModel();
    ReadPinsController readPinsController = new ReadPinsController(
            new ReadPinsInteractor(accounts, new ReadPinsPresenter(readPinsModel), session));
    EditPinViewModel editPinModel = new EditPinViewModel();
    EditPinController editPinController = new EditPinController(new EditPinInteractor(
            accounts, new EditPinPresenter(editPinModel), session, MAX_PASSAGE_WORDS));
    DeletePinViewModel deletePinModel = new DeletePinViewModel();
    DeletePinController deletePinController = new DeletePinController(
            new DeletePinInteractor(accounts, new DeletePinPresenter(deletePinModel), session));
    RemoveFriendPresenter removeFriendPresenter = new RemoveFriendPresenter(profileModel);
    RemoveFriendController removeFriendController = new RemoveFriendController(
            new RemoveFriendInteractor(removeFriendPresenter, session, accounts));
    RespondFriendPresenter respondFriendPresenter = new RespondFriendPresenter(profileModel);
    RespondFriendController respondFriendController = new RespondFriendController(new RespondFriendInteractor(accounts,
            respondFriendPresenter, session));


    ProfileView profileView = new ProfileView(profileController, logoutController, profileModel, addFriendController, removeFriendController, respondFriendController);
    if (friendsComponent != null) {
      profileView.setFriendsComponent(friendsComponent);
    }
    profileView.setPinsComponent(new PinView(readPinsController, readPinsModel,
            profileModel, editPinController, editPinModel, deletePinController, deletePinModel));

    ViewManager viewManager = new ViewManager(navigator);
    viewManager.add(new LoginView(loginController, loginModel, online), "login");
    viewManager.add(new SignupView(signupController, signupModel, online), "signup");
    MapViewModel mapModel = new MapViewModel();
    MapController mapController = new MapController(
        new DisplayMapInteractor(new MapPresenter(mapModel)));
    DefaultTileFactory tileFactory = null;
    if (mapboxToken != null && !mapboxToken.isBlank()) {
      tileFactory = new DefaultTileFactory(new MapboxTileFactoryInfo(mapboxToken));
      tileFactory.setThreadPoolSize(4);
    }
    MapPanel mapPanel = new MapPanel(tileFactory, mapModel);
    // Location-selection integration created with AI assistance.
    LocationSelectionViewModel selectionModel = new LocationSelectionViewModel();
    LocationSelectionController selectionController = new LocationSelectionController(
        new SelectLocationInteractor(new LocationSelectionPresenter(selectionModel, onLocationSelected)));
    mapPanel.enableLocationSelection(selectionController, selectionModel);
    homeModel.addPropertyChangeListener(event -> {
      if (homeModel.getState().getUsername() == null) {
        selectionController.cancel();
      }
    });
    viewManager.add(new HomeView(mapPanel, mapController,
        logoutController, profileController, homeModel), ViewNames.HOME_VIEW);
    viewManager.add(profileView, "profile");
    viewManager.add(new ChangePasswordView(changeController, changeModel),
        "change-password");

    viewManager.add(new LookUpBookView(lookUpController, bookSearchViewModel),
        ViewNames.LOOKUP_VIEW);
    viewManager.add(new ReaderView(bookReaderViewModel, navigator, searchController, selectController),
        ViewNames.READER_VIEW);


    viewManager.setPreferredSize(new Dimension(1000, 700));
    return viewManager;
  }

  /**
   * Builds the desktop window containing the account and map flows.
   * @return configured application window
   */
  public JFrame build() {
    JFrame frame = new JFrame("Passage Map | Accounts and Profile");
    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    frame.setContentPane(buildContent());
    frame.setMinimumSize(new Dimension(780, 490));
    frame.pack();
    frame.setLocationRelativeTo(null);
    return frame;
  }
}
