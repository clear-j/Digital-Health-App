package ac.uk.southampton.sddp.group45.application.controllers;

import ac.uk.southampton.sddp.group45.application.jsonobjects.Appointment;
import ac.uk.southampton.sddp.group45.application.jsonobjects.User;
import ac.uk.southampton.sddp.group45.application.jsonobjects.UserInfo;
import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import okhttp3.*;
import org.jspecify.annotations.Nullable;
import org.springframework.messaging.converter.JacksonJsonMessageConverter;
import org.springframework.messaging.converter.StringMessageConverter;
import org.springframework.messaging.simp.stomp.*;
import org.springframework.web.socket.WebSocketHttpHeaders;
import org.springframework.web.socket.client.WebSocketClient;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;

import java.io.IOException;
import java.lang.reflect.Type;
import java.security.NoSuchAlgorithmException;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class APIController {
    private final OkHttpClient client = new OkHttpClient();
    private final AuthenticationController authentication = new AuthenticationController();
    private final Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class, new JsonDeserializer<LocalDateTime>() {
                @Override
                public LocalDateTime deserialize(JsonElement json, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
                    return LocalDateTime.parse(json.getAsString());
                }
            })
            .setPrettyPrinting()
            .create();

    private String token = null;
    private final String API_BASE_URL = "http://127.0.0.1:8081";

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

            return client.newCall(request).execute();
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

    public User getUser() {
        try (Response response = makeGetRequest("/user")) {
            String body = response.body().string();

            return gson.fromJson(body, User.class);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Appointment> getAvailableAppointments() {
        try (Response response = makeGetRequest("/availableAppointments")) {
            String body = response.body().string();

            Type appointmentList = new TypeToken<ArrayList<Appointment>>() {}.getType();

            return gson.fromJson(body, appointmentList);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Appointment> getAvailableAppointmentsByDate(Timestamp date) {
        try (Response response = makeGetRequest(String.format("/availableAppointmentsByDate?dateStart=%s&dateEnd=%s",
                Timestamp.valueOf(date.toLocalDateTime().toLocalDate().atStartOfDay()),
                Timestamp.valueOf(date.toLocalDateTime().toLocalDate().atTime(LocalTime.MAX))))) {
            String body = response.body().string();

            Type appointmentList = new TypeToken<ArrayList<Appointment>>() {}.getType();

            return gson.fromJson(body, appointmentList);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Appointment> getAppointments() {
        try (Response response = makeGetRequest("/appointments")) {
            String body = response.body().string();

            Type appointmentList = new TypeToken<ArrayList<Appointment>>() {}.getType();

            return gson.fromJson(body, appointmentList);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean bookAppointment(Integer id) {
        RequestBody body = new FormBody.Builder()
                .add("id", String.valueOf(id))
                .build();

        Response response = makePostRequest("/bookAppointment", body);
        response.close();

        return response.isSuccessful();
    }

    public List<Appointment> getAppointmentsByDate(LocalDateTime date) {
        try (Response response = makeGetRequest(String.format("/appointmentsByDate?dateStart=%s&dateEnd=%s",
                date.toLocalDate().atStartOfDay(),
                date.toLocalDate().atTime(LocalTime.MAX)))) {
            String body = response.body().string();

            System.out.println(body);

            Type appointmentList = new TypeToken<ArrayList<Appointment>>() {}.getType();

            return gson.fromJson(body, appointmentList);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public UserInfo getUserInfo() {
        try (Response response = makeGetRequest("/userInfo")) {
            String body = response.body().string();

            return gson.fromJson(body, UserInfo.class);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean registerUser(String nhsNumber) {
        RequestBody body = new FormBody.Builder()
                .add("nhsNumber", nhsNumber)
                .build();

        Response response = makePostRequest("/register", body);
        response.close();

        return response.isSuccessful();
    }

    public boolean addAppointment(LocalDateTime start, Integer duration) {
        RequestBody body = new FormBody.Builder()
                .add("start", start.toString())
                .add("duration", String.valueOf(duration))
                .build();

        Response response = makePostRequest("/addAppointment", body);
        response.close();

        return response.isSuccessful();
    }

    public Appointment getActiveAppointment() {
        try (Response response = makeGetRequest("/activeAppointment")) {
            String body = response.body().string();

            if (response.body().contentLength() == 0) {
                return null;
            }

            return gson.fromJson(body, Appointment.class);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean isAuthenticated() {
        try (Response response = makeGetRequest("/user")) {
            return response.isSuccessful();
        }
    }

    public StompSession connectWebsocket() {
        WebSocketClient webSocketClient = new StandardWebSocketClient();
        WebSocketStompClient webSocketStompClient = new WebSocketStompClient(webSocketClient);
        webSocketStompClient.setMessageConverter(new JacksonJsonMessageConverter());

        StompHeaders connectHeaders = new StompHeaders();
        connectHeaders.add("Authorization", "Bearer " + token);

        String url = "ws://127.0.0.1:8081/ws";
        return webSocketStompClient.connectAsync(url, new WebSocketHttpHeaders(), connectHeaders, new StompSessionHandlerAdapter() {}).join();
    }
}
