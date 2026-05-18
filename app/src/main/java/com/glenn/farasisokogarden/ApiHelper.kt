package com.glenn.farasisokogarden

import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.loopj.android.http.AsyncHttpClient
import com.loopj.android.http.JsonHttpResponseHandler
import com.loopj.android.http.RequestParams
import cz.msebera.android.httpclient.Header
import org.json.JSONArray
import org.json.JSONObject

class ApiHelper(var context: Context) {

    private val client = AsyncHttpClient()

    init {
        // --- FIXED: Using explicit setter methods for timeouts ---
        client.setTimeout(15000)        // 15 seconds
        client.setConnectTimeout(15000)
        client.setResponseTimeout(15000)

        client.setEnableRedirects(true, true, true)
        client.setUserAgent("Mozilla/5.0 (Android 10)")
    }

    // 1. GENERIC POST
    fun post(api: String, params: RequestParams) {
        client.post(api, params, object : JsonHttpResponseHandler() {
            override fun onSuccess(statusCode: Int, headers: Array<out Header>?, response: JSONObject?) {
                Toast.makeText(context, "Success!", Toast.LENGTH_SHORT).show()
            }
            override fun onFailure(statusCode: Int, headers: Array<out Header>?, throwable: Throwable?, errorResponse: JSONObject?) {
                Toast.makeText(context, "Post Failed: ${throwable?.message}", Toast.LENGTH_LONG).show()
            }
        })
    }

    // 2. LOGIN FUNCTION
    fun post_login(api: String, params: RequestParams) {
        Toast.makeText(context, "Signing in...", Toast.LENGTH_SHORT).show()
        client.post(api, params, object : JsonHttpResponseHandler() {
            override fun onSuccess(statusCode: Int, headers: Array<out Header>?, response: JSONObject?) {
                val user = response?.optJSONObject("user")
                if (user != null) {
                    val username = user.optString("username", "Farmer")
                    val prefs = context.getSharedPreferences("user_session", Context.MODE_PRIVATE).edit()
                    prefs.putString("username", username)
                    prefs.apply()

                    val intent = Intent(context, MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    context.startActivity(intent)
                } else {
                    Toast.makeText(context, "Invalid Credentials", Toast.LENGTH_LONG).show()
                }
            }
            override fun onFailure(statusCode: Int, headers: Array<out Header>?, throwable: Throwable?, errorResponse: JSONObject?) {
                Toast.makeText(context, "Login Failed", Toast.LENGTH_LONG).show()
            }
        })
    }

    // 3. LOAD PRODUCTS
    fun loadProducts(url: String, recyclerView: RecyclerView, progressBar: ProgressBar? = null) {
        progressBar?.visibility = View.VISIBLE

        client.get(url, object : JsonHttpResponseHandler() {
            override fun onSuccess(statusCode: Int, headers: Array<out Header>?, response: JSONObject) {
                progressBar?.visibility = View.GONE
                // Look for common keys: "products", "data", or "items"
                val array = response.optJSONArray("products")
                    ?: response.optJSONArray("data")
                    ?: response.optJSONArray("items")
                    ?: JSONArray()
                updateRecycler(array, recyclerView)
            }

            override fun onSuccess(statusCode: Int, headers: Array<out Header>?, response: JSONArray) {
                progressBar?.visibility = View.GONE
                updateRecycler(response, recyclerView)
            }

            override fun onFailure(statusCode: Int, headers: Array<out Header>?, throwable: Throwable?, errorResponse: JSONObject?) {
                progressBar?.visibility = View.GONE
                Log.e("API_ERROR", "Error: ${throwable?.message}")
                Toast.makeText(context, "Cannot connect to server", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updateRecycler(array: JSONArray, recyclerView: RecyclerView) {
        if (array.length() == 0) {
            Toast.makeText(context, "No items found", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            val productList = ProductAdapter.fromJsonArray(array)
            recyclerView.adapter = ProductAdapter(productList)
        } catch (e: Exception) {
            Log.e("ADAPTER_ERROR", e.message ?: "Check your Product model class")
        }
    }

    fun addToCart(params: RequestParams) = post("http://glennw.alwaysdata.net/api/add_to_cart", params)
}