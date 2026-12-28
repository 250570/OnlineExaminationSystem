package com.example.online_examination_system.repository

import com.example.online_examination_system.model.QuestionModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class QuestionRepoImpl : QuestionRepo {

    private val ref: DatabaseReference = FirebaseDatabase.getInstance().getReference("questions")

    override fun addQuestion(question: QuestionModel, callback: (Boolean, String) -> Unit) {
        val id = ref.child(question.examId).push().key
            ?: return callback(false, "Unable to generate question ID")
        question.id = id
        ref.child(question.examId).child(id).setValue(question)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    callback(true, "Question added successfully")
                } else {
                    callback(false, task.exception?.localizedMessage ?: "Failed to add question")
                }
            }
    }

    override fun getQuestionsByExam(
        examId: String,
        callback: (Boolean, String, List<QuestionModel>?) -> Unit
    ) {
        ref.child(examId).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<QuestionModel>()
                for (child in snapshot.children) {
                    child.getValue(QuestionModel::class.java)?.let { list.add(it) }
                }
                callback(true, "Questions fetched", list)
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message, null)
            }
        })
    }

    override fun deleteQuestion(
        examId: String,
        questionId: String,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(examId).child(questionId).removeValue()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    callback(true, "Question deleted")
                } else {
                    callback(false, task.exception?.localizedMessage ?: "Failed to delete question")
                }
            }
    }
}
