package de.uniks.stp25.controller.sub.map;
/*
import de.uniks.stp25.model.User;
import de.uniks.stp25.model.dto.rx.*;
import de.uniks.stp25.model.dto.tx.CreateBuildingDTO;
import de.uniks.stp25.model.dto.tx.CreateMoveDTO;
import de.uniks.stp25.model.map.GraphEdge;
import de.uniks.stp25.model.map.GraphNode;
import de.uniks.stp25.model.map.HexTile;
import de.uniks.stp25.network.REST.PioneersApiService;
import de.uniks.stp25.network.ws.EventListener;
import de.uniks.stp25.service.GraphService;
import de.uniks.stp25.service.InGameService;
import de.uniks.stp25.utils.TestSubscriber;
import io.reactivex.rxjava3.core.Observable;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.testfx.api.FxToolkit;
import org.testfx.framework.junit5.ApplicationTest;

import java.util.Collections;
import java.util.HashMap;

import static javafx.collections.FXCollections.observableArrayList;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.testfx.util.WaitForAsyncUtils.waitForFxEvents;
/*
@ExtendWith(MockitoExtension.class)
public class MapControllerTest extends ApplicationTest {

    @Mock
    private PioneersApiService pioneersApiService;
    @Mock
    private InGameService inGameService;
    @Mock
    private User user;
    @Mock
    private BuildingsController buildingsController;
    @Mock
    private EventListener eventListener;

    @Spy
    private GraphService graphService;

    private TestSubscriber subscriber;
    private MapController mapController;
    private AutoCloseable mocks;

    private final GameResponseDTO testGame = new GameResponseDTO(null, null, "game123", "Test Game", "owner", 1, false);
    private final TileResponseDTO testTile = new TileResponseDTO(0, 0, 0, "forest", 5);
    private final MapResponseDTO testMapResponse = new MapResponseDTO("game12p", Collections.singletonList(testTile));

    @Override
    public void start(Stage stage) throws Exception {
        mocks = MockitoAnnotations.openMocks(this);

        HashMap<String, String> colorMap = new HashMap<>();
        colorMap.put("myUserId", "DODGERBLUE");
        colorMap.put("otherUserId", "CRIMSON");

        subscriber = new TestSubscriber();
        mapController = new MapController();

        mapController.pioneersApiService = pioneersApiService;
        mapController.graphService = graphService;
        mapController.subscriber = subscriber;
        mapController.inGameService = inGameService;
        mapController.user = user;
        mapController.buildingsController = buildingsController;
        mapController.game = testGame;
        mapController.colorMap = colorMap;

        graphService.setEventListener(eventListener);

        FXMLLoader loader = new FXMLLoader(MapController.class.getResource("Map.fxml"));
        loader.setRoot(mapController);
        loader.setControllerFactory(param -> mapController);

        Parent root = loader.load();
        stage.setScene(new Scene(root));
        stage.setFullScreen(true);
        stage.show();
    }

    @BeforeEach
    void setUp() {
        when(user.getUserID()).thenReturn("myUserId");
        when(inGameService.getGameID()).thenReturn("game123");
        when(eventListener.listen(anyString(), any())).thenReturn(Observable.empty());
    }

    @AfterEach
    void cleanup() throws Exception {
        FxToolkit.cleanupStages();
        if (mocks != null) {
            mocks.close();
        }
        subscriber.dispose();
    }

    // loads map and builds graph
    @Test
    void testRender() {
        when(pioneersApiService.getMap("game123")).thenReturn(Observable.just(testMapResponse));

        // @OnRender must be called
        interact(mapController::render);

        // Api call for the map
        verify(pioneersApiService).getMap("game123");

        // hexTiles on map
        assertEquals(1, lookup(node -> node instanceof HexTile).queryAll().size());

        // graph existing
        assertFalse(graphService.getNodes().isEmpty());
    }

    // show highlight and builds when clicked on
    @Test
    void testHandleSettlementButton() {
        interact(() -> {
            mapController.tileContainer.setPrefSize(800, 600);
            mapController.buildGraphFromTiles(Collections.singletonList(testTile));
        });

        // player wants to build
        doReturn(observableArrayList("myUserId")).when(inGameService).getCurrentPlayerIds();
        when(inGameService.getCurrentAction()).thenReturn("build");
        when(buildingsController.isSettlementSelected()).thenReturn(true);

        //  suitable node
        GraphNode validNode = graphService.getNodes().iterator().next();
        doReturn(true).when(graphService).isValidSettlementSpot(eq(validNode), any(), eq(false));

        // Mock api response for building
        MoveResponseDTO moveResponse = new MoveResponseDTO(null, null, "game123", "build", 0, null);
        when(pioneersApiService.createMove(eq("game123"), any(CreateMoveDTO.class))).thenReturn(Observable.just(moveResponse));

        interact(() -> mapController.handleSettlementButton());

        // check for highlight show up
        Node highlight = lookup(node -> "highlight-settlement".equals(node.getUserData())).query();
        assertNotNull(highlight);
        assertInstanceOf(Circle.class, highlight);

        clickOn(highlight);

        // Check if Api call for building is called
        ArgumentCaptor<CreateMoveDTO> moveCaptor = ArgumentCaptor.forClass(CreateMoveDTO.class);
        verify(pioneersApiService).createMove(eq("game123"), moveCaptor.capture());

        // Check the dto
        CreateMoveDTO sentMove = moveCaptor.getValue();
        assertEquals("build", sentMove.action());
        assertEquals("settlement", sentMove.building().type());
    }

    @Test
    void testHandleRoadButton() {

        GraphNode nodeA = graphService.getOrCreateNode(new Point2D(50, 50));
        GraphNode nodeB = graphService.getOrCreateNode(new Point2D(100, 100));
        GraphEdge validEdge = new GraphEdge(nodeA, nodeB, graphService);
        nodeA.getEdges().add(validEdge);

        doReturn(observableArrayList("myUserId")).when(inGameService).getCurrentPlayerIds();
        when(inGameService.getCurrentAction()).thenReturn("build");
        when(buildingsController.isRoadSelected()).thenReturn(true);


        doReturn(true).when(graphService).isValidRoadSpot(eq(validEdge));
        lenient().doReturn(validEdge).when(graphService).getRightEdge(any());
        validEdge.setBuildingTileAndSide(new TileResponseDTO(0, 0, 0, "ocean", -1), 3);


        MoveResponseDTO moveResponse = new MoveResponseDTO(null, null, "game123", "build", 0, null);
        when(pioneersApiService.createMove(eq("game123"), any(CreateMoveDTO.class))).thenReturn(Observable.just(moveResponse));

        interact(() -> mapController.handleRoadButton());

        Node highlight = lookup(node -> "highlight-road".equals(node.getUserData())).query();
        assertNotNull(highlight);
        assertInstanceOf(Circle.class, highlight);
        clickOn(highlight);

        ArgumentCaptor<CreateMoveDTO> moveCaptor = ArgumentCaptor.forClass(CreateMoveDTO.class);
        verify(pioneersApiService).createMove(eq("game123"), moveCaptor.capture());

        CreateMoveDTO sentMove = moveCaptor.getValue();
        assertEquals("build", sentMove.action());
        assertEquals("road", sentMove.building().type());
    }

    @Test
    void testAddRoad() {
        // DTO to build a street
        BuildingResponseDTO roadDto = new BuildingResponseDTO(0, 0, 0, "road-id-1", 3, "road", "game123", "myUserId");
        GraphNode nodeA = new GraphNode(1, new Point2D(50, 50), graphService);
        GraphNode nodeB = new GraphNode(2, new Point2D(150, 150), graphService);
        GraphEdge expectedEdge = new GraphEdge(nodeA, nodeB, graphService);

        doReturn(expectedEdge).when(graphService).getEdgePosition(
                eq(roadDto.x()), eq(roadDto.z()), eq(roadDto.side()), any(Pane.class)
        );


        Line highlight = new Line();
        highlight.setUserData("highlight-road");
        interact(() -> mapController.tileContainer.getChildren().add(highlight));
        assertEquals(1, lookup(node -> "highlight-road".equals(node.getUserData())).queryAll().size());

        interact(() -> mapController.addRoad(roadDto));
        waitForFxEvents();

        Line streetLine = lookup(node -> ("road" + roadDto.owner()).equals(node.getUserData())).query();
        assertNotNull(streetLine);

        assertEquals(Color.DODGERBLUE, streetLine.getStroke());
        assertEquals(6, streetLine.getStrokeWidth());
        assertEquals(50, streetLine.getStartX());
        assertEquals(50, streetLine.getStartY());
        assertEquals(150, streetLine.getEndX());
        assertEquals(150, streetLine.getEndY());

        verify(graphService).markEdgeOccupied(expectedEdge);
        verify(graphService).markOwnEdgeOccupied(expectedEdge);
        verify(buildingsController).removeBorder();

        assertEquals(0, lookup(node -> "highlight-road".equals(node.getUserData())).queryAll().size());
    }

    @Test
    void testHandleCityButton() {
        ImageView mySettlement = new ImageView();
        mySettlement.setUserData("settlement" + "myUserId");
        mySettlement.setLayoutX(175);
        mySettlement.setLayoutY(175);
        interact(() -> mapController.tileContainer.getChildren().add(mySettlement));

        doReturn(observableArrayList("myUserId")).when(inGameService).getCurrentPlayerIds();
        when(inGameService.getCurrentAction()).thenReturn("build");
        when(buildingsController.isCitySelected()).thenReturn(true);

        CreateBuildingDTO cityDto = new CreateBuildingDTO(1, 2, -3, 0, "city");
        Point2D settlementCenter = new Point2D(200, 200);
        doReturn(cityDto).when(graphService).getCityDTO(settlementCenter);

        MoveResponseDTO moveResponse = new MoveResponseDTO(null, null, "game123", "build", 0, null);
        when(pioneersApiService.createMove(eq("game123"), any(CreateMoveDTO.class))).thenReturn(Observable.just(moveResponse));

        interact(() -> mapController.handleCityButton());

        Node highlight = lookup(node -> "highlight-city".equals(node.getUserData())).query();
        assertNotNull(highlight);
        assertInstanceOf(Circle.class, highlight);
        assertEquals(settlementCenter.getX(), highlight.getLayoutX());
        assertEquals(settlementCenter.getY(), highlight.getLayoutY());

        clickOn(highlight);

        ArgumentCaptor<CreateMoveDTO> moveCaptor = ArgumentCaptor.forClass(CreateMoveDTO.class);
        verify(pioneersApiService).createMove(eq("game123"), moveCaptor.capture());

        CreateMoveDTO sentMove = moveCaptor.getValue();
        assertEquals("build", sentMove.action());
        assertSame(cityDto, sentMove.building());
        assertEquals("city", sentMove.building().type());

        assertFalse(mapController.tileContainer.getChildren().contains(mySettlement));
    }

    @Test
    void testAddBuilding() {
        BuildingResponseDTO settlementDto = new BuildingResponseDTO(0, 0, 0, "settlement-id-1", 0, "settlement", "game123", "myUserId");

        Point2D cornerPosition = new Point2D(0, 0);

        interact(() -> mapController.tileContainer.setPrefSize(400, 400));
        doReturn(cornerPosition).when(graphService).getCornerPosition(anyInt(), anyInt(), anyInt());

        Point2D finalPosition = cornerPosition.add(mapController.tileContainer.getWidth() / 2.0, mapController.tileContainer.getHeight() / 2.0);
        GraphNode targetNode = new GraphNode(1, finalPosition, graphService);

        doReturn(targetNode).when(graphService).getOrCreateNode(eq(finalPosition));
        doReturn(false).when(graphService).isNodeOccupied(targetNode);

        interact(() -> mapController.addBuilding(settlementDto));
        waitForFxEvents();

        interact(() -> mapController.addBuilding(settlementDto));
        waitForFxEvents();
        ImageView buildingView = lookup(node -> ("settlement" + settlementDto.owner()).equals(node.getUserData())).query();
        assertNotNull(buildingView);

        //pos.getX() - 25, pos.getY() - 25
        //cast to int because of decimal inaccuracies
        assertEquals(325.0, (int) buildingView.getLayoutX());
        assertEquals(325.0, (int) buildingView.getLayoutY());

    }

    @Test
    void testAddBuilding_addsCity() {
        BuildingResponseDTO cityDto = new BuildingResponseDTO(1, 1, 1, "city-id-1", 1, "city", "game123", "otherUserId");

        Point2D cornerPosition = new Point2D(250, 250);
        interact(() -> mapController.tileContainer.setPrefSize(500, 500));
        doReturn(cornerPosition).when(graphService).getCornerPosition(anyInt(), anyInt(), anyInt());
        GraphNode targetNode = new GraphNode(2, cornerPosition.add(250, 250), graphService);
        doReturn(targetNode).when(graphService).getOrCreateNode(any(Point2D.class));
        doReturn(false).when(graphService).isNodeOccupied(targetNode);

        Circle settlementHighlight = new Circle();
        settlementHighlight.setUserData("highlight-settlement");
        Circle cityHighlight = new Circle();
        cityHighlight.setUserData("highlight-city");
        interact(() -> mapController.tileContainer.getChildren().addAll(settlementHighlight, cityHighlight));
        assertEquals(2, mapController.tileContainer.getChildren().size());

        interact(() -> mapController.addBuilding(cityDto));
        waitForFxEvents();

        ImageView cityView = lookup(node -> ("city" + cityDto.owner()).equals(node.getUserData())).query();
        assertNotNull(cityView);

        verify(graphService).markNodeOccupied(targetNode);
        verify(graphService, never()).markOwnNodeOccupied(targetNode);

        assertEquals(1, mapController.tileContainer.getChildren().size());
        assertTrue(mapController.tileContainer.getChildren().contains(cityView));
    }
}

 */