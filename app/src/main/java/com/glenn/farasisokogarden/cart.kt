package com.glenn.farasisokogarden

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class CartActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)

        val productName = findViewById<TextView>(R.id.productName)
        val addToCartButton = findViewById<Button>(R.id.btnAddToCart)

        addToCartButton.setOnClickListener {
            val item = productName.text.toString()

            // Logic to add item to your data structure or database goes here

            showToast("$item added to your cart")
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}