package de.uniks.stp25.controller.sub.map;

import de.uniks.stp25.Main;
import de.uniks.stp25.model.dto.FieldSelectTargetDTO;
import de.uniks.stp25.model.dto.rx.TileResponseDTO;
import de.uniks.stp25.service.GraphService;
import javafx.animation.Interpolator;
import javafx.animation.TranslateTransition;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;


class MapRobberController {
    private static Point2D currentRobberPosition;
    private static ImageView robber = new ImageView(Objects.requireNonNull(Main.class.getResource("images/InGame/Sonstiges/robber.png")).toExternalForm());

    public static ImageView getRobber() {
        return robber;
    }

    public static void robberHighlight(
            List<TileResponseDTO> tiles,
            Pane tileContainer,
            int tileSize,
            List<Node> currentHighlights,
            GraphService graphService,
            Consumer<TileResponseDTO> onHexSelectedCallback
    ) {
        for (TileResponseDTO tile : tiles) {
            Point2D pos = graphService.cubeToPixel(tile.x(), tile.z()).add((tileContainer.getWidth() / 2.0), (tileContainer.getHeight() / 2.0));

            if (currentRobberPosition != null && currentRobberPosition.getX() == pos.getX() && currentRobberPosition.getY() == pos.getY()) {
                continue;
            }

            double radius = tileSize * 0.6;
            Circle highlight = new Circle(radius, Color.rgb(255, 255, 255, 0.3));
            highlight.setLayoutX(pos.getX());
            highlight.setLayoutY(pos.getY());
            highlight.setStroke(Color.GRAY);
            highlight.setUserData("highlight-robber");

            highlight.setOnMouseClicked(e -> {
                tileContainer.getChildren().removeAll(currentHighlights);
                currentHighlights.clear();

                onHexSelectedCallback.accept(tile);
            });

            tileContainer.getChildren().add(highlight);
            currentHighlights.add(highlight);
        }
    }

    public static void placeRobber(Point2D pos, int tileSize) {
        double scaleFactor = 0.6;

        robber.setFitWidth(2 * tileSize * scaleFactor);
        robber.setFitHeight(2 * tileSize * scaleFactor);
        robber.setLayoutX(pos.getX() - robber.getFitWidth() / 2.0);
        robber.setLayoutY(pos.getY() - robber.getFitHeight() / 2.0);
        currentRobberPosition = pos;
    }

    private static void moveRobber(Point2D to, int tileSize) {
        if (currentRobberPosition != null) {
            TranslateTransition move = new TranslateTransition(Duration.millis(300), robber); // must be inside the if body!!!
            move.setByX(to.getX() - currentRobberPosition.getX());
            move.setByY(to.getY() - currentRobberPosition.getY());
            move.setInterpolator(Interpolator.EASE_BOTH);

            move.play();
        } else {
            robber.setVisible(true);
            placeRobber(to, tileSize); // initial placement of robber if not set, yet. i.e., when no desert
        }
    }

    public static void updateRobber(FieldSelectTargetDTO rob, Pane tileContainer, int tileSize,GraphService graphService) {
        Point2D pos = graphService.cubeToPixel(rob.x(), rob.z()).add((tileContainer.getWidth() / 2.0), (tileContainer.getHeight() / 2.0));
        moveRobber(pos, tileSize);
        currentRobberPosition = pos;
    }

    public static void reset(){
        currentRobberPosition = null;
        robber = new ImageView(Objects.requireNonNull(Main.class.getResource("images/InGame/Sonstiges/robber.png")).toExternalForm());
    }
}
