package de.uniks.stp25.controller.sub;

import de.uniks.stp25.App;
import de.uniks.stp25.model.Sprite;
import de.uniks.stp25.model.dto.rx.MapTemplateResponseDTO;
import de.uniks.stp25.model.dto.rx.UserResponseDTO;
import de.uniks.stp25.network.REST.MapTemplatesApiService;
import de.uniks.stp25.network.ws.EventListener;
import de.uniks.stp25.util.ImageCache;
import jakarta.inject.Inject;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.controller.Subscriber;

import java.util.Comparator;
import java.util.List;

import static de.uniks.stp25.controller.util.DialogNav.destroyDialog;

public abstract class MapSelectorBaseController extends AnchorPane {
    @FXML
    public Label switchSearchLabel;
    @FXML
    public ListView<MapTemplateResponseDTO> mapsListView;
    @FXML
    public TextField filterTextField;
    @FXML
    public Button cancelButton;
    @FXML
    ImageView sortModeImg;
    @FXML
    public HBox switchSearchHBox;
    @Param("overlayHBox")
    HBox overlayHBox;
    @Inject
    public App app;
    @Inject
    public Subscriber subscriber;
    @Inject
    MapTemplatesApiService mapTemplatesApiService;
    @Inject
    EventListener eventListener;

    public final ObservableList<MapTemplateResponseDTO> mapTList = FXCollections.observableArrayList();
    public final ObservableList<MapTemplateResponseDTO> mapTListShown = FXCollections.observableArrayList();
    protected boolean sortAscending = true;
    private final ChangeListener<String> filterChangeListener = this::handleFilterChanged;
    protected final String NAME = "Name";
    protected Comparator<MapTemplateResponseDTO> sortAscByName, sortDescByName;

    @OnRender
    public void render() {
        // Comparators for sorting maps by name
        sortAscByName = (t1, t2) -> t1.name().compareToIgnoreCase(t2.name());
        sortDescByName = (t1, t2) -> t2.name().compareToIgnoreCase(t1.name());

        cancelButton.setOnAction(event -> destroyDialog(overlayHBox, app));
        filterTextField.textProperty().addListener(filterChangeListener);
        switchSearchHBox.setOnMouseClicked(this::toggleSearchLabelText);
    }

    @OnDestroy
    public void destroy() {
        mapsListView.getItems().clear();
        subscriber.dispose();
        filterTextField.textProperty().removeListener(filterChangeListener);
    }

    protected abstract void sortList();
    protected void loadMapsForUsers(List<UserResponseDTO> users) {
        for (UserResponseDTO user : users) {
            subscriber.subscribe(mapTemplatesApiService.getMapTemplates(user._id()), this::handleReceivedTemplates);
        }
    }

    /* --------------- handler methods ---------------------------------------------------------------------------------*/
    protected abstract void toggleSearchLabelText(MouseEvent mouseEvent);
    protected void handleReceivedTemplates(List<MapTemplateResponseDTO> mapTemplateResponseDTOS) {
        mapTList.addAll(mapTemplateResponseDTOS);
        mapTListShown.addAll(mapTemplateResponseDTOS);
        sortList();
    }

    public void switchSortMode() {
        sortAscending = !sortAscending;
        if (sortAscending) {
            sortModeImg.setImage(ImageCache.get(Sprite.arrow_down));
        } else {
            sortModeImg.setImage(ImageCache.get(Sprite.arrow_up));
        }
        sortList();
    }

    private void handleFilterChanged(ObservableValue<? extends String> observableValue, String oldValue, String newValue) {
        if (newValue == null || newValue.isEmpty()) {
            mapTListShown.clear();
            mapTListShown.addAll(mapTList);
        } else {
            mapTListShown.clear();
            for (MapTemplateResponseDTO mapTemplate : mapTList) {
                if (mapTemplate.name().toLowerCase().contains(newValue.toLowerCase().trim())) {
                    mapTListShown.add(mapTemplate);
                } else {
                    mapTListShown.removeIf(mapTemplateDTO -> mapTemplateDTO.name().equalsIgnoreCase(mapTemplate.name()));
                }
            }
        }
    }
    /* --------------- handler methods ---------------------------------------------------------------------------------*/
}
