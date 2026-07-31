package com.example.reliseru.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.reliseru.ApiService;
import com.example.reliseru.R;
import com.example.reliseru.RetrofitClient;
import com.example.reliseru.model.Characteristic;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

public class ProductCharacteristicsFragment extends Fragment {

    private static final String ARG_PRODUCT_ID = "product_id";
    private LinearLayout specsContainer;

    // Метод для создания нового фрагмента с передачей ID товара
    public static ProductCharacteristicsFragment newInstance(String productId) {
        ProductCharacteristicsFragment fragment = new ProductCharacteristicsFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PRODUCT_ID, productId);
        Log.d("ProductCharacteristicsFragment", "Передаём productId в аргументы: " + productId);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Инфлейтинг макета фрагмента
        View view = inflater.inflate(R.layout.fragment_characteristics, container, false);
        specsContainer = view.findViewById(R.id.characteristics_container);

        // Получаем переданный ID товара
        if (getArguments() != null) {
            String productId = getArguments().getString(ARG_PRODUCT_ID);
            if (productId != null) {
                try {
                    // Преобразуем productId в int
                    int productIdInt = Integer.parseInt(productId);
                    fetchCharacteristics(productIdInt);  // Загружаем характеристики для данного товара
                } catch (NumberFormatException e) {
                    addTextView("Ошибка: неверный формат ID товара.");
                    Log.e("ProductCharacteristicsFragment", "Неверный формат ID товара: " + productId);
                }
            }
        }

        return view;
    }

    // Метод для загрузки характеристик товара
    private void fetchCharacteristics(int productId) {
        Log.d("ProductCharacteristicsFragment", "Запрос характеристик для товара с ID: " + productId);

        Retrofit retrofit = RetrofitClient.getClient();
        ApiService apiService = retrofit.create(ApiService.class);

        Call<List<Characteristic>> call = apiService.getProductCharacteristics("get_product_characteristics", productId);

        call.enqueue(new Callback<List<Characteristic>>() {
            @Override
            public void onResponse(Call<List<Characteristic>> call, Response<List<Characteristic>> response) {
                Log.d("ProductCharacteristicsFragment", "onResponse вызван");

                if (response.isSuccessful()) {
                    List<Characteristic> characteristics = response.body();

                    if (characteristics == null || characteristics.isEmpty()) {
                        addTextView("Нет характеристик для этого товара.");
                        return;
                    }

                    // Добавляем характеристики в контейнер
                    for (Characteristic characteristic : characteristics) {
                        Log.d("ProductCharacteristicsFragment", "Характеристика: " + characteristic.getName() + " = " + characteristic.getValue());
                        addCharacteristicToView(characteristic.getName(), characteristic.getValue());
                    }
                } else {
                    Log.e("ProductCharacteristicsFragment", "Ответ НЕ успешный. Код: " + response.code());
                    addTextView("Ошибка загрузки характеристик. Код ответа: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<Characteristic>> call, Throwable t) {
                Log.e("ProductCharacteristicsFragment", "Ошибка при выполнении запроса: " + t.getMessage(), t);
                addTextView("Ошибка загрузки данных: " + t.getMessage());
            }
        });

    }

    // Метод для добавления текста в контейнер
    private void addTextView(String text) {
        TextView specView = new TextView(getContext());
        specView.setText(text);
        specView.setTextSize(16);
        specView.setPadding(0, 8, 0, 8);
        specsContainer.addView(specView);
    }


    private void addCharacteristicToView(String name, String value) {
        View characteristicItem = getLayoutInflater().inflate(R.layout.characteristic_item, null);

        TextView attributeName = characteristicItem.findViewById(R.id.attribute_name);
        TextView attributeValue = characteristicItem.findViewById(R.id.attribute_value);

        attributeName.setText(name);
        attributeValue.setText(value);

        specsContainer.addView(characteristicItem);
    }
}
