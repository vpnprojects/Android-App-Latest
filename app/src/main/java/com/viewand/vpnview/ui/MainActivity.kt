package com.viewand.vpnview.ui

import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.findNavController
import com.viewand.vpnview.R
import com.viewand.vpnview.ViewVpnApplication
import com.viewand.vpnview.databinding.ActivityMainBinding
import com.gentlebreeze.vpn.sdk.model.VpnState
import com.google.android.material.bottomnavigation.BottomNavigationView
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch


@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        val packageManager = packageManager

        // Get a list of all installed apps

        // Get a list of all installed apps
        val packages = packageManager.getInstalledApplications(PackageManager.GET_META_DATA)

        // Iterate through the list and print package names

        // Iterate through the list and print package names
        for (packageInfo in packages) {
            val packageName = packageInfo.packageName
            Log.e("Package Name", "$packageName")

        }
        val bottomnav = binding.bottomNavigationView
        bottomnav.setOnNavigationItemSelectedListener(navListener)
//binding.bottomNavigationView.setSel
    }


    private fun initView() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                findNavController(R.id.fragmentContainerView).currentBackStack.collect { list ->
                    if (list.last().destination.id == R.id.homeFragment) {
                        bottomUIController(true)
                        binding.bottomNavigationView.menu.getItem(0).isChecked = true
                    } else if (list.last().destination.id == R.id.splash) {
                        bottomUIController(false)
                    } else if (list.last().destination.id == R.id.diagonisticFragment) {
                        bottomUIController(true)
                    } else if (list.last().destination.id == R.id.notificationFragment) {
                        bottomUIController(false)
                    } else if (list.last().destination.id == R.id.serverlistFragment) {
                        bottomUIController(true)

                        binding.bottomNavigationView.menu.getItem(1).isChecked = true
                    } else if (list.last().destination.id == R.id.supportFragment) {
                        binding.bottomNavigationView.menu.getItem(2).isChecked = true
                    } else if (list.last().destination.id == R.id.settingsFragment) {
                        binding.bottomNavigationView.menu.getItem(3).isChecked = true
                    } else if (list.last().destination.id == R.id.loginFragment) {
                        bottomUIController(false)

                    }


                }
            }
        }
    }

    private fun bottomUIController(boolean: Boolean) {
        if (boolean) {
            binding.bottomNavigationView.visibility = View.VISIBLE

        } else {
            binding.bottomNavigationView.visibility = View.GONE

        }

    }

    override fun onBackPressed() {
        Log.e("onbackpressed", "")
        val navigation =
            findNavController(R.id.fragmentContainerView).currentBackStackEntry?.destination?.id/*if (getSupportFragmentManager().getBackStackEntryCount() > 1){
            getSupportFragmentManager().popBackStack();
        }else {
            finish();
            super.onBackPressed()
        }*/
        if (navigation == R.id.homeFragment) {
            finish()

        } else if (navigation == R.id.supportFragment) {
            findNavController(R.id.fragmentContainerView).popBackStack()
        } else if (navigation == R.id.settingsFragment) {
            findNavController(R.id.fragmentContainerView).popBackStack()
        } else if (navigation == R.id.serverlistFragment) {
            findNavController(R.id.fragmentContainerView).popBackStack()
        } else if (navigation == R.id.loginFragment) {
            finish()
        } else if (navigation == R.id.splash) {
            findNavController(R.id.fragmentContainerView).popBackStack()
        } else {
            super.onBackPressed()
        }

    }



    private val navListener = BottomNavigationView.OnNavigationItemSelectedListener { item ->
        when (item.itemId) {
            R.id.home -> {
                findNavController(R.id.fragmentContainerView).navigate(R.id.homeFragment)


            }

            R.id.settings -> {

                findNavController(R.id.fragmentContainerView).navigate(R.id.settingsFragment)
            }

            R.id.location -> {


                findNavController(R.id.fragmentContainerView).navigate(R.id.serverlistFragment)
            }

            R.id.support -> {

                findNavController(R.id.fragmentContainerView).navigate(R.id.supportFragment)
            }
        }
        true
    }
}
