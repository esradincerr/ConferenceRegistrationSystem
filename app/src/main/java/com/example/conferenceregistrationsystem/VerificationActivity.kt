package com.example.conferenceregistrationsystem

import android.graphics.BitmapFactory
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.conferenceregistrationsystem.data.AppDatabase
import com.example.conferenceregistrationsystem.data.User
import com.example.conferenceregistrationsystem.repository.UserRepository
import com.example.conferenceregistrationsystem.viewmodel.UserViewModel
import com.example.conferenceregistrationsystem.viewmodel.UserViewModelFactory
import java.io.File

class VerificationActivity : AppCompatActivity() {

    private lateinit var viewModel: UserViewModel
    private var hasSearched: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_verification)

        val dao = AppDatabase.getDatabase(this).userDao()
        val repository = UserRepository(dao)
        val factory = UserViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[UserViewModel::class.java]

        val rootLayout = findViewById<View>(R.id.mainLayoutVerification)
        val etSearchId = findViewById<EditText>(R.id.etSearchId)
        val btnSearch = findViewById<Button>(R.id.btnSearch)
        val tvResult = findViewById<TextView>(R.id.tvResult)
        val imgProfileVerify = findViewById<ImageView>(R.id.imgProfileVerify)
        val resultContainer = findViewById<View>(R.id.resultContainer)

        setScreenTone(rootLayout, tvResult, Tone.Neutral)
        resultContainer.visibility = View.GONE
        tvResult.visibility = View.GONE
        imgProfileVerify.visibility = View.GONE

        viewModel.searchResult.observe(this) { user: User? ->
            if (!hasSearched) return@observe

            if (user == null) {
                setScreenTone(rootLayout, tvResult, Tone.NotFound)
                resultContainer.visibility = View.VISIBLE
                tvResult.text = "ID not found!"
                tvResult.visibility = View.VISIBLE
                imgProfileVerify.visibility = View.GONE
                Toast.makeText(this, "ID not found!", Toast.LENGTH_SHORT).show()
                return@observe
            }

            val tone = when (user.type) {
                1 -> Tone.Full
                2 -> Tone.Student
                else -> Tone.None
            }
            setScreenTone(rootLayout, tvResult, tone)

            val typeStr = when (user.type) {
                1 -> "Full Participant"
                2 -> "Student"
                else -> "None"
            }

            tvResult.text = "ID: ${user.id}\nName: ${user.title} ${user.name}\nType: $typeStr"
            tvResult.visibility = View.VISIBLE
            resultContainer.visibility = View.VISIBLE

            if (!user.photoPath.isNullOrBlank()) {
                val imgFile = File(user.photoPath!!)
                if (imgFile.exists()) {
                    val bmp = BitmapFactory.decodeFile(imgFile.absolutePath)
                    imgProfileVerify.setImageBitmap(bmp)
                    imgProfileVerify.visibility = View.VISIBLE
                } else {
                    imgProfileVerify.visibility = View.GONE
                }
            } else {
                imgProfileVerify.visibility = View.GONE
            }
        }

        btnSearch.setOnClickListener {
            val idStr = etSearchId.text.toString().trim()
            val userId = idStr.toIntOrNull()
            if (userId == null) {
                Toast.makeText(this, "Please enter a valid numeric ID", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            hasSearched = true
            viewModel.getUserById(userId)
        }
    }

    private enum class Tone { Neutral, NotFound, Full, Student, None }

    private fun setScreenTone(root: View, tv: TextView, tone: Tone) {
        val bg = when (tone) {
            Tone.Neutral -> Color.parseColor("#FAF7FF")
            Tone.NotFound -> Color.RED
            Tone.Full -> Color.GREEN
            Tone.Student -> Color.BLUE
            Tone.None -> Color.parseColor("#FFA500")
        }
        root.setBackgroundColor(bg)

        val textColor = Color.parseColor("#2B2633")
        tv.setTextColor(textColor)
    }
}
