package ac.uk.southampton.sddp.group45.application.controllers;

import ac.uk.southampton.sddp.group45.application.APIResponse;
import ac.uk.southampton.sddp.group45.application.jsonobjects.*;
import com.google.gson.*;
import lombok.Getter;
import lombok.Setter;
import okhttp3.*;
import org.springframework.messaging.converter.JacksonJsonMessageConverter;
import org.springframework.messaging.simp.stomp.*;
import org.springframework.web.socket.WebSocketHttpHeaders;
import org.springframework.web.socket.client.WebSocketClient;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.type.TypeFactory;

import java.io.IOException;
import java.lang.reflect.Type;
import java.security.NoSuchAlgorithmException;
import java.time.*;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class APIController {
    // API and authentication setup
    private final OkHttpClient client = new OkHttpClient();
    private final AuthenticationController authentication = new AuthenticationController();
    private ObjectMapper objectMapper = new ObjectMapper();

    private final Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class, new JsonDeserializer<LocalDateTime>() {
                @Override
                public LocalDateTime deserialize(JsonElement json, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
                    return LocalDateTime.parse(json.getAsString());
                }
            })
            .setPrettyPrinting()
            .create();

    @Getter
    @Setter
    private String token = null;

    // API URL
    private final String API_BASE_URL = "http://127.0.0.1:8081";

    public APIController() {
    }

    // Authentication
    public CompletableFuture<Void> authenticate() throws NoSuchAlgorithmException {
        return authentication.oauthLogin().thenAccept(this::setToken);
    }

    // API request
    private <T> APIResponse<T> makeGetRequest(String url, JavaType type) {
        Request request = new Request.Builder().url(API_BASE_URL + url).header("Authorization", String.format("Bearer %s", token)).build();

        try (Response response = client.newCall(request).execute()) {
            if (response.code() != 200) {
                return new APIResponse<>(false, "Unsuccessful request");
            }

            // Handle typing for deserialisation
            JavaType finalType = objectMapper.getTypeFactory().constructParametricType(APIResponse.class, type);

            // Deserialise JSON response from API into Java class
            String responseBody = response.body().string();
            return objectMapper.readValue(responseBody, finalType);
        } catch (IOException e) {
            return new APIResponse<>(false, "Unknown error");
        }
    }

    // API input
    private Response makePostRequest(String url, RequestBody body) {
        Request request = new Request.Builder().url(API_BASE_URL + url).header("Authorization", String.format("Bearer %s", token)).post(body).build();

        try {
            return client.newCall(request).execute();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    // Current user
    public APIResponse<User> getUser() {
        return makeGetRequest("/user", objectMapper.getTypeFactory().constructType(User.class));
    }

    // Fetch all open appointments
    public APIResponse<List<Appointment>> getAvailableAppointments() {
        return makeGetRequest("/availableAppointments", objectMapper.getTypeFactory().constructCollectionType(List.class, Appointment.class));
    }

    // Fetch all open appointments for a specific date
    public APIResponse<List<Appointment>> getAvailableAppointmentsByDate(LocalDate date) {
        return makeGetRequest(String.format("/availableAppointmentsByDate?dateStart=%s&dateEnd=%s",
                date.atStartOfDay(),
                date.atTime(LocalTime.MAX)), objectMapper.getTypeFactory().constructCollectionType(List.class, Appointment.class));
    }

    public APIResponse<List<AppointmentType>> getAppointmentTypes() {
        return makeGetRequest("/appointmentTypes", objectMapper.getTypeFactory().constructCollectionType(List.class, AppointmentType.class));
    }

    // Fetch all appointments
    public APIResponse<List<Appointment>> getAppointments() {
        return makeGetRequest("/appointments", objectMapper.getTypeFactory().constructCollectionType(List.class, Appointment.class));
    }

    // Book an appointment
    public APIResponse<Appointment> bookAppointment(Integer id, Integer appointmentType) {
        RequestBody requestBody = new FormBody.Builder()
                .add("id", String.valueOf(id))
                .add("type", String.valueOf(appointmentType))
                .build();

        try (Response response = makePostRequest("/bookAppointment", requestBody)) {
            String responseBody = response.body().string();

            return new ObjectMapper().readValue(responseBody, new TypeReference<>() {});
        } catch (IOException e) {
            return new APIResponse<>(false, "Unknown error");
        }
    }

    // Fetch all appointments for a specific date
    public APIResponse<List<Appointment>> getAppointmentsByDate(LocalDate date) {
        return makeGetRequest(String.format("/appointmentsByDate?dateStart=%s&dateEnd=%s",
                date.atStartOfDay(),
                date.atTime(LocalTime.MAX)), objectMapper.getTypeFactory().constructCollectionType(List.class, Appointment.class));
    }

    // Fetch user info
    public APIResponse<UserInfo> getUserInfo() {
        return makeGetRequest("/userInfo", objectMapper.getTypeFactory().constructType(UserInfo.class));
    }

    public APIResponse<UserInfo> updateUserInfo(String nhsNumber, Integer genderIdentity) {
        RequestBody requestBody = new FormBody.Builder()
                .add("nhsNumber", nhsNumber)
                .add("genderIdentity", String.valueOf(genderIdentity))
                .build();

        try (Response response = makePostRequest("/updateUserInfo", requestBody)) {
            String responseBody = response.body().string();

            return new ObjectMapper().readValue(responseBody, new TypeReference<>() {});
        } catch (IOException e) {
            return new APIResponse<>(false, "Unknown error");
        }
    }

    // Add an appointment
    public APIResponse<Appointment> addAppointment(LocalDateTime start, Integer duration) {
        RequestBody requestBody = new FormBody.Builder()
                .add("start", start.toString())
                .add("duration", String.valueOf(duration))
                .build();

        try (Response response = makePostRequest("/addAppointment", requestBody)) {
            String responseBody = response.body().string();

            return new ObjectMapper().readValue(responseBody, new TypeReference<>() {});
        } catch (IOException e) {
            return new APIResponse<>(false, "Unknown error");
        }
    }

    // Fetch a currently ongoing appointment
    public APIResponse<Appointment> getActiveAppointment() {
        return makeGetRequest("/activeAppointment", objectMapper.getTypeFactory().constructType(Appointment.class));
    }

    public APIResponse<Appointment> getNextAppointment() {
        return makeGetRequest("/nextAppointment", objectMapper.getTypeFactory().constructType(Appointment.class));
    }

    // Fetch all booked clinician appointments
    public APIResponse<List<Appointment>> getBookedClinicianAppointments() {
        return makeGetRequest("/bookedClinicianAppointments", objectMapper.getTypeFactory().constructCollectionType(List.class, Appointment.class));
    }

    // Fetch all booked clinician appointments for a specific date
    public APIResponse<List<Appointment>> getBookedClinicianAppointmentsByDate(LocalDate date) {
        return makeGetRequest(String.format("/bookedClinicianAppointmentsByDate?dateStart=%s&dateEnd=%s",
                date.atStartOfDay(),
                date.atTime(LocalTime.MAX)), objectMapper.getTypeFactory().constructCollectionType(List.class, Appointment.class));
    }

    // Fetch all clinician appointments
    public APIResponse<List<Appointment>> getClinicianAppointments() {
        return makeGetRequest("/clinicianAppointments", objectMapper.getTypeFactory().constructCollectionType(List.class, Appointment.class));
    }

    // Fetch all clinician appointments for a specific date
    public APIResponse<List<Appointment>> getClinicianAppointmentsByDate(LocalDate date) {
        return makeGetRequest(String.format("/clinicianAppointmentsByDate?dateStart=%s&dateEnd=%s",
                date.atStartOfDay(),
                date.atTime(LocalTime.MAX)), objectMapper.getTypeFactory().constructCollectionType(List.class, Appointment.class));
    }

    public APIResponse<List<GenderIdentity>> getGenderIdentities() {
        return makeGetRequest("/genderIdentities", objectMapper.getTypeFactory().constructCollectionType(List.class, GenderIdentity.class));
    }

    public APIResponse<Appointment> cancelAppointment(Integer appointmentId) {
        RequestBody requestBody = new FormBody.Builder()
                .add("appointmentId", String.valueOf(appointmentId))
                .build();

        try (Response response = makePostRequest("/cancelAppointment", requestBody)) {
            String responseBody = response.body().string();

            return new ObjectMapper().readValue(responseBody, new TypeReference<>() {});
        } catch (IOException e) {
            return new APIResponse<>(false, "Unknown error");
        }
    }

    public APIResponse<List<Appointment>> getAppointmentsByMonthYear(YearMonth date) {
        return makeGetRequest(
                String.format("/availableAppointmentsByDate?dateStart=%s&dateEnd=%s",
                        LocalDateTime.of(date.getYear(), date.getMonth(), 1, 0, 0),
                        LocalDateTime.of(date.getYear(), date.getMonth(), date.getMonth().length(Year.isLeap(date.getYear())), LocalDateTime.MAX.getHour(), LocalDateTime.MAX.getMinute())
                ), objectMapper.getTypeFactory().constructCollectionType(List.class, Appointment.class));
    }

    public boolean isAuthenticated() {
        return getUser().isSuccessful();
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
