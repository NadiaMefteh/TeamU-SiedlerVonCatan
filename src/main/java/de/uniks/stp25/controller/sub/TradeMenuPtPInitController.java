package de.uniks.stp25.controller.sub;

import de.uniks.stp25.App;
import de.uniks.stp25.controller.util.CustomSpinnerLRController;
import de.uniks.stp25.model.Sprite;
import de.uniks.stp25.service.TradeMenuPtPInitService;
import de.uniks.stp25.util.ImageCache;
import de.uniks.stp25.util.NotificationHelper;
import io.reactivex.rxjava3.functions.Consumer;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.ObservableList;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import javax.inject.Provider;
import java.util.Map;

import static de.uniks.stp25.util.Constants.*;

@Component(view = "TradeMenuPtP.fxml")
public class TradeMenuPtPInitController extends StackPane {
    @FXML
    public Button tradingCancelButton;
    @FXML
    public Button tradingTradeButton;
    @FXML
    public VBox marginVBox;
    @FXML
    public Label tradingTitleLabel;
    @FXML
    public Label offerTitleLabel;
    @FXML
    public Label demandTitleLabel;
    @FXML
    public HBox woolRowHBox;
    @FXML
    public HBox oreRowHBox;
    @FXML
    public HBox brickRowHBox;
    @FXML
    public HBox woodRowHBox;
    @FXML
    public HBox grainRowHBox;
    @FXML
    public StackPane rootStackPane;
    @Inject
    App app;
    @Inject
    Subscriber subscriber;
    @Inject
    NotificationHelper notificationHelper;
    @Inject
    TradeMenuPtPInitService tradeMenuPtPInitService;
    @Inject
    Provider<CustomSpinnerLRController> customSpinnerLRControllerProvider;
    @Param("tradeDialogVBox")
    VBox tradeDialogVBox;
    // Bindings for navigation controller
    public final BooleanProperty cancelClicked = new SimpleBooleanProperty(false);
    public final BooleanProperty tradeInitialized = new SimpleBooleanProperty(false);

    @Inject
    public TradeMenuPtPInitController(TradeMenuPtPInitService tradeMenuPtPInitService) {
        this.tradeMenuPtPInitService = tradeMenuPtPInitService;
    }

    @OnRender
    public void render() {
        renderCustomSpinners();

        tradeMenuPtPInitService.resetService();

        tradingTradeButton.setOnAction(this::handleTradeButtonClicked);
        tradingCancelButton.setOnAction(this::handleCancelTradeClicked);
        // background and resizing
        BackgroundSize backgroundSize = new BackgroundSize(100, 100, true, true, true, false);
        rootStackPane.setBackground(new Background(new BackgroundImage(ImageCache.get(Sprite.schriftrolle_background),
                BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.DEFAULT, backgroundSize)));
    }

    private void renderCustomSpinners() {
        Map<HBox, String> spinnerMap = Map.of(woolRowHBox, WOOL, oreRowHBox, ORE, brickRowHBox, BRICK, woodRowHBox, LUMBER, grainRowHBox, GRAIN);

        ObservableList<Node> children;
        for (Map.Entry<HBox, String> e : spinnerMap.entrySet()) {   // for all resources... (resourceHBox)
            for (int i = 0; i < 2; i++) {                           // for offer and demand...
                Consumer<String> addMethod;                         // select the necessary method for adding resources...
                Consumer<String> removeMethod;
                CustomSpinnerLRController customSpinnerLRController = customSpinnerLRControllerProvider.get();
                if (i == 0) {                                       // case offer
                    addMethod = str -> {
                        if (!tradeMenuPtPInitService.addToOffer(e.getValue(), customSpinnerLRController.amountProperty)) {
                            notificationHelper.showInfo("You don`t have any " + e.getValue() + " left to trade with!");
                        }
                    };
                    removeMethod = str -> {
                        if (!tradeMenuPtPInitService.removeFromOffer(e.getValue(), customSpinnerLRController.amountProperty)) {
                            notificationHelper.showInfo("You cunning fellow, you are not allowed to offer negative amounts of " + e.getValue() + "!");
                        }
                    };
                } else {                                                // case demand
                    addMethod = str -> {
                        if (!tradeMenuPtPInitService.addToDemand(e.getValue(), customSpinnerLRController.amountProperty)) {
                            notificationHelper.showInfo("You reached the maximum amount of " + e.getValue() + " you can receive via trading!");
                        }
                    };
                    removeMethod = str -> {
                        if (!tradeMenuPtPInitService.removeFromDemand(e.getValue(), customSpinnerLRController.amountProperty)) {
                            notificationHelper.showInfo("Hey, negative amounts of " + e.getValue() + " for demand are bad for you, so you can't do that!");
                        }
                    };
                }
                // subscribe to increase and decrease buttons
                subscriber.subscribe(customSpinnerLRController.onLeftImageClicked(), addMethod,
                        throwable -> notificationHelper.showInfo(throwable.getMessage()));
                subscriber.subscribe(customSpinnerLRController.onRightImageClicked(), removeMethod,
                        throwable -> notificationHelper.showInfo(throwable.getMessage()));
                // init and render
                children = e.getKey().getChildren();
                if (i == 0) {
                    children.addFirst(app.initAndRender(customSpinnerLRController));
                } else {
                    children.addLast(app.initAndRender(customSpinnerLRController));
                }
            }
        }
    }

    /*---------- handler methods --------------------------------------------------------------------------------------*/
    public void handleCancelTradeClicked(Event event) {
        if (!tradeInitialized.get()) cancelClicked.set(true);
    }

    public void handleTradeButtonClicked(Event event) {
        tradeMenuPtPInitService.initiateTrade(cancelClicked, tradeInitialized, subscriber);
    }

    /*---------- handler methods --------------------------------------------------------------------------------------*/
    @OnDestroy
    public void destroy() {
        tradeMenuPtPInitService.resetService();
        if (subscriber != null) subscriber.dispose();
    }
}
