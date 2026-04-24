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
import tools.jackson.databind.JavaType;
import tools.jackson.databind.ObjectMapper;

import java.awt.print.Book;
import java.io.IOException;
import java.lang.reflect.Type;
import java.security.NoSuchAlgorithmException;
import java.time.*;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class APIController {
    // API and authentication setup
    private final OkHttpClient client = new OkHttpClient();
    private final AuthenticationController authentication = new AuthenticationController();
    private final ObjectMapper objectMapper = new ObjectMapper();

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
    private final String API_SCHEME = "http";
    private final String API_HOST = "127.0.0.1";
    private final int API_PORT = 8081;

    public APIController() {
    }

    // Authentication
    public CompletableFuture<Void> authenticate() throws NoSuchAlgorithmException {
        return authentication.oauthLogin().thenAccept(this::setToken);
    }

    private LocalDateTime getStartOfMonth(YearMonth yearMonth) {
        return yearMonth.atDay(1).atTime(LocalTime.MIN);
    }

    private LocalDateTime getEndOfMonth(YearMonth yearMonth) {
        return yearMonth.atDay(yearMonth.getMonth().length(Year.isLeap(yearMonth.getYear()))).atTime(LocalTime.MAX);
    }

    // API request
    private <T> APIResponse<T> makeGetRequest(HttpUrl url, JavaType type) {
        Request request = new Request.Builder().url(url).header("Authorization", String.format("Bearer %s", token)).build();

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
    private <T> APIResponse<T> makePostRequest(HttpUrl url, RequestBody body, JavaType type) {
        Request request = new Request.Builder().url(url).header("Authorization", String.format("Bearer %s", token)).post(body).build();

        try (Response response = client.newCall(request).execute()) {
            // Handle typing for deserialisation
            JavaType finalType = objectMapper.getTypeFactory().constructParametricType(APIResponse.class, type);

            // Deserialise JSON response from API into Java class
            String responseBody = response.body().string();

            return objectMapper.readValue(responseBody, finalType);
        } catch (IOException e) {
            return new APIResponse<>(false, "Unknown error");
        }
    }

    // Current user
    public APIResponse<User> getUser() {
        HttpUrl url = new HttpUrl.Builder()
                .scheme(API_SCHEME)
                .host(API_HOST)
                .port(API_PORT)
                .addPathSegment("user")
                .build();

        return makeGetRequest(url, objectMapper.getTypeFactory().constructType(User.class));
    }
    // Fetch all open appointments
    public APIResponse<List<Appointment>> getAvailableAppointments() {
        HttpUrl url = new HttpUrl.Builder()
                .scheme(API_SCHEME)
                .host(API_HOST)
                .port(API_PORT)
                .addPathSegment("availableAppointments")
                .build();

        return makeGetRequest(url, objectMapper.getTypeFactory().constructCollectionType(List.class, Appointment.class));
    }

    // Fetch all open appointments for a specific date
    public APIResponse<List<Appointment>> getAvailableAppointmentsByDate(LocalDate date) {
        HttpUrl url = new HttpUrl.Builder()
                .scheme(API_SCHEME)
                .host(API_HOST)
                .port(API_PORT)
                .addPathSegment("availableAppointmentsByDate")
                .addQueryParameter("dateStart", date.atStartOfDay().toString())
                .addQueryParameter("dateEnd", date.atTime(LocalTime.MAX).toString())
                .build();

        return makeGetRequest(url, objectMapper.getTypeFactory().constructCollectionType(List.class, Appointment.class));
    }

    public APIResponse<List<AppointmentType>> getAppointmentTypes() {
        HttpUrl url = new HttpUrl.Builder()
                .scheme(API_SCHEME)
                .host(API_HOST)
                .port(API_PORT)
                .addPathSegment("appointmentTypes")
                .build();

        return makeGetRequest(url, objectMapper.getTypeFactory().constructCollectionType(List.class, AppointmentType.class));
    }

    // All Bookings
    public APIResponse<List<Booking>> getAllBookings() {
        HttpUrl url = new HttpUrl.Builder()
                .scheme(API_SCHEME)
                .host(API_HOST)
                .port(API_PORT)
                .addPathSegment("allBookings")
                .build();

        return makeGetRequest(url, objectMapper.getTypeFactory().constructCollectionType(List.class, Booking.class));
    }


    // Fetch all appointments
    public APIResponse<List<Appointment>> getBookings() {
        HttpUrl url = new HttpUrl.Builder()
                .scheme(API_SCHEME)
                .host(API_HOST)
                .port(API_PORT)
                .addPathSegment("bookings")
                .build();

        return makeGetRequest(url, objectMapper.getTypeFactory().constructCollectionType(List.class, Booking.class));
    }

    // Book an appointment
    public APIResponse<Appointment> bookAppointment(Integer id, Integer appointmentType) {
        HttpUrl url = new HttpUrl.Builder()
                .scheme(API_SCHEME)
                .host(API_HOST)
                .port(API_PORT)
                .addPathSegment("bookAppointment")
                .build();

        RequestBody requestBody = new FormBody.Builder()
                .add("appointmentId", String.valueOf(id))
                .add("type", String.valueOf(appointmentType))
                .build();

        return makePostRequest(url, requestBody, objectMapper.getTypeFactory().constructType(Appointment.class));
    }

    // Fetch all appointments for a specific date
    public APIResponse<List<Booking>> getBookingsByDate(LocalDate date) {
        HttpUrl url = new HttpUrl.Builder()
                .scheme(API_SCHEME)
                .host(API_HOST)
                .port(API_PORT)
                .addPathSegment("bookingsByDate")
                .addQueryParameter("dateStart", date.atStartOfDay().toString())
                .addQueryParameter("dateEnd", date.atTime(LocalTime.MAX).toString())
                .build();

        return makeGetRequest(url, objectMapper.getTypeFactory().constructCollectionType(List.class, Booking.class));
    }

    public APIResponse<List<Booking>> getBookingsByMonth(YearMonth date) {
        HttpUrl url = new HttpUrl.Builder()
                .scheme(API_SCHEME)
                .host(API_HOST)
                .port(API_PORT)
                .addPathSegment("bookingsByDate")
                .addQueryParameter("dateStart", getStartOfMonth(date).toString())
                .addQueryParameter("dateEnd", getEndOfMonth(date).toString())
                .build();

        return makeGetRequest(url, objectMapper.getTypeFactory().constructCollectionType(List.class, Booking.class));
    }

    public APIResponse<User> updateUserInfo(String nhsNumber, Integer genderIdentity) {
        HttpUrl url = new HttpUrl.Builder()
                .scheme(API_SCHEME)
                .host(API_HOST)
                .port(API_PORT)
                .addPathSegment("updateUserInfo")
                .build();

        RequestBody requestBody = new FormBody.Builder()
                .add("nhsNumber", nhsNumber)
                .add("genderIdentity", String.valueOf(genderIdentity))
                .build();

        return makePostRequest(url, requestBody, objectMapper.getTypeFactory().constructType(User.class));
    }

    public APIResponse<Appointment> updateAppointmentNotes(Integer id, String notes) {
        HttpUrl url = new HttpUrl.Builder()
                .scheme(API_SCHEME)
                .host(API_HOST)
                .port(API_PORT)
                .addPathSegment("updateAppointmentNotes")
                .build();

        RequestBody requestBody = new FormBody.Builder()
                .add("appointmentId", String.valueOf(id))
                .add("notes", notes)
                .build();

        return makePostRequest(url, requestBody, objectMapper.getTypeFactory().constructType(Appointment.class));
    }

    // Add an appointment
    public APIResponse<Appointment> addAppointment(LocalDateTime start, LocalDateTime end) {
        HttpUrl url = new HttpUrl.Builder()
                .scheme(API_SCHEME)
                .host(API_HOST)
                .port(API_PORT)
                .addPathSegment("addAppointment")
                .build();

        RequestBody requestBody = new FormBody.Builder()
                .add("start", start.toString())
                .add("end", end.toString())
                .build();

        return makePostRequest(url, requestBody, objectMapper.getTypeFactory().constructType(Appointment.class));
    }

    // Fetch a currently ongoing appointment
    public APIResponse<Booking> getActiveBooking() {
        HttpUrl url = new HttpUrl.Builder()
                .scheme(API_SCHEME)
                .host(API_HOST)
                .port(API_PORT)
                .addPathSegment("activeBooking")
                .build();

        return makeGetRequest(url, objectMapper.getTypeFactory().constructType(Booking.class));
    }

    public APIResponse<Booking> getNextBooking() {
        HttpUrl url = new HttpUrl.Builder()
                .scheme(API_SCHEME)
                .host(API_HOST)
                .port(API_PORT)
                .addPathSegment("nextBooking")
                .build();

        return makeGetRequest(url, objectMapper.getTypeFactory().constructType(Booking.class));
    }

    // Fetch all clinician appointments
    public APIResponse<List<Appointment>> getPhysicianAppointments() {
        HttpUrl url = new HttpUrl.Builder()
                .scheme(API_SCHEME)
                .host(API_HOST)
                .port(API_PORT)
                .addPathSegment("physicianAppointments")
                .build();

        return makeGetRequest(url, objectMapper.getTypeFactory().constructCollectionType(List.class, Appointment.class));
    }

    // Fetch all clinician appointments for a specific date
    public APIResponse<List<Appointment>> getPhysicianAppointmentsByDate(LocalDate date) {
        HttpUrl url = new HttpUrl.Builder()
                .scheme(API_SCHEME)
                .host(API_HOST)
                .port(API_PORT)
                .addPathSegment("physicianAppointmentsByDate")
                .addQueryParameter("dateStart", date.atStartOfDay().toString())
                .addQueryParameter("dateEnd", date.atTime(LocalTime.MAX).toString())
                .build();

        return makeGetRequest(url, objectMapper.getTypeFactory().constructCollectionType(List.class, Appointment.class));
    }

    public APIResponse<List<GenderIdentity>> getGenderIdentities() {
        HttpUrl url = new HttpUrl.Builder()
                .scheme(API_SCHEME)
                .host(API_HOST)
                .port(API_PORT)
                .addPathSegment("genderIdentities")
                .build();

        return makeGetRequest(url, objectMapper.getTypeFactory().constructCollectionType(List.class, GenderIdentity.class));

    }

    public APIResponse<Void> cancelBooking(Integer bookingId) {
        HttpUrl url = new HttpUrl.Builder()
                .scheme(API_SCHEME)
                .host(API_HOST)
                .port(API_PORT)
                .addPathSegment("cancelBooking")
                .build();

        RequestBody requestBody = new FormBody.Builder()
                .add("bookingId", String.valueOf(bookingId))
                .build();

        return makePostRequest(url, requestBody, objectMapper.getTypeFactory().constructType(Void.class));
    }

    public APIResponse<List<Appointment>> getAvailableAppointmentsInMonth(YearMonth date) {
        HttpUrl url = new HttpUrl.Builder()
                .scheme(API_SCHEME)
                .host(API_HOST)
                .port(API_PORT)
                .addPathSegment("availableAppointmentsByDate")
                .addQueryParameter("dateStart", getStartOfMonth(date).toString())
                .addQueryParameter("dateEnd", getEndOfMonth(date).toString())
                .build();

        return makeGetRequest(url, objectMapper.getTypeFactory().constructCollectionType(List.class, Appointment.class));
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
