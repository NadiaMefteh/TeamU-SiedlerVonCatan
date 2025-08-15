package de.uniks.stp25.model.dto.rx;

/**
 *
 * @param x (req)
 * @param y (req)
 * @param z (req)
 * @param side (req)
 * @param type (opt)
 */
public record HarborResponseDTO(int x, int y, int z, int side, String type) { }
