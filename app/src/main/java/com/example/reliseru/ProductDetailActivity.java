package com.example.reliseru;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.reliseru.fragment.ProductCharacteristicsFragment;
import com.example.reliseru.model.Product;

public class ProductDetailActivity extends AppCompatActivity {
    private Button homebutton, catalogbutton, cartbutton, profilebutton, addToCartButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        homebutton = findViewById(R.id.home_button);
        catalogbutton = findViewById(R.id.catalog_button);
        cartbutton = findViewById(R.id.cart_button);
        profilebutton = findViewById(R.id.profile_button);
        addToCartButton = findViewById(R.id.add_to_cart_button);

        Intent intent = getIntent();
        Product product = (Product) intent.getSerializableExtra("product");

        if (product != null) {
            setProductDetails(product);

            ProductCharacteristicsFragment fragment = ProductCharacteristicsFragment.newInstance(String.valueOf(product.getProductId()));
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.characteristics_container, fragment)
                    .commit();

            addToCartButton.setOnClickListener(v -> addToCart(product));
        } else {
            Log.e("ProductDetailActivity", "Продукт не передан через Intent");
        }

        homebutton.setOnClickListener(v -> startActivity(new Intent(this, MainActivity.class)));
        catalogbutton.setOnClickListener(v -> startActivity(new Intent(this, CatalogActivity.class)));
        cartbutton.setOnClickListener(v -> startActivity(new Intent(this, CartActivity.class)));
        profilebutton.setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));
    }

    private void setProductDetails(Product product) {
        ImageView imageView = findViewById(R.id.product_image);
        TextView nameTextView = findViewById(R.id.product_name);
        TextView priceTextView = findViewById(R.id.product_price);
        TextView productIdTextView = findViewById(R.id.product_id);

        nameTextView.setText(product.getName() != null ? product.getName() : "Без названия");
        priceTextView.setText(product.getPrice() + " ₽");
        productIdTextView.setText("ID товара: " + product.getProductId());

        if (product.getImage() != null) {
            Glide.with(this).load(product.getImage()).into(imageView);
        } else {
            Log.e("ProductDetailActivity", "Изображение отсутствует");
        }
    }

    private void addToCart(Product product) {
        CartItem cartItem = new CartItem(product.getProductId(), product.getName(), product.getPrice(), product.getImage());
        CartManager.getInstance().addItemToCart(cartItem);
        Toast.makeText(this, "Товар добавлен в корзину", Toast.LENGTH_SHORT).show();
    }
}
