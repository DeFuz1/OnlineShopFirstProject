package com.example.reliseru;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.reliseru.adapter.ProductAdapter;
import com.example.reliseru.model.Product;

import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {
    private Button homeButton, catalogButton, cartButton, profileButton;
    private EditText searchBar;
    private RecyclerView productsRecyclerView;
    private ProductAdapter productAdapter;
    private ApiService apiService;
    private ProgressBar progressBar;
    private boolean isLoading = false;
    private Handler searchHandler = new Handler(Looper.getMainLooper());


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Установка цвета статус-бара
        getWindow().setStatusBarColor(getResources().getColor(R.color.maincolor));

        // Инициализация UI компонентов
        initializeUI();

        // Настройка RecyclerView
        setupRecyclerView();

        // Настройка Retrofit и API-сервиса
        setupRetrofit();

        // Обработчики кнопок
        setupButtonListeners();

        // Обработчик поиска
        setupSearchBar();

        // Загрузка товаров с сервера
        loadProducts(0);

        // Добавляем слушатель текста для дебаунса
        searchBar.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
                // Перезапуск поиска через небольшую задержку
                searchHandler.removeCallbacksAndMessages(null);
                searchHandler.postDelayed(() -> searchProducts(charSequence.toString().trim()), 500);
            }

            @Override
            public void afterTextChanged(android.text.Editable editable) {}
        });
    }


    private void initializeUI() {
        homeButton = findViewById(R.id.home_button);
        catalogButton = findViewById(R.id.catalog_button);
        cartButton = findViewById(R.id.cart_button);
        profileButton = findViewById(R.id.profile_button);
        searchBar = findViewById(R.id.search_bar);
        productsRecyclerView = findViewById(R.id.products_recycler_view);
        progressBar = findViewById(R.id.progress_bar);
    }

    private void setupRecyclerView() {
        productsRecyclerView.setLayoutManager(new GridLayoutManager(this, 1));
        productAdapter = new ProductAdapter(this, new ArrayList<>());
        productsRecyclerView.setAdapter(productAdapter);

        // Добавляем слушатель для подгрузки товаров при прокрутке
        productsRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                if (!recyclerView.canScrollVertically(1)) {
                    loadMoreProducts();
                }
            }
        });
    }


    private void setupRetrofit() {
        apiService = RetrofitClient.getClient().create(ApiService.class);
    }

    private void setupButtonListeners() {
        catalogButton.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, CatalogActivity.class)));
        cartButton.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, CartActivity.class)));
        profileButton.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ProfileActivity.class)));
    }

    private void setupSearchBar() {
        searchBar.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                String query = searchBar.getText().toString().trim();
                if (!query.isEmpty()) {
                    searchProducts(query);
                } else {
                    Toast.makeText(MainActivity.this, "Введите текст для поиска", Toast.LENGTH_SHORT).show();
                }
                return true;
            }
            return false;
        });
    }

    private void searchProducts(String query) {
        Log.d("MainActivity", "Поиск товаров с запросом: " + query);

        // Запрос товаров с параметром поиска
        apiService.searchProducts(query, 10, 0).enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                Log.d("MainActivity", "Response code: " + response.code());
                Log.d("MainActivity", "Response body: " + response.body());

                if (response.isSuccessful() && response.body() != null) {
                    List<Product> filteredProducts = response.body();
                    if (!filteredProducts.isEmpty()) {
                        productAdapter.updateProducts(filteredProducts);
                    } else {
                        Toast.makeText(MainActivity.this, "Товары не найдены", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    handleErrorResponse(response);
                }
            }

            @Override
            public void onFailure(Call<List<Product>> call, Throwable t) {
                handleFailure(t);
            }
        });
    }




    private void loadProducts(int startIndex) {
        if (isLoading) return; // Чтобы избежать повторных запросов во время загрузки

        isLoading = true;
        progressBar.setVisibility(View.VISIBLE);
        Log.d("MainActivity", "Загрузка товаров с индексом: " + startIndex);

        apiService.getProducts(10, startIndex).enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                progressBar.setVisibility(View.GONE);
                isLoading = false;

                Log.d("MainActivity", "Response code: " + response.code());
                Log.d("MainActivity", "Response body: " + response.body());

                if (response.isSuccessful() && response.body() != null) {
                    List<Product> products = response.body();
                    if (!products.isEmpty()) {
                        productAdapter.updateProducts(products);
                        Log.d("MainActivity", "Загружено товаров: " + products.size());
                    } else {
                        Log.d("MainActivity", "Нет новых товаров для загрузки.");
                    }
                } else {
                    handleErrorResponse(response);
                }
            }

            @Override
            public void onFailure(Call<List<Product>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                isLoading = false;
                handleFailure(t);
            }
        });
    }

    private int searchStartIndex = 0;  // Индекс начала для поиска

    private void loadMoreProducts() {
        if (isLoading) return;

        isLoading = true;
        int nextStartIndex = searchStartIndex + productAdapter.getItemCount();
        Log.d("MainActivity", "Загружаем товары начиная с индекса: " + nextStartIndex);

        apiService.searchProducts(searchBar.getText().toString(), 40, nextStartIndex).enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                isLoading = false;
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    List<Product> products = response.body();
                    if (!products.isEmpty()) {
                        productAdapter.addProducts(products);
                        searchStartIndex += products.size();  // Обновляем индекс поиска
                    } else {
                        Log.d("MainActivity", "Нет новых товаров для загрузки.");
                    }
                } else {
                    handleErrorResponse(response);
                }
            }

            @Override
            public void onFailure(Call<List<Product>> call, Throwable t) {
                isLoading = false;
                progressBar.setVisibility(View.GONE);
                handleFailure(t);
            }
        });
    }


    private void handleErrorResponse(Response<List<Product>> response) {
        int code = response.code();
        try {
            // Извлечение и логирование тела ошибки
            String errorBody = response.errorBody().string();
            Log.e("MainActivity", "Тело ошибки: " + errorBody);

            // Обработка ошибки сервера
            if (code == 500) {
                Toast.makeText(MainActivity.this, "Ошибка сервера. Попробуйте позже.", Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Обработка других кодов ошибок
        if (code == 400) {
            Toast.makeText(MainActivity.this, "Неверный запрос. Проверьте данные.", Toast.LENGTH_SHORT).show();
        } else if (code == 401) {
            Toast.makeText(MainActivity.this, "Не авторизованы. Пожалуйста, войдите в систему.", Toast.LENGTH_SHORT).show();
        } else if (code == 403) {
            Toast.makeText(MainActivity.this, "Запрещено. У вас нет прав доступа.", Toast.LENGTH_SHORT).show();
        } else if (code == 404) {
            Toast.makeText(MainActivity.this, "Ресурс не найден", Toast.LENGTH_SHORT).show();
        } else if (code == 500) {
            Toast.makeText(MainActivity.this, "Ошибка сервера. Попробуйте позже", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(MainActivity.this, "Неизвестная ошибка, код: " + code, Toast.LENGTH_SHORT).show();
        }

        Log.e("MainActivity", "Ошибка с кодом: " + code);
    }

    private void handleFailure(Throwable t) {
        if (t instanceof SocketTimeoutException) {
            Log.e("MainActivity", "SocketTimeoutException", t);
            Toast.makeText(MainActivity.this, "Время ожидания истекло", Toast.LENGTH_SHORT).show();
        } else if (t instanceof UnknownHostException) {
            Log.e("MainActivity", "UnknownHostException", t);
            Toast.makeText(MainActivity.this, "Проблемы с соединением", Toast.LENGTH_SHORT).show();
        } else {
            Log.e("MainActivity", "Error during request: ", t);
            Toast.makeText(MainActivity.this, "Ошибка при загрузке", Toast.LENGTH_SHORT).show();
        }
    }
}
