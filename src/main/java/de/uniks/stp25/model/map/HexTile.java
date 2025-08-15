package de.uniks.stp25.model.map;

import de.uniks.stp25.Main;
import de.uniks.stp25.model.dto.rx.TileResponseDTO;
import de.uniks.stp25.model.dto.tx.TileTemplateDTO;
import de.uniks.stp25.service.MapEditorService;
import de.uniks.stp25.util.NotificationHelper;
import javafx.geometry.Pos;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;

import java.util.Objects;

public class HexTile extends StackPane {
    private boolean isEmpty = false;
    double coinScaleFactor = 0.5;
    private final ImageView tileView = new ImageView();
    private final ImageView resourceView = new ImageView();
    private final ImageView numberView = new ImageView();
    public HexTile(TileResponseDTO tile, double r) {
        String type = tile.type();
        Polygon hexagon = createHexagon(r);
        Image tileImage = new Image(Objects.requireNonNull(
                Main.class.getResource("images/tiles/" + type + ".png")).toExternalForm()
        );
        tileView.setImage(tileImage);
        tileView.setFitWidth(2 * r);
        tileView.setFitHeight(2 * r);
        tileView.setClip(hexagon);

        StackPane hex = new StackPane(tileView);
        getChildren().add(hex); // <--- Kachel immer zuerst hinzufügen

        // Versuche, den numberToken in eine Zahl umzuwandeln

        int numberToken = Integer.parseInt(tile.numberToken()); // <--- Hier wird der String zur Zahl
        if (numberToken != 7) {
            Image numberImage = new Image(Objects.requireNonNull(
                    Main.class.getResource("images/InGame/coins/coin" + numberToken + ".png")).toExternalForm()
            );
            ImageView numberView = new ImageView(numberImage);
            numberView.setSmooth(false);
            numberView.setPreserveRatio(true);
            numberView.setFitWidth(2 * r * coinScaleFactor);
            numberView.setFitHeight(2 * r * coinScaleFactor);
            getChildren().add(numberView); // <--- Zahlen-Bild darüber legen
        }

        // Dieser Fehler passiert bei "random". Wir tun nichts, was korrekt ist.
        // Es wird einfach keine Zahl angezeigt.


        setPrefSize(2 * r, 2 * r);
        setAlignment(Pos.CENTER);
        setTranslateX(-r);
        setTranslateY(-r);
    }
    public HexTile(TileTemplateDTO tile, double r, MapEditorService mapEditorService, NotificationHelper notificationHelper) {
        Polygon hexagon = createHexagon(r);

        if (mapEditorService != null) {
            hexagon.setFill(Color.TRANSPARENT);
            hexagon.setStroke(Color.BLACK);
            hexagon.setStrokeWidth(1);
            isEmpty = true;

            setOnMousePressed(event -> {
                String newType = mapEditorService.getCurrentType();
                String newHarbor = mapEditorService.getCurrentHarbor();
                String coin = mapEditorService.getCoin();
                String specificHarborType = mapEditorService.getSpecificHarborType();
                if (mapEditorService.getIsEraserSelected() && !isEmpty) {
                    mapEditorService.removeTile(tile);
                    tileView.setImage(null);
                    resourceView.setImage(null);
                    numberView.setImage(null);
                    getChildren().remove(resourceView);
                    getChildren().remove(tileView);
                    getChildren().remove(numberView);
                    hexagon.setFill(Color.TRANSPARENT);
                    hexagon.setStroke(Color.BLACK);
                    hexagon.setStrokeWidth(1);
                    getChildren().add(hexagon);
                    isEmpty = true;
                    mapEditorService.setIsEraserSelected(false);
                    mapEditorService.setCurrentCoin("invalid");
                    mapEditorService.setCurrentHarbor("invalid");
                    mapEditorService.setCurrentType("invalid");
                    return;
                }
                if (mapEditorService.getIsEraserSelected()) return;
                if (event.isPrimaryButtonDown() && !(
                        (coin.equals("invalid") && newType.equals("invalid") && !newHarbor.equals("invalid")) ||
                        (!coin.equals("invalid") && !newType.equals("invalid") && newHarbor.equals("invalid"))
                )) {
                    notificationHelper.showInfo("Tile and Number or a Harbor have to be selected");
                } else if (event.isPrimaryButtonDown()) {
                    int side = mapEditorService.getSide();
                    isEmpty = false;
                    if (newHarbor.equals("harborSpecific")) {
                        setSpecificHarbor(specificHarborType, side + "", r, mapEditorService, tile, false);
                    } else if (newHarbor.equals("harborNormal")) {
                        setNormalHarbor(side + "", r, mapEditorService, tile, false);
                    } else {
                        setTile(newType, coin, r, mapEditorService, tile, false);
                    }
                }
            });

            getChildren().add(hexagon);
        }
        setPrefSize(2 * r, 2 * r);
        setAlignment(Pos.CENTER);
        setTranslateX(-r);
        setTranslateY(-r);

        if (!tile.type().equals("build") && (tile.type().equals("1") || tile.type().equals("3") || tile.type().equals("5") || tile.type().equals("7") || tile.type().equals("9") || tile.type().equals("11"))) {
            if (tile.numberToken()==null || tile.numberToken().equals("random")) {
                setNormalHarbor(tile.type(), r, mapEditorService, tile, true);
            } else {
                setSpecificHarbor(tile.numberToken(), tile.type(), r, mapEditorService, tile, true);
            }
            isEmpty = false;
        } else if (!tile.type().equals("build")) {
            setTile(tile.type(), tile.numberToken(), r, mapEditorService, tile, true);
            isEmpty = false;
        }
    }

    private void setSpecificHarbor(String type, String side, double r, MapEditorService mapEditorService, TileTemplateDTO tile, boolean isMapLoading) {
        Image newImage = new Image(Objects.requireNonNull(
                Main.class.getResource("images/harbor/New_Harbor_Images/Harbor_Specific_" + side + ".png")).toExternalForm()
        );
        tileView.setImage(newImage);

        tileView.setClip(createHexagon(r));
        tileView.setFitWidth(2 * r);
        tileView.setFitHeight(2 * r);

        getChildren().clear();
        StackPane hex = new StackPane(tileView);
        getChildren().add(hex);
        Image resourceImage = new Image(Objects.requireNonNull(
                Main.class.getResource("images/InGame/Handkarten/" + type + ".png")).toExternalForm()
        );
        resourceView.setImage(resourceImage);
        resourceView.setFitWidth(1.5 * r * coinScaleFactor);
        resourceView.setFitHeight(1.5 * r * coinScaleFactor);
        resourceView.setSmooth(false);
        resourceView.setPreserveRatio(true);
        resourceView.setTranslateY(20);
        getChildren().add(resourceView);
        mapEditorService.applyTypeToHarbor(tile, isMapLoading);
    }

    private void setNormalHarbor(String side, double r, MapEditorService mapEditorService, TileTemplateDTO tile, boolean isMapLoading) {
        Image newImage = new Image(Objects.requireNonNull(
                Main.class.getResource("images/harbor/New_Harbor_Images/Harbor_Normal_" + side + ".png")).toExternalForm()
        );
        tileView.setImage(newImage);

        tileView.setClip(createHexagon(r));
        tileView.setFitWidth(2 * r);
        tileView.setFitHeight(2 * r);

        getChildren().clear();
        StackPane hex = new StackPane(tileView);
        getChildren().add(hex);
        mapEditorService.applyTypeToHarbor(tile, isMapLoading);
    }

    private void setTile(String newType, String coin, double r, MapEditorService mapEditorService, TileTemplateDTO tile, boolean isMapLoading) {
        Image newImage = new Image(Objects.requireNonNull(
                Main.class.getResource("images/tiles/" + newType + ".png")).toExternalForm()
        );
        tileView.setImage(newImage);

        tileView.setClip(createHexagon(r));
        tileView.setFitWidth(2 * r);
        tileView.setFitHeight(2 * r);

        getChildren().clear();
        StackPane hex = new StackPane(tileView);
        getChildren().add(hex);

        if (!coin.equals("7") && !newType.equals("desert")) {
            Image numberImage = new Image(Objects.requireNonNull(
                    Main.class.getResource("images/InGame/coins/coin" + coin + ".png")).toExternalForm()
            );
            numberView.setImage(numberImage);
            numberView.setFitWidth(2 * r * coinScaleFactor);
            numberView.setFitHeight(2 * r * coinScaleFactor);
            numberView.setSmooth(false);
            numberView.setPreserveRatio(true);
            getChildren().add(numberView);
        }
        mapEditorService.applyTypeToTile(tile, isMapLoading);
    }


    private Polygon createHexagon(double r) {
        Polygon hexagon = new Polygon();
        for (int i = 0; i < 6; i++) {
            double angle = Math.toRadians(60 * i - 30);
            double x = r + r * Math.cos(angle);
            double y = r + r * Math.sin(angle);
            hexagon.getPoints().addAll(x, y);
        }
        return hexagon;
    }
}
