package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.controller.sub.MusicController;
import de.uniks.stp25.model.User;
import de.uniks.stp25.service.AuthService;
import de.uniks.stp25.service.UserService;
import de.uniks.stp25.util.NotificationHelper;
import javafx.beans.value.ChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import org.fulib.fx.annotation.controller.Controller;
import org.fulib.fx.annotation.controller.Title;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnKey;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.controller.Subscriber;
import retrofit2.HttpException;

import javax.inject.Inject;
import java.util.Map;

import static de.uniks.stp25.util.Constants.*;

@Title("createAccount")
@Controller
public class CreateAccountController extends BaseController {

    @FXML
    TextField createAccountUsername;
    @FXML
    PasswordField createAccountPassword;
    @FXML
    PasswordField confirmPassword;
    @FXML
    Button SignUpButton;
    @FXML
    Label errorMessage;
    @FXML
    HBox musicControllerBox;
    @Inject
    AuthService authService;
    @Inject
    User user;

    @Inject
    UserService userService;
    @Inject
    NotificationHelper notificationHelper;
    @Inject
    MusicController musicController;

    private final ChangeListener<String> createAccountPasswordChangeListener = (observable, oldValue, newValue) -> {
        if (newValue.length() < 8) {
            errorMessage.setText("Password must be at least 8 characters long");
        } else {
            errorMessage.setText("");
        }
    };
    private final ChangeListener<String> confirmPasswordChangeListener = (observable, oldValue, newValue) -> {
        if (!newValue.equals(createAccountPassword.getText())) {
            errorMessage.setText("Passwords do not match");
        } else {
            errorMessage.setText("");
        }
    };

    @Inject
    public CreateAccountController(App app, Subscriber subscriber, UserService userService, NotificationHelper notificationHelper, AuthService authService, User user) {
        super(app, subscriber);
        this.userService = userService;
        this.notificationHelper = notificationHelper;
        this.authService = authService;
        this.user = user;
    }

    @OnRender
    public void onRender() {
        passwordConfirmation();
        musicControllerBox.getChildren().add(app.initAndRender(musicController));
    }

    @OnDestroy
    public void onDestroy() {
        app.destroy(musicController);
        subscriber.dispose();
        createAccountPassword.textProperty().removeListener(createAccountPasswordChangeListener);
        confirmPassword.textProperty().removeListener(confirmPasswordChangeListener);
    }

    private void passwordConfirmation() {
        errorMessage.setText("");
        SignUpButton.disableProperty().bind(
                createAccountPassword.textProperty().isEqualTo(confirmPassword.textProperty()).not()
                        .or(createAccountPassword.textProperty().length().lessThan(8))
        );
        createAccountPassword.textProperty().addListener(createAccountPasswordChangeListener);
        confirmPassword.textProperty().addListener(confirmPasswordChangeListener);
    }

    public void onOptionsClick() {
        musicControllerBox.setVisible(!musicControllerBox.isVisible());
    }

    @OnKey(code = KeyCode.ESCAPE)
    public void SignIn() {
        app.show("/login");
    }

    @OnKey(code = KeyCode.ENTER)
    @FXML
    public void SignUp() {
        //added after finding a failure in testing the wrong password.
        if ((!confirmPassword.getText().equals(createAccountPassword.getText())) || createAccountPassword.getText().length() < 8) {
            return;
        }
        SignUpButton.disableProperty().unbind();
        SignUpButton.setDisable(true);
        subscriber.subscribe(userService.createUser(createAccountUsername.getText(), null, createAccountPassword.getText()), result -> {
            String username = createAccountUsername.getText();
            String password = createAccountPassword.getText();
            //added due to clients wishing to log automatically after creating an account without having to go to the loginScreen again.
            subscriber.subscribe(authService.login(username, password),
                    loginResult -> {
                        user.setUserID(loginResult._id()).setName(loginResult.name()).setStatus(loginResult.status()).setAvatar(loginResult.avatar());
                        authService.removeTokenFromFile();
                        user.setAutologin(false);
                        app.show("/lobby");
                    },
                    loginError -> {
                        notificationHelper.showError("Account created, but automatic login failed. Please log in manually with your credentials.");
                        app.show("/login", Map.of("username", username, "password", password));
                    }
            );

        }, throwable -> {
            if (throwable instanceof HttpException httpException) {
                switch (httpException.code()) {
                    case 400 -> notificationHelper.showError(ERROR_MESSAGE_VALIDATION_FAILED);
                    case 409 -> {
                        errorMessage.setText("Username already taken");
                        notificationHelper.showError(ERROR_MESSAGE_USERNAME_ALREADY_TAKEN);
                    }
                    case 429 -> notificationHelper.showError(ERROR_MESSAGE_RATE_LIMIT_REACHED);
                    default -> notificationHelper.showError(ERROR_MESSAGE_UNKNOWN_ERROR_CODE);
                }
            }
        });
        SignUpButton.setDisable(false);
        passwordConfirmation();
    }

}


