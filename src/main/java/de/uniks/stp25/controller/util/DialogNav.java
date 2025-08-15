package de.uniks.stp25.controller.util;

import de.uniks.stp25.App;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public class DialogNav {
    public static void showDialog(Node hookInNode, Node component, Map<String, Object> params, App app) {
        if (hookInNode == null) {
            System.out.println("Trade dialog VBox is not available (likely spectator mode). Skipping dialog.");
            return;
        }
        destroyDialog(hookInNode, app);

        if (params == null) {
            destroyDialog(hookInNode, app).add(app.initAndRender(component));
        } else {
            destroyDialog(hookInNode, app).add(app.initAndRender(component, params));
        }
        hookInNode.setVisible(true);
        hookInNode.setMouseTransparent(false);
    }

    public static List<Node> destroyDialog(Node hookInNode, App app) {
        if (hookInNode == null) {
            return List.of();
        }
        List<Node> children = switch (hookInNode) {      // those can have modifiable children
            case VBox vBox -> vBox.getChildren();
            case HBox hBox -> hBox.getChildren();
            case StackPane stackPane -> stackPane.getChildren();
            case AnchorPane anchorPane -> anchorPane.getChildren();
            case Group group -> group.getChildren();
            default -> new LinkedList<>();
        };
        if (!children.isEmpty()) {
            children.forEach(child -> destroyIfController(child, app));
            children.clear();
        }
        hookInNode.setVisible(false);
        hookInNode.setMouseTransparent(true);
        return children;
    }

    private static void destroyIfController(Node node, App app) {
        try {
            app.destroy(node);
        } catch (IllegalArgumentException ignore) {
        } // if not a component or controller --> do nothing
    }
}
