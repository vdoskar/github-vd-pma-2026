package com.example.a16adventofsii

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.example.a16adventofsii.databinding.ActivityMainBinding

/**
 * Advent of SII, vánoční aplikace (úkol 014).
 * Hlavní aktivita drží horní lištu a spodní navigaci. Tři obrazovky (Kalendář, Přehled, Nastavení)
 * jsou fragmenty a přepíná je Navigation Component stejně jako v 13NavigationDemo.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    private lateinit var appBarConfiguration: AppBarConfiguration

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // NavHostFragment vlastní NavController, který přepíná fragmenty podle nav_graph.xml
        val navHost = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHost.navController

        setSupportActionBar(binding.toolbar)

        // Všechny tři obrazovky jsou hlavní, proto na nich není šipka zpět
        appBarConfiguration = AppBarConfiguration(
            setOf(R.id.calendarFragment, R.id.statsFragment, R.id.settingsFragment)
        )
        setupActionBarWithNavController(navController, appBarConfiguration)
        binding.bottomNav.setupWithNavController(navController)
    }

    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp(appBarConfiguration) || super.onSupportNavigateUp()
    }
}
