package de.uniks.stp25.service;

import de.uniks.stp25.model.User;
import de.uniks.stp25.model.dto.rx.LoginResultDTO;
import de.uniks.stp25.network.REST.AuthApiService;
import io.reactivex.rxjava3.core.Observable;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;

import static de.uniks.stp25.DummyCollection.loginResultAlice;
import static de.uniks.stp25.util.Constants.TOKEN_PATH;
import static de.uniks.stp25.util.Constants.ULTRABYTELABS;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    AuthApiService authApiService;
    @Mock
    User user;

    @Spy
    TokenStorage tokenStorage;

    @InjectMocks
    AuthService authService;

    private String dir;
    private File testDir;
    private File testTokenFile;
    private AutoCloseable mocks;

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        dir = authService.getDir();
        testDir = new File(dir + "/" + ULTRABYTELABS);
        testTokenFile = new File(dir + "/" + ULTRABYTELABS + TOKEN_PATH);

        cleanUpFiles();
    }

    @AfterEach
    void tearDown() throws Exception {
        if (mocks != null) {
            mocks.close();
        }
        cleanUpFiles();
    }

    private void cleanUpFiles() {
        if (testTokenFile.exists() && !testTokenFile.delete()) {
            System.err.println("Warning: Could not delete test token file: " + testTokenFile.getAbsolutePath());
        }
        if (testDir.exists() && !testDir.delete()) {
            System.err.println("Warning: Could not delete test directory: " + testDir.getAbsolutePath());
        }
    }

    @Test
    void login() {
        when(authApiService.login(any())).thenReturn(Observable.just(loginResultAlice));

        authService.login(loginResultAlice.name(), "password").test().assertValue(loginResultAlice);

        verify(authApiService).login(any());
        verify(tokenStorage).setToken(loginResultAlice.accessToken());
        verify(user).setUserID(loginResultAlice._id());
    }

    @Test
    void loginWithToken() {
        String refreshToken = "dummy-refresh-token";
        when(authApiService.refresh(any())).thenReturn(Observable.just(loginResultAlice));

        authService.loginWithToken(refreshToken)
                .test()
                .assertComplete()
                .assertNoErrors()
                .assertValue(result ->
                        result.accessToken().equals(loginResultAlice.accessToken()) &&
                                result._id().equals(loginResultAlice._id())
                );

        verify(authApiService).refresh(argThat(dto -> dto.refreshToken().equals(refreshToken)));
        verify(tokenStorage).setToken(loginResultAlice.accessToken());
        verify(user).setUserID(loginResultAlice._id());
    }

    @Test
    void testGetDir() {
        assertNotNull(dir);
        assertFalse(dir.isEmpty());
    }

    @Test
    void testCreateDirCreatesFolderAndFile() {
        authService.createDir();
        assertTrue(testDir.exists(), "Directory should be created.");
        assertTrue(testTokenFile.exists(), "Token file should be created.");
    }

    @Test
    void testWriteTokenToFile() {
        authService.createDir();
        authService.writeTokenToFile(loginResultAlice);

        assertTrue(testTokenFile.exists());

        try {
            String content = Files.readString(testTokenFile.toPath());
            assertTrue(content.contains("refreshTokenAlice"));
        } catch (IOException e) {
            fail("Could not read token file: " + e.getMessage());
        }
    }

    @Test
    void testGetTokenFromFile() {
        authService.createDir();
        authService.writeTokenToFile(loginResultAlice);

        String token = authService.getTokenFromFile();

        assertEquals(loginResultAlice.refreshToken(), token);
    }

    @Test
    void testRemoveTokenFromFile() {
        authService.createDir();
        authService.writeTokenToFile(loginResultAlice);
        authService.removeTokenFromFile();

        try {
            String content = Files.readString(testTokenFile.toPath());
            assertFalse(content.contains(loginResultAlice.refreshToken()));
        } catch (IOException e) {
            fail("Could not read token file: " + e.getMessage());
        }
    }

    @Test
    void testCreateDirWhenDirectoryAlreadyExists() {
        assertTrue(testDir.mkdirs(), "Setup: Failed to create test directory.");
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        authService.createDir();
        String output = outContent.toString();
        assertTrue(output.contains("Directory already exists."));

        System.setOut(System.out);
    }

    @Test
    void testCreateDirWhenFileAlreadyExists() throws IOException {
        assertTrue(testDir.mkdirs());
        assertTrue(testTokenFile.createNewFile(), "Setup: Failed to create test token file.");
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        authService.createDir();
        String output = outContent.toString();
        assertTrue(output.contains("File already exists."));

        System.setOut(System.out);
    }

    @Test
    void testCreateDirHandlesIOException() {
        AuthService evilAuthService = new AuthService() {
            @Override
            public String getDir() {
                return "/root"; // A directory where we likely don't have write permissions
            }
        };

        RuntimeException thrown = assertThrows(RuntimeException.class, evilAuthService::createDir);
        assertNotNull(thrown.getCause());
        assertInstanceOf(IOException.class, thrown.getCause());
    }

    @Test
    void testGetDirForNonWindowsOS() {
        String originalOsName = System.getProperty("os.name");
        String originalUserHome = System.getProperty("user.home");
        try {
            System.setProperty("os.name", "Linux");
            String fakeHome = "/home/testuser";
            System.setProperty("user.home", fakeHome);

            String dir = authService.getDir();
            assertEquals(fakeHome, dir);
        } finally {
            System.setProperty("os.name", originalOsName);
            System.setProperty("user.home", originalUserHome);
        }
    }

    @Test
    void testRemoveTokenFromFileHandlesIOException() {
        AuthService evilAuthService = new AuthService() {
            @Override
            public String getDir() {
                return "/non_existent_dir_123456789";
            }
        };
        assertThrows(RuntimeException.class, evilAuthService::removeTokenFromFile);
    }

    @Test
    void testGetTokenFromFileHandlesIOException() {
        AuthService evilAuthService = new AuthService() {
            @Override
            public String getDir() {
                return "/non_existent_dir_123456";
            }
        };
        assertThrows(RuntimeException.class, evilAuthService::getTokenFromFile);
    }

    @Test
    void testGetTokenFromFileReturnsNullWhenTokenMissing() throws IOException {
        authService.createDir();
        String jsonContent = "{\"someOtherKey\": \"someValue\"}";
        Files.write(testTokenFile.toPath(), jsonContent.getBytes());

        String result = authService.getTokenFromFile();
        assertNull(result);
    }

    @Test
    void testWriteTokenToFileHandlesIOException() {
        AuthService evilAuthService = new AuthService() {
            @Override
            public String getDir() {
                return "/not_writable_987654321";
            }
        };
        LoginResultDTO dto = new LoginResultDTO("c", "u", "id", "name", "s", "a", "acc", "ref");
        assertThrows(RuntimeException.class, () -> evilAuthService.writeTokenToFile(dto));
    }
}