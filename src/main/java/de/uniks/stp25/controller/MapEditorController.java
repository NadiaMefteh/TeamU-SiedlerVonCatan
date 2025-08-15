package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.Main;
import de.uniks.stp25.controller.sub.*;
import de.uniks.stp25.controller.sub.map.ChooseHarborController;
import de.uniks.stp25.model.dto.rx.MapTemplateResponseDTO;
import de.uniks.stp25.model.dto.tx.TileTemplateDTO;
import de.uniks.stp25.model.dto.tx.UpdateMapTemplateDTO;
import de.uniks.stp25.model.map.HexTile;
import de.uniks.stp25.network.REST.MapTemplatesApiService;
import de.uniks.stp25.service.GraphService;
import de.uniks.stp25.service.MapEditorService;

import de.uniks.stp25.util.NotificationHelper;
import jakarta.inject.Inject;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Point2D;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import org.fulib.fx.annotation.controller.Controller;
import org.fulib.fx.annotation.controller.Title;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Provider;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;



@Title("MapEditor")
@Controller
public class MapEditorController extends BaseController{
    @FXML
    public StackPane rootStackPane;
    @FXML
    public HBox topHBox;
    @FXML
    public HBox musicControllerBox;
    @FXML
    public AnchorPane mapPane;
    @FXML
    public Pane tileContainer;
    @FXML
    public ScrollPane scrollPane;
    @FXML
    public HBox coinHBox;
    @FXML
    public HBox saveScreenBox;
    @FXML
    public HBox harborHBox;
    @FXML
    public Button predefinedTilesButton;
    @FXML
    public Button randomTilesButton;
    @FXML
    public Button predefinedNumersButton;
    @FXML
    public Button randomNumbersButton;
    @FXML
    public Button predefinedHarborsButton;
    @FXML
    public Button randomHarborsButton;
    @FXML
    public ImageView olivewoodView;
    @FXML
    public ImageView peacockView;
    @FXML
    public ImageView travertineView;
    @FXML
    public ImageView emmerView;
    @FXML
    public ImageView desertView;
    @FXML
    public ImageView copperOreView;
    @FXML
    public HBox eraserBox;

    private ChangeListener<Number> widthListener;
    private ChangeListener<Number> heightListener;
    private ImageView backgroundView;
    @Param("mapID")
    String mapID;
    @Param("formMapSelection")
    boolean formMapSelection;
    MapTemplateResponseDTO mapToLoad;
    @Inject
    MusicController musicController;
    @Inject
    MapEditorService mapEditorService;
    @Inject
    GraphService graphService;
    @Inject
    MapTemplatesApiService mapTemplatesApiService;
    @Inject
    NotificationHelper notificationHelper;
    @Inject
    Provider<SaveMapController> saveMapControllerProvider;
    @Inject
    Provider<ChooseHarborController> chooseHarborControllerProvider;
    private final List<ImageView> tilesViews = new ArrayList<>();
    private final List<ImageView> numberViews = new ArrayList<>();
    private final List<ImageView> harborViews = new ArrayList<>();
    private boolean randomHarborClicked = false;
    private ChangeListener<Boolean> eraserListener;

    @Inject
    public MapEditorController(App app, Subscriber subscriber) {
        super(app, subscriber);
    }

    @OnRender
    public void render() {
        setBackground();
        musicControllerBox.getChildren().add(app.initAndRender(musicController));
        subscriber.subscribe(
                mapTemplatesApiService.getMapTemplateById(this.mapID),
                response -> {
                    this.mapToLoad = response;
                }
                ,error -> notificationHelper.showInfo("Couldn't load map")
        );
        eraserListener = (obs, oldVal, newVal) -> {
            eraserBox.setStyle(newVal ? "-fx-background-color: rgba(255, 255, 255, 0.5); -fx-background-radius: 20; -fx-border-color:#333; -fx-border-width: 3; -fx-border-radius: 20;" : "-fx-background-color: rgba(255, 255, 255, 0.5); -fx-background-radius: 20;");
        };
        mapEditorService.isEraserSelectedProperty().addListener(eraserListener);
        for (int i = 2; i <= 12; i++) {
            if (i == 7) continue;
            Image numberImage = new Image(Objects.requireNonNull(
                    Main.class.getResource("images/InGame/coins/coin" + i + ".png")).toExternalForm()
            );
            ImageView coinView = new ImageView(numberImage);
            coinView.setFitWidth(70);
            coinView.setFitHeight(70);
            coinView.setOpacity(0.3);
            coinView.setPreserveRatio(true);
            numberViews.add(coinView);
            final int coinValue = i;
            coinView.setOnMouseClicked(event -> {
                disableCoinViews();
                disableHarborViews();
                coinView.setOpacity(1.0);
                mapEditorService.setCurrentCoin(String.valueOf(coinValue));
            });
            coinHBox.getChildren().add(coinView);
        }
        for (int i = 1; i <= 11; i += 2) {
            Image harborImage = new Image(Objects.requireNonNull(
                    Main.class.getResource("images/harbor/New_Harbor_Images/Harbor_Specific_" + i + ".png")).toExternalForm()
            );
            ImageView harborView = new ImageView(harborImage);
            harborView.setFitWidth(65);
            harborView.setFitHeight(65);
            harborView.setOpacity(0.3);
            harborView.setPreserveRatio(true);
            harborViews.add(harborView);

            final int side = i;
            harborView.setOnMouseClicked(event -> {
                disableHarborViews();
                disableTileViews();
                disableCoinViews();
                harborView.setOpacity(1.0);
                if (!randomHarborClicked) {
                    saveScreenBox.getChildren().add(app.initAndRender(chooseHarborControllerProvider.get(), Map.of("saveScreenBox", saveScreenBox)));
                    saveScreenBox.setMouseTransparent(false);
                }
                randomHarborClicked = false;
                mapEditorService.setCurrentHarbor("harborSpecific");
                mapEditorService.setCurrentHarborSide(side);
            });
            harborHBox.getChildren().add(harborView);
        }
        for (int i = 1; i <= 11; i += 2) {
            Image harborImage = new Image(Objects.requireNonNull(
                    Main.class.getResource("images/harbor/New_Harbor_Images/Harbor_Normal_" + i + ".png")).toExternalForm()
            );
            ImageView harborView = new ImageView(harborImage);
            harborView.setFitWidth(65);
            harborView.setFitHeight(65);
            harborView.setOpacity(0.3);
            harborView.setPreserveRatio(true);
            harborViews.add(harborView);

            final int side = i;
            harborView.setOnMouseClicked(event -> {
                disableHarborViews();
                disableTileViews();
                disableCoinViews();
                harborView.setOpacity(1.0);
                mapEditorService.setCurrentHarbor("harborNormal");
                mapEditorService.setCurrentHarborSide(side);
            });
            harborHBox.getChildren().add(harborView);
        }
        disableCoinViews();
        disableTileViews();
        disableHarborViews();

        Platform.runLater(() -> {
            displayMap();
            scrollPane.setStyle("-fx-background: #d8d2bb; -fx-background-color: #d8d2bb;");
            mapEditorService.setCurrentHarbor("invalid");
            mapEditorService.setCurrentType("invalid");
            mapEditorService.setCurrentCoin("invalid");
        });
    }
    private void displayMap() {
        int radius = 15;
        List<TileTemplateDTO> tiles = mapEditorService.getTiles(radius, mapToLoad);
        int tileSize = 55;
        tileContainer.getChildren().clear();
        double minX = Double.MAX_VALUE, maxX = Double.MIN_VALUE;
        double minY = Double.MAX_VALUE, maxY = Double.MIN_VALUE;

        for (TileTemplateDTO tile : tiles) {
            Point2D pos = cubeToPixel(tile.x(), tile.z(), tileSize);
            minX = Math.min(minX, pos.getX());
            maxX = Math.max(maxX, pos.getX());
            minY = Math.min(minY, pos.getY());
            maxY = Math.max(maxY, pos.getY());
        }
        double mapWidth = maxX - minX;
        double mapHeight = maxY - minY;
        double centerOffsetX = (tileContainer.getPrefWidth() - mapWidth) / 2.0;
        double centerOffsetY = (tileContainer.getPrefHeight() - mapHeight) / 2.0;
        for (TileTemplateDTO tile : tiles) {
            HexTile hexTile = new HexTile(tile, tileSize, mapEditorService, notificationHelper);
            Point2D pos = cubeToPixel(tile.x(), tile.z(), tileSize);
            double layoutX = (pos.getX() - minX) + centerOffsetX;
            double layoutY = (pos.getY() - minY) + centerOffsetY;
            hexTile.setLayoutX(layoutX);
            hexTile.setLayoutY(layoutY);
            tileContainer.getChildren().add(hexTile);
        }
        tilesViews.add(olivewoodView);
        tilesViews.add(peacockView);
        tilesViews.add(emmerView);
        tilesViews.add(copperOreView);
        tilesViews.add(desertView);
        tilesViews.add(travertineView);
        Platform.runLater(() -> {
            scrollPane.setHvalue(0.5);
            scrollPane.setVvalue(0.5);
        });
    }
    public Point2D cubeToPixel(int x, int z, int tileSize) {
        double width = Math.sqrt(3) * tileSize;
        double height = 2 * tileSize;
        double xPos = width * (x + z / 2.0);
        double yPos = height * (3.0 / 4.0) * z;
        return new Point2D(xPos, yPos);
    }
    private void setBackground() {
        backgroundView = new ImageView(
                new Image(Objects.requireNonNull(Main.class.getResource("images/MapEditor/mapEditorBackground.png")).toExternalForm())
        );
        backgroundView.setPreserveRatio(false);
        backgroundView.setFitWidth(rootStackPane.getWidth());
        backgroundView.setFitHeight(rootStackPane.getHeight());
        widthListener = (obs, oldVal, newVal) -> backgroundView.setFitWidth(newVal.doubleValue());
        heightListener = (obs, oldVal, newVal) -> backgroundView.setFitHeight(newVal.doubleValue());
        rootStackPane.widthProperty().addListener(widthListener);
        rootStackPane.heightProperty().addListener(heightListener);
        rootStackPane.getChildren().add(0, backgroundView);
    }

    public void onOptionsClick() {
        musicControllerBox.setVisible(!musicControllerBox.isVisible());
    }
    public void onSaveMap(ActionEvent actionEvent) {
        subscriber.subscribe(
                mapTemplatesApiService.updateMapTemplate(this.mapID, new UpdateMapTemplateDTO(null, null, null, mapEditorService.getEditedTiles(), mapEditorService.getEditedHarborsCorrected())),
                response -> Platform.runLater(() -> {
                    notificationHelper.showInfo("Map saved");
                    mapEditorService.emptyTiles();
                    app.show("/mapEditorLobby");
                })
                ,error -> notificationHelper.showInfo("Map can't be saved, Check for legal placement")
        );
    }

    public void onCancel(ActionEvent actionEvent) {
        saveScreenBox.getChildren().add(app.initAndRender(saveMapControllerProvider.get(), Map.of(
                "mapID", mapID,
                "map", new UpdateMapTemplateDTO(null, null, null, mapEditorService.getEditedTiles(), mapEditorService.getEditedHarborsCorrected()),
                "saveScreenBox", saveScreenBox,
                "formMapSelection", formMapSelection)));
        saveScreenBox.setMouseTransparent(false);
    }
    @OnDestroy
    public void onDestroy() {
        mapEditorService.isEraserSelectedProperty().removeListener(eraserListener);
        subscriber.dispose();
        super.destroy();
        if (widthListener != null) {
            rootStackPane.widthProperty().removeListener(widthListener);
        }
        if (heightListener != null) {
            rootStackPane.heightProperty().removeListener(heightListener);
        }
    }

    public void onOlivewood(MouseEvent mouseEvent) {
        disableTileViews();
        disableHarborViews();
        olivewoodView.setOpacity(1.0);
        mapEditorService.setCurrentType("forest");
    }

    public void onPeacock(MouseEvent mouseEvent) {
        disableTileViews();
        disableHarborViews();
        peacockView.setOpacity(1.0);
        mapEditorService.setCurrentType("pasture");
    }

    public void onTravertine(MouseEvent mouseEvent) {
        disableTileViews();
        disableHarborViews();
        travertineView.setOpacity(1.0);
        mapEditorService.setCurrentType("hills");
    }

    public void onEmmer(MouseEvent mouseEvent) {
        disableTileViews();
        disableHarborViews();
        emmerView.setOpacity(1.0);
        mapEditorService.setCurrentType("fields");
    }

    public void onDesert(MouseEvent mouseEvent) {
        disableTileViews();
        disableHarborViews();
        desertView.setOpacity(1.0);
        mapEditorService.setCurrentType("desert");
    }

    public void onCopperOre(MouseEvent mouseEvent) {
        disableTileViews();
        disableHarborViews();
        copperOreView.setOpacity(1.0);
        mapEditorService.setCurrentType("mountains");
    }

    public void onPredefinedTiles(ActionEvent actionEvent) {
        predefinedTilesButton.setStyle("-fx-border-width: 5; -fx-border-color: #333; -fx-font-size: 14;");
        randomTilesButton.setStyle("");
        predefinedHarborsButton.setStyle("-fx-font-size: 14;");
        randomHarborsButton.setStyle("");
        enableTileViews();
        disableHarborViews();
        mapEditorService.setCurrentType("invalid");
        mapEditorService.setCurrentHarbor("invalid");
        mapEditorService.setIsEraserSelected(false);
    }

    public void onRandomTiles(ActionEvent actionEvent) {
        predefinedHarborsButton.setStyle("-fx-font-size: 14;");
        predefinedTilesButton.setStyle("-fx-font-size: 14;");
        randomTilesButton.setStyle("-fx-border-width: 5; -fx-border-color: #333;");
        randomHarborsButton.setStyle("");
        disableTileViews();
        disableHarborViews();
        mapEditorService.setCurrentType("random");
        mapEditorService.setCurrentHarbor("invalid");
        mapEditorService.setIsEraserSelected(false);
    }

    public void onPredefinedNumbers(ActionEvent actionEvent) {
        predefinedNumersButton.setStyle("-fx-border-width: 5; -fx-border-color: #333; -fx-font-size: 14;");
        randomNumbersButton.setStyle("");
        predefinedHarborsButton.setStyle("-fx-font-size: 14;");
        randomHarborsButton.setStyle("");
        enableCoinViews();
        disableHarborViews();
        mapEditorService.setCurrentCoin("invalid");
        mapEditorService.setCurrentHarbor("invalid");
        mapEditorService.setIsEraserSelected(false);
    }

    public void onRandomNumbers(ActionEvent actionEvent) {
        predefinedHarborsButton.setStyle("-fx-font-size: 14;");
        predefinedNumersButton.setStyle("-fx-font-size: 14;");
        randomNumbersButton.setStyle("-fx-border-width: 5; -fx-border-color: #333;");
        randomHarborsButton.setStyle("");
        disableCoinViews();
        disableHarborViews();
        mapEditorService.setCurrentCoin("random");
        mapEditorService.setCurrentHarbor("invalid");
        mapEditorService.setIsEraserSelected(false);
    }

    public void onPredefinedHarbors(ActionEvent actionEvent) {
        predefinedHarborsButton.setStyle("-fx-border-width: 5; -fx-border-color: #333; -fx-font-size: 14;");
        randomNumbersButton.setStyle("");
        predefinedNumersButton.setStyle("-fx-font-size: 14;");
        randomHarborsButton.setStyle("");
        randomTilesButton.setStyle("");
        predefinedTilesButton.setStyle("-fx-font-size: 14;");
        enableHarborViews();
        disableCoinViews();
        disableTileViews();
        mapEditorService.setCurrentType("invalid");
        mapEditorService.setCurrentHarbor("invalid");
        mapEditorService.setCurrentCoin("invalid");
        mapEditorService.setIsEraserSelected(false);
    }

    public void onRandomHarbors(ActionEvent actionEvent) {
        predefinedHarborsButton.setStyle(" -fx-font-size: 14;");
        randomNumbersButton.setStyle("");
        predefinedNumersButton.setStyle("-fx-font-size: 14;");
        randomHarborsButton.setStyle("-fx-border-width: 5; -fx-border-color: #333;");
        randomTilesButton.setStyle("");
        predefinedTilesButton.setStyle("-fx-font-size: 14;");
        mapEditorService.setRandomHarborType();
        mapEditorService.setCurrentHarbor("harborSpecific");
        disableTileViews();
        disableCoinViews();
        enableHarborViews();
        randomHarborClicked = true;
        mapEditorService.setCurrentType("invalid");
        mapEditorService.setCurrentCoin("invalid");
        mapEditorService.setIsEraserSelected(false);
    }
    public void disableTileViews() {
        for (ImageView tileView : tilesViews) {
            tileView.setOpacity(0.3);
            tileView.setDisable(true);
        }
    }
    public void enableTileViews() {
        for (ImageView tileView : tilesViews) {
            tileView.setOpacity(1.0);
            tileView.setDisable(false);
        }
    }
    public void disableCoinViews() {
        for (ImageView coinView : numberViews) {
            coinView.setOpacity(0.3);
            coinView.setDisable(true);
        }
    }
    public void enableCoinViews() {
        for (ImageView coinView : numberViews) {
            coinView.setOpacity(1.0);
            coinView.setDisable(false);
        }
    }
    public void disableHarborViews() {
        for (ImageView harborView : harborViews) {
            harborView.setOpacity(0.3);
            harborView.setDisable(true);
        }
    }
    public void enableHarborViews() {
        for (ImageView harborView : harborViews) {
            harborView.setOpacity(1.0);
            harborView.setDisable(false);
        }
    }
    public void onEraser(MouseEvent mouseEvent) {
        mapEditorService.setIsEraserSelected(true);
        disableHarborViews();
        disableCoinViews();
        disableTileViews();
        predefinedHarborsButton.setStyle(" -fx-font-size: 14;");
        randomNumbersButton.setStyle("");
        predefinedNumersButton.setStyle("-fx-font-size: 14;");
        randomHarborsButton.setStyle("");
        randomTilesButton.setStyle("");
        predefinedTilesButton.setStyle("-fx-font-size: 14;");
    }
}
