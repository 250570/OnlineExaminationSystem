package com.example.online_examination_system.repository

import com.example.online_examination_system.model.SubjectModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class SubjectRepoImpl : SubjectRepo {

    private val ref: DatabaseReference = FirebaseDatabase.getInstance().getReference("subjects")

    override fun addSubject(subject: SubjectModel, callback: (Boolean, String) -> Unit) {
        val id = ref.push().key ?: return callback(false, "Unable to generate subject ID")
        subject.id = id
        ref.child(id).setValue(subject)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    callback(true, "Subject added successfully")
                } else {
                    callback(false, task.exception?.localizedMessage ?: "Failed to add subject")
                }
            }
    }

    override fun getAllSubjects(callback: (Boolean, String, List<SubjectModel>?) -> Unit) {
        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<SubjectModel>()
                for (child in snapshot.children) {
                    child.getValue(SubjectModel::class.java)?.let { list.add(it) }
                }
                callback(true, "Subjects fetched", list)
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message, null)
            }
        })
    }

    override fun updateSubject(
        id: String,
        subject: SubjectModel,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(id).updateChildren(subject.toMap())
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    callback(true, "Subject updated")
                } else {
                    callback(false, task.exception?.localizedMessage ?: "Failed to update subject")
                }
            }
    }

    override fun deleteSubject(id: String, callback: (Boolean, String) -> Unit) {
        ref.child(id).removeValue()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    callback(true, "Subject deleted")
                } else {
                    callback(false, task.exception?.localizedMessage ?: "Failed to delete subject")
                }
            }
    }
}
