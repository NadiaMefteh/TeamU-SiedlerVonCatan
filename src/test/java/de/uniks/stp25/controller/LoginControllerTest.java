package de.uniks.stp25.controller;

import de.uniks.stp25.ControllerTest;
import de.uniks.stp25.model.User;
import de.uniks.stp25.model.dto.rx.LoginResultDTO;
import de.uniks.stp25.service.AuthService;
import de.uniks.stp25.util.NotificationHelper;
import de.uniks.stp25.utils.TestSubscriber;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import io.reactivex.rxjava3.schedulers.Schedulers;
import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testfx.api.FxToolkit;

import javax.inject.Inject;
import java.io.IOException;
import java.lang.reflect.Method;

import static de.uniks.stp25.DummyCollection.*;
import static de.uniks.stp25.util.Constants.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.testfx.util.WaitForAsyncUtils.waitForFxEvents;

public class LoginControllerTest extends ControllerTest {

    @Inject
    LoginController loginController;
    @Inject
    AuthService authService;

    @Inject
    User user;
    @Inject
    NotificationHelper notificationHelper;

    @Override
    public void start(Stage stage) throws Exception {

        super.start(stage);

        testComponent.inject(this);
        app.start(stage);
        app.show(loginController);
    }


    @BeforeEach
    void setupRxJavaSchedulersAndFields() {

        RxJavaPlugins.setInitIoSchedulerHandler(s -> Schedulers.trampoline());
        RxJavaPlugins.setInitComputationSchedulerHandler(s -> Schedulers.trampoline());
        RxJavaPlugins.setInitNewThreadSchedulerHandler(s -> Schedulers.trampoline());
        RxJavaPlugins.setInitSingleSchedulerHandler(s -> Schedulers.trampoline());

        when(authService.getTokenFromFile()).thenReturn(null);

    }

    @AfterEach
    void resetRxJavaSchedulers() {
        RxJavaPlugins.reset();
    }

    @AfterEach
    void cleanupStage() throws Exception {
        FxToolkit.cleanupStages();
    }

    @Test
    void
    loginTest() {

        lenient().when(authService.login(any(), any()))
                .thenReturn(Observable.just(new LoginResultDTO(userAlice.createdAt(), userAlice.updatedAt(), userAlice._id(), userAlice.name(), userAlice.status(), userAlice.avatar(), "accessToken", "refreshToken")));
        lenient().doReturn(null).when(app).show("/lobby");


        // Start:
        // Alice has launched SettleTP. She sees the login screen.
        // She has an account with username and password.
        assertEquals("login", stage.getTitle());
        // Action:
        // Alice enters her username and her password. She clicks on "Login".
        write(createUserDtoAlice.name() + "\t");
        write(createUserDtoAlice.password());
        push(KeyCode.ENTER);
        waitForFxEvents();
        // End:
        // Alice is logged in.
    }

    @Test
    void goToSignUpWithHyperlinkTest() {

        // Start:
        // Bob has launched SettleTP. He sees the login screen.
        assertEquals("login", stage.getTitle());

        // Action:
        // Bob enters his username "bob" and remembers that he has no account.
        // Bob clicks on "Sign Up?".
        write(createUserDtoBob.name() + "\t");
        write(createUserDtoBob.password());

        // Reset all previous interactions with 'app',
        // so that we only capture the call triggered by the hyperlink
        reset(app);

        // click on Hyperlink
        Platform.runLater(() -> loginController.signUp.fire());
        waitForFxEvents();

        // End:
        // Bob is redirected to the "createAccount" screen.
        verify(app).show("/createAccount");
    }

    @Test
    void autologinTest() {
        // Token is there
        loginController.subscriber = new TestSubscriber();
        String token = "validToken";
        when(authService.getTokenFromFile()).thenReturn(token);
        LoginResultDTO resultDTO = new LoginResultDTO(
                "createdAt", "updatedAt", "id", "DerSchoene", "status", "avatar", "accessToken", "refreshToken");
        when(authService.loginWithToken(token)).thenReturn(Observable.just(resultDTO));
        doNothing().when(authService).writeTokenToFile(resultDTO);
        doReturn(null).when(app).show("/lobby");
        // User-Object gets set
        loginController.user = user;
        try {
            Method method = loginController.getClass().getDeclaredMethod("autologin");
            method.setAccessible(true);
            method.invoke(loginController);
        } catch (Exception e) {
            fail("Reflection failed: " + e.getMessage());
        }
        assertEquals("id", user.getUserID());
        assertEquals("DerSchoene", user.getName());
        assertTrue(user.isAutologin());
        verify(app).show("/lobby");

        // Error Case: 401
        reset(app, authService, notificationHelper);
        when(authService.getTokenFromFile()).thenReturn(token);
        Observable<LoginResultDTO> errorObs = Observable.error(httpException401);
        when(authService.loginWithToken(token)).thenReturn(errorObs);
        loginController.loginFailed = new Label();
        try {
            Method method = loginController.getClass().getDeclaredMethod("autologin");
            method.setAccessible(true);
            method.invoke(loginController);
        } catch (Exception e) {
            fail("Reflection failed: " + e.getMessage());
        }
        verify(notificationHelper).showError(ERROR_MESSAGE_AUTOLOGIN_FAILED);
        assertTrue(loginController.loginFailed.isVisible());
        assertTrue(loginController.loginFailed.getText().contains("Autologin"));
    }

    //token =Null, does Nothing
    @Test
    void autologin2() {
        loginController.subscriber = new TestSubscriber();
        when(authService.getTokenFromFile()).thenReturn(null);
        // No subscriber should be called
        try {
            Method method = loginController.getClass().getDeclaredMethod("autologin");
            method.setAccessible(true);
            method.invoke(loginController);
        } catch (Exception e) {
            fail("Reflection failed: " + e.getMessage());
        }
        // No call with login with token
        verify(authService, never()).loginWithToken(any());
    }

    // autologin, but with logout, so does nothing
    @Test
    void autologin3() {
        loginController.subscriber = new TestSubscriber();
        String token = "validToken";
        when(authService.getTokenFromFile()).thenReturn(token);
        loginController.logout = true;
        try {
            Method method = loginController.getClass().getDeclaredMethod("autologin");
            method.setAccessible(true);
            method.invoke(loginController);
        } catch (Exception e) {
            fail("Reflection failed: " + e.getMessage());
        }
        verify(authService, never()).loginWithToken(any());
    }

    // error cases
    @Test
    void autologin_Error() {
        loginController.subscriber = new TestSubscriber();
        String token = "validToken";
        when(authService.getTokenFromFile()).thenReturn(token);
        loginController.loginFailed = new Label();

        // IOException
        reset(notificationHelper);
        when(authService.loginWithToken(token)).thenReturn(Observable.error(new IOException("IO error")));
        try {
            Method method = loginController.getClass().getDeclaredMethod("autologin");
            method.setAccessible(true);
            method.invoke(loginController);
        } catch (Exception e) {
            fail("Reflection failed: " + e.getMessage());
        }
        verify(notificationHelper).showError(ERROR_MESSAGE_NO_CONNECTION);

        // HttpException 400
        reset(notificationHelper);
        when(authService.loginWithToken(token)).thenReturn(Observable.error(httpException400));
        try {
            Method method = loginController.getClass().getDeclaredMethod("autologin");
            method.setAccessible(true);
            method.invoke(loginController);
        } catch (Exception e) {
            fail("Reflection failed: " + e.getMessage());
        }
        verify(notificationHelper).showError(ERROR_MESSAGE_VALIDATION_FAILED);
        assertTrue(loginController.loginFailed.isVisible());

        // HttpException 429
        reset(notificationHelper);
        when(authService.loginWithToken(token)).thenReturn(Observable.error(httpException429));
        try {
            Method method = loginController.getClass().getDeclaredMethod("autologin");
            method.setAccessible(true);
            method.invoke(loginController);
        } catch (Exception e) {
            fail("Reflection failed: " + e.getMessage());
        }
        verify(notificationHelper).showError(ERROR_MESSAGE_RATE_LIMIT_REACHED);
        assertTrue(loginController.loginFailed.isVisible());

        // HttpException default
        reset(notificationHelper);
        when(authService.loginWithToken(token)).thenReturn(Observable.error(httpException404));
        try {
            Method method = loginController.getClass().getDeclaredMethod("autologin");
            method.setAccessible(true);
            method.invoke(loginController);
        } catch (Exception e) {
            fail("Reflection failed: " + e.getMessage());
        }
        verify(notificationHelper).showError(ERROR_MESSAGE_UNKNOWN_ERROR_CODE);
        assertTrue(loginController.loginFailed.isVisible());
    }

    // remember me unchecked, removes token
    @Test
    void login2() {
        when(authService.login(any(), any()))
                .thenReturn(Observable.just(new LoginResultDTO("c", "u", "id", "notCreativeEnough", "s", "a", "access", "refresh")));
        doReturn(null).when(app).show("/lobby");

        // set field directly
        loginController.rememberMeCheckBox.setSelected(false);

        loginController.loginUsername.setText("user");
        loginController.loginPassword.setText("pw");

        loginController.login();

        waitForFxEvents();

        verify(authService).removeTokenFromFile();
        verify(authService, never()).writeTokenToFile(any());
    }

    // IoException
    @Test
    void login_Error() {
        when(authService.login(any(), any())).thenReturn(Observable.error(new IOException("IO error")));
        loginController.loginUsername.setText("user");
        loginController.loginPassword.setText("pw");
        loginController.login();
        waitForFxEvents();
        verify(notificationHelper).showError(ERROR_MESSAGE_NO_CONNECTION);
    }

    //Remember me check, writes token
    @Test
    void login3() {
        LoginResultDTO resultDTO = new LoginResultDTO(
                "createdAt", "updatedAt", "id", "DerWunderschoene", "status", "avatar", "accessToken", "refreshToken"
        );
        when(authService.login(any(), any()))
                .thenReturn(Observable.just(resultDTO));
        doReturn(null).when(app).show("/lobby");

        //Checkbox
        loginController.rememberMeCheckBox.setSelected(true);

        loginController.loginUsername.setText("user");
        loginController.loginPassword.setText("pw");

        loginController.login();

        waitForFxEvents();

        verify(authService).writeTokenToFile(resultDTO);
        // removeTokenFromFile
        verify(authService, never()).removeTokenFromFile();
    }

    //with IOException
    @Test
    void autologin_Error2() {

        loginController.subscriber = new TestSubscriber();
        String token = "validToken";
        when(authService.getTokenFromFile()).thenReturn(token);
        when(authService.loginWithToken(token)).thenReturn(Observable.error(new IOException("Simulated IO error")));

        try {
            Method method = loginController.getClass().getDeclaredMethod("autologin");
            method.setAccessible(true);
            method.invoke(loginController);
        } catch (Exception e) {
            fail("Reflection failed: " + e.getMessage());
        }


        verify(notificationHelper).showError(ERROR_MESSAGE_NO_CONNECTION);
    }

    //with HttpException 400, shows ValidationFailed
    @Test
    void login_Error2() {

        when(authService.login(any(), any())).thenReturn(Observable.error(httpException400));
        loginController.loginUsername.setText("user");
        loginController.loginPassword.setText("pw");
        loginController.loginFailed = new Label();
        loginController.loginButton = new Button();
        loginController.notificationHelper = notificationHelper;

        loginController.login();
        waitForFxEvents();

        verify(notificationHelper).showError(ERROR_MESSAGE_VALIDATION_FAILED);
        assertTrue(loginController.loginFailed.isVisible());
    }
}