package com.example.miapinasa;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Random;
import org.json.JSONException;
import org.json.JSONObject;

// Clase que se encarga de realizar la solicitud a la API de la NASA para obtener los datos de la foto del día
public class NasaApodClient {

    // URL base de la API de la NASA para obtener la foto del día
    private static final String NASA_APOD_API_URL = "https://api.nasa.gov/planetary/apod";
    // URL para la API de Asteroides (NeoWs)
    private static final String NASA_ASTEROID_API_URL = "https://api.nasa.gov/neo/rest/v1/feed";
    // Clave de la API
    private static final String API_KEY = "YRJ2echHSaxOgsARQSk8gxHB7byYoxPuIgBL33nR";

    // Metodo público que realiza la solicitud a la API y devuelve un objeto JSON con los datos de la respuesta
    public JSONObject getApodData() throws IOException, JSONException {
        // Generar una fecha aleatoria y agregarla a la URL
        String randomDate = getRandomDate();

        // Añadir el date a la URL
        String urlWithParams = NASA_APOD_API_URL + "?api_key=" + API_KEY + "&date=" + randomDate;

        // Se crea un objeto URL con la URL construida
        URL url = new URL(urlWithParams);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        int responseCode = conn.getResponseCode();

        if (responseCode != HttpURLConnection.HTTP_OK) {
            throw new IOException("Error en la solicitud: " + responseCode);
        }

        BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        String inputLine;
        StringBuilder response = new StringBuilder();

        while ((inputLine = in.readLine()) != null) {
            response.append(inputLine);
        }
        in.close();

        // Se convierte la respuesta en un objeto JSON y se retorna
        return new JSONObject(response.toString());
    }

    // Metodo para generar una fecha aleatoria en el pasado (por ejemplo, en los últimos 10 años)
    private String getRandomDate() {
        // Desarrollar metodo
        Calendar calendar = Calendar.getInstance();
        Random random = new Random();

        // 10 años son aproximadamente 3650 días. Restamos un número aleatorio de días.
        int daysToSubtract = random.nextInt(3650);
        calendar.add(Calendar.DAY_OF_YEAR, -daysToSubtract);

        // Formatear a YYYY-MM-DD
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        return dateFormat.format(calendar.getTime());
    }

    // Metodo para obtener datos de Asteroides
    public JSONObject getAsteroidData() throws IOException, JSONException {
        // Usaremos una fecha fija (ej: 1 de enero de 2024) para asegurar que siempre haya datos
        String date = "2024-01-01";
        String urlWithParams = NASA_ASTEROID_API_URL + "?start_date=" + date + "&end_date=" + date + "&api_key=" + API_KEY;

        URL url = new URL(urlWithParams);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");

        if (conn.getResponseCode() != HttpURLConnection.HTTP_OK) {
            throw new IOException("Error en Asteroides: " + conn.getResponseCode());
        }

        BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        String inputLine;
        StringBuilder response = new StringBuilder();
        while ((inputLine = in.readLine()) != null) {
            response.append(inputLine);
        }
        in.close();

        return new JSONObject(response.toString());
    }
}