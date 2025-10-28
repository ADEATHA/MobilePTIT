package com.example.test4.data.db

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.test4.data.model.*

class BookStoreDbHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "BookStore.db"
        private const val DATABASE_VERSION = 1

        // Tên bảng
        private const val TABLE_SACH = "sach"
        private const val TABLE_KHACH_HANG = "khach_hang"
        private const val TABLE_DON_HANG = "don_hang"

        // Cột chung
        private const val COLUMN_ID = "id"

        // Cột bảng Sách
        private const val COLUMN_TEN_SACH = "ten_sach"
        private const val COLUMN_TAC_GIA = "tac_gia"
        private const val COLUMN_GIA = "gia"
        private const val COLUMN_THE_LOAI = "the_loai"

        // Cột bảng Khách hàng
        private const val COLUMN_HO_TEN = "ho_ten"
        private const val COLUMN_DIEN_THOAI = "dien_thoai"
        private const val COLUMN_EMAIL = "email"

        // Cột bảng Đơn hàng
        private const val COLUMN_SACH_ID = "sach_id"
        private const val COLUMN_KHACH_HANG_ID = "khach_hang_id"
        private const val COLUMN_NGAY_DAT_HANG = "ngay_dat_hang"
        private const val COLUMN_SO_LUONG = "so_luong"
        private const val COLUMN_THANH_TIEN = "thanh_tien"
    }

    override fun onCreate(db: SQLiteDatabase) {
        // Tạo bảng Sách
        val createSachTable = """
            CREATE TABLE $TABLE_SACH (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_TEN_SACH TEXT NOT NULL,
                $COLUMN_TAC_GIA TEXT NOT NULL,
                $COLUMN_GIA REAL NOT NULL,
                $COLUMN_THE_LOAI TEXT NOT NULL
            )
        """.trimIndent()

        // Tạo bảng Khách hàng
        val createKhachHangTable = """
            CREATE TABLE $TABLE_KHACH_HANG (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_HO_TEN TEXT NOT NULL,
                $COLUMN_DIEN_THOAI TEXT NOT NULL,
                $COLUMN_EMAIL TEXT NOT NULL
            )
        """.trimIndent()

        // Tạo bảng Đơn hàng
        val createDonHangTable = """
            CREATE TABLE $TABLE_DON_HANG (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_SACH_ID INTEGER NOT NULL,
                $COLUMN_KHACH_HANG_ID INTEGER NOT NULL,
                $COLUMN_NGAY_DAT_HANG TEXT NOT NULL,
                $COLUMN_SO_LUONG INTEGER NOT NULL,
                $COLUMN_THANH_TIEN REAL NOT NULL,
                FOREIGN KEY($COLUMN_SACH_ID) REFERENCES $TABLE_SACH($COLUMN_ID),
                FOREIGN KEY($COLUMN_KHACH_HANG_ID) REFERENCES $TABLE_KHACH_HANG($COLUMN_ID)
            )
        """.trimIndent()

        db.execSQL(createSachTable)
        db.execSQL(createKhachHangTable)
        db.execSQL(createDonHangTable)

        // Thêm dữ liệu mẫu
        insertSampleData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_DON_HANG")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_SACH")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_KHACH_HANG")
        onCreate(db)
    }

    private fun insertSampleData(db: SQLiteDatabase) {
        // Thêm sách mẫu
        insertBook(db, Book(tenSach = "Lập trình Kotlin", tacGia = "Nguyễn Văn A", gia = 150000.0, theLoai = "Khoa học"))
        insertBook(db, Book(tenSach = "Truyện Kiều", tacGia = "Nguyễn Du", gia = 80000.0, theLoai = "Văn học"))
        insertBook(db, Book(tenSach = "Dế Mèn phiêu lưu ký", tacGia = "Tô Hoài", gia = 50000.0, theLoai = "Thiếu nhi"))
        insertBook(db, Book(tenSach = "Android Programming", tacGia = "Trần Văn B", gia = 200000.0, theLoai = "Khoa học"))
        insertBook(db, Book(tenSach = "Số Đỏ", tacGia = "Vũ Trọng Phụng", gia = 70000.0, theLoai = "Văn học"))

        // Thêm khách hàng mẫu
        insertCustomer(db, Customer(hoTen = "Trần Thị B", dienThoai = "0901234567", email = "tranb@email.com"))
        insertCustomer(db, Customer(hoTen = "Lê Văn C", dienThoai = "0912345678", email = "levanc@email.com"))
        insertCustomer(db, Customer(hoTen = "Phạm Thị D", dienThoai = "0923456789", email = "phamd@email.com"))

        // Thêm đơn hàng mẫu
        insertOrder(db, Order(sachId = 1, khachHangId = 1, ngayDatHang = "2025-10-20", soLuong = 2, thanhTien = 300000.0))
        insertOrder(db, Order(sachId = 2, khachHangId = 1, ngayDatHang = "2025-10-25", soLuong = 1, thanhTien = 80000.0))
        insertOrder(db, Order(sachId = 3, khachHangId = 2, ngayDatHang = "2025-10-22", soLuong = 3, thanhTien = 150000.0))
        insertOrder(db, Order(sachId = 4, khachHangId = 2, ngayDatHang = "2025-10-26", soLuong = 1, thanhTien = 200000.0))
        insertOrder(db, Order(sachId = 5, khachHangId = 3, ngayDatHang = "2025-10-24", soLuong = 2, thanhTien = 140000.0))
    }

    // ============ SÁCH ============
    fun insertBook(db: SQLiteDatabase? = null, book: Book): Long {
        val database = db ?: writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TEN_SACH, book.tenSach)
            put(COLUMN_TAC_GIA, book.tacGia)
            put(COLUMN_GIA, book.gia)
            put(COLUMN_THE_LOAI, book.theLoai)
        }
        val result = database.insert(TABLE_SACH, null, values)
        if (db == null) database.close()
        return result
    }

    fun getAllBooks(): List<Book> {
        val books = mutableListOf<Book>()
        val db = readableDatabase
        val cursor: Cursor = db.query(TABLE_SACH, null, null, null, null, null, null)

        with(cursor) {
            while (moveToNext()) {
                val book = Book(
                    id = getInt(getColumnIndexOrThrow(COLUMN_ID)),
                    tenSach = getString(getColumnIndexOrThrow(COLUMN_TEN_SACH)),
                    tacGia = getString(getColumnIndexOrThrow(COLUMN_TAC_GIA)),
                    gia = getDouble(getColumnIndexOrThrow(COLUMN_GIA)),
                    theLoai = getString(getColumnIndexOrThrow(COLUMN_THE_LOAI))
                )
                books.add(book)
            }
        }
        cursor.close()
        return books
    }

    fun searchBooksByName(query: String): List<Book> {
        val books = mutableListOf<Book>()
        val db = readableDatabase
        val selection = "$COLUMN_TEN_SACH LIKE ?"
        val selectionArgs = arrayOf("%$query%")
        val cursor = db.query(TABLE_SACH, null, selection, selectionArgs, null, null, null)

        with(cursor) {
            while (moveToNext()) {
                val book = Book(
                    id = getInt(getColumnIndexOrThrow(COLUMN_ID)),
                    tenSach = getString(getColumnIndexOrThrow(COLUMN_TEN_SACH)),
                    tacGia = getString(getColumnIndexOrThrow(COLUMN_TAC_GIA)),
                    gia = getDouble(getColumnIndexOrThrow(COLUMN_GIA)),
                    theLoai = getString(getColumnIndexOrThrow(COLUMN_THE_LOAI))
                )
                books.add(book)
            }
        }
        cursor.close()
        return books
    }

    fun getBooksByCategory(category: String): List<Book> {
        val books = mutableListOf<Book>()
        val db = readableDatabase
        val selection = "$COLUMN_THE_LOAI = ?"
        val selectionArgs = arrayOf(category)
        val cursor = db.query(TABLE_SACH, null, selection, selectionArgs, null, null, null)

        with(cursor) {
            while (moveToNext()) {
                val book = Book(
                    id = getInt(getColumnIndexOrThrow(COLUMN_ID)),
                    tenSach = getString(getColumnIndexOrThrow(COLUMN_TEN_SACH)),
                    tacGia = getString(getColumnIndexOrThrow(COLUMN_TAC_GIA)),
                    gia = getDouble(getColumnIndexOrThrow(COLUMN_GIA)),
                    theLoai = getString(getColumnIndexOrThrow(COLUMN_THE_LOAI))
                )
                books.add(book)
            }
        }
        cursor.close()
        return books
    }

    // ============ KHÁCH HÀNG ============
    fun insertCustomer(db: SQLiteDatabase? = null, customer: Customer): Long {
        val database = db ?: writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_HO_TEN, customer.hoTen)
            put(COLUMN_DIEN_THOAI, customer.dienThoai)
            put(COLUMN_EMAIL, customer.email)
        }
        val result = database.insert(TABLE_KHACH_HANG, null, values)
        if (db == null) database.close()
        return result
    }

    fun getAllCustomers(): List<Customer> {
        val customers = mutableListOf<Customer>()
        val db = readableDatabase
        val cursor = db.query(TABLE_KHACH_HANG, null, null, null, null, null, null)

        with(cursor) {
            while (moveToNext()) {
                val customer = Customer(
                    id = getInt(getColumnIndexOrThrow(COLUMN_ID)),
                    hoTen = getString(getColumnIndexOrThrow(COLUMN_HO_TEN)),
                    dienThoai = getString(getColumnIndexOrThrow(COLUMN_DIEN_THOAI)),
                    email = getString(getColumnIndexOrThrow(COLUMN_EMAIL))
                )
                customers.add(customer)
            }
        }
        cursor.close()
        return customers
    }

    // ============ ĐÔN HÀNG ============
    fun insertOrder(db: SQLiteDatabase? = null, order: Order): Long {
        val database = db ?: writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_SACH_ID, order.sachId)
            put(COLUMN_KHACH_HANG_ID, order.khachHangId)
            put(COLUMN_NGAY_DAT_HANG, order.ngayDatHang)
            put(COLUMN_SO_LUONG, order.soLuong)
            put(COLUMN_THANH_TIEN, order.thanhTien)
        }
        val result = database.insert(TABLE_DON_HANG, null, values)
        if (db == null) database.close()
        return result
    }

    fun getAllOrders(): List<OrderItem> {
        val orders = mutableListOf<OrderItem>()
        val db = readableDatabase
        val query = """
            SELECT 
                dh.$COLUMN_ID as order_id,
                s.$COLUMN_TEN_SACH,
                kh.$COLUMN_HO_TEN,
                dh.$COLUMN_NGAY_DAT_HANG,
                dh.$COLUMN_SO_LUONG,
                dh.$COLUMN_THANH_TIEN
            FROM $TABLE_DON_HANG dh
            INNER JOIN $TABLE_SACH s ON dh.$COLUMN_SACH_ID = s.$COLUMN_ID
            INNER JOIN $TABLE_KHACH_HANG kh ON dh.$COLUMN_KHACH_HANG_ID = kh.$COLUMN_ID
            ORDER BY dh.$COLUMN_NGAY_DAT_HANG DESC, dh.$COLUMN_THANH_TIEN DESC
        """.trimIndent()

        val cursor = db.rawQuery(query, null)

        with(cursor) {
            while (moveToNext()) {
                val orderItem = OrderItem(
                    orderId = getInt(getColumnIndexOrThrow("order_id")),
                    tenSach = getString(getColumnIndexOrThrow(COLUMN_TEN_SACH)),
                    tenKhachHang = getString(getColumnIndexOrThrow(COLUMN_HO_TEN)),
                    ngayDatHang = getString(getColumnIndexOrThrow(COLUMN_NGAY_DAT_HANG)),
                    soLuong = getInt(getColumnIndexOrThrow(COLUMN_SO_LUONG)),
                    thanhTien = getDouble(getColumnIndexOrThrow(COLUMN_THANH_TIEN))
                )
                orders.add(orderItem)
            }
        }
        cursor.close()
        return orders
    }

    fun getOrdersByCustomer(customerId: Int): List<OrderItem> {
        val orders = mutableListOf<OrderItem>()
        val db = readableDatabase
        val query = """
            SELECT 
                dh.$COLUMN_ID as order_id,
                s.$COLUMN_TEN_SACH,
                kh.$COLUMN_HO_TEN,
                dh.$COLUMN_NGAY_DAT_HANG,
                dh.$COLUMN_SO_LUONG,
                dh.$COLUMN_THANH_TIEN
            FROM $TABLE_DON_HANG dh
            INNER JOIN $TABLE_SACH s ON dh.$COLUMN_SACH_ID = s.$COLUMN_ID
            INNER JOIN $TABLE_KHACH_HANG kh ON dh.$COLUMN_KHACH_HANG_ID = kh.$COLUMN_ID
            WHERE dh.$COLUMN_KHACH_HANG_ID = ?
            ORDER BY dh.$COLUMN_NGAY_DAT_HANG DESC, dh.$COLUMN_THANH_TIEN DESC
        """.trimIndent()

        val cursor = db.rawQuery(query, arrayOf(customerId.toString()))

        with(cursor) {
            while (moveToNext()) {
                val orderItem = OrderItem(
                    orderId = getInt(getColumnIndexOrThrow("order_id")),
                    tenSach = getString(getColumnIndexOrThrow(COLUMN_TEN_SACH)),
                    tenKhachHang = getString(getColumnIndexOrThrow(COLUMN_HO_TEN)),
                    ngayDatHang = getString(getColumnIndexOrThrow(COLUMN_NGAY_DAT_HANG)),
                    soLuong = getInt(getColumnIndexOrThrow(COLUMN_SO_LUONG)),
                    thanhTien = getDouble(getColumnIndexOrThrow(COLUMN_THANH_TIEN))
                )
                orders.add(orderItem)
            }
        }
        cursor.close()
        return orders
    }
}
