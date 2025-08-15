package de.uniks.stp25.controller.sub;

import de.uniks.stp25.model.User;
import de.uniks.stp25.model.dto.rx.MapTemplateResponseDTO;
import de.uniks.stp25.network.REST.MapTemplatesApiService;
import jakarta.inject.Inject;
import javafx.scene.input.MouseEvent;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.constructs.listview.ComponentListCell;

import javax.inject.Provider;
import java.util.Comparator;
import java.util.HashMap;

@Component(view = "MapSelectorOwnMaps.fxml")
public class MapSelectorOwnMapsController extends MapSelectorBaseController {
    @Inject
    Provider<MapPreviewOwnSubComponent> mapPreviewSubComponentProvider;
    @Inject
    MapTemplatesApiService mapTemplatesApiService;
    @Inject
    User user;
    private Comparator<MapTemplateResponseDTO> sortAscByDescription, sortDescByDescription;

    @Inject
    public MapSelectorOwnMapsController() {
    }

    @Override
    public void render() {
        super.render();

        sortAscByDescription = (t1, t2) -> t1.description().compareToIgnoreCase(t2.description());
        sortDescByDescription = (t1, t2) -> t2.description().compareToIgnoreCase(t1.description());
        mapsListView.setItems(mapTListShown);
        mapsListView.setCellFactory(param -> new ComponentListCell<>(app,
                mapPreviewSubComponentProvider, new HashMap<>() {{
            put("overlayHBox", overlayHBox);
        }}));
        subscriber.subscribe(mapTemplatesApiService.getMapTemplates(user.getUserID()), this::handleReceivedTemplates);
    }

    @Override
    protected void sortList() {
        mapTListShown.sort((sortAscending ? sortAscByName : sortDescByName));
        if (switchSearchLabel.getText().equals(NAME)) {
            mapTListShown.sort((sortAscending ? sortAscByDescription : sortDescByDescription));
        } else {
            mapTListShown.sort((sortAscending ? sortAscByName : sortDescByName));
        }
    }

    @Override
    protected void toggleSearchLabelText(MouseEvent mouseEvent) {
        final String DESCRIPTION = "Descr.";
        switchSearchLabel.setText(switchSearchLabel.getText().equals(NAME) ? DESCRIPTION : NAME);
    }
}
