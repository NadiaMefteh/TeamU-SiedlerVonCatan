package de.uniks.stp25.controller.sub;

import de.uniks.stp25.App;
import de.uniks.stp25.model.Sprite;
import de.uniks.stp25.service.InGameService;
import de.uniks.stp25.util.ImageCache;
import de.uniks.stp25.util.NotificationHelper;
import jakarta.inject.Inject;
import jakarta.inject.Provider;
import javafx.beans.value.ChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.util.Callback;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.controller.Subscriber;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static de.uniks.stp25.util.Constants.*;

@Component(view = "TradingWithBankSubComponent.fxml")
public class TradingWithBankSubComponent extends StackPane {
    @FXML
    public Button cancelTradeWithBankButton;
    @FXML
    public HBox resourceCardBox;
    @FXML
    public ImageView card1;
    @FXML
    public ImageView card2;
    @FXML
    public ImageView card3;
    @FXML
    public ImageView card4;
    @FXML
    public ImageView card5;
    @FXML
    public ImageView pic1;
    @FXML
    public ImageView pic2;
    @FXML
    public ImageView pic3;
    @FXML
    public ImageView pic4;
    @FXML
    public ImageView pic5;
    @FXML
    public Text upperText;
    @FXML
    public Text lowerText;
    @FXML
    StackPane rootStack;

    @Inject
    App app;
    @Inject
    Provider<ResourceCardSubComponent> resourceCardSubComponentProvider;
    @Inject
    Subscriber subscriber;
    @Inject
    InGameService inGameService;
    @Inject
    NotificationHelper notificationHelper;

    @Param("parent")
    VBox parent;
    @Param("closeTradeMenuCallback")
    Callback<TradingWithBankSubComponent, Void> closeTradeMenuCallback;

    public ArrayList<ResourceCardSubComponent> resourceCardSubComponents = new ArrayList<>();
    public HashMap<String, Integer> selectMap = new HashMap<>();
    private List<ImageView> allImages = new ArrayList<>();
    private final HashMap<String, Integer> discardMap = new HashMap<>();
    private boolean ownResourceSelected;
    private final ChangeListener<Number> heightChangeListener = (observable, oldValue, newValue) -> {
        rootStack.setMaxSize(newValue.doubleValue() * 2 / 3, newValue.doubleValue());
        rootStack.setMinSize(newValue.doubleValue() * 2 / 3, newValue.doubleValue());
    };

    @Inject
    public TradingWithBankSubComponent() {
    }

    @OnRender
    public void onRender() {
        BackgroundSize backgroundSize = new BackgroundSize(100, 100, true, true, false, true);
        rootStack.setBackground(new Background(new BackgroundImage(ImageCache.get(Sprite.schriftrolle_background_gerdreht),
                BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.DEFAULT, backgroundSize)));

        parent.heightProperty().addListener(heightChangeListener);

        renderResourceCards("");
        update();
        allImages = List.of(pic1, pic2, pic3, pic4, pic5, card1, card2, card3, card4, card5);
        setImagesDisabled(true);
        ownResourceSelected = false;
    }

    public void onCancelClicked() {
        closeTradeMenuCallback.call(this);
    }

    public void renderResourceCards(String resourceName) {
        for (String resource : RESOURCES) {
            Map<String, Object> map = Map.of("resource", resource, "resourceMap", inGameService.getOwnPlayer().resourceProperty(), "showSelector", false, "selectMap", selectMap);
            ResourceCardSubComponent resourceCardSubComponent = resourceCardSubComponentProvider.get();
            resourceCardBox.getChildren().add(app.initAndRender(resourceCardSubComponent, map));
            resourceCardSubComponent.setOnMouseClicked(event -> handleOwnResourceCardClicked(resourceCardSubComponent));
            resourceCardSubComponents.add(resourceCardSubComponent);
            if (resourceName.isEmpty()) {
                resourceCardSubComponent.setDisabledStyle(false);
            } else resourceCardSubComponent.setDisabledStyle(!resourceName.equals(resource));
            resourceCardSubComponent.updateCardCount();
        }
    }

    public void update() {
        for (ResourceCardSubComponent resourceCardSubComponent : resourceCardSubComponents) {
            resourceCardSubComponent.updateCardCount();
        }
    }

    @OnDestroy
    public void onDestroy() {
        for (ResourceCardSubComponent resourceCardSubComponent : resourceCardSubComponents) {
            app.destroy(resourceCardSubComponent);
        }
        subscriber.dispose();
        parent.heightProperty().removeListener(heightChangeListener);
    }

    private void setImagesDisabled(boolean disabled) {
        double opacity = disabled ? 0.4 : 1.0;
        for (ImageView img : allImages) {
            img.setOpacity(opacity);
            img.setDisable(disabled);
        }
    }

    private void handleOwnResourceCardClicked(ResourceCardSubComponent resourceCardSubComponent) {
        String resource = resourceCardSubComponent.resource;
        String count = resourceCardSubComponent.resourceCountLabel.getText();
        int countInt = Integer.parseInt(count);

        if(!ownResourceSelected && countInt >= 4){
            discardMap.put(resource, -4);
            updateResourceCardStyle(resource);
            ownResourceSelected = true;
        }else{
            notificationHelper.showInfo("You do not have enough " + RESOURCES_MAP.get(resource) + "!");
        }

        if (ownResourceSelected) {
            setImagesDisabled(false);
            upperText.setText("SELECT ONE RESOURCE YOU NEED");
            upperText.setTextAlignment(TextAlignment.CENTER);
            lowerText.setText("");
        }
    }

    @FXML
    public void handleConfirmTrade(MouseEvent event) {
        ImageView img = (ImageView) event.getSource();
        String clickedId = img.getId();

        switch (clickedId) {
            case "card1", "pic1":
                if (!discardMap.containsKey(WOOL)) discardMap.put(WOOL, 1);
                break;
            case "card2", "pic2":
                if (!discardMap.containsKey(ORE)) discardMap.put(ORE, 1);
                break;
            case "card3", "pic3":
                if (!discardMap.containsKey(BRICK)) discardMap.put(BRICK, 1);
                break;
            case "card4", "pic4":
                if (!discardMap.containsKey(LUMBER)) discardMap.put(LUMBER, 1);
                break;
            case "card5", "pic5":
                if (!discardMap.containsKey(GRAIN)) discardMap.put(GRAIN, 1);
                break;
        }
        if (discardMap.containsValue(1)) { // cannot give four XY and receive one XY. resources must be different
            subscriber.subscribe(inGameService.tradeWithBank(discardMap),
                    moveResponseDTO -> parent.setVisible(false),
                    throwable -> notificationHelper.showError("Failed to trade with bank: " + throwable.getMessage()));
        } else {
            notificationHelper.showInfo("You are not allowed to give and receive the same resource type. Remember, that trade would be bad for you!");
        }
    }

    private void updateResourceCardStyle(String resourceName) {
        for (ResourceCardSubComponent resourceCardSubComponent : resourceCardSubComponents) {
            resourceCardSubComponent.setDisabledStyle(!resourceCardSubComponent.resource.equals(resourceName));
        }
    }
}
