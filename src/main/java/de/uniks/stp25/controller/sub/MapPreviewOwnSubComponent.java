package de.uniks.stp25.controller.sub;

import de.uniks.stp25.model.dto.rx.MapTemplateResponseDTO;
import jakarta.inject.Inject;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import org.fulib.fx.annotation.controller.Component;
import org.jetbrains.annotations.NotNull;

@Component(view = "MapPreviewOwnComponent.fxml")
public class MapPreviewOwnSubComponent extends MapPreviewBaseSubComponent {
    @FXML
    Label descriptionLabel;

    @Inject
    public MapPreviewOwnSubComponent() {
    }

    @Override
    public void setItem(@NotNull MapTemplateResponseDTO mapTemplateResponseDTO) {
        this.mapTemplateResponseDTO = mapTemplateResponseDTO;
        nameLabel.setText(mapTemplateResponseDTO.name());
        descriptionLabel.setText(mapTemplateResponseDTO.description());
    }
}
