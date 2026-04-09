package com.healal.orviouniverse.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.healal.orviouniverse.core.Nodes
import com.healal.orviouniverse.core.Resource
import com.healal.orviouniverse.data.model.UserRegister
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import kotlin.coroutines.resume

@Suppress("NULLABILITY_MISMATCH_BASED_ON_JAVA_ANNOTATIONS")
class AuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {

    fun getUserCoinsFlow(uid: String): Flow<Int> = callbackFlow {
        val subscription = firestore.collection(Nodes.USER).document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null && snapshot.exists()) {
                    val coins = snapshot.getLong("coins")?.toInt() ?: 0
                    trySend(coins)
                }
            }
        awaitClose { subscription.remove() }
    }

    suspend fun addCoinsToUser(uid: String, amount: Int): Resource<Unit> =
        suspendCancellableCoroutine { continuation ->
            firestore.collection(Nodes.USER).document(uid)
                .update("coins", FieldValue.increment(amount.toLong()))
                .addOnSuccessListener {
                    continuation.resume(Resource.Success(Unit))
                }
                .addOnFailureListener {
                    continuation.resume(Resource.Error(it.localizedMessage ?: "Failed to update coins"))
                }
        }

    suspend fun registerUser(userReq: UserRegister): Resource<FirebaseUser> =
        suspendCancellableCoroutine { continuation ->
            auth.createUserWithEmailAndPassword(userReq.email, userReq.password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val firebaseUser = task.result?.user!!
                        val userData = hashMapOf(
                            "uid" to firebaseUser.uid,
                            "name" to userReq.name,
                            "email" to userReq.email,
                            "coins" to 50L,
                            "createdAt" to System.currentTimeMillis()
                        )
                        firestore.collection(Nodes.USER).document(firebaseUser.uid).set(userData)
                            .addOnSuccessListener {
                                continuation.resume(Resource.Success(firebaseUser))
                            }
                            .addOnFailureListener { e -> continuation.resume(Resource.Error(e.localizedMessage)) }
                    } else {
                        continuation.resume(
                            Resource.Error(task.exception?.localizedMessage ?: "Registration failed")
                        )
                    }
                }
        }

    suspend fun signInWithGoogle(idToken: String): Resource<FirebaseUser> =
        suspendCancellableCoroutine { continuation ->
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            auth.signInWithCredential(credential).addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = task.result?.user!!
                    firestore.collection(Nodes.USER).document(user.uid).get()
                        .addOnSuccessListener { document ->
                            if (!document.exists()) {
                                val userData = hashMapOf(
                                    "uid" to user.uid,
                                    "name" to (user.displayName ?: "Orvio User"),
                                    "email" to user.email,
                                    "coins" to 50L,
                                    "createdAt" to System.currentTimeMillis()
                                )
                                firestore.collection(Nodes.USER).document(user.uid).set(userData)
                                    .addOnSuccessListener { continuation.resume(Resource.Success(user)) }
                                    .addOnFailureListener { continuation.resume(Resource.Error(it.localizedMessage)) }
                            } else {
                                continuation.resume(Resource.Success(user))
                            }
                        }
                } else {
                    continuation.resume(
                        Resource.Error(task.exception?.localizedMessage ?: "Google Login Failed")
                    )
                }
            }
        }

    suspend fun loginAsGuest(): Resource<FirebaseUser> =
        suspendCancellableCoroutine { continuation ->
            auth.signInAnonymously().addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = task.result?.user!!
                    val userData = hashMapOf(
                        "uid" to user.uid,
                        "name" to "Guest User",
                        "email" to "Guest",
                        "coins" to 50L,
                        "createdAt" to System.currentTimeMillis()
                    )
                    firestore.collection(Nodes.USER).document(user.uid).set(userData)
                        .addOnSuccessListener { continuation.resume(Resource.Success(user)) }
                        .addOnFailureListener { continuation.resume(Resource.Error(it.localizedMessage)) }
                } else {
                    continuation.resume(
                        Resource.Error(task.exception?.localizedMessage ?: "Guest Login Failed")
                    )
                }
            }
        }

    suspend fun loginUser(email: String, password: String): Resource<FirebaseUser> =
        suspendCancellableCoroutine { continuation ->
            auth.signInWithEmailAndPassword(email, password).addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = task.result?.user
                    if (user != null) continuation.resume(Resource.Success(user))
                    else continuation.resume(Resource.Error("User not found"))
                } else {
                    continuation.resume(
                        Resource.Error(task.exception?.localizedMessage ?: "Login failed")
                    )
                }
            }
        }

    fun getCurrentUser(): FirebaseUser? = auth.currentUser
    fun logout() = auth.signOut()
    fun getUserDocument(uid: String) = firestore.collection(Nodes.USER).document(uid)
}