package de.uniks.stp25.controller.sub.map;

import de.uniks.stp25.App;
import de.uniks.stp25.Main;
import de.uniks.stp25.controller.InGameController;
import de.uniks.stp25.controller.sub.HarborConfirmationDialog;
import de.uniks.stp25.controller.sub.HarborTradeSubComponent;
import de.uniks.stp25.model.User;
import de.uniks.stp25.model.dto.rx.HarborResponseDTO;
import de.uniks.stp25.model.map.GraphEdge;
import de.uniks.stp25.service.GraphService;
import de.uniks.stp25.service.InGameService;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;

import java.util.*;
import java.util.function.Consumer;

public class MapHarborController {

    private static final Map<HarborResponseDTO, StackPane> harborViews = new HashMap<>();
    private static final List<Node> activeHarborHighlights = new ArrayList<>();
    private static List<HarborResponseDTO> mapHarbors;

    public static void activateHarborInteraction(
            int tileSize,
            InGameService inGameService,
            App app,
            InGameController inGameController,
            User user,
            HarborConfirmationDialog dialog,
            HarborTradeSubComponent tradeComponent
    ) {
        deactivateHarborInteraction();
        Map<String, List<HarborResponseDTO>> playerHarbors = inGameService.getPlayerHarbors();
        List<HarborResponseDTO> myHarbors = playerHarbors.get(user.getUserID());
        if (myHarbors == null) return;

        for (HarborResponseDTO harbor : myHarbors) {
            if (inGameService.isHarborNewlyBuilt(harbor)) {
                continue;
            }
            StackPane harborStackPane = harborViews.get(harbor);
            if (harborStackPane != null) {
                // Glow-Effekt
                DropShadow glow = new DropShadow();
                glow.setColor(Color.GOLD);
                glow.setRadius(25);
                glow.setSpread(0.65);
                harborStackPane.setEffect(glow);
                String tradeButtonFileName;

                if (harbor.type() == null) {
                    tradeButtonFileName = "TradeButton_.png";
                } else {
                    tradeButtonFileName = "TradeButton_" + harbor.type() + ".png";
                }
                String tradeButtonPath = "/de/uniks/stp25/images/harbor/Trade_Button/" + tradeButtonFileName;
                try {
                    Image tradeButtonImage = new Image(Objects.requireNonNull(Main.class.getResource(tradeButtonPath)).toExternalForm());
                    ImageView tradeButtonView = new ImageView(tradeButtonImage);

                    tradeButtonView.setFitHeight(tileSize);
                    tradeButtonView.setFitWidth(tileSize);
                    tradeButtonView.setUserData("trade_button_overlay");
                    harborStackPane.getChildren().add(tradeButtonView);

                } catch (Exception e) {
                    System.err.println("Error: Trade-button image not found: " + tradeButtonPath);
                }

                harborStackPane.setOnMouseClicked(event -> openTradeWindow(
                        harbor,
                        app,
                        inGameController,
                        tradeComponent,
                        tileSize,
                        inGameService,
                        user,
                        dialog
                ));
                activeHarborHighlights.add(harborStackPane);
            }
        }
    }

    public static void setMapHarbors(List<HarborResponseDTO> harbors) {
        mapHarbors = harbors;
    }

    public static void deactivateHarborInteraction() {
        for (Node view : activeHarborHighlights) {
            if (view instanceof StackPane harborStackPane) {
                harborStackPane.setEffect(null);
                harborStackPane.setOnMouseClicked(null);

                harborStackPane.getChildren().removeIf(child -> "trade_button_overlay".equals(child.getUserData()));
            }
        }
        activeHarborHighlights.clear();
    }

    private static void openTradeWindow(
            HarborResponseDTO harbor,
            App app,
            InGameController inGameController,
            HarborTradeSubComponent tradeComponent,
            int tileSize,
            InGameService inGameService,
            User user,
            HarborConfirmationDialog dialog
    ) {
        deactivateHarborInteraction();
        HBox harborDialogBox = inGameController.harborTradeBox;

        if (harborDialogBox == null) {
            System.err.println("Error: harborTradeBox in InGameController is null!");
            return;
        }
        if (!harborDialogBox.getChildren().isEmpty()) {
            app.destroy(harborDialogBox.getChildren().getFirst());
            harborDialogBox.getChildren().clear();
        }

        if (harbor.type() != null) {
            showConfirmationDialog(harbor, inGameController, dialog, app, tileSize, inGameService, user, tradeComponent);
        } else {
            showTradeUI(harbor, app, inGameController, tradeComponent, tileSize, inGameService, user, dialog);
        }
    }

    private static void showTradeUI(
            HarborResponseDTO harbor,
            App app,
            InGameController inGameController,
            HarborTradeSubComponent tradeComponent,
            int tileSize,
            InGameService inGameService,
            User user,
            HarborConfirmationDialog dialog
    ) {
        HBox harborTradeBox = inGameController.harborTradeBox;
        if (!harborTradeBox.getChildren().isEmpty()) {
            app.destroy(harborTradeBox.getChildren().getFirst());
            harborTradeBox.getChildren().clear();
        }
        harborTradeBox.getChildren().add(app.initAndRender(tradeComponent, Map.of(
                "parent", harborTradeBox,
                "harbor", harbor,
                "onCloseCallback", (Runnable) () -> MapHarborController.activateHarborInteraction(tileSize, inGameService, app, inGameController, user, dialog, tradeComponent)
        )));
        harborTradeBox.setVisible(true);
    }

    private static void showConfirmationDialog(
            HarborResponseDTO harbor,
            InGameController inGameController,
            HarborConfirmationDialog dialog,
            App app,
            int tileSize,
            InGameService inGameService,
            User user,
            HarborTradeSubComponent tradeComponent
    ) {
        HBox harborDialogBox = inGameController.harborTradeBox;

        int tradeRate = 2;

        harborDialogBox.getChildren().add(app.initAndRender(dialog, Map.of(
                "parent", harborDialogBox,
                "harborType", harbor.type(),
                "tradeRate", tradeRate,

                "onConfirmation", (Consumer<Boolean>) (Boolean accepted) -> {
                    if (accepted) {
                        showTradeUI(harbor, app, inGameController, tradeComponent, tileSize, inGameService, user, dialog);
                    } else {
                        activateHarborInteraction(tileSize, inGameService, app, inGameController, user, dialog, tradeComponent);
                    }
                }
        )));
        harborDialogBox.setVisible(true);
    }

    private static void drawHarborImages(
            GraphService graphService,
            Pane tileContainer,
            int tileSize
    ) {
        if (mapHarbors == null || mapHarbors.isEmpty()) {
            return;
        }

        for (HarborResponseDTO harborInfo : mapHarbors) {
            // step1 find the edge of the tile where the harbor is located
            GraphEdge harborEdge = graphService.findEdgeForHarbor(harborInfo, tileContainer);
            if (harborEdge == null) {
                continue;
            }
            // step2: calculate the position
            Point2D p1 = harborEdge.getA().getPosition();
            Point2D p2 = harborEdge.getB().getPosition();
            Point2D edgeCenter = p1.midpoint(p2);

            Point2D tileCenter = graphService.cubeToPixel(harborInfo.x(), harborInfo.z())
                    .add(tileContainer.getWidth() / 2.0, tileContainer.getHeight() / 2.0);
            Point2D directionVector = edgeCenter.subtract(tileCenter).normalize();
            Point2D imagePosition = edgeCenter.add(directionVector.multiply(tileSize * 0.6));


            String harborPrefix;
            String fileName;

            if (harborInfo.type() == null) {
                harborPrefix = "Harbor_Normal_";
            } else {
                harborPrefix = "Harbor_Specific_";
            }

            int sideForImage = getCorrectedHarborSide(harborInfo.side());
            // add side info
            fileName = harborPrefix + sideForImage + ".png";

            // resources direction
            String imagePath = "/de/uniks/stp25/images/harbor/New_Harbor_Images/" + fileName;

            try {
                Image harborImage = new Image(Objects.requireNonNull(Main.class.getResource(imagePath)).toExternalForm());
                ImageView harborView = new ImageView(harborImage);

                double harborSize = 1.8 * tileSize;
                harborView.setFitWidth(harborSize);
                harborView.setFitHeight(harborSize);

                StackPane harborStackPane = new StackPane();
                harborStackPane.getChildren().add(harborView);
                if (harborInfo.type() != null) {
                    String resourceImagePath = "/de/uniks/stp25/images/harbor/Resources/" + harborInfo.type() + ".png";
                    Image resourceImage = new Image(Objects.requireNonNull(Main.class.getResource(resourceImagePath)).toExternalForm());
                    ImageView resourceView = new ImageView(resourceImage);

                    double resourceSize = tileSize * 0.5;
                    resourceView.setFitWidth(resourceSize);
                    resourceView.setFitHeight(resourceSize);
                    resourceView.setOpacity(0.75);

                    harborStackPane.getChildren().add(resourceView);

                    double bottomMargin = harborSize * 0.15;
                    StackPane.setAlignment(resourceView, Pos.BOTTOM_CENTER);
                    StackPane.setMargin(resourceView, new Insets(0, 0, bottomMargin, 0));
                }

                harborStackPane.setLayoutX(imagePosition.getX() - (harborSize / 2));
                harborStackPane.setLayoutY(imagePosition.getY() - (harborSize / 2));


                tileContainer.getChildren().addFirst(harborStackPane);
                harborViews.put(harborInfo, harborStackPane);
            } catch (Exception e) {
                System.err.println("Error: Image of harbor not found '" + imagePath + "'. Exception: " + e.getClass().getSimpleName() + " - " + e.getMessage());
            }
        }
    }

    public static void processHarbors(GraphService graphService, Pane tileContainer, int tileSize) {
        if (mapHarbors == null || mapHarbors.isEmpty()) {
            return;
        }
        graphService.assignHarborsToNode(mapHarbors, tileContainer);
        drawHarborImages(graphService, tileContainer, tileSize);
    }

    private static int getCorrectedHarborSide(int serverSide) {
        return switch (serverSide) {
            case 1 -> 11;
            case 3 -> 1;
            case 5 -> 3;
            case 7 -> 5;
            case 9 -> 7;
            case 11 -> 9;
            default -> {
                System.err.println("Not requested side: " + serverSide);
                yield serverSide;
            }
        };
    }
}
