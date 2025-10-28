package com.example.test4.data.model

data class Book(
    val id: Int = 0,
    val tenSach: String,
    val tacGia: String,
    val gia: Double,
    val theLoai: String // "Khoa học", "Văn học", "Thiếu nhi"
)
