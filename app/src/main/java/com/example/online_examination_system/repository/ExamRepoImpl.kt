package com.example.online_examination_system.repository

import com.example.online_examination_system.model.ExamModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class ExamRepoImpl : ExamRepo {

    private val ref: DatabaseReference = FirebaseDatabase.getInstance().getReference("exams")

    override fun addExam(exam: ExamModel, callback: (Boolean, String) -> Unit) {
        val id = ref.push().key ?: return callback(false, "Unable to generate exam ID")
        exam.id = id
        ref.child(id).setValue(exam)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    callback(true, "Exam scheduled successfully")
                } else {
                    callback(false, task.exception?.localizedMessage ?: "Failed to add exam")
                }
            }
    }

    override fun getAllExams(callback: (Boolean, String, List<ExamModel>?) -> Unit) {
        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<ExamModel>()
                for (child in snapshot.children) {
                    child.getValue(ExamModel::class.java)?.let { list.add(it) }
                }
                callback(true, "Exams fetched", list)
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message, null)
            }
        })
    }

    override fun updateExam(id: String, exam: ExamModel, callback: (Boolean, String) -> Unit) {
        ref.child(id).updateChildren(exam.toMap())
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    callback(true, "Exam updated")
                } else {
                    callback(false, task.exception?.localizedMessage ?: "Failed to update exam")
                }
            }
    }

    override fun deleteExam(id: String, callback: (Boolean, String) -> Unit) {
        ref.child(id).removeValue()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    callback(true, "Exam deleted")
                } else {
                    callback(false, task.exception?.localizedMessage ?: "Failed to delete exam")
                }
            }
    }
}
