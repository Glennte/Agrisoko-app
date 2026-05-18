package com.glenn.farasisokogarden

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.gms.location.*
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.launch
import com.glenn.farasisokogarden.R

class MainActivity : AppCompatActivity() {

    private lateinit var generativeModel: GenerativeModel
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    companion object {
        private const val LOCATION_PERMISSION_CODE = 100
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        // 1. Fix Window Insets (Padding for status bar)
        val mainView = findViewById<View>(R.id.main)
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
                insets
            }
        }

        // 2. Initialize UI Components
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerview)
        val progressBar = findViewById<ProgressBar>(R.id.progress_bar)
        val edtMessage = findViewById<EditText>(R.id.edtMessage)
        val btnSend = findViewById<ImageButton>(R.id.btnSend)
        val txtChatResponse = findViewById<TextView>(R.id.txtChatResponse)
        val marquee = findViewById<TextView>(R.id.marquee)

        // Buttons
        val btnLocation = findViewById<Button>(R.id.btnLocation)
        val btnCall = findViewById<Button>(R.id.btnCall)
        val btnAll = findViewById<Button>(R.id.btnAllItems)
      //  val btnLoadProducts = findVieById<Button>(R.id.btn)
        val about = findViewById<Button>(R.id.aboutinfo)
        val signInBtn = findViewById<Button>(R.id.SignIn)

        // 3. Setup RecyclerView
        recyclerView?.layoutManager = LinearLayoutManager(this)
        recyclerView?.setHasFixedSize(true)

        // 4. Gemini AI Setup (Text-Based)
        generativeModel = GenerativeModel(
            modelName = "gemini-1.5-flash",
            // WARNING: API keys should not be hardcoded in production apps.
            apiKey = "AIzaSyAjyWAgqvfZoIcxcH0AE2f4LGpFJuoVMlk",
            systemInstruction = content { text("You are the Farasisoko Garden assistant. You are an expert agronomist. Help Kenyan farmers with crop advice.") }
        )

        // 5. Click Listeners
        btnSend?.setOnClickListener {
            val query = edtMessage?.text.toString().trim()
            if (query.isNotEmpty()) {
                sendMessageToAI(query, txtChatResponse, progressBar, edtMessage)
            } else {
             //   Toast.makeText(this, getString(R.string.msg_please_enter_message), Toast.LENGTH_SHORT).show()
            }
        }

        btnAll?.setOnClickListener {
            fetchProducts(recyclerView, progressBar)
              }

        btnLocation?.setOnClickListener {
            handleLocationClick()
        }

        btnCall?.setOnClickListener {
            startActivity(Intent(Intent.ACTION_DIAL, "tel:+254715864969".toUri()))
        }

        about?.setOnClickListener {
            startActivity(Intent(this, About::class.java))
        }

        signInBtn?.setOnClickListener {
            startActivity(Intent(this, SignIn::class.java))
        }

        marquee?.isSelected = true // Start marquee animation
    }

    // --- AI CHAT LOGIC ---
    private fun sendMessageToAI(query: String, responseView: TextView?, loader: ProgressBar?, input: EditText?) {
        loader?.visibility = View.VISIBLE
        input?.setText("")
        lifecycleScope.launch {
            try {
                val result = generativeModel.generateContent(query)
                responseView?.text = result.text
            } catch (e: Exception) {
              //  responseView?.text = getString(R.string.msg_connection_failed)
                Log.e("AI_ERROR", e.toString())
            } finally {
                loader?.visibility = View.GONE
            }
        }
    }

    // --- LOCATION LOGIC ---
    private fun handleLocationClick() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION), LOCATION_PERMISSION_CODE)
        } else {
            getCurrentLocation()
        }
    }

    @SuppressLint("MissingPermission")
    private fun getCurrentLocation() {
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                val uri = Uri.parse("geo:${location.latitude},${location.longitude}?q=${location.latitude},${location.longitude}")
                val intent = Intent(Intent.ACTION_VIEW, uri)
                intent.setPackage("com.google.android.apps.maps")
                startActivity(intent)
            } else {
             //   Toast.makeText(this, getString(R.string.msg_unable_to_get_location), Toast.LENGTH_SHORT).show()
            }
        }
    }

    // --- PRODUCT FETCH LOGIC ---
    private fun fetchProducts(rv: RecyclerView?, pb: ProgressBar?) {
        pb?.visibility = View.VISIBLE
        val apiURL = "http://glennw.alwaysdata.net/api/getproductdetails"
        try {
            // Ensure ApiHelper.kt exists in your project
            val helper = ApiHelper(this)
            helper.loadProducts(apiURL, rv!!, pb!!)
        } catch (e: Exception) {
            pb?.visibility = View.GONE
            Log.e("API_ERROR", e.message ?: "Unknown Error")
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_CODE && (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED)) {
            getCurrentLocation()
        }
    }
}
