package de.uniks.stp25.controller.sub.map;

import de.uniks.stp25.App;
import de.uniks.stp25.model.User;
import de.uniks.stp25.model.dto.rx.MapTemplateResponseDTO;
import de.uniks.stp25.network.REST.MapTemplatesApiService;
import de.uniks.stp25.network.ws.EventListener;
import de.uniks.stp25.util.NotificationHelper;
import jakarta.inject.Inject;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.constructs.listview.ComponentListCell;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Provider;
import java.util.HashMap;

import static de.uniks.stp25.util.Constants.*;

@Component(view = "MapEditorSelection.fxml")
public class MapEditorSelectionController extends VBox {
    @FXML
    public ListView<MapTemplateResponseDTO> mapListView;
    @Param("overlayVBox")
    VBox overlayVBox;
    @Inject
    App app;
    @Inject
    Subscriber subscriber;
    @Inject
    User user;
    @Inject
    EventListener eventListener;
    @Inject
    NotificationHelper notificationHelper;
    @Inject
    MapTemplatesApiService mapTemplatesApiService;
    private final ObservableList<MapTemplateResponseDTO> mapTList = FXCollections.observableArrayList();
    @Inject
    Provider<MapEditorSelectionSubComponent> mapEditorSelectionSubComponentProvider;

    @Inject
    public MapEditorSelectionController() {
    }

    @OnRender
    public void render() {
        mapListView.setItems(mapTList);
        mapListView.setCellFactory(param -> new ComponentListCell<>(app,
                mapEditorSelectionSubComponentProvider, new HashMap<>() {{
            put("overlayVBox", overlayVBox);
        }}));

        loadMaps();
        createWS();
    }

    public void loadMaps() {
        subscriber.subscribe(mapTemplatesApiService.getMapTemplates(user.getUserID()), mapTemplateResponseDTOS -> {
                    mapTList.addAll(mapTemplateResponseDTOS);
                    mapTList.sort((t1, t2) -> t1.name().compareToIgnoreCase(t2.name()));
                },
                throwable -> notificationHelper.showError("Cannot load your maps. Try open the editor again. " +
                        "Error: " + throwable.getMessage()));
    }

    protected void createWS() {
        subscriber.subscribe(eventListener.listen(MAPS + ".*." + CREATED, MapTemplateResponseDTO.class),
                event -> {
                    if (event.data().createdBy().equals(user.getUserID())) mapTList.add(event.data());
                }
        );
        subscriber.subscribe(eventListener.listen(MAPS + ".*." + UPDATED, MapTemplateResponseDTO.class),
                event -> {
                    if (!event.data().createdBy().equals(user.getUserID())) return;
                    for (int i = 0; i < mapTList.size(); i++) {
                        if (mapTList.get(i)._id().equals(event.data()._id())) {
                            mapTList.set(i, event.data());
                            break;
                        }
                    }
                }
        );
        subscriber.subscribe(eventListener.listen(MAPS + ".*." + DELETED, MapTemplateResponseDTO.class),
                event -> mapTList.removeIf(template -> event.data()._id().equals(template._id()))
        );
    }

    @OnDestroy
    public void destroy() {
        if (subscriber != null) subscriber.dispose();
    }
}
