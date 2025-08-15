package de.uniks.stp25.controller.sub;
/*
import de.uniks.stp25.model.GameMemberVM;
import de.uniks.stp25.model.dto.rx.MemberResponseDTO;
import de.uniks.stp25.model.dto.rx.UserResponseDTO;
import de.uniks.stp25.service.MemberService;
import de.uniks.stp25.util.ImageCache;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.testfx.api.FxToolkit;
import org.testfx.framework.junit5.ApplicationTest;

import java.io.IOException;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;
import static org.testfx.util.WaitForAsyncUtils.waitForFxEvents;

@ExtendWith(MockitoExtension.class)
public class MemberSubComponentTest extends ApplicationTest {

    @Mock
    private MemberService memberService;

    private MemberSubComponent memberSubComponent;
    private AutoCloseable mocks;

    private GameMemberVM memberVM;

    private final UserResponseDTO testUser = new UserResponseDTO(null, null, "user1", "TestUser", "online", "avatar_1.png");
    private final MemberResponseDTO memberNotReady = new MemberResponseDTO(null, null, "game1", "user1", false, "");
    private final MemberResponseDTO memberReadyWithColor = new MemberResponseDTO(null, null, "game1", "user1", true, "#FF0000");

    private Image readyIcon;
    private Image notReadyIcon;

    @BeforeAll
    public static void setupHeadlessMode() {
        try {
            FxToolkit.registerPrimaryStage();
            ImageCache.getInstance();
        } catch (Exception e) {
            // ignore
        }
    }

    @Override
    public void start(Stage stage) throws IOException {
        mocks = MockitoAnnotations.openMocks(this);

        readyIcon = new Image(Objects.requireNonNull(getClass().getResource("/de/uniks/stp25/images/readyIcon.png")).toExternalForm());
        notReadyIcon = new Image(Objects.requireNonNull(getClass().getResource("/de/uniks/stp25/images/notReadyIcon.png")).toExternalForm());

        memberSubComponent = new MemberSubComponent();
        memberSubComponent.memberService = memberService;

        FXMLLoader loader = new FXMLLoader(MemberSubComponent.class.getResource("MemberView.fxml"));

        loader.setRoot(memberSubComponent);
        loader.setControllerFactory(param -> {
            if (param == MemberSubComponent.class) {
                return memberSubComponent;
            }
            try {
                return param.getConstructor().newInstance();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });

        HBox rootNode = (HBox) loader.load();

        stage.setScene(new Scene(memberSubComponent));
        stage.show();
    }

    @AfterEach
    public void tearDown() throws Exception {
        FxToolkit.cleanupStages();
        if (mocks != null) {
            mocks.close();
        }
    }

    //NotReady
    @Test
    void testInitialState() {
        memberVM = new GameMemberVM(memberNotReady, testUser);
        interact(() -> memberSubComponent.setItem(memberVM));
        waitForFxEvents();

        assertEquals("TestUser", memberSubComponent.memberLabel.getText());
        assertEquals(notReadyIcon.getUrl(), memberSubComponent.readyView.getImage().getUrl());
        assertNull(memberSubComponent.colorImageView.getImage());
    }

    //Ready with color
    @Test
    void testInitialState2() {
        memberVM = new GameMemberVM(memberReadyWithColor, testUser);
        interact(() -> memberSubComponent.setItem(memberVM));
        waitForFxEvents();

        assertEquals("TestUser", memberSubComponent.memberLabel.getText());
        assertEquals(readyIcon.getUrl(), memberSubComponent.readyView.getImage().getUrl());
        assertNotNull(memberSubComponent.colorImageView.getImage());
    }

    //Check for GUI changes
    @Test
    void testPropertyChanges() {
        memberVM = new GameMemberVM(memberNotReady, testUser);
        interact(() -> memberSubComponent.setItem(memberVM));
        waitForFxEvents();
        assertEquals(notReadyIcon.getUrl(), memberSubComponent.readyView.getImage().getUrl());
        assertNull(memberSubComponent.colorImageView.getImage());

        interact(() -> memberVM.setReady(true));
        waitForFxEvents();

        assertEquals(readyIcon.getUrl(), memberSubComponent.readyView.getImage().getUrl());

        interact(() -> memberVM.setColor("#00FF00"));
        waitForFxEvents();

        assertNotNull(memberSubComponent.colorImageView.getImage());

        interact(() -> memberVM.setReady(false));
        waitForFxEvents();

        assertEquals(notReadyIcon.getUrl(), memberSubComponent.readyView.getImage().getUrl());
    }

    // should remove listeners from previous item
    @Test
    void setItem() {
        GameMemberVM firstMember = new GameMemberVM(memberNotReady, testUser);
        GameMemberVM secondMember = new GameMemberVM(memberReadyWithColor, testUser);

        interact(() -> memberSubComponent.setItem(firstMember));
        waitForFxEvents();

        Image initialImage = memberSubComponent.readyView.getImage();
        interact(() -> firstMember.setReady(true));
        waitForFxEvents();
        Image imageAfterFirstChange = memberSubComponent.readyView.getImage();

        assertNotSame(initialImage, imageAfterFirstChange);

        interact(() -> memberSubComponent.setItem(secondMember));
        waitForFxEvents();

        Image imageBeforeLastChange = memberSubComponent.readyView.getImage();
        interact(() -> firstMember.setReady(false));
        waitForFxEvents();
        Image imageAfterLastChange = memberSubComponent.readyView.getImage();

        assertSame(imageBeforeLastChange, imageAfterLastChange);
    }
}

 */