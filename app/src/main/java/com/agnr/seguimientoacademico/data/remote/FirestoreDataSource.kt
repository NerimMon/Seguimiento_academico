package com.agnr.seguimientoacademico.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class FirestoreDataSource(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    suspend fun upsertDocumento(
        coleccion: String,
        documentoId: String,
        datos: Map<String, Any?>
    ) = withContext(Dispatchers.IO) {
        val limpios = datos.filterValues { it != null }.mapValues { it.value as Any }
        firestore.collection(coleccion)
            .document(documentoId)
            .set(limpios, SetOptions.merge())
            .await()
    }

    suspend fun obtenerDocumentos(
        coleccion: String
    ): List<Pair<String, Map<String, Any>>> = withContext(Dispatchers.IO) {
        firestore.collection(coleccion)
            .get()
            .await()
            .documents
            .mapNotNull { doc ->
                val data = doc.data ?: return@mapNotNull null
                doc.id to data
            }
    }

    suspend fun eliminarDocumento(
        coleccion: String,
        documentoId: String
    ) = withContext(Dispatchers.IO) {
        firestore.collection(coleccion)
            .document(documentoId)
            .delete()
            .await()
    }
}