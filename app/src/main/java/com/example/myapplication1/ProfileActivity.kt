package com.example.myapplication1

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class ProfileActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference

    private lateinit var editTextName: EditText
    private lateinit var editTextEmail: EditText
    private lateinit var editTextPhone: EditText
    private lateinit var editTextCountry: EditText
    private lateinit var editTextAddress: EditText
    private lateinit var buttonSave: Button
    private lateinit var buttonLogout: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        // Initialize Firebase
        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance().getReference("users")

        // Get current user
        val currentUser = auth.currentUser
        if (currentUser == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, SignInActivity::class.java))
            finish()
            return
        }

        // Initialize UI elements
        editTextName = findViewById(R.id.editTextName)
        editTextEmail = findViewById(R.id.editTextEmail)
        editTextPhone = findViewById(R.id.editTextPhone)
        editTextCountry = findViewById(R.id.editTextCountry)
        editTextAddress = findViewById(R.id.editTextAddress)
        buttonSave = findViewById(R.id.buttonSave)
        buttonLogout = findViewById(R.id.buttonLogout)

        // Set email field (non-editable)
        editTextEmail.setText(currentUser.email)
        editTextEmail.isEnabled = false

        // Load existing profile data
        loadUserProfile(currentUser.uid)

        // Save button click
        buttonSave.setOnClickListener {
            saveUserProfile(currentUser.uid)
        }

        // Logout button click
        buttonLogout.setOnClickListener {
            auth.signOut()
            Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, SignInActivity::class.java))
            finish()
        }
    }

    // ✅ Load user profile safely
    private fun loadUserProfile(userId: String) {
        database.child(userId).get().addOnSuccessListener { snapshot ->
            if (snapshot.exists()) {
                val name = snapshot.child("name").getValue(String::class.java) ?: ""
                val phone = snapshot.child("phone").getValue(String::class.java) ?: ""
                val country = snapshot.child("country").getValue(String::class.java) ?: ""
                val address = snapshot.child("address").getValue(String::class.java) ?: ""

                editTextName.setText(name)
                editTextPhone.setText(phone)
                editTextCountry.setText(country)
                editTextAddress.setText(address)
            } else {
                Toast.makeText(this, "No profile data found, please fill it in.", Toast.LENGTH_SHORT).show()
            }
        }.addOnFailureListener {
            Toast.makeText(this, "Failed to load profile", Toast.LENGTH_SHORT).show()
        }
    }

    // ✅ Save user profile
    private fun saveUserProfile(userId: String) {
        val name = editTextName.text.toString().trim()
        val phone = editTextPhone.text.toString().trim()
        val country = editTextCountry.text.toString().trim()
        val address = editTextAddress.text.toString().trim()

        val userProfile = mapOf(
            "name" to name,
            "phone" to phone,
            "country" to country,
            "address" to address,
            "email" to auth.currentUser?.email
        )

        database.child(userId).setValue(userProfile).addOnSuccessListener {
            Toast.makeText(this, "Profile saved successfully", Toast.LENGTH_SHORT).show()
        }.addOnFailureListener {
            Toast.makeText(this, "Failed to save profile", Toast.LENGTH_SHORT).show()
        }
    }
}
