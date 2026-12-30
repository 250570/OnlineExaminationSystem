package com.example.online_examination_system.repository

import com.example.online_examination_system.model.ResultModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class ResultRepoImpl : ResultRepo {

    private val ref: DatabaseReference = FirebaseDatabase.getInstance().getReference("results")

    override fun submitResult(result: ResultModel, callback: (Boolean, String) -> Unit) {
        val id = ref.push().key ?: return callback(false, "Unable to generate result ID")
        result.id = id
        ref.child(id).setValue(result)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    callback(true, "Exam submitted successfully")
                } else {
                    callback(false, task.exception?.localizedMessage ?: "Failed to submit exam")
                }
            }
    }

    override fun getResultsByStudent(
        studentId: String,
        callback: (Boolean, String, List<ResultModel>?) -> Unit
    ) {
        ref.orderByChild("studentId").equalTo(studentId)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val list = mutableListOf<ResultModel>()
                    for (child in snapshot.children) {
                        child.getValue(ResultModel::class.java)?.let { list.add(it) }
                    }
                    callback(true, "Results fetched", list.sortedByDescending { it.submittedAt })
                }

                override fun onCancelled(error: DatabaseError) {
                    callback(false, error.message, null)
                }
            })
    }

    override fun getAllResults(callback: (Boolean, String, List<ResultModel>?) -> Unit) {
        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<ResultModel>()
                for (child in snapshot.children) {
                    child.getValue(ResultModel::class.java)?.let { list.add(it) }
                }
                callback(true, "Results fetched", list.sortedByDescending { it.submittedAt })
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message, null)
            }
        })
    }
}
