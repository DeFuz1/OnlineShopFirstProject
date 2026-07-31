package com.example.reliseru;

import android.content.Intent;
import android.os.Bundle;
import android.view.Window;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    private LinearLayout authSection;
    private Button homebutton;
    private Button catalogbutton;
    private Button cartbutton;
    private Button profilebutton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        homebutton = findViewById(R.id.home_button);
        catalogbutton = findViewById(R.id.catalog_button);
        cartbutton = findViewById(R.id.cart_button);
        profilebutton = findViewById(R.id.profile_button);
        authSection = findViewById(R.id.auth_section);
        Window window = getWindow();
        window.setStatusBarColor(getResources().getColor(R.color.maincolor));

        // Переход на главную
        homebutton.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, MainActivity.class);
            startActivity(intent);
        });

        // Переход в каталог
        catalogbutton.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, CatalogActivity.class);
            startActivity(intent);
        });

        // Переход в профиль
        cartbutton.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, CartActivity.class);
            startActivity(intent);
        });

    }
}

