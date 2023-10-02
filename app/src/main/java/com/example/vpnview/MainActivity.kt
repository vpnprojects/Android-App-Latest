package com.example.vpnview

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.fragment.app.Fragment
import com.example.vpnview.databinding.ActivityMainBinding
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {
    private lateinit var binding:ActivityMainBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding=ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        val bottomnav=binding.bottomNavigationView
        bottomnav.setOnNavigationItemSelectedListener ( navListener )
        supportFragmentManager.beginTransaction().replace(R.id.fragmentContainer, HomeFragment()).commit()

    }
    private val navListener = BottomNavigationView.OnNavigationItemSelectedListener { item ->
        lateinit var selectedFragment: Fragment
        when (item.itemId) {
            R.id.home -> {
                selectedFragment = HomeFragment()
            }
            R.id.settings -> {
                selectedFragment = SettingsFragment()
            }
            R.id.location -> {
                selectedFragment = HomeFragment()
            }
            R.id.support->{
                selectedFragment=SupportFragment()
            }
        }
        supportFragmentManager.beginTransaction().replace(R.id.fragmentContainer, selectedFragment).commit()
        true
    }
}