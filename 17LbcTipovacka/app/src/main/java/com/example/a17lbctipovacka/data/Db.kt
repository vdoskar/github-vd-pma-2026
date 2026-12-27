package com.example.a17lbctipovacka.data

import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Názvy kolekcí ve Firestore na jednom místě, aby se neopakovaly v celé aplikaci. */
object Db {
    val firestore = FirebaseFirestore.getInstance()

    val users = firestore.collection("users")
    val skaters = firestore.collection("skaters")
    val rounds = firestore.collection("rounds")
    val results = firestore.collection("results")
    val duels = firestore.collection("duels")

    /** Údaje o losování: kdy proběhlo a na kolik kol. */
    val draw = firestore.collection("info").document("draw")

    /** ID přihlášeného hráče, prázdné = nikdo není přihlášený. */
    val myId: String get() = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()

    /** Tipy jsou uložené uvnitř kola (podkolekce). */
    fun tips(roundId: String) = rounds.document(roundId).collection("tips")

    /** ID se skládá z kola a hráče, takže nové vyhodnocení přepíše staré body. */
    fun result(roundId: String, userId: String): DocumentReference =
        results.document(roundId + "_" + userId)

    /**
     * Počká na dokončení operace Firebase. Čeká se na vlákně pro vstup a výstup (Dispatchers.IO),
     * hlavní vlákno zůstává volné. Díky tomu jde víc operací napsat pod sebe.
     * Chyba serveru vyhodí ExecutionException, chybějící odpověď po 15 s TimeoutException.
     */
    suspend fun <T> await(task: Task<T>): T = withContext(Dispatchers.IO) {
        Tasks.await(task, 15, TimeUnit.SECONDS)
    }
}
