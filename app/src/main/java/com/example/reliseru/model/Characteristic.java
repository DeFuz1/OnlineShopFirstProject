package com.example.reliseru.model;

import android.text.Html;

import com.google.gson.annotations.SerializedName;

public class Characteristic {

    public String getFormattedValue() {
        return Html.fromHtml(value, Html.FROM_HTML_MODE_LEGACY).toString();
    }
    @SerializedName("product_id")
    private String productId;

    @SerializedName("attribute_name")
    private String name;

    @SerializedName("attribute_value")
    private String value;

    public String getName() {
        return name;
    }

    public String getValue() {
        return value;
    }
}

