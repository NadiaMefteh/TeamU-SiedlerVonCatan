package de.uniks.stp25.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import de.uniks.stp25.model.User;
import de.uniks.stp25.model.dto.rx.LoginResultDTO;
import de.uniks.stp25.model.dto.tx.LoginDTO;
import de.uniks.stp25.model.dto.tx.RefreshDTO;
import de.uniks.stp25.network.REST.AuthApiService;
import io.reactivex.rxjava3.core.Observable;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.io.File;
import java.io.IOException;

import static de.uniks.stp25.util.Constants.*;

@Singleton
public class AuthService {

    @Inject
    AuthApiService authApiService;
    @Inject
    TokenStorage tokenStorage;
    @Inject
    User user;

    @Inject
    public AuthService() {
    }


    // Login with the given username and password
    public Observable<LoginResultDTO> login(String username, String password) {
        return authApiService
                .login(new LoginDTO(username, password))
                .doOnNext(loginResultDTO -> {
                    String tmp_ac = loginResultDTO.accessToken();// todo remove
                    System.out.println(tmp_ac);
                    tokenStorage.setToken(tmp_ac);
                    user.setUserID(loginResultDTO._id());
                });
    }

    public Observable<LoginResultDTO> loginWithToken(String refreshToken) {
        return authApiService.refresh(new RefreshDTO(refreshToken))
                .doOnNext(loginResultDTO -> {
                    tokenStorage.setToken(loginResultDTO.accessToken());
                    user.setUserID(loginResultDTO._id());
                });
    }

    public void createDir() {
        String dir = getDir();

        File directory = new File(dir + "/" + ULTRABYTELABS);
        if (directory.mkdir()) {
            System.out.println("Created directory: " + directory.getName());
        } else {
            System.out.println("Directory already exists.");
        }
        File tokenFile = new File(dir + "/" + ULTRABYTELABS + TOKEN_PATH);
        try {
            if (tokenFile.createNewFile()) {
                System.out.println("File created: " + tokenFile.getName());
            } else {
                System.out.println("File already exists.");
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public String getDir() {
        String os = (System.getProperty("os.name")).toLowerCase();
        if (os.contains("win")) {
            return System.getenv("AppData");
        } else {
            return System.getProperty("user.home");
        }
    }

    public void writeTokenToFile(LoginResultDTO result) {
        ObjectMapper objectMapper = new ObjectMapper();
        ObjectNode jsonNode = objectMapper.createObjectNode();
        jsonNode.put(REFRESH_TOKEN, result.refreshToken());
        try {
            objectMapper.writeValue(new File(getDir() + "/" + ULTRABYTELABS + TOKEN_PATH), jsonNode);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void removeTokenFromFile() {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            JsonNode jsonNode = objectMapper.readTree(new File(getDir() + "/" + ULTRABYTELABS + TOKEN_PATH));
            if (jsonNode.has(REFRESH_TOKEN)) {
                ((ObjectNode) jsonNode).remove(REFRESH_TOKEN);
                objectMapper.writeValue(new File(getDir() + "/" + ULTRABYTELABS + TOKEN_PATH), jsonNode);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public String getTokenFromFile() {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            JsonNode jsonNode = objectMapper.readTree(new File(getDir() + "/" + ULTRABYTELABS + TOKEN_PATH));
            if (jsonNode.has(REFRESH_TOKEN) && !jsonNode.get(REFRESH_TOKEN).isNull()) {
                return jsonNode.get(REFRESH_TOKEN).asText();
            } else {
                return null;
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}

