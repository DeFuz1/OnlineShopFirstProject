package com.example.reliseru;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.reliseru.adapter.ProductAdapter;
import com.example.reliseru.model.Product;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CategoryActivity extends AppCompatActivity {

    private Button homebutton, catalogbutton, cartbutton, profilebutton;
    private RecyclerView recyclerView;
    private ProductAdapter adapter;
    private String category;
    private int categoryId;
    private TextView categoryTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category);

        homebutton = findViewById(R.id.home_button);
        catalogbutton = findViewById(R.id.catalog_button);
        cartbutton = findViewById(R.id.cart_button);
        profilebutton = findViewById(R.id.profile_button);
        categoryTitle = findViewById(R.id.category_title);
        recyclerView = findViewById(R.id.recycler_view_category);

        // Проверка, что recyclerView не null
        if (recyclerView == null) {
            Log.e("CategoryActivity", "RecyclerView is null");
            return;
        }

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Получаем ID категории из Intent
        int categoryId = getIntent().getIntExtra("category", 0);
        String category = "Неизвестная категория";

        switch (categoryId) {
            case 1: 
                category = "Ноутбуки";
                break;
            case 24:
                category = "Умные колонки";
                break;
            case 25:
                category = "Кофемашины";
                break;
            case 26:
                category = "Моноблоки";
                break;
            case 27:
                category = "Смартфоны";
                break;
            case 32:
                category = "Планшеты";
                break;
            default:
                category = "Неизвестная категория";
                break;
        }


        categoryTitle.setText("" + category);

        // Загружаем товары по категории
        loadProductsByCategory(categoryId);

        // Переход на главную
        homebutton.setOnClickListener(v -> {
            Intent intent = new Intent(CategoryActivity.this, MainActivity.class);
            startActivity(intent);
        });

        // Переход в каталог
        catalogbutton.setOnClickListener(v -> {
            Intent intent = new Intent(CategoryActivity.this, CatalogActivity.class);
            startActivity(intent);
        });
        // Переход в корзину
        cartbutton.setOnClickListener(v -> {
            Intent intent = new Intent(CategoryActivity.this, CartActivity.class);
            startActivity(intent);
        });

        // Переход в профиль
        profilebutton.setOnClickListener(v -> {
            Intent intent = new Intent(CategoryActivity.this, ProfileActivity.class);
            startActivity(intent);
        });
    }

    private void loadProductsByCategory(int categoryId) {
        ApiService apiService = RetrofitClient.getApiService();
        Call<List<Product>> call = apiService.getProductsInCategory(categoryId);

        call.enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Product> products = response.body();
                    adapter = new ProductAdapter(CategoryActivity.this, products);

                    // Проверяем, что recyclerView не null, перед установкой адаптера
                    if (recyclerView != null) {
                        recyclerView.setAdapter(adapter);
                    } else {
                        Log.e("CategoryActivity", "RecyclerView is null");
                    }
                } else {
                    Toast.makeText(CategoryActivity.this, "Ошибка загрузки данных", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Product>> call, Throwable t) {
                Toast.makeText(CategoryActivity.this, "Ошибка: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

    }




}

