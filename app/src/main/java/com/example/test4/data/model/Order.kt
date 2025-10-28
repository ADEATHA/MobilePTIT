package com.example.test4.data.model

data class Order(
    val id: Int = 0,
    val sachId: Int,
    val khachHangId: Int,
    val ngayDatHang: String,
    val soLuong: Int,
    val thanhTien: Double
)
