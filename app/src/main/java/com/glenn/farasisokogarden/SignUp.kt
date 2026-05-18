package com.glenn.farasisokogarden

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.loopj.android.http.RequestParams

class SignUp : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_sign_up)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val signUp=findViewById<TextView>(R.id.signup_link)
        signUp.setOnClickListener {
            val signUpIntent= Intent(applicationContext, SignIn::class.java)
            startActivity(signUpIntent)
    }

           //Finding the edit text by intent
        val username=findViewById< EditText>(R.id.username)

        val phone =findViewById< EditText>(R.id.phone)

        val email=findViewById< EditText>(R.id.email)

        val password=findViewById< EditText>(R.id.password)

        val  signUpButton=findViewById<Button>(R.id.register)



        signUpButton.setOnClickListener {
            val api ="https://bridgit.alwaysdata.net/api/signup"
        //request param to collect the user details
            val data= RequestParams()
            data.put("email",email.text.toString())
            data.put("phone",phone.text.toString())
            data.put("username",username.text.toString())
            data.put("password",password.text.toString().trim())

           //api helper to deliver our data
            val helper= ApiHelper(applicationContext)
            helper.post(api,data)



        }

    }
}


