package ac.uk.southampton.sddp.group45.application;

import javafx.beans.value.ObservableValue;
import javafx.concurrent.Worker;
import javafx.scene.Scene;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import okhttp3.*;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

public class Authentication {
    private final String REDIRECT_URL = "https://dev-56m3hydg7j1wyybd.us.auth0.com/mobile";
    private final String CLIENT_ID = "h5scZirS6shBR9wkygtFXFTiQT5hjIlB";
    private final String BASE_URL = "https://dev-56m3hydg7j1wyybd.us.auth0.com";

    private final String verifier;
    private final String challenge;

    public Authentication() throws NoSuchAlgorithmException {
        this.verifier = createCodeVerifier();
        this.challenge = createCodeChallenge(this.verifier);
    }

    private String getURL() throws NoSuchAlgorithmException {
        return String.format("%s/authorize?response_type=code&client_id=%s&redirect_uri=%s&code_challenge_method=S256&code_challenge=%s&scope=openid profile email&audience=fKTmJQk8jryozSBLIXN77t85ePyIa7", BASE_URL, CLIENT_ID, REDIRECT_URL, challenge);
    }

    public static String createCodeVerifier() {
        final SecureRandom sr = new SecureRandom();
        final byte[] code = new byte[32];
        sr.nextBytes(code);

        return Base64.getUrlEncoder().withoutPadding().encodeToString(code);
    }

    public static String createCodeChallenge(final String codeVerifier) throws NoSuchAlgorithmException {
        final byte[] bytes = codeVerifier.getBytes(StandardCharsets.US_ASCII);
        final MessageDigest md = MessageDigest.getInstance("SHA-256");
        md.update(bytes, 0, bytes.length);

        return Base64.getUrlEncoder().withoutPadding().encodeToString(md.digest());
    }

    private String exchangeCode(String accessCode) throws URISyntaxException, IOException, InterruptedException {
        OkHttpClient client = new OkHttpClient();
        RequestBody body = new FormBody.Builder()
                .add("grant_type", "authorization_code")
                .add("client_id", CLIENT_ID)
                .add("code", accessCode)
                .add("code_verifier", verifier)
                .add("redirect_uri", REDIRECT_URL)
                .build();

        Request request = new Request.Builder().post(body).url("https://dev-56m3hydg7j1wyybd.us.auth0.com/oauth/token").build();

        try (Response response = client.newCall(request).execute()) {
            return response.body().string();
        }
    }

    public void oauthLogin() throws NoSuchAlgorithmException {
        Stage stage = new Stage();

        WebView webview = new WebView();
        WebEngine engine = webview.getEngine();

        engine.getLoadWorker().stateProperty().addListener((ObservableValue<? extends Worker.State> observable, Worker.State oldValue, Worker.State newValue) -> {
            if (newValue == Worker.State.SUCCEEDED) {
                String location = engine.getLocation();
                System.out.println(location);
                if (location.contains("code") && location.startsWith(REDIRECT_URL)) {
                    String accessCode = location.substring(location.indexOf("code=") + 5);

                    stage.close();

                    try {
                        String token = exchangeCode(accessCode);
                        System.out.println(token);
                    } catch (URISyntaxException e) {
                        throw new RuntimeException(e);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        });

        engine.load(getURL());

        Scene scene = new Scene(webview);
        stage.setScene(scene);
        stage.show();
    }
}
