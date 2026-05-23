package com.example.papeleriacloud.activities

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.papeleriacloud.R
import com.example.papeleriacloud.adapters.ProductAdapter
import com.example.papeleriacloud.models.CartStore
import com.example.papeleriacloud.models.Product
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class SellerActivity : AppCompatActivity() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private lateinit var adapter: ProductAdapter
    private var allProducts = listOf<Product>()
    private lateinit var sectionTitle: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (auth.currentUser == null) {
            goLogin()
            return
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(18), dp(16), dp(16))
            setBackgroundColor(Color.rgb(245, 248, 253))
        }

        val title = TextView(this).apply {
            text = "Papelería Cloud"
            textSize = 26f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.rgb(10, 31, 68))
        }

        val search = EditText(this).apply {
            hint = "Buscador: buscar productos..."
            textSize = 15f
            setSingleLine(true)
            setTextColor(Color.rgb(10, 31, 68))
            setHintTextColor(Color.rgb(95, 103, 117))
            setBackgroundResource(R.drawable.search_bg)
            setPadding(dp(18), 0, dp(18), 0)
        }

        val banner = TextView(this).apply {
            text = "🎒 Todo para tu escuela y oficina\nCompra fácil, rápido y con Pick Up"
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.rgb(25, 103, 210))
            setPadding(dp(18), dp(18), dp(18), dp(18))
            setBackgroundResource(R.drawable.login_card)
        }

        val catTitle = TextView(this).apply {
            text = "Categorías"
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.rgb(10, 31, 68))
        }

        val gridCategories = GridLayout(this).apply {
            columnCount = 4
            setPadding(0, 0, 0, dp(8))
        }

        val categories = listOf(
            "✍️" to "Escritura",
            "🎨" to "Arte y diseño",
            "📒" to "Cuadernos",
            "📄" to "Papel",
            "📐" to "Escolares",
            "🖨️" to "Impresión",
            "💼" to "Oficina",
            "📎" to "Accesorios"
        )

        categories.forEach { item ->
            val card = categoryCard(item.first, item.second)
            card.setOnClickListener {
                filterByCategory(item.second)
            }
            gridCategories.addView(card, gridParams())
        }

        sectionTitle = TextView(this).apply {
            text = "Productos destacados"
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.rgb(10, 31, 68))
        }

        val recycler = RecyclerView(this).apply {
            layoutManager = GridLayoutManager(this@SellerActivity, 2)
        }

        adapter = ProductAdapter(
            mutableListOf(),
            { product -> ProductDetailActivity.open(this, product.id) },
            { product ->
                if (product.stock <= 0) {
                    toast("Producto sin stock")
                } else {
                    CartStore.add(product)
                    toast("${product.name} agregado al carrito")
                }
            }
        )

        recycler.adapter = adapter

        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(4), 0, dp(8))
        }

        val home = bottomButton("🏠\nInicio")
        val catalog = bottomButton("🛍️\nCatálogo")
        val cart = bottomButton("🛒\nCarrito")
        val profile = bottomButton("👤\nPerfil")

        listOf(home, catalog, cart, profile).forEach {
            bottom.addView(
                it,
                LinearLayout.LayoutParams(0, dp(64), 1f).apply {
                    rightMargin = dp(4)
                }
            )
        }

        listOf(title, search, banner, catTitle, gridCategories, sectionTitle).forEach {
            root.addView(
                it,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(10) }
            )
        }

        root.addView(
            recycler,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        root.addView(
            bottom,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(95)
            ).apply {
                bottomMargin = dp(32)
            }
        )

        setContentView(root)

        home.setOnClickListener {
            sectionTitle.text = "Productos destacados"
            adapter.update(allProducts)
        }

        catalog.setOnClickListener {
            sectionTitle.text = "Catálogo completo"
            adapter.update(allProducts)
        }

        cart.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        profile.setOnClickListener {
            showProfileMenu()
        }

        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {
            }

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                filterByText(s.toString())
            }

            override fun afterTextChanged(s: Editable?) {
            }
        })

        loadProducts()
    }

    private fun loadProducts() {
        db.collection("products").addSnapshotListener { snapshot, error ->
            if (error != null) {
                toast("Error: ${error.message}")
                return@addSnapshotListener
            }

            allProducts = snapshot?.documents?.map { d ->
                Product(
                    id = d.id,
                    name = d.getString("name") ?: "",
                    category = d.getString("category") ?: "",
                    price = d.getDouble("price") ?: 0.0,
                    stock = (d.getLong("stock") ?: 0).toInt(),
                    lowStock = (d.getLong("lowStock") ?: 5).toInt(),
                    imageUrl = d.getString("imageUrl") ?: "",
                    suggestion = d.getString("suggestion") ?: ""
                )
            } ?: emptyList()

            adapter.update(allProducts)
        }
    }

    private fun filterByCategory(category: String) {
        sectionTitle.text = category

        val filtered = allProducts.filter {
            it.category.equals(category, true)
        }

        adapter.update(filtered)
    }

    private fun filterByText(text: String) {
        val query = text.trim()

        if (query.isBlank()) {
            sectionTitle.text = "Productos destacados"
            adapter.update(allProducts)
            return
        }

        sectionTitle.text = "Resultados de búsqueda"

        val filtered = allProducts.filter {
            it.name.contains(query, true) ||
                    it.category.contains(query, true) ||
                    it.suggestion.contains(query, true)
        }

        adapter.update(filtered)
    }

    private fun categoryCard(icon: String, textValue: String): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(4), dp(8), dp(4), dp(8))
            setBackgroundResource(R.drawable.login_card)

            val iconView = TextView(this@SellerActivity).apply {
                text = icon
                textSize = 24f
                gravity = Gravity.CENTER
            }

            val label = TextView(this@SellerActivity).apply {
                text = textValue
                textSize = 9f
                gravity = Gravity.CENTER
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.rgb(35, 45, 65))
                maxLines = 3
                setPadding(dp(2), 0, dp(2), 0)
            }

            addView(iconView)
            addView(label)
        }
    }

    private fun gridParams(): GridLayout.LayoutParams {
        return GridLayout.LayoutParams().apply {
            width = 0
            height = dp(112)
            columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
            setMargins(dp(4), dp(4), dp(4), dp(8))
        }
    }

    private fun bottomButton(textValue: String): Button {
        return Button(this).apply {
            text = textValue
            textSize = 11f
            setAllCaps(false)
            setTextColor(Color.WHITE)
            setBackgroundResource(R.drawable.btn_primary_modern)
        }
    }

    private fun showProfileMenu() {
        val options = arrayOf(
            "💬 Contactar por WhatsApp",
            "🚪 Cerrar sesión"
        )

        AlertDialog.Builder(this)
            .setTitle("Perfil")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> openWhatsApp()
                    1 -> {
                        auth.signOut()
                        CartStore.clear()
                        goLogin()
                    }
                }
            }
            .show()
    }

    private fun openWhatsApp() {
        val phone = "522721828117"
        val message = "Hola, tengo una duda sobre un producto o pedido."
        val url = "https://wa.me/$phone?text=${Uri.encode(message)}"
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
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

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}