package com.example.test4.ui.view

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener  // ← Thêm import này
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.test4.R
import com.example.test4.data.model.Book
import com.example.test4.data.model.Customer
import com.example.test4.databinding.ActivityMainBinding  // ← SỬA: không phải databinding.ActivityMainBinding
import com.example.test4.ui.viewmodel.OrdersViewModel
import java.util.Calendar


class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var ordersViewModel: OrdersViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ordersViewModel = ViewModelProvider(this)[OrdersViewModel::class.java]

        // Setup Bottom Navigation
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        binding.bottomNavigationView.setupWithNavController(navController)

        // Floating Action Button
        binding.fabAddOrder.setOnClickListener {
            showAddOrderDialog()
        }
    }

    private fun showAddOrderDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_order, null)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setTitle("Tạo đơn hàng mới")
            .setPositiveButton("Tạo", null)
            .setNegativeButton("Hủy", null)
            .create()

        dialog.setOnShowListener {
            val spinnerSach = dialogView.findViewById<Spinner>(R.id.spinnerSach)
            val spinnerKhachHang = dialogView.findViewById<Spinner>(R.id.spinnerKhachHang)
            val editTextNgay = dialogView.findViewById<EditText>(R.id.editTextNgay)
            val editTextSoLuong = dialogView.findViewById<EditText>(R.id.editTextSoLuong)
            val textViewThanhTien = dialogView.findViewById<TextView>(R.id.textViewThanhTien)

            var selectedBook: Book? = null
            var selectedCustomer: Customer? = null

            // Setup Spinner Sách
            ordersViewModel.books.observe(this) { books ->
                val bookNames = books.map { "${it.tenSach} - ${String.format("%,.0f", it.gia)}đ" }
                val bookAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, bookNames)
                bookAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                spinnerSach.adapter = bookAdapter

                spinnerSach.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                        selectedBook = books[position]
                        updateThanhTien(editTextSoLuong, textViewThanhTien, selectedBook)
                    }
                    override fun onNothingSelected(parent: AdapterView<*>?) {}
                }
            }

            // Setup Spinner Khách hàng
            ordersViewModel.customers.observe(this) { customers ->
                val customerNames = customers.map { it.hoTen }
                val customerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, customerNames)
                customerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                spinnerKhachHang.adapter = customerAdapter

                spinnerKhachHang.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                        selectedCustomer = customers[position]
                    }
                    override fun onNothingSelected(parent: AdapterView<*>?) {}
                }
            }

            // DatePicker
            editTextNgay.setOnClickListener {
                val calendar = Calendar.getInstance()
                val datePickerDialog = DatePickerDialog(
                    this,
                    { _, year, month, day ->
                        editTextNgay.setText("$year-${String.format("%02d", month + 1)}-${String.format("%02d", day)}")
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
                )
                datePickerDialog.show()
            }

            // Tính thành tiền
            editTextSoLuong.addTextChangedListener {
                updateThanhTien(editTextSoLuong, textViewThanhTien, selectedBook)
            }

            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val soLuong = editTextSoLuong.text.toString().toIntOrNull()
                val ngayDatHang = editTextNgay.text.toString()

                if (selectedBook != null && selectedCustomer != null && soLuong != null && ngayDatHang.isNotEmpty()) {
                    ordersViewModel.insertOrder(
                        selectedBook!!.id,
                        selectedCustomer!!.id,
                        ngayDatHang,
                        soLuong,
                        selectedBook!!.gia
                    )
                    Toast.makeText(this, "Đã tạo đơn hàng", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                } else {
                    Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show()
                }
            }
        }

        dialog.show()
    }

    private fun updateThanhTien(editTextSoLuong: EditText, textViewThanhTien: TextView, book: Book?) {
        val soLuong = editTextSoLuong.text.toString().toIntOrNull()
        if (book != null && soLuong != null) {
            val thanhTien = book.gia * soLuong
            textViewThanhTien.text = "Thành tiền: ${String.format("%,.0f", thanhTien)}đ"
        }
    }
}
