package de.uniks.stp25.service;

import javax.inject.Inject;
import javax.inject.Singleton;
import de.uniks.stp25.Main;
import java.util.prefs.Preferences;

@Singleton
public class PrefService {
    private final Preferences preferences = Preferences.userNodeForPackage(Main.class);

    @Inject
    public PrefService() {
    }

    public String getRefreshToken() {
        return preferences.get("refreshToken", "");
    }

    public void setRefreshToken(String refreshToken) {
        preferences.put("refreshToken", refreshToken);
    }
}