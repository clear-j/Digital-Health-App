package ac.uk.southampton.sddp.group45.application.controllers;

import ac.uk.southampton.sddp.group45.application.jsonobjects.User;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import okhttp3.*;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.concurrent.CompletableFuture;

public class APIController {
    private final OkHttpClient client = new OkHttpClient();
    private final AuthenticationController authentication = new AuthenticationController();
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    private String token = null;
    private final String API_BASE_URL = "http://127.0.0.1:8080";

    public APIController() {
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

        try {
            Response response = client.newCall(request).execute();

            return response;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private Response makePostRequest(String url, RequestBody body) {
        Request request = new Request.Builder().url(API_BASE_URL + url).header("Authorization", String.format("Bearer %s", token)).post(body).build();

        try {
            return client.newCall(request).execute();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public User getUserInfo() {
        try (Response response = makeGetRequest("/user")) {
            String body = response.body().string();

            return gson.fromJson(body, User.class);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void createAppointment(String physicianId, String start, Integer duration) {
        RequestBody body = new FormBody.Builder()
                .add("physicianId", physicianId)
                .add("start", start)
                .add("duration", String.valueOf(duration))
                .build();
        Response response = makePostRequest("/appointment", body);
        response.close();
    }

    public String getAppointments() {
        try (Response response = makeGetRequest("/availableAppointments")) {
            return response.body().string();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean isAuthenticated() {
        try (Response response = makeGetRequest("/user")) {
            return response.isSuccessful();
        }
    }
}
