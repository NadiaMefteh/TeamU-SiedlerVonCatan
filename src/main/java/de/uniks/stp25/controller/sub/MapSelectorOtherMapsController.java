package de.uniks.stp25.controller.sub;

import de.uniks.stp25.model.dto.rx.MapTemplateResponseDTO;
import de.uniks.stp25.model.dto.rx.UserResponseDTO;
import de.uniks.stp25.network.REST.UserApiService;
import jakarta.inject.Inject;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.scene.input.MouseEvent;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.constructs.listview.ComponentListCell;

import javax.inject.Provider;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

import static de.uniks.stp25.util.Constants.*;
import static de.uniks.stp25.util.Constants.DELETED;
import static de.uniks.stp25.util.Constants.MAPS;

@Component(view = "MapSelectorOtherMaps.fxml")
public class MapSelectorOtherMapsController extends MapSelectorBaseController {
    @Inject
    Provider<MapPreviewOtherSubComponent> mapPreviewSubComponentProvider;
    @Inject
    UserApiService userApiService;
    private Comparator<MapTemplateResponseDTO> sortAscByCreator, sortDescByCreator;
    protected final Map<String, String> uIdNameMap = new HashMap<>();

    @Inject
    public MapSelectorOtherMapsController() {
    }

    @Override
    public void render() {
        super.render();

        // Comparators for sorting maps by creator
        sortAscByCreator = (t1, t2) -> uIdNameMap.get(t1.createdBy()).compareToIgnoreCase(uIdNameMap.get(t2.createdBy()));
        sortDescByCreator = (t1, t2) -> uIdNameMap.get(t2.createdBy()).compareToIgnoreCase(uIdNameMap.get(t1.createdBy()));

        mapsListView.setItems(mapTListShown);
        mapsListView.setCellFactory(param -> new ComponentListCell<>(app,
                mapPreviewSubComponentProvider, new HashMap<>() {{
            put("overlayHBox", overlayHBox);
            put("uIdNameMap", uIdNameMap);
        }}));

        loadMaps();
        createWS();
    }

    protected void toggleSearchLabelText(MouseEvent mouseEvent) {
        final String CREATOR = "Creator";
        switchSearchLabel.setText(switchSearchLabel.getText().equals(NAME) ? CREATOR : NAME);
    }

    protected void sortList() {
        mapTListShown.sort((sortAscending ? sortAscByName : sortDescByName));
        if (switchSearchLabel.getText().equals(NAME)) {
            mapTListShown.sort((sortAscending ? sortAscByCreator : sortDescByCreator));
        } else {
            mapTListShown.sort((sortAscending ? sortAscByName : sortDescByName));
        }
    }

    //, throwable -> notificationHelper.showError("Cannot show maps because the update of the users failed. Try open this dialog again. Error: " + throwable.getMessage())
    public void loadMaps() {
        ObservableList<UserResponseDTO> users = FXCollections.observableArrayList();
        subscriber.subscribe(userApiService.getUsers(null, null), users::addAll); // hier entsteht Fehler, weil ids nicht gesetzt?!
        users.addListener((ListChangeListener<? super UserResponseDTO>) observable -> loadMapsForUsers(users));
    }

    protected void createWS() {
        subscriber.subscribe(eventListener.listen(MAPS + ".*." + CREATED, MapTemplateResponseDTO.class),
                event -> {
                    mapTList.add(event.data());
                    if (event.data().name().toLowerCase().contains(filterTextField.getText().toLowerCase().trim())) {
                        mapTListShown.add(event.data());
                    }
                    sortList();
                }
        );
        subscriber.subscribe(eventListener.listen(MAPS + ".*." + UPDATED, MapTemplateResponseDTO.class),
                event -> {
                    for (int i = 0; i < mapTList.size(); i++) {
                        if (mapTList.get(i)._id().equals(event.data()._id())) {
                            mapTList.set(i, event.data());
                            break;
                        }
                    }
                    if (event.data().name().toLowerCase().contains(filterTextField.getText().toLowerCase().trim())) {
                        for (int i = 0; i < mapTListShown.size(); i++) {
                            if (mapTListShown.get(i)._id().equals(event.data()._id())) {
                                boolean needsSort = !mapTListShown.get(i).name().equals(event.data().name());

                                mapTListShown.set(i, event.data());

                                if (needsSort) {
                                    sortList();
                                }
                                break;
                            }
                        }
                    }
                }
        );
        subscriber.subscribe(eventListener.listen(MAPS + ".*." + DELETED, MapTemplateResponseDTO.class),
                event -> {
                    mapTList.removeIf(template -> event.data()._id().equals(template._id()));
                    mapTListShown.removeIf(template -> event.data()._id().equals(template._id()));
                }
        );
    }
}
