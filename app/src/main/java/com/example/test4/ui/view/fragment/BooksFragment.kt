package com.example.test4.ui.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.test4.databinding.FragmentBooksBinding
import com.example.test4.ui.view.adapter.BooksAdapter
import com.example.test4.ui.viewmodel.BooksViewModel

class BooksFragment : Fragment() {

    private lateinit var viewModel: BooksViewModel
    private lateinit var adapter: BooksAdapter
    private var _binding: FragmentBooksBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBooksBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(requireActivity())[BooksViewModel::class.java]

        adapter = BooksAdapter()
        binding.recyclerViewBooks.layoutManager = LinearLayoutManager(context)
        binding.recyclerViewBooks.adapter = adapter

        viewModel.books.observe(viewLifecycleOwner) { books ->
            adapter.submitList(books)
        }

        binding.searchEditText.addTextChangedListener { text ->
            if (!text.isNullOrEmpty()) {
                viewModel.searchBooks(text.toString())
            } else {
                viewModel.loadAllBooks()
            }
        }

        binding.checkboxKhoaHoc.setOnCheckedChangeListener { _, _ -> filterByCategory() }
        binding.checkboxVanHoc.setOnCheckedChangeListener { _, _ -> filterByCategory() }
        binding.checkboxThieuNhi.setOnCheckedChangeListener { _, _ -> filterByCategory() }
    }

    private fun filterByCategory() {
        val selectedCategories = mutableListOf<String>()
        if (binding.checkboxKhoaHoc.isChecked) selectedCategories.add("Khoa học")
        if (binding.checkboxVanHoc.isChecked) selectedCategories.add("Văn học")
        if (binding.checkboxThieuNhi.isChecked) selectedCategories.add("Thiếu nhi")

        viewModel.filterByCategory(selectedCategories)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
