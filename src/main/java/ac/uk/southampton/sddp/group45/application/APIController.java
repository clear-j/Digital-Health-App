package ac.uk.southampton.sddp.group45.application;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.concurrent.CompletableFuture;

public class APIController {
    private OkHttpClient client = new OkHttpClient();
    private String token = null;
    private Authentication authentication = new Authentication();
    private final String API_BASE_URL = "http://127.0.0.1:8080";

    public APIController() throws NoSuchAlgorithmException {
    }

    public CompletableFuture<Void> authenticate() throws NoSuchAlgorithmException {
        return authentication.oauthLogin().thenAccept(this::setToken);
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getToken() {
        return token;
    }

    private Response makeGetRequest(String url) {
        Request request = new Request.Builder().url(API_BASE_URL + url).header("Authorization", String.format("Bearer %s", token)).build();

        try (Response response = client.newCall(request).execute()) {
            return response;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean isAuthenticated() {
        return makeGetRequest("/user").isSuccessful();
    }
}
