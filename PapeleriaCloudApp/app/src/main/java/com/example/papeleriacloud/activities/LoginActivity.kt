package com.example.papeleriacloud.activities

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.InputType
import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.papeleriacloud.R
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore

class LoginActivity : AppCompatActivity() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val googleCode = 9001

    private lateinit var loginButton: Button
    private lateinit var googleButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        auth.currentUser?.email?.let {
            goByEmail(it)
            return
        }

        val scroll = ScrollView(this).apply {
            setBackgroundResource(R.drawable.bg_login_gradient)
            isFillViewport = true
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(22), dp(18), dp(22), dp(30))
        }

        val image = ImageView(this).apply {
            setImageResource(R.drawable.ic_stationery_header)
            scaleType = ImageView.ScaleType.FIT_CENTER
            adjustViewBounds = true
        }

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(22), dp(22), dp(22), dp(24))
            setBackgroundResource(R.drawable.login_card)
            elevation = dp(8).toFloat()
        }

        val title = TextView(this).apply {
            text = "Papelería Cloud"
            textSize = 30f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.rgb(10, 31, 68))
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "Sistema inteligente de ventas"
            textSize = 16f
            setTextColor(Color.rgb(95, 103, 117))
            gravity = Gravity.CENTER
            setPadding(0, dp(4), 0, dp(22))
        }

        val email = input(
            "Correo electrónico",
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        )

        val password = input(
            "Contraseña",
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        )

        loginButton = Button(this).apply {
            text = "Iniciar sesión"
            textSize = 17f
            setAllCaps(false)
            setTextColor(Color.WHITE)
            setBackgroundResource(R.drawable.btn_primary_modern)
        }

        googleButton = Button(this).apply {
            text = "Continuar con Google"
            textSize = 16f
            setAllCaps(false)
            setTextColor(Color.rgb(10, 31, 68))
            setBackgroundResource(R.drawable.btn_light_modern)
        }

        root.addView(
            image,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(220)
            )
        )

        card.addView(title)
        card.addView(subtitle)

        card.addView(
            email,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(58)
            )
        )

        card.addView(space(14))

        card.addView(
            password,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(58)
            )
        )

        card.addView(space(20))

        card.addView(
            loginButton,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(56)
            )
        )

        card.addView(space(12))

        card.addView(
            googleButton,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(56)
            )
        )

        root.addView(
            card,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        scroll.addView(root)

        setContentView(scroll)

        loginButton.setOnClickListener {

            val mail = email.text.toString().trim()
            val pass = password.text.toString().trim()

            if (mail.isEmpty() || pass.isEmpty()) {
                showError("Completa correo y contraseña")
                return@setOnClickListener
            }

            loginEmail(mail, pass)
        }

        googleButton.setOnClickListener {
            loginGoogle()
        }
    }

    private fun loginEmail(email: String, pass: String) {

        loginButton.isEnabled = false
        loginButton.text = "Entrando..."

        auth.signInWithEmailAndPassword(email, pass)
            .addOnSuccessListener {

                val currentEmail = auth.currentUser?.email ?: email

                saveUserRole(currentEmail)
            }
            .addOnFailureListener { e ->

                loginButton.isEnabled = true
                loginButton.text = "Iniciar sesión"

                showError(
                    "Error login:\n${e.localizedMessage}"
                )
            }
    }

    private fun loginGoogle() {

        try {

            googleButton.isEnabled = false
            googleButton.text = "Abriendo Google..."

            val options =
                GoogleSignInOptions.Builder(
                    GoogleSignInOptions.DEFAULT_SIGN_IN
                )
                    .requestIdToken(
                        "108678478183-4k3571s6b0kviq52i9ogfe0kr9ktt15t.apps.googleusercontent.com"
                    )
                    .requestEmail()
                    .build()

            val client = GoogleSignIn.getClient(this, options)

            client.signOut().addOnCompleteListener {
                startActivityForResult(
                    client.signInIntent,
                    googleCode
                )
            }

        } catch (e: Exception) {

            googleButton.isEnabled = true
            googleButton.text = "Continuar con Google"

            showError(
                "Error Google:\n${e.localizedMessage}"
            )
        }
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {

        super.onActivityResult(
            requestCode,
            resultCode,
            data
        )

        if (requestCode == googleCode) {

            try {

                val task =
                    GoogleSignIn.getSignedInAccountFromIntent(data)

                val account =
                    task.getResult(ApiException::class.java)

                val token = account.idToken

                if (token.isNullOrEmpty()) {

                    googleButton.isEnabled = true
                    googleButton.text = "Continuar con Google"

                    showError("No se recibió token")
                    return
                }

                val credential =
                    GoogleAuthProvider.getCredential(
                        token,
                        null
                    )

                auth.signInWithCredential(credential)
                    .addOnSuccessListener {

                        val email =
                            auth.currentUser?.email ?: ""

                        saveUserRole(email)
                    }
                    .addOnFailureListener { e ->

                        googleButton.isEnabled = true
                        googleButton.text =
                            "Continuar con Google"

                        showError(
                            "Error Firebase Google:\n${e.localizedMessage}"
                        )
                    }

            } catch (e: ApiException) {

                googleButton.isEnabled = true
                googleButton.text = "Continuar con Google"

                Log.e(
                    "GOOGLE_LOGIN",
                    "Codigo: ${e.statusCode}",
                    e
                )

                showError(
                    "Error Google código: ${e.statusCode}"
                )

            } catch (e: Exception) {

                googleButton.isEnabled = true
                googleButton.text = "Continuar con Google"

                showError(
                    "Error Google:\n${e.localizedMessage}"
                )
            }
        }
    }

    private fun saveUserRole(email: String) {

        val uid = auth.currentUser?.uid

        if (uid == null) {

            showError("No se pudo obtener UID")
            return
        }

        val role =
            if (isAdminEmail(email))
                "admin"
            else
                "seller"

        db.collection("users")
            .document(uid)
            .set(
                mapOf(
                    "email" to email,
                    "role" to role
                )
            )
            .addOnSuccessListener {
                goByEmail(email)
            }
            .addOnFailureListener {
                goByEmail(email)
            }
    }

    private fun goByEmail(email: String) {

        val intent = Intent()

        if (isAdminEmail(email)) {

            intent.setClassName(
                this,
                "com.example.papeleriacloud.activities.AdminActivity"
            )

        } else {

            intent.setClassName(
                this,
                "com.example.papeleriacloud.activities.SellerActivity"
            )
        }

        intent.flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        finish()
    }

    private fun isAdminEmail(email: String): Boolean {

        return email.equals(
            "admin@papeleria.com",
            true
        )
    }

    private fun input(
        hintText: String,
        type: Int
    ): EditText {

        return EditText(this).apply {

            hint = hintText
            inputType = type

            textSize = 16f

            setSingleLine(true)

            setTextColor(
                Color.rgb(10, 31, 68)
            )

            setHintTextColor(
                Color.rgb(120, 130, 145)
            )

            setBackgroundResource(
                R.drawable.input_modern
            )

            setPadding(
                dp(16),
                0,
                dp(16),
                0
            )
        }
    }

    private fun space(height: Int): View {

        return Space(this).apply {

            layoutParams =
                LinearLayout.LayoutParams(
                    1,
                    dp(height)
                )
        }
    }

    private fun dp(value: Int): Int {

        return (
                value *
                        resources.displayMetrics.density
                ).toInt()
    }

    private fun showError(message: String) {

        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show()

        AlertDialog.Builder(this)
            .setTitle("Aviso")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }
}