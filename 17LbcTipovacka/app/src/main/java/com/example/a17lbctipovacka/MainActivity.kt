package com.example.a17lbctipovacka

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.example.a17lbctipovacka.data.Db
import com.example.a17lbctipovacka.data.Round
import com.example.a17lbctipovacka.databinding.ActivityMainBinding
import com.example.a17lbctipovacka.ui.NOTIFICATIONS_KEY
import com.example.a17lbctipovacka.ui.dataStore
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * LBC Tipovačka, semestrální práce.
 * Hlavní aktivita drží horní lištu a spodní navigaci (jako 13NavigationDemo)
 * a po dobu svého běhu sleduje databázi kvůli notifikacím.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    private var roundsListener: ListenerRegistration? = null
    private var drawListener: ListenerRegistration? = null

    // První odpověď listeneru jsou stará data, na ta se neupozorňuje
    private var knownRounds: Map<String, Round>? = null
    private var firstDraw = true

    private val requestNotifications =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Firebase si přihlášení pamatuje. Kdo přihlášený není, jde na LoginActivity.
        if (Db.myId == "") {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHost = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHost.navController
        setSupportActionBar(binding.toolbar)
        // Všechny čtyři obrazovky jsou hlavní, proto na nich není šipka zpět
        val appBarConfiguration = AppBarConfiguration(
            setOf(R.id.roundFragment, R.id.duelsFragment, R.id.standingsFragment, R.id.profileFragment)
        )
        setupActionBarWithNavController(navController, appBarConfiguration)
        binding.bottomNav.setupWithNavController(navController)

        Notifications.createChannel(this)
        // Po otočení displeje se znovu neptáme
        if (savedInstanceState == null) {
            requestNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        listenForNews()
    }

    /** Sleduje kola a losování, dokud aktivita existuje (tedy i když je aplikace na pozadí). */
    private fun listenForNews() {
        roundsListener = Db.rounds.addSnapshotListener { snapshot, error ->
            if (snapshot == null) {
                Log.w("MainActivity", "Kola se nepodařilo načíst", error)
                return@addSnapshotListener
            }
            val oldRounds = knownRounds
            if (oldRounds != null) {
                for (change in snapshot.documentChanges) {
                    val round = Round.from(change.document)
                    val wasEvaluated = oldRounds[round.id]?.evaluated ?: false
                    if (change.type == DocumentChange.Type.ADDED && !round.isClosed) {
                        notifyIfEnabled(
                            "new_round", getString(R.string.notification_new_round, round.number), round.mainMatch.title
                        )
                    } else if (change.type == DocumentChange.Type.MODIFIED && round.evaluated && !wasEvaluated) {
                        notifyIfEnabled(
                            "evaluated", getString(R.string.notification_evaluated, round.number),
                            getString(R.string.notification_evaluated_text)
                        )
                    }
                }
            }
            knownRounds = snapshot.documents.map { Round.from(it) }.associateBy { it.id }
        }

        drawListener = Db.draw.addSnapshotListener { snapshot, error ->
            if (snapshot == null) {
                Log.w("MainActivity", "Losování se nepodařilo načíst", error)
                return@addSnapshotListener
            }
            // hasPendingWrites = vlastní zápis, který server ještě nepotvrdil
            if (snapshot.metadata.hasPendingWrites()) return@addSnapshotListener
            if (!firstDraw && snapshot.exists()) {
                notifyIfEnabled("draw", getString(R.string.notification_draw), getString(R.string.notification_draw_text))
            }
            firstDraw = false
        }
    }

    /** Notifikace jde vypnout v Profilu, nastavení je v DataStore. */
    private fun notifyIfEnabled(tag: String, title: String, text: String) {
        lifecycleScope.launch {
            val enabled = dataStore.data.first()[NOTIFICATIONS_KEY] ?: true
            if (enabled) Notifications.show(applicationContext, tag, title, text)
        }
    }

    override fun onDestroy() {
        roundsListener?.remove()
        drawListener?.remove()
        super.onDestroy()
    }
}
