package com.example.online_examination_system.repository

import com.example.online_examination_system.model.SubjectModel

interface SubjectRepo {
    fun addSubject(subject: SubjectModel, callback: (Boolean, String) -> Unit)
    fun getAllSubjects(callback: (Boolean, String, List<SubjectModel>?) -> Unit)
    fun updateSubject(id: String, subject: SubjectModel, callback: (Boolean, String) -> Unit)
    fun deleteSubject(id: String, callback: (Boolean, String) -> Unit)
}
