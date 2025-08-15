package de.uniks.stp25.service;

import de.uniks.stp25.controller.sub.map.MapController;
import de.uniks.stp25.model.GameSettings;
import de.uniks.stp25.model.User;
import de.uniks.stp25.model.dto.rx.BuildingResponseDTO;
import de.uniks.stp25.model.dto.rx.HarborResponseDTO;
import de.uniks.stp25.model.dto.tx.CreateBuildingDTO;
import de.uniks.stp25.model.map.GraphEdge;
import de.uniks.stp25.model.map.GraphNode;
import de.uniks.stp25.network.ws.EventListener;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Line;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.*;

import static de.uniks.stp25.util.Constants.*;

@Singleton
public class GraphService {

    @Inject
    User user;
    @Inject
    EventListener eventListener;
    @Inject
    GameSettings gameSettings;
    int tileSize;

    private final Map<Point2D, GraphNode> nodes = new HashMap<>();
    private int nodeIdCounter = 0;
    private final HashMap<GraphNode, String> occupiedNodes = new HashMap<>();
    private final Set<GraphNode> selfOccupiedNodes = new HashSet<>();
    private final Set<GraphEdge> occupiedEdges = new HashSet<>();
    private final Set<GraphEdge> selfOccupiedEdges = new HashSet<>();
    MapController mapController;
    private final ObservableList<BuildingResponseDTO> buildings = FXCollections.observableArrayList();
    private double halfBuildingSize;


    @Inject
    public GraphService() {

    }

    public GraphService(User user,EventListener eventListener,GameSettings gameSettings){
        this.user = user;
        this.eventListener = eventListener;
        this.gameSettings = gameSettings;
    }

    public void markNodeOccupied(GraphNode node, String userId) {
        occupiedNodes.put(node, userId);
    }

    public void markOwnNodeOccupied(GraphNode node) {
        selfOccupiedNodes.add(node);
    }

    public void markEdgeOccupied(GraphEdge edge) {
        occupiedEdges.add(edge);
    }

    public void markOwnEdgeOccupied(GraphEdge edge) {
        selfOccupiedEdges.add(edge);
    }

    public GraphNode getOrCreateNode(Point2D pos) {
        for (Point2D key : nodes.keySet()) {
            if (key.distance(pos) < 1e-6) return nodes.get(key);
        }

        GraphNode node = new GraphNode(nodeIdCounter++, pos, this);
        nodes.put(pos, node);
        return node;
    }

    public Collection<GraphNode> getNodes() {
        return nodes.values();
    }

    public void init() {
        resetLists();
        tileSize = gameSettings.getTileSize();
    }

    public boolean isNotValidSettlementSpot(GraphNode node, Collection<Node> overlayChildren, boolean isFounding) {
        // Rule 1: neighboring nodes cannot have a settlement
        for (GraphEdge edge : node.getEdges()) {
            GraphNode neighbor = edge.getOther(node);
            boolean neighborHasSettlementOrCity = overlayChildren.stream().anyMatch(n ->
                    ((n.getUserData() != null && n.getUserData().toString().startsWith(SETTLEMENT))
                            || (n.getUserData() != null && n.getUserData().toString().startsWith(CITY)))
                            && closeTo(n, neighbor.getPosition()));
            if (neighborHasSettlementOrCity) return true;
        }

        // Rule 2: no building on this node
        boolean nodeHasBuilding = overlayChildren.stream().anyMatch(n ->
                n instanceof ImageView && closeTo(n, node.getPosition()));
        if (nodeHasBuilding) return true;

        // Rule 3: at least one touching road
        boolean hasConnectedRoad = true;
        if (!isFounding) {
            hasConnectedRoad = overlayChildren.stream().anyMatch(n ->
                    n instanceof Line && lineConnectsTo(n, node.getPosition()) && n.getUserData().equals(ROAD + user.getUserID()));
        }
        return !hasConnectedRoad;
    }

    public boolean isValidRoadSpot(GraphEdge edge) {
        GraphNode a = edge.getA();
        GraphNode b = edge.getB();

        boolean alreadyBuilt = occupiedEdges.contains(edge);
        if (alreadyBuilt) return false;
        if (occupiedNodes.containsKey(a) || occupiedNodes.containsKey(b)) return false;
        return selfOccupiedNodes.contains(a) || selfOccupiedNodes.contains(b) || isConnectedToBuiltRoad(a) || isConnectedToBuiltRoad(b);
    }

    private boolean isConnectedToBuiltRoad(GraphNode node) {
        return node.getEdges().stream().anyMatch(selfOccupiedEdges::contains);
    }

    private boolean closeTo(Node node, Point2D point) {
        double epsilon = 1e-3;

        double nodeX = node.getLayoutX();
        double nodeY = node.getLayoutY();

        if (node instanceof ImageView) {
            nodeX += halfBuildingSize;
            nodeY += halfBuildingSize;
        }

        Point2D nodeCenter = new Point2D(nodeX, nodeY);
        return nodeCenter.distance(point) < epsilon;
    }

    private boolean lineConnectsTo(Node node, Point2D point) {
        if (!(node instanceof Line line)) return false;
        Point2D s = new Point2D(line.getStartX(), line.getStartY());
        Point2D e = new Point2D(line.getEndX(), line.getEndY());
        return s.distance(point) < 1 || e.distance(point) < 1;
    }

    public Point2D cubeToPixel(int x, int z) {
        double width = Math.sqrt(3) * tileSize;
        double height = 2 * tileSize;
        double xPos = width * (x + z / 2.0);
        double yPos = height * (3.0 / 4.0) * z;
        return new Point2D(xPos, yPos);
    }

    public void assignMissingOceanTiles(Pane tileContainer) {
        for (GraphNode node : nodes.values()) {
            if (node.getBuildingTile() == null) {
                node.getEffectiveBuildingTile(tileContainer);
            }
        }
    }

    public ObservableList<BuildingResponseDTO> getBuildings() {
        return buildings;
    }

    public void setMapController(MapController mapController) {
        this.mapController = mapController;
    }

    public void subscribeToBuildings(String gameId, Subscriber subscriber) {
        subscriber.subscribe(
                eventListener.listen(GAMES + "." + gameId + "." + BUILDINGS + ".*." + CREATED, BuildingResponseDTO.class),
                event -> Platform.runLater(() -> buildings.add(event.data())),
                error -> System.err.println("Error while build-event: " + error.getMessage())
        );
        subscriber.subscribe(
                eventListener.listen(GAMES + "." + gameId + "." + BUILDINGS + ".*." + UPDATED, BuildingResponseDTO.class),
                event -> Platform.runLater(() -> buildings.add(event.data())),
                error -> System.err.println("Error while build-event: " + error.getMessage())
        );
    }

    public Point2D getCornerPosition(int x, int z, int side) {
        int corner = 0;
        if (side == 0) {
            corner = 5;
        } else if (side == 6) {
            corner = 2;
        }
        Point2D center = cubeToPixel(x, z);
        double angleDeg = 60 * corner - 30;
        double angleRad = Math.toRadians(angleDeg);
        double cornerRadius = tileSize;
        double dx = cornerRadius * Math.cos(angleRad);
        double dy = cornerRadius * Math.sin(angleRad);
        return new Point2D(center.getX() + dx, center.getY() + dy);
    }

    public GraphEdge getEdgePosition(int x, int z, int side, Pane tileContainer) {
        Point2D center = cubeToPixel(x, z).add((tileContainer.getWidth() / 2.0), (tileContainer.getHeight() / 2.0));
        int cornerA, cornerB;
        switch (side) {
            case 3 -> {
                cornerA = 0;
                cornerB = 1;
            }
            case 7 -> {
                cornerA = 2;
                cornerB = 3;
            }
            case 11 -> {
                cornerA = 4;
                cornerB = 5;
            }
            default -> throw new IllegalArgumentException("Unsupported side: " + side);
        }

        Point2D pointA = getCornerPoint(center, cornerA);
        Point2D pointB = getCornerPoint(center, cornerB);

        for (GraphNode node : getNodes()) {
            for (GraphEdge edge : node.getEdges()) {
                Point2D aPos = edge.getA().getPosition();
                Point2D bPos = edge.getB().getPosition();

                if (arePointsEqualUnordered(aPos, bPos, pointA, pointB)) {
                    return edge;
                }
            }
        }
        System.out.println("No matching edge found for tile (" + x + "," + z + ") with side " + side);
        return null;
    }

    public Point2D getCornerPoint(Point2D center, int cornerIndex) {
        double angleDeg = 60 * cornerIndex - 30;
        double angleRad = Math.toRadians(angleDeg);
        return new Point2D(
                center.getX() + tileSize * Math.cos(angleRad),
                center.getY() + tileSize * Math.sin(angleRad)
        );
    }

    private boolean arePointsEqualUnordered(Point2D a1, Point2D b1, Point2D a2, Point2D b2) {
        return (a1.distance(a2) < 0.3 && b1.distance(b2) < 0.3) || (a1.distance(b2) < 0.3 && b1.distance(a2) < 0.3);
    }

    public GraphEdge getRightEdge(GraphEdge edge) {
        GraphNode a = edge.getA();
        GraphNode b = edge.getB();
        for (GraphEdge e : b.getEdges()) {
            if (e.getA() == b && e.getB() == a) {
                edge.setBuildingTileAndSide(e.getBuildingOriginTile(), e.getBuildingSide());
            }
        }
        return edge;
    }

    public CreateBuildingDTO getCityDTO(Point2D cityPosition) {

        for (GraphNode node : nodes.values()) {
            if (node.getPosition().distance(cityPosition) < 10) {
                return new CreateBuildingDTO(node.getBuildingTile().x(), node.getBuildingTile().y(), node.getBuildingTile().z(), node.getBuildingSide(), "city");
            }
        }
        throw new IllegalStateException("No matching GraphNode found.");
    }

    public void setEventListener(EventListener eventListener) {
        this.eventListener = eventListener;
    }

    public int getCornerIndex(Point2D nodePos, Point2D refCenter) {
        int cornerIndex = -1;
        double minDist = Double.MAX_VALUE;

        for (int i = 0; i < 6; i++) {
            double angle_deg = 60 * i - 30;
            double angle_rad = Math.toRadians(angle_deg);
            double x = refCenter.getX() + tileSize * Math.cos(angle_rad);
            double y = refCenter.getY() + tileSize * Math.sin(angle_rad);
            Point2D corner = new Point2D(x, y);
            double dist = nodePos.distance(corner);

            if (dist < minDist) {
                minDist = dist;
                cornerIndex = i;
            }
        }
        return cornerIndex;
    }

    public String getNodeUserId(GraphNode graphNode) {
        return occupiedNodes.getOrDefault(graphNode, null);
    }

    public void assignHarborsToNode(List<HarborResponseDTO> harbors, Pane tileContainer) {
        for (HarborResponseDTO harbor : harbors) {
            // The Tile on which the harbor is
            // you only need 2 variables to calculate the position, the third is redundant
            Point2D tileCenter = cubeToPixel(harbor.x(), harbor.z())
                    .add(tileContainer.getWidth() / 2.0, tileContainer.getHeight() / 2.0);

            // now look on the sides. 1,3,5,7,9,11
            int corner1_index, corner2_index;
            switch (harbor.side()) {
                case 1:
                    corner1_index = 5;
                    corner2_index = 0;
                    break;
                case 3:
                    corner1_index = 0;
                    corner2_index = 1;
                    break;
                case 5:
                    corner1_index = 1;
                    corner2_index = 2;
                    break;
                case 7:
                    corner1_index = 2;
                    corner2_index = 3;
                    break;
                case 9:
                    corner1_index = 3;
                    corner2_index = 4;
                    break;
                case 11:
                    corner1_index = 4;
                    corner2_index = 5;
                    break;
                default:
                    System.err.println("Unknown harbor side value: " + harbor.side());
                    continue;
            }
            Point2D pos1 = getCornerPoint(tileCenter, corner1_index);
            Point2D pos2 = getCornerPoint(tileCenter, corner2_index);
            GraphNode node1 = findClosestNode(pos1);
            GraphNode node2 = findClosestNode(pos2);
            if (node1 != null) {
                node1.setHarborInfo(harbor);
            } else {
                System.err.println("Could not find GraphNode for harbor at position 1.");
            }

            if (node2 != null) {
                node2.setHarborInfo(harbor);
            } else {
                System.err.println("Could not find GraphNode for harbor at position 2.");
            }
        }
    }

    public GraphEdge findEdgeForHarbor(HarborResponseDTO harbor, Pane tileContainer) {
        // you only need 2 variables to calculate the position, the third is redundant
        Point2D tileCenter = cubeToPixel(harbor.x(), harbor.z())
                .add(tileContainer.getWidth() / 2.0, tileContainer.getHeight() / 2.0);

        int corner1_index, corner2_index;
        switch (harbor.side()) {
            case 1:
                corner1_index = 5;
                corner2_index = 0;
                break;
            case 3:
                corner1_index = 0;
                corner2_index = 1;
                break;
            case 5:
                corner1_index = 1;
                corner2_index = 2;
                break;
            case 7:
                corner1_index = 2;
                corner2_index = 3;
                break;
            case 9:
                corner1_index = 3;
                corner2_index = 4;
                break;
            case 11:
                corner1_index = 4;
                corner2_index = 5;
                break;
            default:
                return null;
        }

        GraphNode node1 = findClosestNode(getCornerPoint(tileCenter, corner1_index));
        GraphNode node2 = findClosestNode(getCornerPoint(tileCenter, corner2_index));

        if (node1 == null || node2 == null) return null;

        return node1.getEdges().stream()
                .filter(edge -> edge.getOther(node1) == node2)
                .findFirst()
                .orElse(null);
    }

    private GraphNode findClosestNode(Point2D pos1) {
        return nodes.values().stream()
                .min(Comparator.comparingDouble(node -> node.getPosition().distance(pos1)))
                .orElse(null);
    }

    public MapController getMapController() {
        return mapController;
    }

    public void setHalfBuildingSize(double halfBuildingSize) {
        this.halfBuildingSize = halfBuildingSize;
    }

    public void resetLists() {
        buildings.clear();
        occupiedEdges.clear();
        occupiedNodes.clear();
        selfOccupiedEdges.clear();
        selfOccupiedNodes.clear();
        nodeIdCounter = 0;
        nodes.clear();
    }
}
