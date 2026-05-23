package com.example.papeleriacloud.activities

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.papeleriacloud.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AdminActivity : AppCompatActivity() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private var selectedId = ""

    private lateinit var name: EditText
    private lateinit var category: EditText
    private lateinit var price: EditText
    private lateinit var stock: EditText
    private lateinit var imageUrl: EditText
    private lateinit var suggestion: EditText
    private lateinit var listBox: LinearLayout
    private lateinit var alertBox: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scroll = ScrollView(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(18))
            setBackgroundColor(Color.rgb(245, 248, 253))
        }

        val title = TextView(this).apply {
            text = "Inventario ADM"
            textSize = 28f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.rgb(10, 31, 68))
        }

        val subtitle = TextView(this).apply {
            text = "Agrega, edita, elimina productos y revisa stock bajo"
            textSize = 15f
            setTextColor(Color.rgb(80, 90, 105))
            setPadding(0, dp(4), 0, dp(12))
        }

        name = input("Nombre del producto")
        category = input("Categoría")
        price = input("Precio")
        price.inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        stock = input("Stock")
        stock.inputType = InputType.TYPE_CLASS_NUMBER
        imageUrl = input("URL de imagen")
        suggestion = input("Sugerencia de compra")

        val save = mainButton("Guardar / Actualizar")
        val delete = dangerButton("Eliminar seleccionado")
        val clear = lightButton("Limpiar campos")
        val demo = mainButton("Cargar productos ejemplo")
        val exit = lightButton("Cerrar sesión")

        alertBox = TextView(this).apply {
            text = "Alertas de stock bajo aparecerán aquí"
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.rgb(190, 45, 45))
            setPadding(0, dp(10), 0, dp(10))
        }

        val listTitle = TextView(this).apply {
            text = "Productos registrados"
            textSize = 22f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.rgb(10, 31, 68))
            setPadding(0, dp(10), 0, dp(8))
        }

        listBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        listOf(
            title, subtitle,
            label("Datos del producto"),
            name, category, price, stock, imageUrl, suggestion,
            save, delete, clear, demo, exit,
            alertBox, listTitle, listBox
        ).forEach {
            root.addView(
                it,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(8) }
            )
        }

        scroll.addView(root)
        setContentView(scroll)

        save.setOnClickListener { saveProduct() }
        delete.setOnClickListener { deleteProduct() }
        clear.setOnClickListener { clearFields() }
        demo.setOnClickListener { seedProducts() }
        exit.setOnClickListener {
            auth.signOut()
            goLogin()
        }

        listenProducts()
    }

    private fun listenProducts() {
        db.collection("products").addSnapshotListener { snapshot, error ->
            if (error != null) {
                Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_LONG).show()
                return@addSnapshotListener
            }

            listBox.removeAllViews()

            val docs = snapshot?.documents ?: emptyList()

            val low = docs.filter {
                (it.getLong("stock") ?: 0) <= (it.getLong("lowStock") ?: 5)
            }

            alertBox.text = if (low.isEmpty()) {
                "Sin alertas de stock bajo"
            } else {
                low.joinToString("\n") {
                    "⚠ ${it.getString("name")} casi se agota. Stock: ${it.getLong("stock")}"
                }
            }

            docs.forEach { d ->
                val n = d.getString("name") ?: ""
                val c = d.getString("category") ?: ""
                val p = d.getDouble("price") ?: 0.0
                val s = d.getLong("stock") ?: 0
                val img = d.getString("imageUrl") ?: ""
                val sug = d.getString("suggestion") ?: ""

                val card = TextView(this).apply {
                    text = "$n\nCategoría: $c\nPrecio: $$p  |  Stock: $s\nToca para editar"
                    textSize = 15f
                    setTextColor(Color.rgb(20, 30, 45))
                    setPadding(dp(14), dp(12), dp(14), dp(12))
                    setBackgroundResource(R.drawable.login_card)
                }

                card.setOnClickListener {
                    selectedId = d.id
                    name.setText(n)
                    category.setText(c)
                    price.setText(p.toString())
                    stock.setText(s.toString())
                    imageUrl.setText(img)
                    suggestion.setText(sug)
                    Toast.makeText(this, "Producto seleccionado", Toast.LENGTH_SHORT).show()
                }

                listBox.addView(
                    card,
                    LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = dp(10) }
                )
            }
        }
    }

    private fun saveProduct() {
        val n = name.text.toString().trim()
        val c = category.text.toString().trim()

        if (n.isBlank() || c.isBlank()) {
            Toast.makeText(this, "Escribe nombre y categoría", Toast.LENGTH_LONG).show()
            return
        }

        val id = if (selectedId.isBlank()) {
            db.collection("products").document().id
        } else {
            selectedId
        }

        val data = mapOf(
            "name" to n,
            "category" to c,
            "price" to (price.text.toString().toDoubleOrNull() ?: 0.0),
            "stock" to (stock.text.toString().toIntOrNull() ?: 0),
            "lowStock" to 5,
            "imageUrl" to imageUrl.text.toString().trim(),
            "suggestion" to suggestion.text.toString().trim()
        )

        db.collection("products").document(id).set(data)
            .addOnSuccessListener {
                Toast.makeText(this, "Producto guardado", Toast.LENGTH_LONG).show()
                clearFields()
            }
    }

    private fun deleteProduct() {
        if (selectedId.isBlank()) {
            Toast.makeText(this, "Selecciona un producto primero", Toast.LENGTH_LONG).show()
            return
        }

        db.collection("products").document(selectedId).delete()
            .addOnSuccessListener {
                Toast.makeText(this, "Producto eliminado", Toast.LENGTH_LONG).show()
                clearFields()
            }
    }

    private fun seedProducts() {
        val products = listOf(
            product("Cuaderno profesional", "Cuadernos", 25.0, 45, "https://images.unsplash.com/photo-1531346878377-a5be20888e57?w=500", "Lápiz No. 2"),
            product("Lápiz No. 2", "Escritura", 5.0, 120, "https://images.unsplash.com/photo-1513364776144-60967b0f800f?w=500", "Sacapuntas"),
            product("Pluma azul", "Escritura", 7.0, 80, "https://images.unsplash.com/photo-1585336261022-680e295ce3fe?w=500", "Cuaderno"),
            product("Resaltador amarillo", "Escritura", 10.0, 60, "https://images.unsplash.com/photo-1586075010923-2dd4570fb338?w=500", "Post-it"),
            product("Pegamento en barra", "Escolares", 12.0, 35, "https://images.unsplash.com/photo-1583485088034-697b5bc54ccd?w=500", "Tijeras"),
            product("Tijeras escolares", "Didácticos", 20.0, 20, "https://images.unsplash.com/photo-1586864387967-d02ef85d93e8?w=500", "Pegamento")
        )

        products.forEach {
            db.collection("products").add(it)
        }

        Toast.makeText(this, "Productos ejemplo cargados", Toast.LENGTH_LONG).show()
    }

    private fun product(name: String, category: String, price: Double, stock: Int, image: String, suggestion: String): Map<String, Any> {
        return mapOf(
            "name" to name,
            "category" to category,
            "price" to price,
            "stock" to stock,
            "lowStock" to 5,
            "imageUrl" to image,
            "suggestion" to suggestion
        )
    }

    private fun clearFields() {
        selectedId = ""
        name.text.clear()
        category.text.clear()
        price.text.clear()
        stock.text.clear()
        imageUrl.text.clear()
        suggestion.text.clear()
    }

    private fun label(text: String): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = 17f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.rgb(10, 31, 68))
        }
    }

    private fun input(hintText: String): EditText {
        return EditText(this).apply {
            hint = hintText
            setSingleLine(true)
            textSize = 15f
            setTextColor(Color.rgb(10, 31, 68))
            setHintTextColor(Color.rgb(110, 120, 135))
            setBackgroundResource(R.drawable.input_modern)
            setPadding(dp(16), 0, dp(16), 0)
        }
    }

    private fun mainButton(text: String): Button {
        return Button(this).apply {
            this.text = text
            setAllCaps(false)
            setTextColor(Color.WHITE)
            setBackgroundResource(R.drawable.btn_primary_modern)
        }
    }

    private fun lightButton(text: String): Button {
        return Button(this).apply {
            this.text = text
            setAllCaps(false)
            setTextColor(Color.rgb(10, 31, 68))
            setBackgroundResource(R.drawable.btn_light_modern)
        }
    }

    private fun dangerButton(text: String): Button {
        return Button(this).apply {
            this.text = text
            setAllCaps(false)
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(220, 53, 69))
        }
    }

    private fun goLogin() {
        val intent = Intent()
        intent.setClassName(this, "com.example.papeleriacloud.activities.LoginActivity")
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}