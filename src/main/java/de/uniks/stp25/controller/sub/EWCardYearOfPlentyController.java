package de.uniks.stp25.controller.sub;

import de.uniks.stp25.App;
import de.uniks.stp25.controller.util.CustomSpinnerLRController;
import de.uniks.stp25.model.Sprite;
import de.uniks.stp25.service.EWCardYearOfPlentyService;
import de.uniks.stp25.util.ImageCache;
import de.uniks.stp25.util.NotificationHelper;
import io.reactivex.rxjava3.functions.Consumer;
import javafx.beans.Observable;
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
import java.util.List;
import java.util.Map;

import static de.uniks.stp25.controller.util.DialogNav.destroyDialog;
import static de.uniks.stp25.util.Constants.*;

@Component(view = "EWCardYearOfPlenty.fxml")
public class EWCardYearOfPlentyController extends StackPane {
    @FXML
    public VBox marginVBox;
    @FXML
    public Label titleLabel;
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
    @FXML
    public Label textLabel1;
    @FXML
    public Label textLabel2;
    @FXML
    public Button confirmButton;
    @Param("dialogContainer")
    StackPane dialogContainer;

    @Inject
    App app;
    @Inject
    Subscriber subscriber;
    @Inject
    NotificationHelper notificationHelper;
    @Inject
    EWCardYearOfPlentyService ewCardYearOfPlentyService;
    @Inject
    Provider<CustomSpinnerLRController> customSpinnerLRControllerProvider;
    // Bindings for navigation controller
    public final BooleanProperty confirmed = new SimpleBooleanProperty(false);

    @Inject
    public EWCardYearOfPlentyController(EWCardYearOfPlentyService ewCardYearOfPlentyService) {
        this.ewCardYearOfPlentyService = ewCardYearOfPlentyService;
    }

    @OnRender
    public void render() {
        renderCustomSpinners();

        ewCardYearOfPlentyService.resetService();
        ewCardYearOfPlentyService.getResetSelection().addListener(this::resetCustomSpinners);

        confirmButton.setOnAction(this::handleConfirmButtonClicked);
        // background and resizing
        BackgroundSize backgroundSize = new BackgroundSize(100, 100, true, true, true, false);
        rootStackPane.setBackground(new Background(new BackgroundImage(ImageCache.get(Sprite.schriftrolle_background),
                BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, backgroundSize)));
    }

    private void resetCustomSpinners(Observable observable) {
        Map<HBox, String> spinnerMap = Map.of(woolRowHBox, WOOL, oreRowHBox, ORE, brickRowHBox, BRICK, woodRowHBox, LUMBER, grainRowHBox, GRAIN);
        for (Map.Entry<HBox, String> e : spinnerMap.entrySet()) {
            List<Node> children = e.getKey().getChildren();
            if (children.size() >= 2) { // HBox should be like: (ImageView, CustomSpinnerLRController)
                if (children.get(1) instanceof CustomSpinnerLRController controller) {
                    controller.amountProperty.set(0);
                } else {
                    System.err.println("Error: Expected CustomSpinnerLRController in EWCardYearOfPlentyController.resetCustomSpinners" +
                            "but got another object");
                }
            } // else: no CustomSpinnerLRController is loaded --> nothing to reset
        }
    }

    private void renderCustomSpinners() {
        Map<HBox, String> spinnerMap = Map.of(woolRowHBox, WOOL, oreRowHBox, ORE, brickRowHBox, BRICK, woodRowHBox, LUMBER, grainRowHBox, GRAIN);
        ObservableList<Node> children;
        for (Map.Entry<HBox, String> e : spinnerMap.entrySet()) {   // for all resources... (resourceHBox)
            Consumer<String> addMethod;                         // select the necessary method for adding resources...
            Consumer<String> removeMethod;
            CustomSpinnerLRController customSpinnerLRController = customSpinnerLRControllerProvider.get();
            addMethod = str -> {
                if (!ewCardYearOfPlentyService.addToSelected(e.getValue(), customSpinnerLRController.amountProperty)) {
                    notificationHelper.showInfo("You can only claim two resources from the bank!");
                }
            };
            removeMethod = str -> ewCardYearOfPlentyService.removeFromSelected(e.getValue(), customSpinnerLRController.amountProperty);
            // subscribe to increase and decrease buttons
            subscriber.subscribe(customSpinnerLRController.onLeftImageClicked(), addMethod,
                    throwable -> notificationHelper.showInfo(throwable.getMessage()));
            subscriber.subscribe(customSpinnerLRController.onRightImageClicked(), removeMethod,
                    throwable -> notificationHelper.showInfo(throwable.getMessage()));
            // init and render
            children = e.getKey().getChildren();
            children.add(1, app.initAndRender(customSpinnerLRController));
        }
    }

    /*---------- handler methods --------------------------------------------------------------------------------------*/
    public void handleConfirmButtonClicked(Event event) {
        ewCardYearOfPlentyService.claimResources(confirmed, subscriber);
        confirmed.addListener((observable, oldValue, newValue) -> destroyDialog(dialogContainer, app));
    }

    /*---------- handler methods --------------------------------------------------------------------------------------*/
    @OnDestroy
    public void destroy() {
        ewCardYearOfPlentyService.resetService();
        if (subscriber != null) subscriber.dispose();
    }
}
