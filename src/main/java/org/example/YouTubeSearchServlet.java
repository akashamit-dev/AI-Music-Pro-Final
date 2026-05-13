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
import java.io.PrintWriter;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@WebServlet("/search")
public class YouTubeSearchServlet extends HttpServlet {

    // 🔴 APNI API KEY YAHAN DAALEIN
    private final String API_KEY = "AIzaSyCEHrgUUKJGe4GI_6QcLeTEu1gyV1dRRHc";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String searchQuery = request.getParameter("q");
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        if (searchQuery == null || searchQuery.trim().isEmpty()) {
            out.print("[]");
            return;
        }

        try {
            // Official Google API URL
            String apiUrl = "https://www.googleapis.com/youtube/v3/search?part=snippet&maxResults=10&q="
                    + searchQuery.replace(" ", "%20") + "&type=video&key=" + API_KEY;

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest apiRequest = HttpRequest.newBuilder().uri(URI.create(apiUrl)).build();
            HttpResponse<String> apiResponse = client.send(apiRequest, HttpResponse.BodyHandlers.ofString());

            JsonObject jsonObject = JsonParser.parseString(apiResponse.body()).getAsJsonObject();
            JsonArray items = jsonObject.getAsJsonArray("items");

            JsonArray myAppResponse = new JsonArray();

            for (JsonElement el : items) {
                JsonObject item = el.getAsJsonObject();
                JsonObject snippet = item.getAsJsonObject("snippet");
                JsonObject song = new JsonObject();

                song.addProperty("title", snippet.get("title").getAsString());
                song.addProperty("artist", snippet.get("channelTitle").getAsString());
                song.addProperty("duration", "Live"); // Official API search mein duration alag se leni padti hai, abhi 'Live' rakhte hain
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