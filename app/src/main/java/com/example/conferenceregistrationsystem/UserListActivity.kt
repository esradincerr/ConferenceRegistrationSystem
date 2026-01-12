package com.example.conferenceregistrationsystem

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.conferenceregistrationsystem.data.AppDatabase
import com.example.conferenceregistrationsystem.repository.UserRepository
import com.example.conferenceregistrationsystem.viewmodel.UserViewModel
import com.example.conferenceregistrationsystem.viewmodel.UserViewModelFactory
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton

class UserListActivity : AppCompatActivity() {

    private lateinit var viewModel: UserViewModel
    private lateinit var adapter: UserAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_list)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarUsers)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        val dao = AppDatabase.getDatabase(this).userDao()
        val repository = UserRepository(dao)
        val factory = UserViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[UserViewModel::class.java]

        val rv = findViewById<RecyclerView>(R.id.rvUsers)
        val emptyText = findViewById<TextView>(R.id.tvEmpty)
        val btnDeleteAll = findViewById<MaterialButton>(R.id.btnDeleteAll)

        adapter = UserAdapter(
            onDeleteClick = { user ->
                AlertDialog.Builder(this)
                    .setTitle("Delete user?")
                    .setMessage("ID: ${user.id}\n${user.title} ${user.name}\n\nDelete this record?")
                    .setPositiveButton("Delete") { _, _ ->
                        viewModel.deleteUser(user)
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        )

        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        viewModel.allUsers.observe(this) { list ->
            adapter.submitList(list)
            val isEmpty = list.isNullOrEmpty()
            emptyText.visibility = if (isEmpty) View.VISIBLE else View.GONE
            rv.visibility = if (isEmpty) View.GONE else View.VISIBLE
            btnDeleteAll.isEnabled = !isEmpty
        }

        btnDeleteAll.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Delete all users?")
                .setMessage("This will remove all registered participants.")
                .setPositiveButton("Delete All") { _, _ ->
                    viewModel.deleteAllUsers()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }
}
