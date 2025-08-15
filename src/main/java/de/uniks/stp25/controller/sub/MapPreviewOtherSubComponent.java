package de.uniks.stp25.controller.sub;

import de.uniks.stp25.model.dto.rx.MapTemplateResponseDTO;
import de.uniks.stp25.network.REST.UserApiService;
import jakarta.inject.Inject;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.param.Param;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

@Component(view = "MapPreviewOtherComponent.fxml")
public class MapPreviewOtherSubComponent extends MapPreviewBaseSubComponent {
    @FXML
    public Label creatorLabel;
    @Inject
    UserApiService userApiService;
    @Param("uIdNameMap")
    Map<String, String> uIdNameMap;

    @Inject
    public MapPreviewOtherSubComponent() {
    }

    @Override
    public void setItem(@NotNull MapTemplateResponseDTO mapTemplateResponseDTO) {
        nameLabel.setText(mapTemplateResponseDTO.name());
        creatorLabel.setText("Loading...");
        subscriber.subscribe(userApiService.getUserByID((mapTemplateResponseDTO.createdBy())),
                userResponseDTO -> {
                    this.mapTemplateResponseDTO = mapTemplateResponseDTO;
                    creatorLabel.setText(userResponseDTO.name());
                    uIdNameMap.put(mapTemplateResponseDTO.createdBy(), userResponseDTO.name());
                },
                throwable -> creatorLabel.setText("failed to load... try reopen the dialog. Error: " + throwable.getMessage()));
    }
}
