package de.uniks.stp25.model.map;

import de.uniks.stp25.model.dto.rx.TileResponseDTO;
import de.uniks.stp25.model.dto.tx.CreateBuildingDTO;
import de.uniks.stp25.service.GraphService;
import javafx.geometry.Point2D;
import javafx.scene.layout.Pane;

import javax.inject.Inject;
import java.util.List;
import java.util.Optional;

public class GraphEdge {

    private final GraphNode a;
    private final GraphNode b;
    private TileResponseDTO buildingOriginTile;
    private int buildingSide = -1;

    @Inject
    GraphService graphService;

    public GraphEdge(GraphNode a, GraphNode b, GraphService graphService) {
        this.a = a;
        this.b = b;
        this.graphService = graphService;
    }

    public void setBuildingTileAndSide(TileResponseDTO tile, int side) {
        this.buildingOriginTile = tile;
        this.buildingSide = side;
    }

    public Optional<CreateBuildingDTO> toBuildingDTO() {
        TileResponseDTO tile = buildingOriginTile;

        if (buildingSide != 3 && buildingSide != 7 && buildingSide != 11) {
            System.out.println("buildingSide: " + buildingSide);
            return Optional.empty();
        }
        System.out.println(tile.numberToken() + "   " + tile.type());
        return Optional.of(new CreateBuildingDTO(
                tile.x(), tile.y(), tile.z(),
                buildingSide,
                "road"
        ));
    }

    public int getBuildingSide() {
        return buildingSide;
    }

    public TileResponseDTO getBuildingOriginTile() {
        return buildingOriginTile;
    }

    public GraphNode getA() {
        return a;
    }

    public GraphNode getB() {
        return b;
    }

    public boolean connects(GraphNode x, GraphNode y) {
        return (a == x && b == y) || (a == y && b == x);
    }

    public GraphNode getOther(GraphNode node) {
        if (node == a) return b;
        if (node == b) return a;
        throw new IllegalArgumentException("Node is not part of this edge");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof GraphEdge edge)) return false;
        return this.connects(edge.a, edge.b);
    }

    @Override
    public int hashCode() {
        return a.getId() ^ b.getId();
    }

    public void getEffectiveBuildingTile(Pane tileContainer) {
        if (this.getBuildingOriginTile() != null) return;
        List<TileResponseDTO> tilesA = this.getA().getTouchingTiles();
        List<TileResponseDTO> tilesB = this.getB().getTouchingTiles();
        TileResponseDTO ref = null;
        for (TileResponseDTO tile : tilesA) {
            if (tilesB.contains(tile)) {
                ref = tile;
                break;
            }
        }
        if (ref == null) {
            throw new IllegalStateException("Edge has no shared tile between its nodes");
        }
        Point2D a = this.getA().getPosition();
        Point2D b = this.getB().getPosition();
        Point2D mid = a.midpoint(b);
        Point2D refCenter = graphService.cubeToPixel(ref.x(), ref.z()).add(tileContainer.getWidth() / 2.0, tileContainer.getHeight() / 2.0);

        int closestCorner = graphService.getCornerIndex(mid, refCenter);

        int side;
        int edx, edy, edz;

        switch (closestCorner) {
            case 3, 4 -> {
                side = 3;
                edx = -1;
                edy = 1;
                edz = 0;
            }
            case 5, 0 -> {
                side = 7;
                edx = 1;
                edy = 0;
                edz = -1;
            }
            case 1, 2 -> {
                side = 11;
                edx = 0;
                edy = -1;
                edz = 1;
            }
            default -> throw new IllegalStateException("Edge near unexpected corner " + closestCorner);
        }

        TileResponseDTO edgeTile = new TileResponseDTO(
                ref.x() + edx,
                ref.y() + edy,
                ref.z() + edz,
                "ocean",
                "-1"
        );

        this.setBuildingTileAndSide(edgeTile, side);
    }

}
