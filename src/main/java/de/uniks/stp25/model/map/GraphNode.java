package de.uniks.stp25.model.map;

import de.uniks.stp25.model.dto.rx.HarborResponseDTO;
import de.uniks.stp25.model.dto.rx.TileResponseDTO;
import de.uniks.stp25.model.dto.tx.CreateBuildingDTO;
import de.uniks.stp25.service.GraphService;
import javafx.geometry.Point2D;
import javafx.scene.layout.Pane;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static de.uniks.stp25.util.Constants.SETTLEMENT;

public class GraphNode {

    @Inject
    GraphService graphService;

    private final int id;
    private final Point2D position;
    private final List<GraphEdge> edges = new ArrayList<>();
    private final List<TileResponseDTO> touchingTiles = new ArrayList<>();
    private TileResponseDTO buildingOriginTile;
    private int buildingSide = -1;
    private HarborResponseDTO harborInfo = null;

    public GraphNode(int id, Point2D position, GraphService graphService) {
        this.id = id;
        this.position = position;
        this.graphService = graphService;
    }

    public int getId() {
        return id;
    }

    public HarborResponseDTO getHarborInfo() {
        return harborInfo;
    }

    public void setHarborInfo(HarborResponseDTO harborInfo) {
        this.harborInfo = harborInfo;
    }
    public void setBuildingTileAndSide(TileResponseDTO tile, int side) {
        this.buildingOriginTile = tile;
        this.buildingSide = side;
    }

    public Optional<CreateBuildingDTO> toBuildingDTO() {
        TileResponseDTO tile = buildingOriginTile;

        if (buildingSide != 0 && buildingSide != 6) {
            System.out.println("buildingSide: " + buildingSide);
            return Optional.empty();
        }
        System.out.println(tile.numberToken() + "   " + tile.type());
        return Optional.of(new CreateBuildingDTO(
                tile.x(), tile.y(), tile.z(),
                buildingSide,
                SETTLEMENT
        ));
    }

    public void getEffectiveBuildingTile(Pane tileContainer) {
        if (buildingOriginTile != null) {
            return;
        }

        if (touchingTiles.isEmpty()) {
            throw new IllegalStateException("Cannot compute fallback tile without touching tiles");
        }

        TileResponseDTO ref = touchingTiles.getFirst();

        Point2D nodePos = this.getPosition();
        Point2D refCenter = graphService.cubeToPixel(ref.x(), ref.z()).add((tileContainer.getWidth() / 2.0), (tileContainer.getHeight() / 2.0));

        int cornerIndex = graphService.getCornerIndex(nodePos, refCenter);

        int dx, dy, dz;

        switch (cornerIndex) {
            case 0 -> {
                dx = 1;
                dy = 0;
                dz = -1;
                buildingSide = 6;
            }
            case 1 -> {
                dx = 0;
                dy = -1;
                dz = 1;
                buildingSide = 0;
            }
            case 3 -> {
                dx = -1;
                dy = 0;
                dz = 1;
                buildingSide = 0;
            }
            case 4 -> {
                dx = 0;
                dy = 1;
                dz = -1;
                buildingSide = 6;
            }
            default -> throw new IllegalStateException("Corner " + cornerIndex + " does not need ocean tile");
        }

        buildingOriginTile = new TileResponseDTO(
                ref.x() + dx,
                ref.y() + dy,
                ref.z() + dz,
                "ocean",
                "-1"
        );
    }

    public TileResponseDTO getBuildingTile() {
        if (buildingOriginTile != null) {
            return buildingOriginTile;
        }
        return null;
    }

    public int getBuildingSide() {
        return buildingSide;
    }

    public Point2D getPosition() {
        return position;
    }

    public List<GraphEdge> getEdges() {
        return edges;
    }

    public void connect(GraphNode other, int side, TileResponseDTO tile) {
        if (other == this) return;
        GraphEdge edge = new GraphEdge(this, other, graphService);
        if (side == 0) {
            edge.setBuildingTileAndSide(tile, 3);
        }
        if (side == 2) {
            edge.setBuildingTileAndSide(tile, 7);
        }
        if (side == 4) {
            edge.setBuildingTileAndSide(tile, 11);
        }
        this.edges.add(edge);
        other.edges.add(edge);
    }

    public void addTouchingTile(TileResponseDTO tile) {
        if (!touchingTiles.contains(tile)) {
            touchingTiles.add(tile);
        }
    }

    public List<TileResponseDTO> getTouchingTiles() {
        return touchingTiles;
    }

}
