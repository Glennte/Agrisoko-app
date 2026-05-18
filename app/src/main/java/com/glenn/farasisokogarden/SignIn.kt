package com.glenn.farasisokogarden

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.loopj.android.http.RequestParams

class SignIn : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_sign_in)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Switch to Sign Up Activity
        val signUpLink = findViewById<TextView>(R.id.signupbutton)
        signUpLink.setOnClickListener {
            val intent = Intent(applicationContext, SignUp::class.java)
            startActivity(intent)
        }

        // find the edit text by id
        val email = findViewById<EditText>(R.id.email)
        val password = findViewById<EditText>(R.id.value)
        val signInButton = findViewById<Button>(R.id.signin)

        // Sign In Logic
        signInButton.setOnClickListener {
            // FIX: Removed the // from the string
            val api = "http://bridgit.alwaysdata.net/api/signin"

            val userEmail = email.text.toString().trim()
            val userPass = password.text.toString().trim()

            if (userEmail.isEmpty() || userPass.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            } else {
                // request param is the container used to collect the user details to the user its like the form data in js
                val data = RequestParams()
                data.put("email", userEmail)
                data.put("password", userPass)

                // Feedback to user
                Toast.makeText(this, "Signing in...", Toast.LENGTH_SHORT).show()

                // Api helper delivers our data to the api
                val helper = ApiHelper(applicationContext)
                helper.post_login(api, data)
            }
        }
    }
}