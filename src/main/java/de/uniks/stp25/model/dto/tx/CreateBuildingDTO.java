package de.uniks.stp25.model.dto.tx;

/**
 * @param x    (req) {@code int} x coordinate of the building
 * @param y    (req) {@code int} y coordinate of the building
 * @param z    (req) {@code int} z coordinate of the building
 * @param side (req) {@code int} side/direction of the building (available: 0, 6, 3, 7, 11)
 * @param type (req) {@code String} type of the building (available: 'settlement', 'city', 'road')
 */
public record CreateBuildingDTO(
        int x,
        int y,
        int z,
        int side,
        String type
) {
}
