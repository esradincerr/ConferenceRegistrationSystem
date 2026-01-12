package com.example.conferenceregistrationsystem

import android.Manifest
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.conferenceregistrationsystem.data.AppDatabase
import com.example.conferenceregistrationsystem.data.User
import com.example.conferenceregistrationsystem.repository.UserRepository
import com.example.conferenceregistrationsystem.viewmodel.UserViewModel
import com.example.conferenceregistrationsystem.viewmodel.UserViewModelFactory
import com.google.android.material.appbar.MaterialToolbar
import java.io.File
import java.io.FileOutputStream

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: UserViewModel
    private lateinit var imgProfile: ImageView
    private var currentPhotoPath: String? = null

    private val takePicturePreviewLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap: Bitmap? ->
            if (bitmap != null) {
                imgProfile.setImageBitmap(bitmap)
                currentPhotoPath = saveImageToInternalStorage(bitmap)
            } else {
                Toast.makeText(this, "Camera canceled", Toast.LENGTH_SHORT).show()
            }
        }

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                openCamera()
            } else {
                Toast.makeText(this, "Camera permission required!", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val toolbar = findViewById<MaterialToolbar>(R.id.topBar)
        setSupportActionBar(toolbar)

        val dao = AppDatabase.getDatabase(this).userDao()
        val repository = UserRepository(dao)
        val factory = UserViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[UserViewModel::class.java]

        val btnWebInfo = findViewById<Button>(R.id.btnWebInfo)
        imgProfile = findViewById(R.id.imgProfile)
        val etUserId = findViewById<EditText>(R.id.etUserId)
        val etFullName = findViewById<EditText>(R.id.etFullName)
        val spinnerTitle = findViewById<Spinner>(R.id.spinnerTitle)
        val radioGroup = findViewById<RadioGroup>(R.id.radioGroupType)
        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val btnGoToVerify = findViewById<Button>(R.id.btnGoToVerify)

        val titles = arrayOf("Prof.", "Dr.", "Student")
        spinnerTitle.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, titles)

        viewModel.insertStatus.observe(this) { success ->
            if (success == true) {
                Toast.makeText(this, "User Registered Successfully!", Toast.LENGTH_SHORT).show()
                etUserId.text?.clear()
                etFullName.text?.clear()
                imgProfile.setImageResource(android.R.drawable.ic_menu_camera)
                currentPhotoPath = null
            } else if (success == false) {
                Toast.makeText(this, "Insert failed! (ID already exists?)", Toast.LENGTH_SHORT).show()
            }
        }

        btnWebInfo.setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.ankarabilim.edu.tr/")))
        }

        imgProfile.setOnClickListener {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }

        btnRegister.setOnClickListener {
            val idStr = etUserId.text.toString().trim()
            val name = etFullName.text.toString().trim()
            val selectedTitle = spinnerTitle.selectedItem.toString()

            val userId = idStr.toIntOrNull()
            if (userId == null || name.isEmpty()) {
                Toast.makeText(this, "Please fill a valid numeric ID and Name", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val selectedRadioId = radioGroup.checkedRadioButtonId
            val type = if (selectedRadioId != -1) {
                val radioButton = findViewById<RadioButton>(selectedRadioId)
                when (radioButton.text.toString()) {
                    "Full Participant" -> 1
                    "Student" -> 2
                    else -> 3
                }
            } else {
                3
            }

            val newUser = User(userId, name, selectedTitle, type, currentPhotoPath)
            viewModel.insertUser(newUser)
        }

        btnGoToVerify.setOnClickListener {
            startActivity(Intent(this, VerificationActivity::class.java))
        }
    }

    private fun openCamera() {
        takePicturePreviewLauncher.launch(null)
    }

    private fun saveImageToInternalStorage(bitmap: Bitmap): String {
        val imagesDir = File(filesDir, "images").apply { mkdirs() }
        val file = File(imagesDir, "profile_${System.currentTimeMillis()}.jpg")
        try {
            FileOutputStream(file).use { stream ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 95, stream)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return file.absolutePath
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_manage_users -> {
                startActivity(Intent(this, UserListActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
