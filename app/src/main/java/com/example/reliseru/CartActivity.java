package com.example.reliseru;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

public class CartActivity extends AppCompatActivity {
    private Button homebutton, catalogbutton, profilebutton, submitOrderButton;
    private LinearLayout cartItemsContainer;
    private TextView totalPriceTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        homebutton = findViewById(R.id.home_button);
        catalogbutton = findViewById(R.id.catalog_button);
        profilebutton = findViewById(R.id.profile_button);
        submitOrderButton = findViewById(R.id.submit_order_button); // Новая кнопка
        cartItemsContainer = findViewById(R.id.cart_items_container);
        totalPriceTextView = findViewById(R.id.total_price);

        displayCartItems();

        homebutton.setOnClickListener(v -> startActivity(new Intent(this, MainActivity.class)));
        catalogbutton.setOnClickListener(v -> startActivity(new Intent(this, CatalogActivity.class)));
        profilebutton.setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));

        // Обработчик нажатия на кнопку для перехода к оформлению заказа
        submitOrderButton.setOnClickListener(v -> {
            Intent intent = new Intent(CartActivity.this, OrderFormActivity.class);
            startActivity(intent);
        });
    }

    private void displayCartItems() {
        cartItemsContainer.removeAllViews();
        int total = 0;

        for (CartItem cartItem : CartManager.getInstance().getCartItems()) {
            // Внешний вертикальный контейнер для всего элемента
            LinearLayout itemLayout = new LinearLayout(this);
            itemLayout.setOrientation(LinearLayout.VERTICAL);
            itemLayout.setPadding(16, 16, 16, 16);
            itemLayout.setBackgroundResource(R.drawable.cart_item_background);

            // Установка отступов между карточками товаров
            LinearLayout.LayoutParams itemLayoutParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            itemLayoutParams.setMargins(16, 16, 16, 16); // Задаем отступы между карточками
            itemLayout.setLayoutParams(itemLayoutParams);

            // Вложенный горизонтальный контейнер
            LinearLayout horizontalLayout = new LinearLayout(this);
            horizontalLayout.setOrientation(LinearLayout.HORIZONTAL);
            horizontalLayout.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            ));

            // Картинка товара
            ImageView imageView = new ImageView(this);
            LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(200, 200);
            imageView.setLayoutParams(imageParams);
            if (cartItem.getImageUrl() != null && !cartItem.getImageUrl().isEmpty()) {
                Glide.with(this).load(cartItem.getImageUrl()).into(imageView);
            } else {
                imageView.setImageResource(R.drawable.ic_logo); // заменяем на ic_logo
            }
            horizontalLayout.addView(imageView);

            // Контейнер справа от картинки
            LinearLayout quantityLayout = new LinearLayout(this);
            quantityLayout.setOrientation(LinearLayout.HORIZONTAL);
            quantityLayout.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.MATCH_PARENT
            ));
            quantityLayout.setPadding(16, 0, 0, 0);
            quantityLayout.setGravity(Gravity.CENTER_VERTICAL);

            // Кнопка минус
            Button minusBtn = new Button(this);
            minusBtn.setText("-");
            minusBtn.setTextSize(14); // Уменьшаем размер кнопок
            minusBtn.setBackgroundColor(getResources().getColor(R.color.maincolor));
            minusBtn.setOnClickListener(v -> {
                cartItem.decreaseQuantity();
                if (cartItem.getQuantity() <= 0) {
                    CartManager.getInstance().removeItem(cartItem.getProductId());
                }
                displayCartItems();
            });
            quantityLayout.addView(minusBtn);

            // Текст с количеством
            TextView qtyText = new TextView(this);
            qtyText.setText(String.valueOf(cartItem.getQuantity()));
            qtyText.setPadding(16, 0, 16, 0);
            quantityLayout.addView(qtyText);

            // Кнопка плюс
            Button plusBtn = new Button(this);
            plusBtn.setText("+");
            plusBtn.setTextSize(14); // Уменьшаем размер кнопок
            plusBtn.setBackgroundColor(getResources().getColor(R.color.maincolor));
            plusBtn.setOnClickListener(v -> {
                cartItem.increaseQuantity();
                displayCartItems();
            });
            quantityLayout.addView(plusBtn);

            horizontalLayout.addView(quantityLayout);
            itemLayout.addView(horizontalLayout);

            // Название, цена и цена
            TextView nameText = new TextView(this);
            nameText.setText(cartItem.getName() + " - " + cartItem.getPrice() + " ₽");
            nameText.setPadding(0, 8, 0, 0);
            itemLayout.addView(nameText);

            TextView pricePerItemText = new TextView(this);
            pricePerItemText.setText("Цена за 1 шт: " + cartItem.getPrice() + " ₽");
            pricePerItemText.setPadding(0, 8, 0, 0);
            itemLayout.addView(pricePerItemText);

            cartItemsContainer.addView(itemLayout);

            total += cartItem.getPrice() * cartItem.getQuantity();
        }

        totalPriceTextView.setText("Итого: " + total + " ₽");
    }
}
