package de.uniks.stp25.util;

import javafx.scene.Node;

import java.util.HashMap;

import static de.uniks.stp25.util.Constants.RESOURCES_MAP;

public class UtilMethods {
    public static HashMap<String, Integer> invertResources(HashMap<String, Integer> resources) {
        for(String resource : RESOURCES_MAP.keySet()){
            resources.put(resource, -resources.getOrDefault(resource, 0));
        }
        return resources;
    }
    public static void scale(Node node, double scale) {
        node.setScaleX(scale);
        node.setScaleY(scale);
    }
}
