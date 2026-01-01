package com.android.shared.data.remote


import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseDatabaseService {
    private val database = FirebaseDatabase.getInstance()

    suspend fun <T> writeData(path: String, data: T) {
        database.getReference(path).setValue(data).await()
    }

    suspend fun <T> readData(path: String, clazz: Class<T>): T? {
        val snapshot = database.getReference(path).get().await()
        return snapshot.getValue(clazz)
    }

    suspend fun deleteData(path: String) {
        database.getReference(path).removeValue().await()
    }

    fun <T> observeData(path: String, clazz: Class<T>): Flow<List<T>> = callbackFlow {
        val listener = database.getReference(path)
            .addValueEventListener(object : com.google.firebase.database.ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val list = snapshot.children.mapNotNull {
                        it.getValue(clazz)
                    }
                    trySend(list)
                }

                override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
                    close(error.toException())
                }
            })

        awaitClose { database.getReference(path).removeEventListener(listener) }
    }

    fun <T> observeDataWithQuery(
        path: String,
        clazz: Class<T>,
        queryBuilder: (com.google.firebase.database.Query) -> com.google.firebase.database.Query
    ): Flow<List<T>> = callbackFlow {
        val query = queryBuilder(database.getReference(path))
        val listener = query.addValueEventListener(
            object : com.google.firebase.database.ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val list = snapshot.children.mapNotNull {
                        it.getValue(clazz)
                    }
                    trySend(list)
                }

                override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
                    close(error.toException())
                }
            }
        )

        awaitClose { query.removeEventListener(listener) }
    }
}