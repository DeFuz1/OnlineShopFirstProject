package com.example.reliseru;

import com.example.reliseru.model.Characteristic;
import com.example.reliseru.model.Product;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface ApiService {
    @GET("123.php")
    Call<List<Product>> getProducts(
            @Query("limit") int limit,
            @Query("start") int start
    );

    @GET("321.php")
    Call<List<Product>> getProductsInCategory(
            @Query("category") int category
    );

    @GET("231.php")
    Call<String> getProductDescription(
            @Query("action") String action,
            @Query("productId") int productId
    );

    @GET("213.php")
    Call<List<Characteristic>> getProductCharacteristics(
            @Query("action") String action,
            @Query("product_id") int productId
    );

    @GET("products/search")
    Call<List<Product>> searchProducts(
            @Query("query") String query,
            @Query("limit") int limit,
            @Query("startIndex") int startIndex
    );

}
