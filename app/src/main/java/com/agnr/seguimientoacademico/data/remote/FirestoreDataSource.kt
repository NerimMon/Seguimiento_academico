package com.agnr.seguimientoacademico.data.remote

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class FirestoreDataSource(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    companion object {
        private const val TAG = "FirestoreDataSource"
    }

    suspend fun upsertDocumento(
        coleccion: String,
        documentoId: String,
        datos: Map<String, Any?>
    ) = withContext(Dispatchers.IO) {
        val col = coleccion.trim()
        val id = documentoId.trim()
        require(col.isNotEmpty()) { "La colección de Firestore no puede estar vacía." }
        require(id.isNotEmpty()) { "El ID del documento en Firestore no puede estar vacío." }

        val limpios: Map<String, Any> = buildMap {
            datos.forEach { (clave, valor) ->
                if (valor != null) {
                    put(clave, valor)
                }
            }
        }

        firestore.collection(col)
            .document(id)
            .set(limpios, SetOptions.merge())
            .await()
        Log.d(TAG, "Upsert exitoso en $col/$id")
    }

    suspend fun obtenerDocumentos(
        coleccion: String
    ): List<Pair<String, Map<String, Any>>> = withContext(Dispatchers.IO) {
        val col = coleccion.trim()
        require(col.isNotEmpty()) { "La colección de Firestore no puede estar vacía." }

        val snapshot = firestore.collection(col)
            .get()
            .await()

        Log.d(TAG, "Obtenidos ${snapshot.documents.size} documentos de $col")
        snapshot.documents.mapNotNull { doc ->
            val data = doc.data ?: return@mapNotNull null
            doc.id to data
        }
    }

    suspend fun eliminarDocumento(
        coleccion: String,
        documentoId: String
    ) = withContext(Dispatchers.IO) {
        val col = coleccion.trim()
        val id = documentoId.trim()
        require(col.isNotEmpty()) { "La colección de Firestore no puede estar vacía." }
        require(id.isNotEmpty()) { "El ID del documento en Firestore no puede estar vacío." }

        firestore.collection(col)
            .document(id)
            .delete()
            .await()
        Log.d(TAG, "Eliminado documento $col/$id")
    }
}