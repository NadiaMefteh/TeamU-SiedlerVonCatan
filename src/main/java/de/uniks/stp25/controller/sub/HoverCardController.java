package de.uniks.stp25.controller.sub;

import de.uniks.stp25.Main;
import jakarta.inject.Inject;
import javafx.collections.ObservableMap;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import static de.uniks.stp25.util.Constants.*;

@Component(view = "HoverField.fxml")
public class HoverCardController extends StackPane {

    @FXML
    public StackPane hoverCardRoot;
    @FXML
    public Label titleLabel;
    @FXML
    public VBox requiredBox;
    @FXML
    public VBox missingBox;
    @FXML
    public ImageView buildingImage;

    @Param("resourceMap")
    ObservableMap<String, Integer> resourceMap;
    @Param("type")
    String type;

    int resourceCountPfau;
    int resourceCountOlivenholz;
    int resourceCountKupfererz;
    int resourceCountTravertin;
    int resourceCountEmmer;

    private final Map<String, String> resourceToImagePath = new HashMap<>();

    @Inject
    public HoverCardController() {
        resourceToImagePath.put(WOOL,   "/de/uniks/stp25/images/InGame/Handkarten/wool.png");
        resourceToImagePath.put(LUMBER, "/de/uniks/stp25/images/InGame/Handkarten/lumber.png");
        resourceToImagePath.put(ORE,    "/de/uniks/stp25/images/InGame/Handkarten/ore.png");
        resourceToImagePath.put(BRICK,  "/de/uniks/stp25/images/InGame/Handkarten/brick.png");
        resourceToImagePath.put(GRAIN,  "/de/uniks/stp25/images/InGame/Handkarten/grain.png");
    }

    @OnRender
    public void render() {
        // Hintergrundbild bleibt unverändert
        hoverCardRoot.setBackground(new Background(new BackgroundImage(
                new Image(Objects.requireNonNull(Main.class.getResource(
                        "images/InGame/Sonstiges/hover_tafel_blank_heller.png")).toExternalForm()),
                BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER,
                new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, false, true)
        )));

        setRessources();
        requiredBox.getChildren().clear();
        missingBox.getChildren().clear();
        addRequiredResource();
        addMissingResource();
    }

    private void setRessources() {
        resourceCountPfau = resourceMap.getOrDefault(WOOL, 0);
        resourceCountOlivenholz = resourceMap.getOrDefault(LUMBER, 0);
        resourceCountKupfererz = resourceMap.getOrDefault(ORE, 0);
        resourceCountTravertin = resourceMap.getOrDefault(BRICK, 0);
        resourceCountEmmer = resourceMap.getOrDefault(GRAIN, 0);
    }

    private HBox createResourceRow(int count, String resourceKey) {
        String imagePath = resourceToImagePath.get(resourceKey);
        ImageView icon = new ImageView(new Image(Objects.requireNonNull(Main.class.getResource(imagePath)).toExternalForm()));
        icon.setFitWidth(30);
        icon.setFitHeight(30);
        icon.setPreserveRatio(true);

        Label countLabel = new Label(String.valueOf(count));
        countLabel.setStyle("-fx-font-size: 14px; -fx-font-family: 'Cinzel'; -fx-text-fill: saddlebrown;");

        HBox row = new HBox(8, countLabel, icon);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    public void addRequiredResource() {
        switch (type) {
            case CITY -> {
                requiredBox.getChildren().add(createResourceRow(2, GRAIN));
                requiredBox.getChildren().add(createResourceRow(3, ORE));
            }
            case SETTLEMENT -> {
                requiredBox.getChildren().add(createResourceRow(1, WOOL));
                requiredBox.getChildren().add(createResourceRow(1, BRICK));
                requiredBox.getChildren().add(createResourceRow(1, GRAIN));
                requiredBox.getChildren().add(createResourceRow(1, LUMBER));
            }
            case ROAD -> {
                requiredBox.getChildren().add(createResourceRow(1, LUMBER));
                requiredBox.getChildren().add(createResourceRow(1, BRICK));
            }
        }
    }

    public void addMissingResource() {
        missingBox.getChildren().clear();

        switch (type) {
            case CITY -> {
                setTitle("build cities");
                if (2 > resourceCountEmmer) {
                    missingBox.getChildren().add(createResourceRow(2 - resourceCountEmmer, GRAIN));
                }
                if (3 > resourceCountKupfererz) {
                    missingBox.getChildren().add(createResourceRow(3 - resourceCountKupfererz, ORE));
                }
            }
            case SETTLEMENT -> {
                setTitle("build settlement");
                if (1 > resourceCountPfau) {
                    missingBox.getChildren().add(createResourceRow(1 - resourceCountPfau, WOOL));
                }
                if (1 > resourceCountTravertin) {
                    missingBox.getChildren().add(createResourceRow(1 - resourceCountTravertin, BRICK));
                }
                if (1 > resourceCountEmmer) {
                    missingBox.getChildren().add(createResourceRow(1 - resourceCountEmmer, GRAIN));
                }
                if (1 > resourceCountOlivenholz) {
                    missingBox.getChildren().add(createResourceRow(1 - resourceCountOlivenholz, LUMBER));
                }
            }
            case ROAD -> {
                setTitle("build road");
                if (1 > resourceCountOlivenholz) {
                    missingBox.getChildren().add(createResourceRow(1 - resourceCountOlivenholz, LUMBER));
                }
                if (1 > resourceCountTravertin) {
                    missingBox.getChildren().add(createResourceRow(1 - resourceCountTravertin, BRICK));
                }
            }
        }
    }

    public void setTitle(String title) {
        titleLabel.setText(title);
    }
}
