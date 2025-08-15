package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.controller.sub.MusicController;
import de.uniks.stp25.model.User;
import de.uniks.stp25.model.dto.rx.LoginResultDTO;
import de.uniks.stp25.model.dto.rx.UserResponseDTO;
import de.uniks.stp25.service.AuthService;
import de.uniks.stp25.service.UserService;
import de.uniks.stp25.util.NotificationHelper;
import io.reactivex.rxjava3.core.Observable;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import org.fulib.fx.controller.Subscriber;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

import java.net.URL;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.testfx.api.FxToolkit.cleanupStages;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
public class CreateAccountControllerTest extends ApplicationTest {

    @Mock
    App app;
    @Mock
    UserService userService;
    @Mock
    AuthService authService;
    @Mock
    NotificationHelper notificationHelper;
    @Mock
    MusicController musicController;

    User user = spy(new User());
    CreateAccountController createAccountController;
    Subscriber subscriber = new Subscriber();
    public AutoCloseable mocks;

    @SuppressWarnings("resource")
    @Override
    public void start(javafx.stage.Stage stage) throws Exception {
        MockitoAnnotations.openMocks(this);

        createAccountController = new CreateAccountController(app, subscriber, userService, notificationHelper, authService, user);
        createAccountController.musicController = musicController;

        when(app.initAndRender(musicController)).thenReturn(musicController);

        final String fxmlPath = "/de/uniks/stp25/controller/CreateAccount.fxml";
        URL resource = getClass().getResource(fxmlPath);
        if (resource == null) fail("FXML-Ressource nicht gefunden: " + fxmlPath);

        FXMLLoader loader = new FXMLLoader(resource);
        loader.setControllerFactory(param -> createAccountController);
        Parent root = loader.load();
        stage.setScene(new Scene(root));
        stage.setWidth(800);
        stage.setHeight(600);
        stage.show();

        WaitForAsyncUtils.waitForFxEvents();
    }

    @AfterEach
    public void teardown() throws Exception {
        if (mocks != null) {
            mocks.close();
        }
        subscriber.dispose();
        cleanupStages();
    }


    @Test
    public void testSuccessfulSignUpAndAutoLogin() {
        String username = "testuser";
        String password = "password123";

        UserResponseDTO createUserResponse = new UserResponseDTO(null, null, "123", username, "offline", null);
        LoginResultDTO loginResponse = new LoginResultDTO(null, null, "123", username, "online", null, "access", "refresh");

        when(userService.createUser(username, null, password)).thenReturn(Observable.just(createUserResponse));
        when(authService.login(username, password)).thenReturn(Observable.just(loginResponse));

        interact(() -> {
            createAccountController.createAccountUsername.setText(username);
            createAccountController.createAccountPassword.setText(password);
            createAccountController.confirmPassword.setText(password);
            createAccountController.SignUpButton.fire();
        });

        verify(app, timeout(1000)).show("/lobby");
    }

    @SuppressWarnings("unchecked")
    @Test
    public void testSignUp_AutoLoginFails() {
        String username = "testuser";
        String password = "password123";

        UserResponseDTO createUserResponse = new UserResponseDTO(null, null, "123", username, "offline", null);
        when(userService.createUser(anyString(), any(), anyString())).thenReturn(Observable.just(createUserResponse));
        when(authService.login(anyString(), anyString())).thenReturn(Observable.error(new RuntimeException("Login failed")));

        interact(() -> {
            createAccountController.createAccountUsername.setText(username);
            createAccountController.createAccountPassword.setText(password);
            createAccountController.confirmPassword.setText(password);
            createAccountController.SignUpButton.fire();
        });

        verify(app, timeout(1000)).show(eq("/login"), any(Map.class));
    }


    @Test
    public void testSignUp_FailsWithMismatchedPasswords() {
        interact(() -> {
            createAccountController.createAccountUsername.setText("testuser");
            createAccountController.createAccountPassword.setText("password123");
            createAccountController.confirmPassword.setText("password456"); // Mismatch
        });

        interact(() -> createAccountController.SignUp());

        verify(userService, never()).createUser(anyString(), any(), anyString());
    }

    @Test
    public void testSignUp_FailsWithShortPassword() {
        interact(() -> {
            createAccountController.createAccountUsername.setText("testuser");
            createAccountController.createAccountPassword.setText("123");
            createAccountController.confirmPassword.setText("123");
        });

        interact(() -> createAccountController.SignUp());

        verify(userService, never()).createUser(anyString(), any(), anyString());
    }
}