package ac.uk.southampton.sddp.group45.application.controllers;

import ac.uk.southampton.sddp.group45.application.jsonobjects.Appointment;
import ac.uk.southampton.sddp.group45.application.jsonobjects.User;
import ac.uk.southampton.sddp.group45.application.jsonobjects.UserInfo;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import okhttp3.*;

import java.io.IOException;
import java.lang.reflect.Type;
import java.security.NoSuchAlgorithmException;
import java.sql.Timestamp;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class APIController {
    private final OkHttpClient client = new OkHttpClient();
    private final AuthenticationController authentication = new AuthenticationController();
    private final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    private String token = null;

    // Use school server URL
    private final String API_BASE_URL = "http://svm00633.ecs.soton.ac.uk:8080";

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
        Request request = new Request.Builder()
                .url(API_BASE_URL + url)
                .header("Authorization", String.format("Bearer %s", token))
                .build();

        try {
            return client.newCall(request).execute();
        } catch (IOException e) {
            System.err.println("[API] Connection error: " + e.getMessage());
            return null;
        }
    }

    private Response makePostRequest(String url, RequestBody body) {
        Request request = new Request.Builder()
                .url(API_BASE_URL + url)
                .header("Authorization", String.format("Bearer %s", token))
                .post(body)
                .build();

        try {
            return client.newCall(request).execute();
        } catch (IOException e) {
            System.err.println("[API] Connection error: " + e.getMessage());
            return null;
        }
    }

    private boolean isValidJson(String body, String startChar) {
        return body != null && !body.trim().isEmpty() && body.trim().startsWith(startChar);
    }

    public User getUser() {
        try {
            Response response = makeGetRequest("/user");
            if (response == null) return null;

            String body = response.body().string();
            response.close();

            if (!response.isSuccessful() || !isValidJson(body, "{")) {
                System.err.println("[API] getUser failed: " + body);
                return null;
            }

            return gson.fromJson(body, User.class);
        } catch (Exception e) {
            System.err.println("[API] getUser error: " + e.getMessage());
            return null;
        }
    }

    public List<Appointment> getAvailableAppointments() {
        try {
            Response response = makeGetRequest("/availableAppointments");
            if (response == null) return new ArrayList<>();

            String body = response.body().string();
            response.close();

            if (!response.isSuccessful() || !isValidJson(body, "[")) {
                return new ArrayList<>();
            }

            Type appointmentList = new TypeToken<ArrayList<Appointment>>() {}.getType();
            return gson.fromJson(body, appointmentList);
        } catch (Exception e) {
            System.err.println("[API] getAvailableAppointments error: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<Appointment> getAvailableAppointmentsByDate(Timestamp date) {
        try {
            Response response = makeGetRequest(String.format("/availableAppointmentsByDate?date=%s", date));
            if (response == null) return new ArrayList<>();

            String body = response.body().string();
            response.close();

            if (!response.isSuccessful() || !isValidJson(body, "[")) {
                return new ArrayList<>();
            }

            Type appointmentList = new TypeToken<ArrayList<Appointment>>() {}.getType();
            return gson.fromJson(body, appointmentList);
        } catch (Exception e) {
            System.err.println("[API] getAvailableAppointmentsByDate error: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<Appointment> getAppointments() {
        try {
            Response response = makeGetRequest("/appointments");
            if (response == null) return new ArrayList<>();

            String body = response.body().string();
            response.close();

            System.out.println("[API] getAppointments response: " + body);

            if (!response.isSuccessful() || !isValidJson(body, "[")) {
                return new ArrayList<>();
            }

            Type appointmentList = new TypeToken<ArrayList<Appointment>>() {}.getType();
            return gson.fromJson(body, appointmentList);
        } catch (Exception e) {
            System.err.println("[API] getAppointments error: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public boolean bookAppointment(Integer id) {
        try {
            RequestBody body = new FormBody.Builder()
                    .add("id", String.valueOf(id))
                    .build();

            Response response = makePostRequest("/bookAppointment", body);
            if (response == null) return false;

            boolean success = response.isSuccessful();
            response.close();
            return success;
        } catch (Exception e) {
            System.err.println("[API] bookAppointment error: " + e.getMessage());
            return false;
        }
    }

    public List<Appointment> getAppointmentsByDate(Timestamp date) {
        try {
            Response response = makeGetRequest(String.format("/appointmentsByDate?dateStart=%s&dateEnd=%s",
                    Timestamp.valueOf(date.toLocalDateTime().toLocalDate().atStartOfDay()),
                    Timestamp.valueOf(date.toLocalDateTime().toLocalDate().atTime(LocalTime.MAX))));
            if (response == null) return new ArrayList<>();

            String body = response.body().string();
            response.close();

            if (!response.isSuccessful() || !isValidJson(body, "[")) {
                return new ArrayList<>();
            }

            Type appointmentList = new TypeToken<ArrayList<Appointment>>() {}.getType();
            return gson.fromJson(body, appointmentList);
        } catch (Exception e) {
            System.err.println("[API] getAppointmentsByDate error: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public UserInfo getUserInfo() {
        try {
            Response response = makeGetRequest("/userinfo");
            if (response == null) return null;

            String body = response.body().string();
            response.close();

            if (!response.isSuccessful() || !isValidJson(body, "{")) {
                System.err.println("[API] getUserInfo failed: " + body);
                return null;
            }

            return gson.fromJson(body, UserInfo.class);
        } catch (Exception e) {
            System.err.println("[API] getUserInfo error: " + e.getMessage());
            return null;
        }
    }

    public boolean registerUser(String nhsNumber) {
        try {
            RequestBody body = new FormBody.Builder()
                    .add("nhsNumber", nhsNumber)
                    .build();

            Response response = makePostRequest("/register", body);
            if (response == null) return false;

            boolean success = response.isSuccessful();
            response.close();
            return success;
        } catch (Exception e) {
            System.err.println("[API] registerUser error: " + e.getMessage());
            return false;
        }
    }

    public boolean isAuthenticated() {
        if (token == null || token.isEmpty()) {
            return false;
        }
        try {
            Response response = makeGetRequest("/user");
            if (response == null) return false;

            boolean success = response.isSuccessful();
            response.close();
            return success;
        } catch (Exception e) {
            System.err.println("[API] isAuthenticated error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Add a new availability slot (for clinicians) - User Story #5
     * @param start Start timestamp of the slot
     * @param durationMinutes Duration in minutes
     * @return true if added successfully
     */
    public boolean addAvailability(Timestamp start, int durationMinutes) {
        try {
            RequestBody body = new FormBody.Builder()
                    .add("start", start.toString())
                    .add("duration", String.valueOf(durationMinutes))
                    .build();

            Response response = makePostRequest("/addAvailability", body);
            if (response == null) return false;

            boolean success = response.isSuccessful();
            response.close();
            return success;
        } catch (Exception e) {
            System.err.println("[API] addAvailability error: " + e.getMessage());
            return false;
        }
    }
}














































