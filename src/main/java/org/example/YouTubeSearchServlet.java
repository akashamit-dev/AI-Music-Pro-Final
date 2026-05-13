package org.example;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Properties;

@WebServlet("/search")
public class YouTubeSearchServlet extends HttpServlet {

    // Class level par sirf declare karo, initialize nahi
    private String API_KEY;

    @Override
    public void init() throws ServletException {
        // Pehle System Environment se key dhoondho (Render ke liye)
        API_KEY = System.getenv("YOUTUBE_API_KEY");

        // Agar environment mein nahi mili (Local testing ke liye), toh purana method try karo
        if (API_KEY == null || API_KEY.isEmpty()) {
            API_KEY = loadKeyFromProperties();
        }
    }

    private String loadKeyFromProperties() {
        Properties props = new Properties();
        try (InputStream input = getServletContext().getResourceAsStream("/WEB-INF/classes/config.properties")) {
            if (input != null) {
                props.load(input);
                return props.getProperty("youtube.api.key");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return "KEY_NOT_FOUND";
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String searchQuery = request.getParameter("q");
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        if (searchQuery == null || searchQuery.trim().isEmpty() || "KEY_NOT_FOUND".equals(API_KEY)) {
            out.print("[]");
            return;
        }

        try {
            // Encode the query to handle special characters
            String encodedQuery = java.net.URLEncoder.encode(searchQuery, "UTF-8");

            String apiUrl = "https://www.googleapis.com/youtube/v3/search?part=snippet&maxResults=10&q="
                    + encodedQuery + "&type=video&key=" + API_KEY;

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest apiRequest = HttpRequest.newBuilder().uri(URI.create(apiUrl)).build();
            HttpResponse<String> apiResponse = client.send(apiRequest, HttpResponse.BodyHandlers.ofString());

            // GSON Parsing logic ekdum sahi hai aapka
            JsonObject jsonObject = JsonParser.parseString(apiResponse.body()).getAsJsonObject();

            // Error handling: Agar API key galat ho toh items nahi milenge
            if (!jsonObject.has("items")) {
                out.print("[]");
                return;
            }

            JsonArray items = jsonObject.getAsJsonArray("items");
            JsonArray myAppResponse = new JsonArray();

            for (JsonElement el : items) {
                JsonObject item = el.getAsJsonObject();
                JsonObject snippet = item.getAsJsonObject("snippet");
                JsonObject song = new JsonObject();

                song.addProperty("title", snippet.get("title").getAsString());
                song.addProperty("artist", snippet.get("channelTitle").getAsString());
                song.addProperty("videoId", item.getAsJsonObject("id").get("videoId").getAsString());

                myAppResponse.add(song);
            }
            out.print(myAppResponse.toString());

        } catch (Exception e) {
            e.printStackTrace();
            out.print("[]");
        }
    }
}