package de.uniks.stp25.service;

import de.uniks.stp25.model.User;
import de.uniks.stp25.model.dto.rx.TileResponseDTO;
import de.uniks.stp25.model.dto.tx.CreateBuildingDTO;
import de.uniks.stp25.model.dto.tx.CreateMoveDTO;
import de.uniks.stp25.model.map.GraphEdge;
import de.uniks.stp25.model.map.GraphNode;
import de.uniks.stp25.network.REST.PioneersApiService;
import jakarta.inject.Inject;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import okhttp3.ResponseBody;
import org.fulib.fx.controller.Subscriber;
import retrofit2.HttpException;
import retrofit2.Response;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static de.uniks.stp25.util.Constants.*;

public class MapService {
    @Inject
    User user;
    @Inject
    InGameService inGameService;
    @Inject
    GraphService graphService;
    @Inject
    PioneersApiService pioneersApiService;
    @Inject
    BuildingsService buildingsService;

    @Inject
    public MapService(){}

    public void buildGraphFromTiles(List<TileResponseDTO> tiles, Pane tileContainer, int tileSize) {
        for (TileResponseDTO tile : tiles) {
            Point2D center = graphService.cubeToPixel(tile.x(), tile.z()).add((tileContainer.getWidth() / 2.0), (tileContainer.getHeight() / 2.0));
            List<Point2D> corners = new ArrayList<>();
            for (int i = 0; i < 6; i++) {
                double angle_deg = 60 * i - 30;
                double angle_rad = Math.toRadians(angle_deg);
                double x = center.getX() + tileSize * Math.cos(angle_rad);
                double y = center.getY() + tileSize * Math.sin(angle_rad);
                corners.add(new Point2D(x, y));
            }

            for (int i = 0; i < 6; i++) {
                GraphNode a = graphService.getOrCreateNode(corners.get(i));
                GraphNode b = graphService.getOrCreateNode(corners.get((i + 1) % 6));
                a.connect(b, i, tile);
                a.addTouchingTile(tile);
                b.addTouchingTile(tile);

                if (i == 5) {
                    a.setBuildingTileAndSide(tile, 0);
                }
                if (i == 2) {
                    a.setBuildingTileAndSide(tile, 6);
                }
            }
        }
        graphService.assignMissingOceanTiles(tileContainer);
    }

    public void checkEdge(Subscriber subscriber, GraphEdge edge, Set<GraphEdge> drawn, String action, Pane tileContainer, int tileSize, List<Node> currentHighlights) {
        if (edge.getBuildingSide() == -1) {
            edge = graphService.getRightEdge(edge);
        }
        if (edge.getBuildingSide() == -1) {
            edge.getEffectiveBuildingTile(tileContainer);
        }
        if (drawn.contains(edge)) return;
        drawn.add(edge);
        if (!graphService.isValidRoadSpot(edge)) return;
        Point2D a = edge.getA().getPosition();
        Point2D b = edge.getB().getPosition();

        double centerX = (a.getX() + b.getX()) / 2;
        double centerY = (a.getY() + b.getY()) / 2;

        double radius = tileSize * 0.216;
        Circle highlight = new Circle(radius);
        highlight.setLayoutX(centerX);
        highlight.setLayoutY(centerY);
        highlight.setFill(Color.rgb(255, 255, 255, 0.35));
        highlight.setStroke(Color.GRAY);
        highlight.setUserData("highlight-road");
        currentHighlights.add(highlight);

        GraphEdge finalEdge = edge;
        highlight.setOnMouseClicked(e -> finalEdge.toBuildingDTO().ifPresent(dto -> createHighlightClickOn(action, dto, subscriber)));
        tileContainer.getChildren().add(highlight);
    }

    public void createHighlightClickOn(String action, CreateBuildingDTO dto, Subscriber subscriber) {
        action = (action.equals(ACTION_ROBBED)) ? ACTION_BUILD : action;
        CreateMoveDTO move = new CreateMoveDTO(action, null, null, null, null, dto);
        subscriber.subscribe(
                pioneersApiService.createMove(inGameService.getGameID(), move),
                m -> buildingsService.handleResponse(dto),
                error -> {
                    System.err.println("Error dto: " + dto);
                    if (error instanceof HttpException httpException) {
                        Response<?> response = httpException.response();
                        if (response != null && response.errorBody() != null) {
                            try (ResponseBody errorBody = response.errorBody()) {
                                String errorJson = errorBody.string();
                                System.err.println("API Error Response (Code: " + httpException.code() + "):");
                                System.err.println(errorJson);
                            } catch (IOException e) {
                                System.err.println("Fehler beim Lesen des Error-Bodys: " + e.getMessage());
                            }
                        } else {
                            System.err.println("API Error (Code: " + httpException.code() + ") mit leerem Fehler-Body.");
                        }

                    }
                    System.err.println("Error: " + error.getMessage());
                }
        );
    }

    public boolean isNotTurn() {
        if (inGameService.getCurrentPlayerIds().contains(user.getUserID().trim())) {
            return false;
        } else {
            System.out.println("Not the current player.");
            return true;
        }
    }

    public boolean isNotFoundingOrBuild(String type) {
        String action = inGameService.currentActionProperty().get();
        if (type.equals(SETTLEMENT)) {
            if (!(action.equals(ACTION_FOUNDING_SETTLEMENT_1)) && !(action.equals(ACTION_FOUNDING_SETTLEMENT_2)) && !(action.equals(ACTION_BUILD)) && !(action.equals(ACTION_ROBBED))) {
                System.out.println("Not a legal move!");
                return true;
            } else {
                return false;
            }
        } else if (type.equals(ROAD)) {
            if (!(action.equals(ACTION_FOUNDING_ROAD_1)) && !(action.equals(ACTION_FOUNDING_ROAD_2)) && !(action.equals(ACTION_BUILD)) && !(action.equals(ACTION_ROBBED)) && !(action.equals("build-road"))) {
                System.out.println("Not a legal move!");
                System.out.println(action);
                return true;
            } else {
                return false;
            }
        }
        return false;
    }
}
