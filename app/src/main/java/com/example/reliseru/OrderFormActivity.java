package com.example.reliseru;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class OrderFormActivity extends AppCompatActivity {


    private Button homeButton, catalogButton, cartButton, profileButton;

    private TextView cartItemsTextView;
    private EditText emailEditText;
    private EditText fullNameEditText;
    private EditText phoneEditText;
    private EditText commentEditText;
    private EditText addressEditText;
    private Button submitOrderButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_form);

        homeButton = findViewById(R.id.home_button);
        catalogButton = findViewById(R.id.catalog_button);
        cartButton = findViewById(R.id.cart_button);
        profileButton = findViewById(R.id.profile_button);
        cartItemsTextView = findViewById(R.id.cart_items_text_view);
        emailEditText = findViewById(R.id.emailedittext);
        fullNameEditText = findViewById(R.id.fullNameEditText);
        phoneEditText = findViewById(R.id.phoneEditText);
        commentEditText = findViewById(R.id.CommentEditText);
        addressEditText = findViewById(R.id.adressEditText);
        submitOrderButton = findViewById(R.id.submitOrderButton);


        // Отобразить товары из CartManager
        cartItemsTextView.setText(getCartItems());

        submitOrderButton.setOnClickListener(v -> {
            String email = emailEditText.getText().toString().trim();

            if (!isValidEmail(email)) {
                Toast.makeText(OrderFormActivity.this, "Введите корректный email", Toast.LENGTH_SHORT).show();
                return;
            }

            List<CartItem> cartItems = CartManager.getInstance().getCartItems();
            if (cartItems.isEmpty()) {
                Toast.makeText(OrderFormActivity.this, "Корзина пуста", Toast.LENGTH_SHORT).show();
                return;
            }

            // Формируем тему и тело письма
            String subject = "Заказ с сайта";
            String body = buildEmailBody(cartItems);

            // Отправляем письмо
            sendEmail(email, subject, body);

            // Очистить корзину после отправки заказа
            cartItems.clear();

            Toast.makeText(OrderFormActivity.this, "Заказ оформлен и письмо отправлено", Toast.LENGTH_SHORT).show();

            finish(); // закрыть форму заказа
        });

        homeButton.setOnClickListener(v -> startActivity(new Intent(this, MainActivity.class)));
        catalogButton.setOnClickListener(v -> startActivity(new Intent(this, CatalogActivity.class)));
        cartButton.setOnClickListener(v -> startActivity(new Intent(this, CartActivity.class)));
        profileButton.setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));
    }

    private String getCartItems() {
        List<CartItem> items = CartManager.getInstance().getCartItems();
        if (items.isEmpty()) {
            return "Корзина пуста.";
        }
        StringBuilder sb = new StringBuilder();
        for (CartItem item : items) {
            sb.append(item.getName())
                    .append(" - ")
                    .append(item.getQuantity())
                    .append(" шт. x ")
                    .append(item.getPrice())
                    .append(" ₽ = ")
                    .append(item.getQuantity() * item.getPrice())
                    .append(" ₽\n");
        }
        return sb.toString();
    }

    private String buildEmailBody(List<CartItem> cartItems) {
        StringBuilder sb = new StringBuilder();
        sb.append("Детали заказа:\n\n");
        sb.append("ФИО: ").append(getTextOrEmpty(fullNameEditText)).append("\n");
        sb.append("Email: ").append(getTextOrEmpty(emailEditText)).append("\n");
        sb.append("Телефон: ").append(getTextOrEmpty(phoneEditText)).append("\n");
        sb.append("Комментарий: ").append(getTextOrEmpty(commentEditText)).append("\n");
        sb.append("Адрес доставки: ").append(getTextOrEmpty(addressEditText)).append("\n\n");

        sb.append("Товары:\n");
        for (CartItem item : cartItems) {
            sb.append(item.getName())
                    .append(" - ")
                    .append(item.getQuantity())
                    .append(" шт. x ")
                    .append(item.getPrice())
                    .append(" ₽ = ")
                    .append(item.getQuantity() * item.getPrice())
                    .append(" ₽\n");
        }
        return sb.toString();
    }

    private String getTextOrEmpty(TextView tv) {
        return tv != null ? tv.getText().toString().trim() : "";
    }

    private boolean isValidEmail(CharSequence email) {
        return !TextUtils.isEmpty(email) && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    private void sendEmail(String userEmail, String subject, String body) {
        Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
        emailIntent.setData(Uri.parse("mailto:reliseshop@inbox.ru")); // почтовый адрес получателя
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, subject);
        emailIntent.putExtra(Intent.EXTRA_TEXT, body);
        // Можно добавить адрес отправителя в тело письма, т.к. EXTRA_EMAIL для отправителя обычно не используется
        // emailIntent.putExtra(Intent.EXTRA_EMAIL, new String[] {userEmail}); // НЕ нужно — это получатели

        try {
            startActivity(Intent.createChooser(emailIntent, "Отправить заказ на почту..."));
        } catch (android.content.ActivityNotFoundException ex) {
            Toast.makeText(this, "Нет установленных приложений для отправки почты", Toast.LENGTH_SHORT).show();
        }
    }
}
