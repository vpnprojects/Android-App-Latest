package com.example.vpnview

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Handler

class Splash : AppCompatActivity() {
    var handle = Handler()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)
        handle.postDelayed({

                val intent = Intent(this@Splash, Login::class.java)
                startActivity(intent)
                finish()




        }, 2000)


    }
}