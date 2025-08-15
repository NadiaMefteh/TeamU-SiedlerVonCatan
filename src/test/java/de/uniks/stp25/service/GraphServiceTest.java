package de.uniks.stp25.service;

import de.uniks.stp25.model.GameSettings;
import de.uniks.stp25.model.User;
import de.uniks.stp25.model.dto.rx.BuildingResponseDTO;
import de.uniks.stp25.model.dto.rx.TileResponseDTO;
import de.uniks.stp25.model.dto.tx.CreateBuildingDTO;
import de.uniks.stp25.model.map.GraphEdge;
import de.uniks.stp25.model.map.GraphNode;
import de.uniks.stp25.network.ws.Event;
import de.uniks.stp25.network.ws.EventListener;
import io.reactivex.rxjava3.core.Observable;
import javafx.embed.swing.JFXPanel;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Line;
import org.fulib.fx.controller.Subscriber;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.testfx.util.WaitForAsyncUtils.waitForFxEvents;
@ExtendWith(MockitoExtension.class)
public class GraphServiceTest {

    @Mock
    User user;
    @Mock
    EventListener eventListener;
    @Spy
    GameSettings gameSettings = new GameSettings();

    GraphService graphService;

    @BeforeAll
    static void initJavaFX() {
        new JFXPanel();
    }

    @BeforeEach
    public void setUp() {
        graphService = new GraphService(user, eventListener, gameSettings);
        graphService.init();

        lenient().when(user.getUserID()).thenReturn("myUserId");
    }

    @Test
    void testGetOrCreateNode() {
        Point2D point1 = new Point2D(10.0, 20.0);
        Point2D point2 = new Point2D(10.0000001, 20.0000001);
        Point2D point3 = new Point2D(30.0, 40.0);

        GraphNode node1 = graphService.getOrCreateNode(point1);
        GraphNode node2 = graphService.getOrCreateNode(point2);
        GraphNode node3 = graphService.getOrCreateNode(point3);

        assertSame(node1, node2);
        assertNotSame(node1, node3);
        assertEquals(2, graphService.getNodes().size());
    }

    @Test
    void testIsValidRoadSpot() {
        GraphNode nodeA = graphService.getOrCreateNode(new Point2D(0, 0));
        GraphNode nodeB = graphService.getOrCreateNode(new Point2D(1, 1));
        GraphNode nodeC = graphService.getOrCreateNode(new Point2D(2, 2));

        GraphEdge edgeAB = new GraphEdge(nodeA, nodeB, graphService);
        nodeA.getEdges().add(edgeAB);
        nodeB.getEdges().add(edgeAB);

        GraphEdge edgeBC = new GraphEdge(nodeB, nodeC, graphService);
        nodeB.getEdges().add(edgeBC);
        nodeC.getEdges().add(edgeBC);

        graphService.markOwnNodeOccupied(nodeA);
        assertTrue(graphService.isValidRoadSpot(edgeAB));

        graphService.getNodes().forEach(n -> n.getEdges().forEach(e -> {
        }));

        graphService.markOwnEdgeOccupied(edgeAB);
        assertTrue(graphService.isValidRoadSpot(edgeBC));

        graphService.markEdgeOccupied(edgeAB);
        assertFalse(graphService.isValidRoadSpot(edgeAB));

        graphService.markNodeOccupied(nodeC, "otherPlayer");

        assertFalse(graphService.isValidRoadSpot(edgeBC));
    }

    @Test
    void testIsNotValidSettlementSpot() {
        graphService.setHalfBuildingSize(10);
        GraphNode node = graphService.getOrCreateNode(new Point2D(50, 50));
        GraphNode neighbor = graphService.getOrCreateNode(new Point2D(100, 100));
        GraphNode roadEnd = graphService.getOrCreateNode(new Point2D(0, 0));
        node.getEdges().add(new GraphEdge(node, neighbor, graphService));
        node.getEdges().add(new GraphEdge(node, roadEnd, graphService));

        List<Node> overlayChildren = new ArrayList<>();

        assertFalse(graphService.isNotValidSettlementSpot(node, overlayChildren, true));

        assertTrue(graphService.isNotValidSettlementSpot(node, overlayChildren, false));

        Line road = new Line(0, 0, 50, 50);
        road.setUserData("road" + "myUserId");
        overlayChildren.add(road);
        assertFalse(graphService.isNotValidSettlementSpot(node, overlayChildren, false));

        ImageView neighborSettlement = new ImageView();
        neighborSettlement.setUserData("settlement" + "otherPlayer");
        neighborSettlement.setLayoutX(100 - 10);
        neighborSettlement.setLayoutY(100 - 10);
        overlayChildren.add(neighborSettlement);
        assertTrue(graphService.isNotValidSettlementSpot(node, overlayChildren, true));

        overlayChildren.remove(neighborSettlement);
        ImageView selfSettlement = new ImageView();
        selfSettlement.setUserData("city" + "myUserId");
        selfSettlement.setLayoutX(50 - 10);
        selfSettlement.setLayoutY(50 - 10);
        overlayChildren.add(selfSettlement);
        assertTrue(graphService.isNotValidSettlementSpot(node, overlayChildren, true));
    }

    @Test
    void testSubscribeToBuildings() {
        String gameId = "game123";
        Subscriber testSubscriber = new Subscriber();
        BuildingResponseDTO newBuilding = new BuildingResponseDTO(0, 0, 0, "b1", 0, "settlement", gameId, "myUserId");
        Event<BuildingResponseDTO> buildingEvent = new Event<>("games." + gameId + ".buildings.b1.created", newBuilding);

        when(eventListener.listen(eq("games." + gameId + ".buildings.*.created"), eq(BuildingResponseDTO.class)))
                .thenReturn(Observable.just(buildingEvent));
        when(eventListener.listen(eq("games." + gameId + ".buildings.*.updated"), eq(BuildingResponseDTO.class)))
                .thenReturn(Observable.empty());

        graphService.subscribeToBuildings(gameId, testSubscriber);
        waitForFxEvents();
        assertEquals(1, graphService.getBuildings().size());
        assertSame(newBuilding, graphService.getBuildings().getFirst());
        testSubscriber.dispose();
    }

    @Test
    void testGetRightEdge() {
        GraphNode nodeA = new GraphNode(1, new Point2D(0, 0), graphService);
        GraphNode nodeB = new GraphNode(2, new Point2D(10, 10), graphService);

        GraphEdge originalEdge = spy(new GraphEdge(nodeA, nodeB, graphService));
        GraphEdge counterEdge = new GraphEdge(nodeB, nodeA, graphService);
        nodeB.getEdges().add(counterEdge);

        TileResponseDTO testTile = new TileResponseDTO(1, 2, -3, "desert", "-1");
        counterEdge.setBuildingTileAndSide(testTile, 7);

        GraphEdge resultEdge = graphService.getRightEdge(originalEdge);

        verify(originalEdge).setBuildingTileAndSide(testTile, 7);
        assertSame(originalEdge, resultEdge);
    }

    @Test
    void testGetCityDTO() {
        Point2D nodePosition = new Point2D(100, 200);
        GraphNode targetNode = graphService.getOrCreateNode(nodePosition);
        TileResponseDTO testTile = new TileResponseDTO(1, 2, -3, "forest", "4");
        targetNode.setBuildingTileAndSide(testTile, 6);

        CreateBuildingDTO resultDTO = graphService.getCityDTO(new Point2D(101, 202));

        assertNotNull(resultDTO);
        assertEquals(1, resultDTO.x());
        assertEquals(6, resultDTO.side());
        assertEquals("city", resultDTO.type());
    }

    @Test
    void testGetEdgePosition() {
        Pane tileContainer = new Pane();
        tileContainer.setPrefSize(800, 600);

        int x = 0, z = 0;
        Point2D center = graphService.cubeToPixel(x, z).add(400, 300);

        Point2D expectedPointA = graphService.getCornerPoint(center, 0);
        Point2D expectedPointB = graphService.getCornerPoint(center, 1);

        GraphNode nodeA = graphService.getOrCreateNode(expectedPointA);
        GraphNode nodeB = graphService.getOrCreateNode(expectedPointB);
        GraphEdge expectedEdge = new GraphEdge(nodeA, nodeB, graphService);
        nodeA.getEdges().add(expectedEdge);

    }

    @Test
    void testAssignMissingOceanTiles() {
        Pane tileContainer = new Pane();
        tileContainer.setPrefSize(800, 600);

        Point2D center = graphService.cubeToPixel(0, 0).add(400, 300);
        Point2D cornerPosition = graphService.getCornerPoint(center, 1);

        GraphNode incompleteNode = graphService.getOrCreateNode(cornerPosition);
        TileResponseDTO touchingLandTile = new TileResponseDTO(0, 0, 0, "forest", "5");
        incompleteNode.addTouchingTile(touchingLandTile);

        assertNull(incompleteNode.getBuildingTile());

        graphService.assignMissingOceanTiles(tileContainer);

        TileResponseDTO assignedTile = incompleteNode.getBuildingTile();
        assertNotNull(assignedTile);
        assertEquals("ocean", assignedTile.type());
        assertEquals(0, incompleteNode.getBuildingSide());
    }
}