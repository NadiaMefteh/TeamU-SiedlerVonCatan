package de.uniks.stp25.controller.sub;

import de.uniks.stp25.App;
import de.uniks.stp25.Main;
import de.uniks.stp25.model.InGamePlayer;
import de.uniks.stp25.model.dto.rx.HarborResponseDTO;
import de.uniks.stp25.service.InGameService;
import jakarta.inject.Inject;
import jakarta.inject.Provider;
import javafx.animation.PauseTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableMap;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Text;
import javafx.util.Duration;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.controller.Subscriber;

import java.util.*;

import static de.uniks.stp25.util.Constants.RESOURCES;
import static de.uniks.stp25.util.Constants.RESOURCES_MAP;

@Component(view = "HarborTrade.fxml")
public class HarborTradeSubComponent extends StackPane {

    @FXML
    public HBox topHBox;
    @FXML
    public HBox bottomHBox;

    @FXML
    public ImageView backgroundImageView;
    @FXML
    public Text infoText;
    @FXML
    public ImageView backArrowImageView;

    @Inject
    public App app;
    @Inject
    public Subscriber subscriber;
    @Inject
    public InGameService inGameService;
    @Inject
    public Provider<ResourceCardSubComponent> resourceCardProvider;

    @Param("parent")
    public HBox parent;
    @Param("harbor")
    public HarborResponseDTO harbor;
    @Param("onCloseCallback")
    public Runnable onCloseCallback;

    private String resourceToGive;
    private int tradeRate;

    @Inject
    public HarborTradeSubComponent() {
    }

    @OnRender
    public void onRender() {
        loadDynamicContent();
        setupResourceCards();
    }

    private void setupResourceCards() {
        InGamePlayer currentPlayer = inGameService.getPlayer();
        if (currentPlayer == null) {
            System.err.println("HarborTrade: no current player");
            return;
        }

        topHBox.getChildren().clear();
        bottomHBox.getChildren().clear();

        String harborResourceType = harbor.type();
        this.tradeRate = (harborResourceType == null) ? 3 : 2;

        if (harborResourceType == null) {
            infoText.setText("Select 3 identical resources to trade.");
            setupNormalHarbor(currentPlayer);
        } else {
            String frontendResourceName = RESOURCES_MAP.getOrDefault(harborResourceType, harborResourceType);
            infoText.setText("Trade 2 " + frontendResourceName + " for any other resource.");
            setupSpecificHarbor(currentPlayer, harborResourceType);
        }
    }

    private ImageView createStackPileImageView(String resource) {
        String imagePath = "/de/uniks/stp25/images/harbor/Trade_Resources/stack_pile_" + resource + ".png";

        ImageView imageView = new ImageView();
        try {
            Image image = new Image(Objects.requireNonNull(Main.class.getResource(imagePath)).toExternalForm());
            imageView.setImage(image);
        } catch (Exception e) {
            System.err.println("Error: Stack pile image not found for resource '" + resource + "' at path: " + imagePath);
        }
        imageView.setFitHeight(120);
        imageView.setPreserveRatio(true);
        imageView.setUserData(resource);
        return imageView;
    }

    private Node createResourceCardNode(String resource, ObservableMap<String, Integer> playerResourceMap) {
        ResourceCardSubComponent card = resourceCardProvider.get();

        Node cardNode = app.initAndRender(card, Map.of(
                "resource", resource,
                "resourceMap", playerResourceMap,
                "showSelector", false
        ));

        cardNode.setScaleX(0.6);
        cardNode.setScaleY(0.6);
        cardNode.setUserData(resource);
        return cardNode;
    }

    private void setupNormalHarbor(InGamePlayer currentPlayer) {
        ObservableMap<String, Integer> playerResources = currentPlayer.resourceProperty();

        for (String resource : RESOURCES) {
            Node cardNode = createResourceCardNode(resource, playerResources);

            int currentAmount = playerResources.getOrDefault(resource, 0);
            if (currentAmount < tradeRate) {
                cardNode.setOpacity(0.4);
                cardNode.setDisable(true);
            } else {
                cardNode.setOnMouseClicked(e -> handleGiveResourceClick(resource));
            }
            bottomHBox.getChildren().add(cardNode);
        }

        for (String resource : RESOURCES) {
            ImageView stackPileView = createStackPileImageView(resource);
            stackPileView.setOpacity(0.4);
            stackPileView.setDisable(true);
            topHBox.getChildren().add(stackPileView);
        }
    }

    private void setupSpecificHarbor(InGamePlayer self, String harborResource) {
        this.resourceToGive = harborResource;
        int currentAmount = self.resourceProperty().getOrDefault(harborResource, 0);
        if (currentAmount < tradeRate) {
            infoText.setText("You don't have enough " + RESOURCES_MAP.get(harborResource) + " to trade.");
        } else {
            infoText.setText("Select a resource to receive.");
        }

        for (String resource : RESOURCES) {
            if (resource.equals(harborResource)) {
                continue;
            }
            ImageView stackPileView = createStackPileImageView(resource);
            if (currentAmount >= tradeRate) {
                stackPileView.setDisable(false);
                stackPileView.setOpacity(1.0);
                stackPileView.setOnMouseClicked(e -> handleReceiveResourceClick(resource));
            } else {
                stackPileView.setDisable(true);
                stackPileView.setOpacity(0.4);
            }
            topHBox.getChildren().add(stackPileView);
        }
    }

    private void handleGiveResourceClick(String resource) {
        this.resourceToGive = resource;
        infoText.setText("Select one Resource you need.");

        bottomHBox.getChildren().forEach(node -> {
            node.setDisable(true);
            node.setOpacity(0.4);
        });

        topHBox.getChildren().forEach(node -> {
            String receiveResource = (String) node.getUserData();
            if (receiveResource != null && !receiveResource.equals(resource)) {
                node.setOpacity(1.0);
                node.setDisable(false);
                node.setOnMouseClicked(e -> handleReceiveResourceClick(receiveResource));
            }
        });
    }

    private void handleReceiveResourceClick(String resourceToReceive) {
        topHBox.getChildren().forEach(node -> node.setDisable(true));
        bottomHBox.getChildren().forEach(node -> node.setDisable(true));

        infoText.setText("Trading...");
        inGameService.executeTrade(subscriber, resourceToGive, tradeRate, resourceToReceive);

        PauseTransition pause = new PauseTransition(Duration.seconds(1.5));
        pause.setOnFinished(event -> closeWindow());
        pause.play();
    }

    private void loadDynamicContent() {
        String imagePath;
        if (harbor.type() == null) {
            tradeRate = 3;
            imagePath = "/de/uniks/stp25/images/harbor/Trade_Image/Trade_Normal_Harbor.png";
        } else {
            tradeRate = 2;
            imagePath = "/de/uniks/stp25/images/harbor/Trade_Image/Trade_Specific_Harbor_" + harbor.type() + ".png";
        }

        try {
            backgroundImageView.setImage(new Image(Objects.requireNonNull(Main.class.getResource(imagePath)).toExternalForm()));
        } catch (NullPointerException e) {
            System.err.println("Error: Picture for harbor not found " + imagePath);
        }
    }

    @FXML
    public void onCancelClick() {
        closeWindow();
    }

    private void closeWindow() {
        if (parent != null) {
            parent.setVisible(false);
        }
        if (onCloseCallback != null) {
            onCloseCallback.run();
        }
    }

    @OnDestroy
    public void onDestroy() {
        if (subscriber != null) {
            subscriber.dispose();
        }
    }
}