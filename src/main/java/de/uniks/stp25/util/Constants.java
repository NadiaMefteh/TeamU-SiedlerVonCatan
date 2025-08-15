package de.uniks.stp25.util;

import java.util.List;
import java.util.Map;

public final class Constants {
    /* ------------------ States -----------------------------------------------------------------------*/
    public enum GAME_JOIN_STATE {
        GAME_JOINED, VALIDATION_FAILED, GAME_NOT_FOUND, RATE_LIMIT_REACHED, CLIENT_ERROR,
        INVALID_PASSWORD, USER_ALREADY_JOINED, UNKNOWN_ERROR_CODE
    }

    public enum GAME_STATE {
        GAME_CREATED, VALIDATION_FAILED, TOKEN_FAILURE, NO_PERMISSION_TO_DELETE_GAME,
        GAME_NOT_FOUND, RATE_LIMIT_REACHED, CLIENT_ERROR, INVALID_GAMENAME, INVALID_PASSWORD, UNKNOWN_ERROR_CODE
    }

    public enum GAMES_REST_STATE {
        SUCCESS, VALIDATION_FAILED, TOKEN_FAILURE, NOT_FOUND, RATE_LIMIT_REACHED, UNKNOWN_ERROR_CODE, CLIENT_ERROR, NO_PERMISSION
    }

    /* ------------------ States -----------------------------------------------------------------------*/

    public static final String ACTION_FOUNDING_ROLL = "founding-roll";
    public static final String ACTION_FOUNDING_SETTLEMENT_1 = "founding-settlement-1";
    public static final String ACTION_FOUNDING_SETTLEMENT_2 = "founding-settlement-2";
    public static final String ACTION_FOUNDING_ROAD_1 = "founding-road-1";
    public static final String ACTION_FOUNDING_ROAD_2 = "founding-road-2";
    public static final String ACTION_ROLL = "roll";
    public static final String ACTION_BUILD = "build";
    public static final String ACTION_DROP = "drop";
    public static final String ACTION_ROB = "rob";
    public static final String ACTION_ROBBED = "robbed";
    public static final String ACTION_OFFER = "offer";
    public static final String ACTION_ACCEPT = "accept";
    public static final String ACTION_YEAR_OF_PLENTY = "year-of-plenty";
    public static final String ACTION_MONOPOLY = "monopoly";
    public static final String ACTION_BUILD_ROAD = "build-road";

    public static final String DEV_CARD_ROAD_BUILDING = "road-building";

    public static final String ULTRABYTELABS = "UltrabyteLabs";
    public static final String TOKEN_PATH = "/token.json";
    public static final String REFRESH_TOKEN = "refreshToken";

    public static final String WS_URL = "wss://pioneers.uniks.de/ws/v4";
    public static final String BASE_URL = "https://pioneers.uniks.de/api/v4/";

    public static final String ONLINE = "online";
    public static final String OFFLINE = "offline";

    public static final String GROUPS = "groups";
    public static final String GAMES = "games";
    public static final String USERS = "users";
    public static final String MAPS = "maps";

    public static final String MESSAGES = "messages";
    public static final String MEMBERS = "members";
    public static final String STATE = "state";
    public static final String PLAYERS = "players";
    public static final String BUILDINGS = "buildings";
    public static final String MOVES = "moves";

    public static final String SETTLEMENT = "settlement";
    public static final String CITY = "city";
    public static final String ROAD = "road";

    public static final String CREATED = "created";
    public static final String UPDATED = "updated";
    public static final String DELETED = "deleted";
    public static final String SETTINGS = "settings";

    public static final String UNKNOWN = "unknown";
    public static final List<String> RESOURCES = List.of("grain", "brick", "ore", "lumber", "wool");
    public static final Map<String, String> RESOURCES_MAP = Map.of("grain", "emmer", "brick", "travertine", "ore", "copper ore", "lumber", "olive wood", "wool", "peacock");
    public static final String GRAIN = "grain";
    public static final String BRICK = "brick";
    public static final String ORE = "ore";
    public static final String LUMBER = "lumber";
    public static final String WOOL = "wool";
    public static final String EMMER = "emmer";
    public static final String TRAVERTINE = "travertine";
    public static final String COPPER_ORE = "copper ore";
    public static final String OLIVE_WOOD = "olive wood";
    public static final String PEACOCK = "peacock";

    public static final String BANK_PLAYER_ID = "684072366f72202b72406465";

    public static final int MAX_SONG_INDEX = 7;
    public static final double DEFAULT_VOLUME = 0.30;

    // error messages
    // general
    public static final String ERROR_MESSAGE_VALIDATION_FAILED = "Validation failed. Please login again.";
    public static final String ERROR_MESSAGE_TOKEN_FAILURE = "Missing or invalid token. Please login again.";
    public static final String ERROR_MESSAGE_UNKNOWN_ERROR_CODE = "Unknown error. Please try again.";
    public static final String ERROR_MESSAGE_CLIENT_ERROR = "Something went wrong. Please try again.";
    public static final String ERROR_MESSAGE_RATE_LIMIT_REACHED = "Rate limit reached. Please try again later.";

    // messages
    public static final String ERROR_MESSAGE_INACCESSIBLE_PARENT = "You cannot create a message for this parent.";
    public static final String ERROR_MESSAGE_NAMESPACE_OR_PARENT_NOT_FOUND = "Message could not be sent because the namespace or parent was not found.";
    public static final String ERROR_MESSAGE_MESSAGE_NOT_FOUND = "Message not found. Please try again.";

    // games
    public static final String ERROR_MESSAGE_GAME_NOT_FOUND = "Game not found. Please try again.";
    public static final String ERROR_MESSAGE_DELETE_GAME_NO_PERMISSION = "You do not have permission to delete this game.";
    public static final String ERROR_MESSAGE_INVALID_GAMENAME = "There is already a game with this name. Please choose another name.";
    public static final String ERROR_MESSAGE_INVALID_PASSWORD_JOIN = "The entered password is wrong. Please try again.";
    public static final String ERROR_MESSAGE_INVALID_PASSWORD_CREATE = "The password has to be at least 8 characters long. Please choose another password.";
    public static final String ERROR_MESSAGE_ALREADY_JOINED = "You are already joined this game.";

    // auth
    public static final String ERROR_MESSAGE_USERNAME_ALREADY_TAKEN = "This username is already taken. Please choose another username.";
    public static final String ERROR_MESSAGE_INVALID_PASSWORD_OR_USERNAME = "The username or password is invalid. Please try again.";
    public static final String ERROR_MESSAGE_NO_CONNECTION = "No internet connection or server unreachable! Please try again later.";
    public static final String ERROR_MESSAGE_AUTOLOGIN_FAILED = "Autologin failed. Invalid or expired refresh token. Please login with your credentials.";
}
