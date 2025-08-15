package de.uniks.stp25.controller.sub.map;

import de.uniks.stp25.App;
import de.uniks.stp25.controller.InGameController;
import de.uniks.stp25.controller.sub.BuildingsController;
import de.uniks.stp25.controller.sub.HarborConfirmationDialog;
import de.uniks.stp25.controller.sub.HarborTradeSubComponent;
import de.uniks.stp25.model.GameSettings;
import de.uniks.stp25.model.Sprite;
import de.uniks.stp25.model.User;
import de.uniks.stp25.model.dto.FieldSelectTargetDTO;
import de.uniks.stp25.model.dto.rx.BuildingResponseDTO;
import de.uniks.stp25.model.dto.rx.GameResponseDTO;
import de.uniks.stp25.model.dto.rx.MapResponseDTO;
import de.uniks.stp25.model.dto.rx.TileResponseDTO;
import de.uniks.stp25.model.dto.tx.CreateBuildingDTO;
import de.uniks.stp25.model.dto.tx.CreateMoveDTO;
import de.uniks.stp25.model.map.GraphEdge;
import de.uniks.stp25.model.map.GraphNode;
import de.uniks.stp25.model.map.HexTile;
import de.uniks.stp25.network.REST.PioneersApiService;
import de.uniks.stp25.service.BuildingsService;
import de.uniks.stp25.service.GraphService;
import de.uniks.stp25.service.InGameService;
import de.uniks.stp25.service.MapService;
import de.uniks.stp25.util.ImageCache;
import de.uniks.stp25.util.ImageCreation;
import de.uniks.stp25.util.NotificationHelper;
import javafx.application.Platform;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ChangeListener;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import javax.inject.Provider;
import java.util.*;
import java.util.function.Consumer;

import static de.uniks.stp25.controller.sub.map.MapAnimationController.*;
import static de.uniks.stp25.controller.sub.map.MapHarborController.processHarbors;
import static de.uniks.stp25.controller.sub.map.MapHarborController.setMapHarbors;
import static de.uniks.stp25.controller.sub.map.MapRobberController.getRobber;
import static de.uniks.stp25.controller.sub.map.MapRobberController.placeRobber;
import static de.uniks.stp25.util.Constants.*;

@Component(view = "Map.fxml")
public class MapController extends AnchorPane {
    @FXML
    public Pane tileContainer;
    @FXML
    public AnchorPane mapPane;

    @Inject
    App app;
    @Inject
    PioneersApiService pioneersApiService;
    @Inject
    GraphService graphService;
    @Inject
    BuildingsService buildingsService;
    @Inject
    Subscriber subscriber;
    @Inject
    InGameService inGameService;
    @Inject
    MapService mapService;
    @Inject
    NotificationHelper notificationHelper;
    @Inject
    User user;
    @Inject
    Provider<HarborTradeSubComponent> harborTradeProvider;
    @Inject
    GameSettings gameSettings;
    @Inject
    Provider<HarborConfirmationDialog> harborConfirmationDialogProvider;

    private final List<Node> currentHighlights = new ArrayList<>();
    private final List<Node> buildings = new ArrayList<>();
    private GraphNode lastPlacedSettlementSpot = null;
    private final List<TileResponseDTO> tiles = new ArrayList<>();
    int tileSize;
    double buildingScaleFactor = 0.8;
    double buildingSize;
    double halfSize;

    @Param("buildingsController")
    BuildingsController buildingsController;
    @Param("gameResponseDTO")
    GameResponseDTO game;
    @Param("colorMap")
    HashMap<String, String> colorMap;
    @Param("inGameController")
    InGameController inGameController;

    /*--------------- Listeners: ------------------------------------------------------------------------------------- */
    private final ListChangeListener<BuildingResponseDTO> buildingsChangeListener = this::handleBuildingsChanged;
    private final ChangeListener<Number> mapHeightChangeListener = (observable, oldValue, newValue) -> {
        mapPane.setPrefWidth(newValue.doubleValue());
        scaleMap(newValue.doubleValue(), oldValue.doubleValue());
    };

    /*--------------- :Listeners ------------------------------------------------------------------------------------- */

    @Inject
    public MapController() {
    }

    @OnRender
    public void render() {
        graphService.setMapController(this);
        ObjectProperty<MapResponseDTO> mapResponseDtoObs = new SimpleObjectProperty<>();
        // member doesn't have the information about the map template --> they need to calculate tileSize and radius
        // by using the tiles from the template they can get from the server
        // the host also calculates the tileSize and radius after the information from the server because he cant sent
        // a radius bigger than 10 but maps can have a 15 radius. --> so calculate and set the radius after sending the
        // template to the server --> host can have radius > 10
        subscriber.subscribe(pioneersApiService.getMap(game._id()), mapResponseDtoObs::setValue,
                throwable -> notificationHelper.showError("Could not load map. Please restart the game. " +
                        "Error: " + throwable.getMessage()));
        // use ObjectProperty to avoid nested subscriptions
        mapResponseDtoObs.addListener((observable, oldValue, mapResponseDTO) -> {
            gameSettings.updateGameSettings(mapResponseDTO.tiles());
            renderWithGameSettings();
        });
    }

    private void renderWithGameSettings() {
        graphService.init();
        tileSize = gameSettings.getTileSize();
        buildingSize = tileSize * buildingScaleFactor;
        halfSize = buildingSize / 2.0;
        graphService.setHalfBuildingSize(halfSize);
        if (game == null) {
            System.err.println("MapController: gameResponseDTO not injected");
            return;
        }
        loadMapFromServer(game._id());
        graphService.subscribeToBuildings(inGameService.getGameID(), subscriber);
        graphService.getBuildings().addListener(buildingsChangeListener);
    }

    private void handleBuildingsChanged(ListChangeListener.Change<? extends BuildingResponseDTO> change) {
        while (change.next()) {
            if (change.wasAdded()) {
                for (BuildingResponseDTO added : change.getAddedSubList()) {
                    buildingsService.onBuildingReceived(added);
                    if (added.type().equals(SETTLEMENT) || added.type().equals(CITY)) {
                        addBuilding(added);
                    } else if (added.type().equals(ROAD)) {
                        addRoad(added);
                    }
                }
            }
        }
    }

    private void loadMapFromServer(String gameId) {
        subscriber.subscribe(
                pioneersApiService.getMap(gameId),
                response -> Platform.runLater(() -> {
                    tiles.addAll(response.tiles());
                    setMapHarbors(response.harbors());
                    displayMap(response.tiles());
                    mapService.buildGraphFromTiles(response.tiles(), tileContainer, tileSize);
                    processHarbors(graphService, tileContainer, tileSize);
                }),
                error -> System.err.println("Map Error: " + error.getMessage())
        );
    }

    public double getTileContainerWidth() {
        return tileContainer.getWidth();
    }

    public double getTileContainerHeight() {
        return tileContainer.getHeight();
    }


    private void displayMap(List<TileResponseDTO> tiles) {
        tileContainer.getChildren().clear();
        boolean robber_exists = false;
        for (TileResponseDTO tile : tiles) {
            HexTile hexTile = new HexTile(tile, tileSize);
            Point2D pos = graphService.cubeToPixel(tile.x(), tile.z());
            hexTile.setLayoutX(pos.getX() + (tileContainer.getWidth() / 2.0));
            hexTile.setLayoutY(pos.getY() + (tileContainer.getHeight() / 2.0));
            tileContainer.getChildren().add(hexTile);

            if (tile.type().equals("desert")) {
                robber_exists = true;
                placeRobber(graphService.cubeToPixel(tile.x(), tile.z()).add((tileContainer.getWidth() / 2.0),
                        (tileContainer.getHeight() / 2.0)), tileSize);
            }
        }
        getRobber().setVisible(robber_exists);  // dont show robber if no desert
        tileContainer.getChildren().add(getRobber());
        mapPane.heightProperty().addListener(mapHeightChangeListener);

        if (mapPane.getHeight() > tileContainer.getHeight()) {
            mapPane.setPrefWidth(mapPane.getHeight());
            scaleMap(mapPane.getHeight(), tileContainer.getHeight());
        }
    }

    public void scaleMap(double newValue, double oldValue) {
        double delta = newValue - oldValue;
        double scale = newValue / oldValue;

        tileContainer.setScaleX(tileContainer.getScaleX() * scale);
        tileContainer.setTranslateX(tileContainer.getTranslateX() + delta / 2);

        tileContainer.setScaleY(tileContainer.getScaleY() * scale);
        tileContainer.setTranslateY(tileContainer.getTranslateY() + delta / 2);
    }

    public void handleSettlementButton() {
        if (!buildingsController.isSettlementSelected()) return;
        if (mapService.isNotTurn()) return;
        if (mapService.isNotFoundingOrBuild(SETTLEMENT)) return;

        clearHighlights();
        String action = inGameService.currentActionProperty().get();

        for (GraphNode node : graphService.getNodes()) {
            if (action.equals(ACTION_FOUNDING_SETTLEMENT_1) || action.equals(ACTION_FOUNDING_SETTLEMENT_2)) {
                if (graphService.isNotValidSettlementSpot(node, tileContainer.getChildren().filtered(buildings::contains), true))
                    continue;
            } else {
                if (graphService.isNotValidSettlementSpot(node, tileContainer.getChildren().filtered(buildings::contains), false))
                    continue;
            }
            double highlightOffset = tileSize * 0.25;
            Circle highlight = new Circle(highlightOffset);
            highlight.setLayoutX(node.getPosition().getX());
            highlight.setLayoutY(node.getPosition().getY());
            highlight.setFill(Color.rgb(255, 255, 255, 0.35));
            highlight.setStroke(Color.GRAY);
            highlight.setUserData("highlight-settlement");
            currentHighlights.add(highlight);
            highlight.setOnMouseClicked(e -> node.toBuildingDTO().ifPresent(dto -> mapService.createHighlightClickOn(action, dto, subscriber)));
            tileContainer.getChildren().add(highlight);
        }
    }

    public void handleRoadButton(String devCard) {
        if (!buildingsController.isRoadSelected() && devCard.isEmpty()) return;
        if (mapService.isNotTurn()) return;
        if (mapService.isNotFoundingOrBuild(ROAD)) return;

        clearHighlights();
        String action = inGameService.currentActionProperty().get();
        action = (action.equals(ACTION_ROBBED)) ? ACTION_BUILD : action;

        Set<GraphEdge> drawn = new HashSet<>();
        if (action.equals(ACTION_FOUNDING_ROAD_1) || action.equals(ACTION_FOUNDING_ROAD_2)) {
            for (GraphEdge edge : lastPlacedSettlementSpot.getEdges()) {
                mapService.checkEdge(subscriber, edge, drawn, action, tileContainer, tileSize, currentHighlights);
            }
        } else {
            for (GraphNode node : graphService.getNodes()) {
                for (GraphEdge edge : node.getEdges()) {
                    mapService.checkEdge(subscriber, edge, drawn, action, tileContainer, tileSize, currentHighlights);
                }
            }
        }
    }

    public void handleCityButton() {
        if (!buildingsController.isCitySelected()) return;
        if (inGameService.isNotCurrentPlayer() || inGameService.isInvalidAction(inGameService.currentActionProperty().get(), List.of(ACTION_BUILD, ACTION_ROBBED)))
            return;
        clearHighlights();
        List<Node> childrenCopy = new ArrayList<>(tileContainer.getChildren());
        for (Node n : childrenCopy) {
            String settlement = SETTLEMENT + user.getUserID();
            if (n instanceof ImageView iv && settlement.equals(iv.getUserData())) {
                double radius = tileSize * 0.42;
                Circle highlight = getCityHighlight(iv, radius);
                tileContainer.getChildren().add(highlight);
                currentHighlights.add(highlight);
            }
        }
    }

    private Circle getCityHighlight(ImageView iv, double radius) {
        Point2D pos = new Point2D(iv.getLayoutX() + radius, iv.getLayoutY() + radius);

        Circle highlight = new Circle(radius, Color.rgb(255, 255, 255, 0.3));
        highlight.setLayoutX(pos.getX());
        highlight.setLayoutY(pos.getY());
        highlight.setStroke(Color.GRAY);
        highlight.setUserData("highlight-city");

        highlight.setOnMouseClicked(e -> {
            CreateBuildingDTO dto = graphService.getCityDTO(pos);
            CreateMoveDTO move = new CreateMoveDTO(ACTION_BUILD, null, null, null, null, dto);
            subscriber.subscribe(
                    pioneersApiService.createMove(inGameService.getGameID(), move),
                    m -> {
                        tileContainer.getChildren().remove(iv);
                        HashMap<String, Integer> buildings = inGameService.getPlayer().getRemainingBuildings();
                        buildings.computeIfPresent(dto.type(), (k, v) -> v - 1);
                        buildings.computeIfPresent(SETTLEMENT, (k, v) -> v + 1);
                        inGameService.getPlayer().setRemainingBuildings(buildings);
                    }, error -> System.err.println("Error: " + error.getMessage())
            );
        });
        return highlight;
    }

    public void addBuilding(BuildingResponseDTO dto) {
        Platform.runLater(() -> {
            Point2D pos = graphService.getCornerPosition(dto.x(), dto.z(), dto.side()).add((tileContainer.getWidth() / 2.0), (tileContainer.getHeight() / 2.0));
            GraphNode node = graphService.getOrCreateNode(pos);
            if (dto.type().equals(CITY)) {
                for (Node existingNode : new ArrayList<>(tileContainer.getChildren())) {
                    if (existingNode instanceof ImageView existingView) {
                        double dx = existingView.getLayoutX() - (pos.getX() - halfSize);
                        double dy = existingView.getLayoutY() - (pos.getY() - halfSize);
                        if (Math.abs(dx) < 3 && Math.abs(dy) < 3) {
                            tileContainer.getChildren().remove(existingView);
                            break;
                        }
                    }
                }
            }

            if (dto.type().equals(SETTLEMENT) || dto.type().equals(CITY)) {
                inGameService.checkForHarborUnlock(dto);
            }
            ImageView buildingView = new ImageView();
            if (dto.type().equals(SETTLEMENT)) {
                buildingView.setImage(ImageCreation.paintImageInColor(ImageCache.get(Sprite.settlement_lined), Color.valueOf(colorMap.get(dto.owner()))));
            } else {
                buildingView.setImage(ImageCreation.paintImageInColor(ImageCache.get(Sprite.city), Color.valueOf(colorMap.get(dto.owner()))));
                animateBuilding(buildingView);
            }
            buildingView.setFitWidth(buildingSize);
            buildingView.setFitHeight(buildingSize);
            buildingView.setPreserveRatio(true);
            buildingView.setLayoutX(pos.getX() - halfSize);
            buildingView.setLayoutY(pos.getY() - halfSize);
            buildingView.setUserData(dto.type().toLowerCase() + dto.owner());
            tileContainer.getChildren().add(buildingView);
            buildings.add(buildingView);
            if (dto.owner().equals(user.getUserID())) {
                graphService.markOwnNodeOccupied(node);
            } else {
                graphService.markNodeOccupied(node, dto.owner());
            }
            if (dto.type().equals(CITY)) {
                animateCity(buildingView);
            } else {
                animateBuilding(buildingView);
            }
            buildingsController.removeBorder();
            tileContainer.getChildren().removeIf(node1 -> "highlight-settlement".equals(node1.getUserData()));
            tileContainer.getChildren().removeIf(node2 -> "highlight-city".equals(node2.getUserData()));
            if (dto.type().equals(SETTLEMENT)) {
                lastPlacedSettlementSpot = node;
            }
        });
    }

    public void addRoad(BuildingResponseDTO dto) {
        Platform.runLater(() -> {
            GraphEdge edge = graphService.getEdgePosition(dto.x(), dto.z(), dto.side(), tileContainer);
            if (edge == null) {
                System.err.println("Edge could not be determined from server data!");
                return;
            }
            Line street = new Line(edge.getA().getPosition().getX(), edge.getA().getPosition().getY(), edge.getB().getPosition().getX(), edge.getB().getPosition().getY());
            street.setStroke(Color.valueOf(colorMap.get(dto.owner())));
            street.setStrokeWidth(6);
            street.setUserData(ROAD + dto.owner());

            // Setze Straße initial unsichtbar
            street.setOpacity(0);

            tileContainer.getChildren().addFirst(street);
            buildings.add(street);

            animateRoad(street);

            tileContainer.getChildren().removeIf(n -> "highlight-road".equals(n.getUserData()));
            graphService.markEdgeOccupied(edge);
            if (dto.owner().equals(user.getUserID())) {
                graphService.markOwnEdgeOccupied(edge);
            }
            buildingsController.removeBorder();
        });
    }

    public void clearHighlights() {
        tileContainer.getChildren().removeAll(currentHighlights);
        currentHighlights.clear();
    }

    @OnDestroy
    public void onDestroy() {
        subscriber.dispose();
        MapRobberController.reset();
        graphService.getBuildings().removeListener(buildingsChangeListener);
        mapPane.heightProperty().removeListener(mapHeightChangeListener);
    }

    public void activateHarborInteraction() {
        MapHarborController.activateHarborInteraction(
                tileSize,
                inGameService,
                app,
                inGameController,
                user,
                harborConfirmationDialogProvider.get(),
                harborTradeProvider.get());
    }

    public void updateRobber(FieldSelectTargetDTO rob) {
        MapRobberController.updateRobber(rob, tileContainer, tileSize, graphService);
    }

    public void robberHighlight(Consumer<TileResponseDTO> onHexSelectedCallback) {
        MapRobberController.robberHighlight(
                tiles,
                tileContainer,
                tileSize,
                currentHighlights,
                graphService,
                onHexSelectedCallback
        );
    }

    public void deactivateHarborInteraction() {
        MapHarborController.deactivateHarborInteraction();
    }

    public GraphService getGraphService() {
        return this.graphService;
    }
}
