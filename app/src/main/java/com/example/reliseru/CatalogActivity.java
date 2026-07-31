package com.example.reliseru;

import android.content.Intent;
import android.os.Bundle;
import android.view.Window;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

public class CatalogActivity extends AppCompatActivity {
    private Button homebutton;
    private Button cartbutton;
    private Button profilebutton;

    private LinearLayout categoryLaptops;
    private LinearLayout categoryMonoblok;
    private LinearLayout categorySmartphone;
    private LinearLayout categoryPlanshet;
    private LinearLayout categoryCoffemachine;
    private LinearLayout categorySmartcolonki;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_catalog);

        // Инициализация кнопок
        homebutton = findViewById(R.id.home_button);
        cartbutton = findViewById(R.id.cart_button);
        profilebutton = findViewById(R.id.profile_button);
        categoryLaptops = findViewById(R.id.category_laptops);
        categoryMonoblok = findViewById(R.id.category_monoblok);
        categorySmartphone = findViewById(R.id.category_smartphone);
        categoryPlanshet = findViewById(R.id.category_planshet);
        categoryCoffemachine = findViewById(R.id.category_coffemachine);
        categorySmartcolonki = findViewById(R.id.category_smartcolonki);

        // Переход в категорию "Ноутбуки"
        categoryLaptops.setOnClickListener(v -> {
            Intent intent = new Intent(CatalogActivity.this, CategoryActivity.class);
            intent.putExtra("category", 1);  // Передаем ID категории 1 для "Ноутбуков"
            startActivity(intent);
        });

        // Переход в категорию "Моноблоки"
        categoryMonoblok.setOnClickListener(v -> {
            Intent intent = new Intent(CatalogActivity.this, CategoryActivity.class);
            intent.putExtra("category", 26);  // Передаем ID категории 26 для "Моноблоков"
            startActivity(intent);
        });

        // Переход в категорию "Смартфоны"
        categorySmartphone.setOnClickListener(v -> {
            Intent intent = new Intent(CatalogActivity.this, CategoryActivity.class);
            intent.putExtra("category", 27);  // Передаем ID категории 27 для "Смартфонов"
            startActivity(intent);
        });

        // Переход в категорию "Планшеты"
        categoryPlanshet.setOnClickListener(v -> {
            Intent intent = new Intent(CatalogActivity.this, CategoryActivity.class);
            intent.putExtra("category", 32);  // Передаем ID категории 32 для "Планшетов"
            startActivity(intent);
        });

        // Переход в категорию "Кофемашины"
        categoryCoffemachine.setOnClickListener(v -> {
            Intent intent = new Intent(CatalogActivity.this, CategoryActivity.class);
            intent.putExtra("category", 25);  // Передаем ID категории 25 для "Кофемашин"
            startActivity(intent);
        });

        // Переход в категорию "Умные колонки"
        categorySmartcolonki.setOnClickListener(v -> {
            Intent intent = new Intent(CatalogActivity.this, CategoryActivity.class);
            intent.putExtra("category", 24);  // Передаем ID категории 24 для "Умных колонок"
            startActivity(intent);
        });

        // Установка цвета статус бара
        Window window = getWindow();
        window.setStatusBarColor(getResources().getColor(R.color.maincolor));

        // Переход на главную
        homebutton.setOnClickListener(v -> {
            Intent intent = new Intent(CatalogActivity.this, MainActivity.class);
            startActivity(intent);
        });

        // Переход в корзину
        cartbutton.setOnClickListener(v -> {
            Intent intent = new Intent(CatalogActivity.this, CartActivity.class);
            startActivity(intent);
        });

        // Переход в профиль
        profilebutton.setOnClickListener(v -> {
            Intent intent = new Intent(CatalogActivity.this, ProfileActivity.class);
            startActivity(intent);
        });
    }
}
