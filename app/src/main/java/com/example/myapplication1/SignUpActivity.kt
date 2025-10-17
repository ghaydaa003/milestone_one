package com.example.myapplication1

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class SignUpActivity : AppCompatActivity() {

    private val TAG = "SignUpActivity"
    private lateinit var auth: FirebaseAuth
    private lateinit var database: FirebaseDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_up)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance()

        val nameField = findViewById<EditText>(R.id.editTextName)
        val emailField = findViewById<EditText>(R.id.editTextEmail)
        val phoneField = findViewById<EditText>(R.id.editTextPhone)
        val countryField = findViewById<EditText>(R.id.editTextCountry)
        val addressField = findViewById<EditText>(R.id.editTextAddress)
        val passwordField = findViewById<EditText>(R.id.editTextPassword)
        val confirmPasswordField = findViewById<EditText>(R.id.editTextConfirmPassword)
        val signUpButton = findViewById<Button>(R.id.buttonSignUp)
        val signInText = findViewById<TextView>(R.id.textViewSignIn)

        signUpButton.setOnClickListener {
            val name = nameField.text.toString().trim()
            val email = emailField.text.toString().trim()
            val phone = phoneField.text.toString().trim()
            val country = countryField.text.toString().trim()
            val address = addressField.text.toString().trim()
            val password = passwordField.text.toString().trim()
            val confirmPassword = confirmPasswordField.text.toString().trim()

            if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (password != confirmPassword) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            signUpButton.isEnabled = false

            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    signUpButton.isEnabled = true
                    if (task.isSuccessful) {
                        val uid = auth.currentUser?.uid
                        if (uid == null) {
                            Toast.makeText(this, "Error: UID is null", Toast.LENGTH_SHORT).show()
                            return@addOnCompleteListener
                        }

                        val userMap = mapOf(
                            "name" to name,
                            "email" to email,
                            "phone" to phone,
                            "country" to country,
                            "address" to address
                        )

                        val usersRef = database.reference.child("users").child(uid)
                        usersRef.setValue(userMap)
                            .addOnSuccessListener {
                                Log.d(TAG, "✅ User data saved successfully for $uid")
                                Toast.makeText(this, "Account created successfully!", Toast.LENGTH_SHORT).show()

                                // Navigate to SignInActivity
                                val intent = Intent(this, SignInActivity::class.java)
                                startActivity(intent)
                                finish()
                            }
                            .addOnFailureListener { e ->
                                Log.e(TAG, "❌ Failed to save user data: ${e.message}", e)
                                Toast.makeText(this, "Failed to save data: ${e.message}", Toast.LENGTH_LONG).show()
                            }

                    } else {
                        Log.e(TAG, "❌ Sign up failed", task.exception)
                        Toast.makeText(this, "Sign up failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                    }
                }
                .addOnFailureListener { e ->
                    signUpButton.isEnabled = true
                    Log.e(TAG, "❌ createUser exception", e)
                    Toast.makeText(this, "Sign up error: ${e.message}", Toast.LENGTH_LONG).show()
                }
        }

        signInText.setOnClickListener {
            startActivity(Intent(this, SignInActivity::class.java))
            finish()
        }
    }
}
