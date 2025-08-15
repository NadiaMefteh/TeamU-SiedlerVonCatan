package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.controller.sub.AutoLoginDialogSubComponent;
import de.uniks.stp25.controller.sub.MusicController;
import de.uniks.stp25.model.User;
import de.uniks.stp25.service.AuthService;
import de.uniks.stp25.util.NotificationHelper;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import org.fulib.fx.annotation.controller.Controller;
import org.fulib.fx.annotation.controller.Title;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnKey;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.controller.Subscriber;
import retrofit2.HttpException;

import javax.inject.Inject;
import java.io.IOException;

import static de.uniks.stp25.util.Constants.*;

@Title("login")
@Controller
public class LoginController extends BaseController {

    @FXML
    Button loginButton;
    @FXML
    PasswordField loginPassword;
    @FXML
    public TextField loginUsername;
    @FXML
    public CheckBox rememberMeCheckBox;
    @FXML
    public HBox musicControllerBox;
    @FXML
    Label loginFailed;
    @FXML
    Pane autoLoginInfoPane;
    @FXML
    Hyperlink signUp;

    @Inject
    User user;
    @Inject
    MusicController musicController;
    @Inject
    AuthService authService;
    @Inject
    NotificationHelper notificationHelper;
    @Inject
    AutoLoginDialogSubComponent autoLoginDialogSubComponent;

    @Param("username")
    String username;
    @Param("password")
    String password;
    @Param("logout")
    boolean logout;

    @Inject
    public LoginController(App app, Subscriber subscriber, User user, AuthService authService, NotificationHelper notificationHelper) {
        super(app, subscriber);
        this.user = user;
        this.authService = authService;
        this.notificationHelper = notificationHelper;
    }

    @OnRender
    public void applyInputs() {
        loginUsername.setText(username);
        loginPassword.setText(password);
        authService.createDir();

        autoLoginInfoPane.getChildren().add(app.initAndRender(autoLoginDialogSubComponent));

        autologin();

        musicControllerBox.getChildren().add(app.initAndRender(musicController));
        musicController.playBackgroundMusic();
    }

    @OnDestroy
    public void onDestroy() {
        app.destroy(musicController);
        app.destroy(autoLoginDialogSubComponent);
        subscriber.dispose();
    }

    public void onOptionsClick() {
        musicControllerBox.setVisible(!musicControllerBox.isVisible());
    }

    @FXML
    @OnKey(code = KeyCode.ENTER)
    public void login() {
        if (autoLoginInfoPane.isVisible()) {
            return;
        }
        loginButton.setDisable(true);
        subscriber.subscribe(
                authService.login(loginUsername.getText(), loginPassword.getText()),
                result -> {
                    user.setUserID(result._id()).setName(result.name()).setStatus(result.status()).setAvatar(result.avatar());

                    if (rememberMeCheckBox.isSelected()) {
                        authService.writeTokenToFile(result);
                        user.setAutologin(true);
                    } else {
                        authService.removeTokenFromFile();
                        user.setAutologin(false);
                    }

                    app.show("/lobby");
                }, throwable -> {
                    System.out.println("Error: " + throwable);
                    if (throwable instanceof IOException) {
                        notificationHelper.showError(ERROR_MESSAGE_NO_CONNECTION);
                    } else if (throwable instanceof HttpException httpException) {
                        switch (httpException.code()) {
                            case 400 -> notificationHelper.showError(ERROR_MESSAGE_VALIDATION_FAILED);
                            case 401 -> notificationHelper.showError(ERROR_MESSAGE_INVALID_PASSWORD_OR_USERNAME);
                            case 429 -> notificationHelper.showError(ERROR_MESSAGE_RATE_LIMIT_REACHED);
                            default -> notificationHelper.showError(ERROR_MESSAGE_UNKNOWN_ERROR_CODE);
                        }
                        loginFailed.setVisible(true);
                    }
                    loginButton.setDisable(false);
                });
    }

    public void signUp() {
        app.show("/createAccount");
    }

    private void autologin() {
        String token = authService.getTokenFromFile();
        if (token != null && !logout) {
            autoLoginInfoPane.setVisible(true);
            setDisableElements(true);

            subscriber.subscribe(authService.loginWithToken(token),
                    result -> {
                        user.setUserID(result._id()).setName(result.name()).setStatus(result.status()).setAvatar(result.avatar()).setAutologin(true);
                        authService.writeTokenToFile(result);
                        app.show("/lobby");
                    },
                    throwable -> {
                        autoLoginDialogSubComponent.update();
                        setDisableElements(false);
                        System.err.println("Failed to autologin: " + throwable.getMessage());
                        if (throwable instanceof IOException) {
                            notificationHelper.showError(ERROR_MESSAGE_NO_CONNECTION);
                        } else if (throwable instanceof HttpException httpException) {
                            switch (httpException.code()) {
                                case 400 -> notificationHelper.showError(ERROR_MESSAGE_VALIDATION_FAILED);
                                case 401 -> {
                                    loginFailed.setText("Autologin: Invalid or expired refresh token");
                                    notificationHelper.showError(ERROR_MESSAGE_AUTOLOGIN_FAILED);
                                }
                                case 429 -> notificationHelper.showError(ERROR_MESSAGE_RATE_LIMIT_REACHED);
                                default -> notificationHelper.showError(ERROR_MESSAGE_UNKNOWN_ERROR_CODE);
                            }
                            loginFailed.setVisible(true);
                        }
                    }
            );
        }
    }

    private void setDisableElements(boolean state) {
        loginUsername.setDisable(state);
        loginPassword.setDisable(state);
        rememberMeCheckBox.setDisable(state);
        loginButton.setDisable(state);
        signUp.setDisable(state);
    }
}
