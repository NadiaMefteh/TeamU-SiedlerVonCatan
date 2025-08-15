package de.uniks.stp25.controller.sub;

import de.uniks.stp25.App;
import de.uniks.stp25.service.InGameService;
import jakarta.inject.Inject;
import jakarta.inject.Provider;
import javafx.collections.ObservableMap;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.text.Text;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.controller.Subscriber;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import static de.uniks.stp25.util.Constants.RESOURCES;

@Component(view = "DiscardCards.fxml")
public class DiscardCardSubComponent extends AnchorPane {

    @FXML
    HBox resourceCardBox;
    @FXML
    Text discardText;
    @FXML
    Button confirmButton;

    @Inject
    App app;
    @Inject
    Provider<ResourceCardSubComponent> resourceCardSubComponentProvider;
    @Inject
    Subscriber subscriber;
    @Inject
    InGameService inGameService;

    @Param("resourceMap")
    ObservableMap<String, Integer> resourceMap;
    @Param("parent")
    HBox parent;

    private final ArrayList<ResourceCardSubComponent> resourceCardSubComponents = new ArrayList<>();
    public  HashMap<String, Integer> selectMap = new HashMap<>();
    private int amountSelected = 0;
    private int amountToDiscard = 0;

    @Inject
    public DiscardCardSubComponent() {
    }

    @OnRender
    public void onRender() {
        renderResourceCards();
    }

    @OnDestroy
    public void onDestroy() {
        for (ResourceCardSubComponent resourceCardSubComponent : resourceCardSubComponents) {
            app.destroy(resourceCardSubComponent);
        }
        subscriber.dispose();
    }

    public void renderResourceCards() {
        for (String resource : RESOURCES) {
            ResourceCardSubComponent resourceCardSubComponent = resourceCardSubComponentProvider.get();
            resourceCardBox.getChildren().add(app.initAndRender(resourceCardSubComponent, Map.of("resource", resource, "resourceMap", resourceMap, "showSelector", true, "selectMap", selectMap)));
            resourceCardSubComponents.add(resourceCardSubComponent);
            resourceCardSubComponent.selectorTextField.textProperty().addListener((observable, oldValue, newValue) -> {
                amountSelected += Integer.parseInt(newValue) - Integer.parseInt(oldValue);
                checkAmount();
            });
        }
    }

    public void update() {
        getAmountToDiscard();
        confirmButton.setDisable(true);
        discardText.setText("You must discard " + amountToDiscard + " cards");
        for (ResourceCardSubComponent resourceCardSubComponent : resourceCardSubComponents) {
            resourceCardSubComponent.updateCardCount();
        }
    }

    private void getAmountToDiscard() {
        amountToDiscard = 0;
        for (String resource : RESOURCES) {
            amountToDiscard += resourceMap.getOrDefault(resource, 0);
        }
        amountToDiscard = amountToDiscard / 2;
    }

    private void checkAmount() {
        confirmButton.setDisable(amountSelected != amountToDiscard);
    }

    @FXML
    public void onConfirmClick() {
        HashMap<String, Integer> discardMap = new HashMap<>();
        for (String resource : RESOURCES) {
            discardMap.put(resource, -selectMap.getOrDefault(resource, 0));
        }

        subscriber.subscribe(inGameService.discardCards(discardMap),
                moveResponseDTO -> {
                    parent.setVisible(false);
                    for (ResourceCardSubComponent resourceCardSubComponent : resourceCardSubComponents) {
                        resourceCardSubComponent.reset();
                        amountToDiscard = 0;
                        amountSelected = 0;
                        selectMap.clear();
                    }
                },
                throwable -> System.err.println("Failed to discard cards: " + throwable.getMessage()));
    }
}
