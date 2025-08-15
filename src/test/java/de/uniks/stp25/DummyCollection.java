package de.uniks.stp25;


import de.uniks.stp25.model.dto.rx.LoginResultDTO;
import de.uniks.stp25.model.dto.rx.UserResponseDTO;
import de.uniks.stp25.model.dto.tx.CreateUserDTO;
import okhttp3.MediaType;
import okhttp3.ResponseBody;
import retrofit2.HttpException;
import retrofit2.Response;


/**
 * DummyCollection is a collection of objects that are used in multiple tests.
 * Each class has a section with objects named by example users.
 * Example users of the project are Alice, Bob, ....
 * Please use the users in that order to keep the consistency of the tests.
 */
@SuppressWarnings("unused")
public class DummyCollection {
    // objects needed for login and registration
    public static final CreateUserDTO createUserDtoAlice = new CreateUserDTO("alice", null, "password");
    public static final CreateUserDTO createUserDtoBob = new CreateUserDTO("bob", null, "password2");

    // LoginResultDTOs
    public static final LoginResultDTO loginResultAlice = new LoginResultDTO(
            null, null, "1", "alice", "online", null, "accessTokenAlice", "refreshTokenAlice"
    );
    public static final LoginResultDTO loginResultBob = new LoginResultDTO(
            null, null, "2", "bob", "online", null, "accessTokenBob", "refreshTokenBob"
    );

    // User objects mainly for pregame
    public static final UserResponseDTO userAlice = new UserResponseDTO(null, null, "1", "alice", "online", null);
    public static final UserResponseDTO userBob = new UserResponseDTO(null, null, "2", "bob", "online", null);

    // Exceptions (aktualisierte ResponseBody.create Syntax)
    public static final HttpException httpException400 = new HttpException(Response.error(400,
            ResponseBody.create("message : [Bad Request]", MediaType.get("application/json"))));
    public static final HttpException httpException401 = new HttpException(Response.error(401,
            ResponseBody.create("Unauthorized", MediaType.get("application/json"))));
    public static final HttpException httpException403 = new HttpException(Response.error(403,
            ResponseBody.create("Forbidden", MediaType.get("application/json"))));
    public static final HttpException httpException404 = new HttpException(Response.error(404,
            ResponseBody.create("Not found", MediaType.get("application/json"))));
    public static final HttpException httpException429 = new HttpException(Response.error(429,
            ResponseBody.create("To many requests", MediaType.get("application/json"))));
    public static final HttpException httpException409 = new HttpException(Response.error(409,
            ResponseBody.create("Already taken", MediaType.get("application/json"))));
    public static final HttpException httpException500 = new HttpException(Response.error(500,
            ResponseBody.create("Unknown error", MediaType.get("application/json"))));
}

