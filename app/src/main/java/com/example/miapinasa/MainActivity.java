package com.example.miapinasa;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {

    private TextView tvTitle, tvDate, tvExplanation;
    private ImageView imageViewApod;
    private Button btnLoadData;
    private Button btnLoadAsteroide;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Enlazar las vistas del XML con Java
        tvTitle = findViewById(R.id.tvTitle);
        tvDate = findViewById(R.id.tvDate);
        tvExplanation = findViewById(R.id.tvExplanation);
        imageViewApod = findViewById(R.id.imageViewApod);
        btnLoadData = findViewById(R.id.btnLoadData);
        btnLoadAsteroide = findViewById(R.id.btnLoadAsteroide);


        // Configurar el botón para cargar los datos
        btnLoadData.setOnClickListener(v -> loadNasaData());
       // Configurar el botón de asteroide
        btnLoadAsteroide.setOnClickListener(v -> loadAsteroidData());
    }
    private void loadNasaData() {
        // Ejecutamos la llamada en un hilo secundario para no bloquear la app
        new Thread(() -> {
            try {
                NasaApodClient client = new NasaApodClient();
                JSONObject apodData = client.getApodData();

                // Extraer la información de la respuesta JSON
                String imageUrl = apodData.getString("url");
                String title = apodData.getString("title");
                String date = apodData.getString("date");
                String explanation = apodData.getString("explanation");

                // Descargar la imagen
                Bitmap bitmap = downloadImage(imageUrl);

                // Volver al hilo principal para actualizar la interfaz
                runOnUiThread(() -> {
                    tvTitle.setText(title);
                    tvDate.setText(date);
                    tvExplanation.setText(explanation);
                    if (bitmap != null) {
                        imageViewApod.setImageBitmap(bitmap);
                    }
                });

            } catch (Exception e) {
                Log.e("NasaApp", "Error al obtener datos", e);
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Error al cargar los datos", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    // Metodo auxiliar para descargar la imagen a partir de su URL
    private Bitmap downloadImage(String urlString) {
        try {
            URL url = new URL(urlString);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setDoInput(true);
            connection.connect();
            InputStream input = connection.getInputStream();
            return BitmapFactory.decodeStream(input);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    // Metodo para cargar y procesar los asteroides
    private void loadAsteroidData() {
        new Thread(() -> {
            try {
                NasaApodClient client = new NasaApodClient();
                JSONObject asteroidData = client.getAsteroidData();

                // El JSON de Asteroides está estructurado por fechas
                JSONObject nearEarthObjects = asteroidData.getJSONObject("near_earth_objects");

                // Entramos en la lista de asteroides de la fecha que pedimos
                org.json.JSONArray asteroidsArray = nearEarthObjects.getJSONArray("2024-01-01");

                // Cogemos el primer asteroide de esa lista
                JSONObject firstAsteroid = asteroidsArray.getJSONObject(0);

                // Extraemos el nombre y si es peligroso
                String name = firstAsteroid.getString("name");
                boolean isHazardous = firstAsteroid.getBoolean("is_potentially_hazardous_asteroid");

                // Extraemos el diámetro máximo (viene anidado en varios objetos)
                JSONObject diameterObj = firstAsteroid.getJSONObject("estimated_diameter").getJSONObject("meters");
                double maxDiameter = diameterObj.getDouble("estimated_diameter_max");

                // Preparamos los textos para nuestra interfaz
                String title = "Asteroide: " + name;
                String date = "Aproximación a la Tierra: 2024-01-01";
                String explanation = "Diámetro máximo estimado: " + String.format("%.2f", maxDiameter) + " metros.\n\n" +
                        "¿Es potencialmente peligroso para la Tierra?: " + (isHazardous ? "¡SÍ, CUIDADO!" : "No, estamos a salvo.");

                // Volver al hilo principal para pintar la interfaz
                runOnUiThread(() -> {
                    tvTitle.setText(title);
                    tvDate.setText(date);
                    tvExplanation.setText(explanation);
                    // Como no hay foto de asteroides, vaciamos el ImageView
                    imageViewApod.setImageDrawable(null);
                });

            } catch (Exception e) {
                Log.e("NasaApp", "Error al obtener datos de Asteroides", e);
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Error al cargar Asteroides", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }
}