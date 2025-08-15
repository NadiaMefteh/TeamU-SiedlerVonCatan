package de.uniks.stp25.controller.sub;

import de.uniks.stp25.App;
import de.uniks.stp25.ControllerTest;
import de.uniks.stp25.model.InGamePlayer;
import de.uniks.stp25.service.InGameService;
import jakarta.inject.Inject;
import jakarta.inject.Provider;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class TradingWithBankSubComponentTest extends ControllerTest {
    TradingWithBankSubComponent component;
    InGameService inGameService;
    Provider<ResourceCardSubComponent> resourceCardSubComponentProvider;
    ResourceCardSubComponent resourceCardSubComponent;
    HBox resourceCardBox;
    @Inject
    App app;
    HashMap<String, Integer> selectMap;

   /* @Override
    public void start(Stage stage) throws Exception {
        super.start(stage);
        testComponent.inject(this);
        component = new TradingWithBankSubComponent();
        Provider<ResourceCardSubComponent> testProvider = new PlayerCardControllerTest.TestHoverCardProvider(mockedHoverCard);

        setPrivateField(playerCardController, "inGameService", inGameService);
        setPrivateField(playerCardController, "app", app);
        setPrivateField(playerCardController, "hoverCardRoadProvider", testProvider);

        app.start(stage);
        stage.requestFocus();
    }*/

    @BeforeEach
    void setUp() {
        inGameService = mock(InGameService.class);
        when(inGameService.getOwnPlayer()).thenReturn(new InGamePlayer());
        resourceCardSubComponentProvider = mock(Provider.class);
        resourceCardSubComponent = mock(ResourceCardSubComponent.class);
        resourceCardBox = new HBox();
        app = mock(App.class);
        selectMap = mock(HashMap.class);

        // Provider gibt immer das gleiche Mock zurück
        when(resourceCardSubComponentProvider.get()).thenReturn(resourceCardSubComponent);
        when(app.initAndRender((Node) any(), any())).thenAnswer(invocation -> new HBox());

        component = new TradingWithBankSubComponent();
        component.inGameService = inGameService;
        component.resourceCardSubComponentProvider = resourceCardSubComponentProvider;
        component.resourceCardBox = resourceCardBox;
        component.app = app;
        component.selectMap = selectMap;
        component.resourceCardSubComponents = new ArrayList<>();
    }

    @Test
    void testRenderResourceCardsWithEmptyResourceName() {
        component.renderResourceCards("");

        assertEquals(5, component.resourceCardSubComponents.size());
        verify(resourceCardSubComponent, times(5)).setDisabledStyle(false);
        verify(resourceCardSubComponent, times(5)).updateCardCount();
    }

    @Test
    void testRenderResourceCardsWithSpecificResourceName() {
        component.renderResourceCards("ore");

        ArgumentCaptor<Boolean> captor = ArgumentCaptor.forClass(Boolean.class);
        verify(resourceCardSubComponent, times(5)).setDisabledStyle(captor.capture());
        List<Boolean> allValues = captor.getAllValues();
        assertEquals(List.of(true, true, false, true, true), allValues);
    }
}
