package xis.jonas.projeto.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.ListenerRegistration

/**
 * Camada preparada para substituir o armazenamento local quando o Firebase
 * estiver configurado. As coleções são isoladas por usuário autenticado.
 */
class FirebaseInventoryRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    fun signIn(email: String, password: String, onResult: (Result<Unit>) -> Unit) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { onResult(Result.success(Unit)) }
            .addOnFailureListener { onResult(Result.failure(it)) }
    }

    fun createAccount(email: String, password: String, onResult: (Result<Unit>) -> Unit) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { onResult(Result.success(Unit)) }
            .addOnFailureListener { onResult(Result.failure(it)) }
    }

    fun signOut() = auth.signOut()

    val isSignedIn: Boolean get() = auth.currentUser != null

    fun listenToStocks(onResult: (Result<List<Stock>>) -> Unit): ListenerRegistration? {
        val userId = auth.currentUser?.uid ?: return null
        return firestore.collection("users").document(userId).collection("inventory")
            .document("stocks")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onResult(Result.failure(error))
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    onResult(Result.success(snapshot.toStocks()))
                }
            }
    }

    fun loadStocks(onResult: (Result<List<Stock>>) -> Unit) {
        val userId = auth.currentUser?.uid
            ?: return onResult(Result.failure(IllegalStateException("Usuário não autenticado")))
        firestore.collection("users").document(userId).collection("inventory")
            .document("stocks").get()
            .addOnSuccessListener { document -> onResult(Result.success(document.toStocks())) }
            .addOnFailureListener { onResult(Result.failure(it)) }
    }

    fun saveStocks(stocks: List<Stock>, onResult: (Result<Unit>) -> Unit) {
        val userId = auth.currentUser?.uid
            ?: return onResult(Result.failure(IllegalStateException("Usuário não autenticado")))
        val payload = stocks.associate { stock ->
            stock.id to mapOf("name" to stock.name, "products" to stock.products.map { product -> product.toMap() })
        }
        firestore.collection("users").document(userId).collection("inventory")
            .document("stocks").set(payload)
            .addOnSuccessListener { onResult(Result.success(Unit)) }
            .addOnFailureListener { onResult(Result.failure(it)) }
    }

    private fun Product.toMap() = mapOf(
        "id" to id, "name" to name, "tag" to tag,
        "qty" to qty, "warning" to warning, "critical" to critical
    )

    @Suppress("UNCHECKED_CAST")
    private fun DocumentSnapshot.toStocks(): List<Stock> = data.orEmpty().mapNotNull { (id, value) ->
        val stock = value as? Map<String, Any?> ?: return@mapNotNull null
        val products = (stock["products"] as? List<Map<String, Any?>>).orEmpty().mapNotNull { product ->
            val name = product["name"] as? String ?: return@mapNotNull null
            Product(
                id = product["id"] as? String ?: return@mapNotNull null,
                name = name,
                tag = product["tag"] as? String ?: "",
                qty = (product["qty"] as? Number)?.toInt() ?: 0,
                warning = (product["warning"] as? Number)?.toInt() ?: 5,
                critical = (product["critical"] as? Number)?.toInt() ?: 2
            )
        }
        Stock(id = id, name = stock["name"] as? String ?: return@mapNotNull null, products = products)
    }
}
