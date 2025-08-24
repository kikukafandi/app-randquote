package com.kikuk.randomquote;

import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.view.View;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {
    private TextView textView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        textView = findViewById(R.id.todayQuote);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        fetchQuote();
    }

    public void onBtnClick(View view){
        fetchQuote();
    }
    private void fetchQuote() {
        new Thread(() -> {
            try {
                URL url = new URL("https://api.api-ninjas.com/v1/quotes");
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setRequestProperty("X-Api-Key", "dzxDLCl8J66mPdqfkjkEkA==dJX3vjDiGuqRm6u5");

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(connection.getInputStream())
                );

                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                // 🔹 Parsing JSON
                JSONArray jsonArray = new JSONArray(response.toString());
                JSONObject firstObject = jsonArray.getJSONObject(0);

                String quote = firstObject.getString("quote");
                String author = firstObject.getString("author");

                String formatted = "\"" + quote + "\"\n\n— " + author;

                runOnUiThread(() -> textView.setText(formatted));

            } catch (IOException e) {
                runOnUiThread(() -> textView.setText(getString(R.string.error_conn, e.getMessage())));
            }catch (Exception e) { // IOException + JSONException
                runOnUiThread(() ->
                        textView.setText(getString(R.string.error_message, e.getMessage()))
                );
            }
        }).start();
    }

}
