package de.uniks.stp25.network.REST;

import de.uniks.stp25.util.Constants.GAME_JOIN_STATE;
import de.uniks.stp25.util.Constants.GAME_STATE;

/// Provides general api-methods. Can be used by many repositories to handle HTTP-Calls
public class ApiGeneral {

    public static GAME_STATE handleGameCreationStatusCode(int code) {
        return switch (code) {
            case 400 -> GAME_STATE.VALIDATION_FAILED;
            case 401 -> GAME_STATE.TOKEN_FAILURE;
            case 403 -> GAME_STATE.NO_PERMISSION_TO_DELETE_GAME;
            case 404 -> GAME_STATE.GAME_NOT_FOUND;
            case 429 -> GAME_STATE.RATE_LIMIT_REACHED;
            default -> GAME_STATE.UNKNOWN_ERROR_CODE;
        };
    }

    public static GAME_JOIN_STATE handleGameJoinStatusCode(int code) {
        return switch (code) {
            case 400 -> GAME_JOIN_STATE.VALIDATION_FAILED;
            case 401 -> GAME_JOIN_STATE.INVALID_PASSWORD;
            case 404 -> GAME_JOIN_STATE.GAME_NOT_FOUND;
            case 409 -> GAME_JOIN_STATE.USER_ALREADY_JOINED;
            case 429 -> GAME_JOIN_STATE.RATE_LIMIT_REACHED;
            default -> GAME_JOIN_STATE.UNKNOWN_ERROR_CODE;
        };
    }

}
