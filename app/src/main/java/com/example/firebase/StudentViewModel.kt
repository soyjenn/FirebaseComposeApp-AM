package com.example.firebase

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class StudentViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    /**
     * Agrega un estudiante a la colección "students" en Firestore.
     */
    fun addStudent(name: String, grade: Double, onResult: (Boolean, String?) -> Unit) {
        if (name.isBlank()) {
            onResult(false, "El nombre no puede estar vacío")
            return
        }

        val student = Student(name.trim(), grade)

        _isLoading.value = true
        viewModelScope.launch {
            db.collection("students")
                .add(student)
                .addOnSuccessListener { documentRef ->
                    _isLoading.value = false
                    Log.d("Firestore", "Documento agregado con ID: ${documentRef.id}")
                    onResult(true, documentRef.id)
                }
                .addOnFailureListener { e ->
                    _isLoading.value = false
                    Log.e("Firestore", "Error al guardar: ", e)
                    onResult(false, e.message)
                }
        }
    }
}

