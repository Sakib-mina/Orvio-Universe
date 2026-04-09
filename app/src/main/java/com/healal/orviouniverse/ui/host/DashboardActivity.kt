package com.healal.orviouniverse.ui.host

import android.annotation.SuppressLint
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.toColorInt
import androidx.core.view.isVisible
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.healal.orviouniverse.R
import com.healal.orviouniverse.databinding.ActivityDashboardBinding
import dagger.hilt.android.AndroidEntryPoint

@Suppress("DEPRECATION")
@AndroidEntryPoint
class DashboardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDashboardBinding
    private lateinit var navController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Status Bar color and Icon appearance setup
        fixStatusBar()

        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Navigation Controller Setup
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.fragmentContainerView2) as NavHostFragment
        navController = navHostFragment.navController

        binding.bottomNav.setupWithNavController(navController)

        setupNavListener()
    }

    @SuppressLint("ObsoleteSdkInt")
    private fun fixStatusBar() {
        window.apply {
            statusBarColor = "#5851DB".toColorInt()

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                val decorView = window.decorView
                var flags = decorView.systemUiVisibility
                flags = flags and View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv()
                decorView.systemUiVisibility = flags
            }
        }
    }
    private fun setupNavListener() {
        navController.addOnDestinationChangedListener { _, destination, _ ->
            val shouldShowBottomNav = when (destination.id) {
                R.id.homeFragment,
                R.id.taskFragment,
                R.id.habitFragment,
                R.id.focusFragment,
                R.id.shopFragment -> true
                else -> false
            }

            binding.bottomNav.isVisible = shouldShowBottomNav

            if (destination.id == R.id.homeFragment) {
                window.statusBarColor = "#5851DB".toColorInt()
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp() || super.onSupportNavigateUp()
    }
}