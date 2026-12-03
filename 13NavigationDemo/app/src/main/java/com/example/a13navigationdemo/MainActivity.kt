package com.example.a13navigationdemo

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.example.a13navigationdemo.databinding.ActivityMainBinding

/**
 * Ukázka Navigation Component (wiki 013b): jeden NavController ovládá
 * horní lištu (Toolbar), spodní navigaci (BottomNavigationView) i vysouvací menu (Drawer).
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    private lateinit var appBarConfiguration: AppBarConfiguration

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // NavHostFragment (FragmentContainerView v layoutu) vlastní NavController,
        // který přepíná fragmenty podle nav_graph.xml
        val navHost = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHost.navController

        // Nastavíme Toolbar jako ActionBar (téma aplikace je NoActionBar, lištu dodáváme sami)
        setSupportActionBar(binding.toolbar)

        // Definujeme hlavní obrazovky (top-level) a propojíme je s DrawerLayoutem.
        // Na top-level obrazovkách se v Toolbaru zobrazí hamburger ikona místo šipky zpět.
        appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.homeFragment,
                R.id.profileFragment,
                R.id.settingsFragment,
                R.id.aboutFragment
            ),
            binding.drawerLayout
        )

        // Propojení Toolbaru, Bottom Navigation a Draweru s NavControllerem
        setupActionBarWithNavController(navController, appBarConfiguration) // titulek podle android:label
        binding.bottomNav.setupWithNavController(navController)
        binding.drawerNav.setupWithNavController(navController)
    }

    // Zajišťuje reakci na kliknutí na hamburger ikonu / šipku zpět v Toolbaru
    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp(appBarConfiguration) || super.onSupportNavigateUp()
    }
}
