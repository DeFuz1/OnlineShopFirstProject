package com.example.reliseru.adapter;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.reliseru.ProductDetailActivity;
import com.example.reliseru.R;
import com.example.reliseru.model.Product;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {
    private Context context;
    private List<Product> productList;

    public ProductAdapter(Context context, List<Product> productList) {
        this.context = context;
        this.productList = productList;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);
        holder.name.setText(product.getName());
        holder.price.setText(product.getPrice() + " ₽");

        // Загрузка изображения
        Glide.with(context)
                .load(product.getImage())
                .placeholder(R.drawable.ic_logo)
                .into(holder.image);

        // Обработчик нажатия на карточку товара
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ProductDetailActivity.class);
            intent.putExtra("product", product);  // Передаем объект Product
            context.startActivity(intent);
        });

        // Логирование информации о продукте и характеристиках
        Log.d("ProductAdapter", "Продукт: " + product.getName() + ", Характеристики: " +
                (product.getCharacteristics() != null ? product.getCharacteristics().size() : 0));

        // Логирование кол-ва характеристик, если они есть
        if (product.getCharacteristics() != null) {
            Log.d("ProductAdapter", "Характеристик: " + product.getCharacteristics().size());
        } else {
            Log.d("ProductAdapter", "Характеристики отсутствуют");
        }
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    public void updateProducts(List<Product> newList) {
        this.productList = newList;
        notifyDataSetChanged();
    }
    public void addProducts(List<Product> newProducts) {
        this.productList.addAll(newProducts);
        notifyItemRangeInserted(this.productList.size() - newProducts.size(), newProducts.size());
    }


    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        TextView name, price;
        ImageView image;

        public ProductViewHolder(View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.product_name);
            price = itemView.findViewById(R.id.product_price);
            image = itemView.findViewById(R.id.product_image);
        }
    }
}
