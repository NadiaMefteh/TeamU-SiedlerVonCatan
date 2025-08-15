package de.uniks.stp25.controller.sub;

import de.uniks.stp25.App;
import de.uniks.stp25.controller.sub.map.MapController;
import de.uniks.stp25.model.Sprite;
import de.uniks.stp25.model.User;
import de.uniks.stp25.service.InGameService;
import de.uniks.stp25.util.ImageCache;
import de.uniks.stp25.util.ImageCreation;
import de.uniks.stp25.util.NotificationHelper;
import javafx.collections.ObservableMap;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;

import javax.inject.Inject;
import javax.inject.Provider;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import static de.uniks.stp25.util.Constants.*;


@Component(view = "Buildings.fxml")
public class BuildingsController extends StackPane {

    @FXML
    public ImageView cityImage;
    @FXML
    public ImageView settlementImage;
    @FXML
    public ImageView roadImage;
    public StackPane buildingsRoot;

    @Param("mapController")
    MapController mapController;
    @Param("resourceMap")
    ObservableMap<String, Integer> resourceMap;
    @Param("colorMap")
    HashMap<String, String> colorMap;
    @Param("conditionMap")
    HashMap<String, Boolean> conditionMap;
    @Param("hoverFieldContainer")
    HBox hoverFieldContainer;

    @Inject
    Provider<HoverCardController> hoverCardProvider;

    @Inject
    NotificationHelper notificationHelper;
    @Inject
    InGameService inGameService;
    @Inject
    User user;
    @Inject
    App app;

    private ImageView selectedImage;
    boolean resourcesSettlement;
    boolean resourcesCity;
    boolean resourcesRoad;
    private final ArrayList<HoverCardController> hoverCardListCity = new ArrayList<>();
    private final ArrayList<HoverCardController> hoverCardListSettlement = new ArrayList<>();
    private final ArrayList<HoverCardController> hoverCardListRoad = new ArrayList<>();

    @Inject
    public BuildingsController() {
    }

    @OnRender
    public void render() {
        setupClickHandlers();
    }

    public void updateImages() {
        checkResources(SETTLEMENT);
        checkResources(CITY);
        checkResources(ROAD);
    }

    private Image createRoadBarImage(boolean enoughResources) {
        String color = enoughResources ? colorMap.get(user.getUserID()) : Color.GRAY.toString();

        Rectangle bar = new Rectangle(40, 6, Color.valueOf(color));
        bar.setArcWidth(3);
        bar.setArcHeight(3);

        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);

        return bar.snapshot(params, new WritableImage(40, 6));
    }

    private void checkResources(String building) {
        String color = colorMap.get(user.getUserID());
        boolean isFoundingRoad = conditionMap.getOrDefault("isFoundingRoad", false);
        boolean isFoundingSettlement = conditionMap.getOrDefault("isFoundingSettlement", false);
        boolean isTurn = conditionMap.getOrDefault("isTurn", false);
        boolean isRoll = conditionMap.getOrDefault("isRoll", false);

        if (!inGameService.currentActionProperty().get().equals(ACTION_BUILD)) {
            if (!isFoundingRoad && !isFoundingSettlement) {
                settlementImage.setImage(ImageCreation.paintImageInColor(ImageCache.get(Sprite.settlement_lined), Color.GRAY));
                cityImage.setImage(ImageCreation.paintImageInColor(ImageCache.get(Sprite.city), Color.GRAY));
                roadImage.setImage(createRoadBarImage(false));
                return;
            }
        }

        switch (building) {
            case SETTLEMENT -> {
                if (isTurn && !isRoll && (isFoundingSettlement || checkResourcesSettlement())) {
                    settlementImage.setImage(ImageCreation.paintImageInColor(ImageCache.get(Sprite.settlement_lined), Color.valueOf(color)));
                    resourcesSettlement = true;
                } else {
                    settlementImage.setImage(ImageCreation.paintImageInColor(ImageCache.get(Sprite.settlement_lined), Color.GRAY));
                    resourcesSettlement = false;
                }
            }
            case CITY -> {
                if (isTurn && !isRoll && checkResourcesCity()) {
                    cityImage.setImage(ImageCreation.paintImageInColor(ImageCache.get(Sprite.city), Color.valueOf(color)));
                    resourcesCity = true;
                } else {
                    cityImage.setImage(ImageCreation.paintImageInColor(ImageCache.get(Sprite.city), Color.GRAY));
                    resourcesCity = false;
                }
            }
            case ROAD -> {
                if (isTurn && !isRoll && (isFoundingRoad || checkResourcesRoad())) {
                    roadImage.setImage(createRoadBarImage(true));
                    resourcesRoad = true;
                } else {
                    roadImage.setImage(createRoadBarImage(false));
                    resourcesRoad = false;
                }
            }
        }
    }

    private boolean checkResourcesSettlement() {
        return resourceMap.getOrDefault(BRICK, 0) >= 1 && resourceMap.getOrDefault(LUMBER, 0) >= 1 && resourceMap.getOrDefault(WOOL, 0) >= 1 && resourceMap.getOrDefault(GRAIN, 0) >= 1;
    }

    private boolean checkResourcesCity() {
        return resourceMap.getOrDefault(GRAIN, 0) >= 2 && resourceMap.getOrDefault(ORE, 0) >= 3;
    }

    private boolean checkResourcesRoad() {
        return resourceMap.getOrDefault(BRICK, 0) >= 1 && resourceMap.getOrDefault(LUMBER, 0) >= 1;
    }

    private void setupClickHandlers() {
        setupButton(roadImage, () -> mapController.handleRoadButton(""), ROAD);
        setupButton(settlementImage, () -> mapController.handleSettlementButton(), SETTLEMENT);
        setupButton(cityImage, () -> mapController.handleCityButton(), CITY);
    }

    private void setupButton(ImageView image, Runnable action, String type) {
        image.setOnMouseClicked(e -> {
            if (selectedImage != null) {
                removeBorder();
            }
            selectedImage = image;

            boolean enoughResources = switch (type) {
                case ROAD -> resourcesRoad;
                case SETTLEMENT -> resourcesSettlement;
                case CITY -> resourcesCity;
                default -> false;
            };
            Boolean enoughBuildings = inGameService.checkEnoughBuildings(type, notificationHelper);
            setBorder(image, (enoughResources && enoughBuildings));
            if (enoughResources && enoughBuildings) {
                action.run();
            } else if (!enoughResources) {
                createNotification(type);
            }
        });
    }

    private void createNotification(String type) {
        StringBuilder message = new StringBuilder();
        if (conditionMap.getOrDefault("isTurn", false)) {
            message.append("To build a ").append(type).append(" you need the following resources:\n");
            switch (type) {
                case ROAD -> message.append("1 ").append(TRAVERTINE).append(", 1 ").append(OLIVE_WOOD);
                case SETTLEMENT ->
                        message.append("1 ").append(TRAVERTINE).append(", 1 ").append(OLIVE_WOOD).append(", 1 ").append(PEACOCK).append(", 1 ").append(EMMER);
                case CITY -> message.append("2 ").append(EMMER).append(", 3 ").append(COPPER_ORE);
            }
        } else {
            message.append("You are not the current player.");
        }
        notificationHelper.showInfo(String.valueOf(message));
    }

    private void setBorder(ImageView image, boolean enoughResources) {
        String color = enoughResources ? user.getColor() : "#888888";
        image.setStyle("-fx-effect: dropshadow(gaussian, " + color + ", 8, 0.4, 0, 0);");
    }

    public void removeBorder() {
        if (selectedImage != null) {
            selectedImage.setStyle("");
        }
    }

    public boolean isRoadSelected() {
        return selectedImage == roadImage;
    }

    public boolean isSettlementSelected() {
        return selectedImage == settlementImage;
    }

    public boolean isCitySelected() {
        return selectedImage == cityImage;
    }


    private void handleHover(String buildingType, boolean hasResources, ArrayList<HoverCardController> hoverCardList) {
        if (hoverCardList.isEmpty() && inGameService.currentActionProperty().get().equals(ACTION_BUILD) && !hasResources) {
            HoverCardController hoverCardController = hoverCardProvider.get();
            Node hoverCard = app.initAndRender(hoverCardController, Map.of(
                    "resourceMap", resourceMap,
                    "type", buildingType
            ));
            hoverFieldContainer.getChildren().add(hoverCard);
            hoverCardList.add(hoverCardController);
        }
    }
    private void handleHoverExit(ArrayList<HoverCardController> hoverCardList) {
        hoverFieldContainer.getChildren().clear();
        if (!hoverCardList.isEmpty()) {
            hoverCardList.removeFirst(); // Oder remove(0), beides ist ok.
        }
    }

    @FXML
    public void onHoverCity() {
        handleHover(CITY, resourcesCity, hoverCardListCity);
    }

    @FXML
    public void onExitCity() {
        handleHoverExit(hoverCardListCity);
    }

    @FXML
    public void onHoverSettlement() {
        handleHover(SETTLEMENT, resourcesSettlement, hoverCardListSettlement);
    }

    @FXML
    public void onExitSettlement() {
        handleHoverExit(hoverCardListSettlement);
    }

    @FXML
    public void onHoverRoad() {
        handleHover(ROAD, resourcesRoad, hoverCardListRoad);
    }

    @FXML
    public void onExitRoad() {
        handleHoverExit(hoverCardListRoad);
    }

}
