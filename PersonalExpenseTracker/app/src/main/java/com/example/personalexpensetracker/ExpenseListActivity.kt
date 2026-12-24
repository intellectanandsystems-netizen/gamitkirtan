package com.example.personalexpensetracker

import android.database.Cursor
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ExpenseListActivity : AppCompatActivity() {

    private lateinit var dbHelper: DataHelper
    private var userId: Int = -1
    private lateinit var recyclerView: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_expense_list)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        dbHelper = DataHelper(this)
        userId = intent.getIntExtra("USER_ID", -1)

        recyclerView = findViewById(R.id.recyclerViewExpenses)
        recyclerView.layoutManager = LinearLayoutManager(this)

        loadExpenses()
    }

    private fun loadExpenses() {
        if (userId != -1) {
            val cursor: Cursor = dbHelper.getAllExpenses(userId)
            val adapter = ExpenseAdapter(cursor) { expenseId ->
                AlertDialog.Builder(this)
                    .setTitle("Delete Expense")
                    .setMessage("Are you sure you want to delete this expense item?")
                    .setPositiveButton("Yes") { _, _ ->
                        if (dbHelper.deleteExpense(expenseId)) {
                            Toast.makeText(this, "Expense deleted successfully", Toast.LENGTH_SHORT).show()
                            loadExpenses()
                        }
                    }
                    .setNegativeButton("No", null)
                    .show()
            }
            recyclerView.adapter = adapter
        }
    }
}
