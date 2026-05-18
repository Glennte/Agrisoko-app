package com.glenn.farasisokogarden

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.loopj.android.http.RequestParams

class Payments : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_payments)

        // Ensure R.id.main exists in your XML layout to avoid NullPointerException
        val mainView = findViewById<android.view.View>(R.id.main)
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
                insets
            }
        }

        // 1. Finding the views
        val productphoto = findViewById<ImageView>(R.id.product_photo)
        val product_name_view = findViewById<TextView>(R.id.productname)
        val amount_view = findViewById<TextView>(R.id.amount)
        val phone = findViewById<EditText>(R.id.phone)
        val paynow = findViewById<Button>(R.id.paynow)
        val addtocart = findViewById<Button>(R.id.btnAddToCart)

        // 2. Retrieve data - using defaultValue to avoid empty UI
        val productname = intent.getStringExtra("product_name") ?: "Unknown Product"
        val productcost = intent.getStringExtra("product_cost")?.toIntOrNull() ?: 0
        val textphoto = intent.getStringExtra("product_photo")

        // 3. Update UI
        product_name_view.text = productname
        amount_view.text = "Ksh $productcost"

        // Glide Loading
        Glide.with(this)
            .load(textphoto)
            .placeholder(R.drawable.img_1)
            .error(R.drawable.img_1)
            .into(productphoto)

        // 4. ADD TO CART
        addtocart.setOnClickListener {
            Toast.makeText(this, "$productname added to your cart", Toast.LENGTH_SHORT).show()
        }

        // 5. PAY NOW LOGIC
        paynow.setOnClickListener {
            val phoneNumber = phone.text.toString().trim()

            if (phoneNumber.isEmpty()) {
                phone.error = "Enter phone number"
                return@setOnClickListener
            }

            // Mpesa API endpoint
            val api = "https://bridgit.alwaysdata.net/api/mpesa_payment"

            // Data using RequestParams
            val data = RequestParams()
            data.put("amount", productcost.toString()) // Ensure it's passed as a string for the request
            data.put("phone", phoneNumber)

            // Post data using ApiHelper
            // Ensure ApiHelper class is defined in your project!
            try {
                val helper = ApiHelper(this) // Use 'this' instead of applicationContext for UI-linked tasks
                helper.post(api, data)
                Toast.makeText(this, "Processing payment for $productname", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(this, "Error starting payment: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}