package de.uniks.stp25.controller.sub.map;

import javafx.animation.*;
import javafx.scene.Node;
import javafx.scene.shape.Line;
import javafx.util.Duration;

/// package private. only allowed to be used by the MapController
class MapAnimationController {
    public static void animateCity(Node node) {
        TranslateTransition rise = new TranslateTransition(Duration.millis(300), node);
        rise.setFromY(50);
        rise.setToY(0);
        rise.setInterpolator(Interpolator.EASE_OUT);

        ScaleTransition scale = new ScaleTransition(Duration.millis(500), node);
        scale.setFromX(0.5);
        scale.setFromY(0.5);
        scale.setToX(1.0);
        scale.setToY(1.0);

        FadeTransition fade = new FadeTransition(Duration.millis(500), node);
        fade.setFromValue(0);
        fade.setToValue(1);

        ParallelTransition cityAnimation = new ParallelTransition(scale, fade, rise);
        cityAnimation.play();
    }

    public static void animateBuilding(Node node) {
        TranslateTransition drop = new TranslateTransition(Duration.millis(300), node);
        drop.setFromY(-50);
        drop.setToY(0);
        drop.setInterpolator(Interpolator.EASE_OUT);

        FadeTransition fade = new FadeTransition(Duration.millis(300), node);
        fade.setFromValue(0);
        fade.setToValue(1);

        ParallelTransition parallelTransition = new ParallelTransition(drop, fade);
        parallelTransition.play();
    }

    public static void animateRoad(Line street) {
        ScaleTransition scale = new ScaleTransition(Duration.millis(300), street);
        scale.setFromX(0);
        scale.setToX(1);
        scale.setFromY(0);
        scale.setToY(1);
        scale.setInterpolator(Interpolator.EASE_OUT);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(300), street);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);

        ParallelTransition all = new ParallelTransition(scale, fadeIn);
        all.play();
    }
}
