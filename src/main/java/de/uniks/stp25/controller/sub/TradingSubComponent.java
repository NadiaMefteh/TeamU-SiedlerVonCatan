package de.uniks.stp25.controller.sub;

import de.uniks.stp25.App;
import de.uniks.stp25.model.dto.rx.MoveResponseDTO;
import de.uniks.stp25.service.InGameService;
import jakarta.inject.Inject;
import jakarta.inject.Provider;
import javafx.beans.value.ChangeListener;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Callback;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;

import java.util.ArrayList;
import java.util.Map;

import static de.uniks.stp25.controller.util.DialogNav.destroyDialog;
import static de.uniks.stp25.controller.util.DialogNav.showDialog;

@Component(view = "TradingComponent.fxml")
public class TradingSubComponent extends AnchorPane {
    @FXML
    public Button tradeWithBankButton;
    @FXML
    public Button tradeWithPlayerButton;

    @Param("parent")
    HBox parent;

    @Inject
    Provider<TradeMenuPtPAcceptOfferController> tradeMenuPtPAcceptOfferControllerProvider;
    @Inject
    Provider<TradeMenuPtPChooseController> TradeMenuPtPChooseControllerProvider;
    @Inject
    Provider<TradeMenuPtPInitController> tradeMenuPtPControllerProvider;
    @Inject
    Provider<TradingWithBankSubComponent> tradingWithBankSubComponentProvider;
    @Param("tradeDialogVBox")
    VBox tradeDialogVBox;
    @Inject
    App app;
    @Inject
    InGameService inGameService;

    private final ChangeListener<Boolean> rolledChangeListener = (obs, oldValue, newValue) -> {
        tradeWithBankButton.setDisable(!newValue);
        tradeWithPlayerButton.setDisable(!newValue);
    };
    private final ChangeListener<Boolean> isCurrentPlayerChangeListener = (observable, oldValue, newValue) -> {
        tradeWithBankButton.setDisable(!newValue);
        tradeWithPlayerButton.setDisable(!newValue);
    };
    private final ChangeListener<Boolean> cancelClickedChangeListener = (observable, oldValue, newValue) -> destroyDialog(tradeDialogVBox, app);
    private final ChangeListener<Boolean> tradeInitializedChangeListener = (observable, oldValue, newValue) ->
            showDialog(tradeDialogVBox, TradeMenuPtPChooseControllerProvider.get(), Map.of("closeTradeMenuCallback", (Callback<TradeMenuPtPChooseController, Void>) tradeMenuPtPChooseController -> {
                destroyDialog(tradeDialogVBox, app);
                return null;
            }), app);
    private final ArrayList<TradeMenuPtPInitController> tradeMenuPtPInitControllers = new ArrayList<>();

    private final ChangeListener<Number> foundingListener = (obs, oldValue, newValue) -> {
        int value = newValue.intValue();
        tradeWithBankButton.setDisable(1 <= value && value < 5);
        tradeWithPlayerButton.setDisable(1 <= value && value < 5);
    };

    @Inject
    public TradingSubComponent() {
    }

    @OnRender
    public void render() {
        tradeWithBankButton.setDisable(true);
        tradeWithPlayerButton.setDisable(true);
        inGameService.getOwnPlayer().isCurrentPlayerProperty().addListener(isCurrentPlayerChangeListener);
        inGameService.getOwnPlayer().hasRolledProperty().addListener(rolledChangeListener);
        inGameService.getOwnPlayer().getFoundingProperty().addListener(foundingListener);
        tradeWithBankButton.setOnMouseClicked(this::handleTradeWithBank);
        tradeWithPlayerButton.setOnAction(this::handleTradeWithPlayerClicked);
    }

    public void handleTradeWithPlayerClicked(Event event) {
        TradeMenuPtPInitController controller = tradeMenuPtPControllerProvider.get();
        showDialog(tradeDialogVBox, controller, Map.of("tradeDialogVBox", tradeDialogVBox), app);
        controller.cancelClicked.addListener(cancelClickedChangeListener);
        // show TradeMenuPtPChooseView when trade has been initialized
        controller.tradeInitialized.addListener(tradeInitializedChangeListener);
        tradeMenuPtPInitControllers.add(controller);
    }

    public void handleOfferReceived(MoveResponseDTO move) {
        showDialog(tradeDialogVBox, tradeMenuPtPAcceptOfferControllerProvider.get(), Map.of("move", move,
                "closeTradeMenuCallback", (Callback<TradeMenuPtPAcceptOfferController, Void>) tradeMenuPtPAcceptOfferController -> {
                    destroyDialog(tradeDialogVBox, app);
                    inGameService.getOwnPlayer().hasRolledProperty().removeListener(rolledChangeListener);
                    inGameService.getOwnPlayer().getFoundingProperty().removeListener(foundingListener);
                    return null;
                }), app);
    }

    private void handleTradeWithBank(MouseEvent mouseEvent) {
        showDialog(tradeDialogVBox, tradingWithBankSubComponentProvider.get(), Map.of(
                "closeTradeMenuCallback", (Callback<TradingWithBankSubComponent, Void>) tradingWithBankSubComponent -> {
                    destroyDialog(tradeDialogVBox, app);
                    return null;
                }, "parent", tradeDialogVBox), app);
    }

    @OnDestroy
    public void onDestroy() {
        inGameService.getOwnPlayer().isCurrentPlayerProperty().removeListener(isCurrentPlayerChangeListener);
        inGameService.getOwnPlayer().hasRolledProperty().removeListener(rolledChangeListener);
        for (TradeMenuPtPInitController tradeMenuPtPInitController : tradeMenuPtPInitControllers) {
            tradeMenuPtPInitController.cancelClicked.removeListener(cancelClickedChangeListener);
            tradeMenuPtPInitController.tradeInitialized.removeListener(tradeInitializedChangeListener);
        }
    }
}
