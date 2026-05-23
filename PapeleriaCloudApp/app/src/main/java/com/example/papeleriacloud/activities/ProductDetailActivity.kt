package com.example.papeleriacloud.activities

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.papeleriacloud.R
import com.example.papeleriacloud.models.CartStore
import com.example.papeleriacloud.models.Product
import com.google.firebase.firestore.FirebaseFirestore

class ProductDetailActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()

    companion object {
        fun open(context: Context, productId: String) {
            val intent = Intent(context, ProductDetailActivity::class.java)
            intent.putExtra("productId", productId)
            context.startActivity(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val productId = intent.getStringExtra("productId") ?: ""

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(12))
            setBackgroundColor(Color.rgb(245, 248, 253))
        }

        val back = Button(this).apply {
            text = "← Regresar"
            setAllCaps(false)
            setBackgroundResource(R.drawable.btn_light_modern)
        }

        val image = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            setBackgroundColor(Color.WHITE)
        }

        val name = TextView(this).apply {
            textSize = 24f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.rgb(10, 31, 68))
            setPadding(0, dp(14), 0, dp(4))
        }

        val category = TextView(this).apply {
            textSize = 15f
            setTextColor(Color.rgb(25, 103, 210))
        }

        val price = TextView(this).apply {
            textSize = 24f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.rgb(25, 140, 80))
            setPadding(0, dp(10), 0, dp(4))
        }

        val stock = TextView(this).apply {
            textSize = 15f
            setTextColor(Color.rgb(80, 90, 105))
        }

        val suggestion = TextView(this).apply {
            textSize = 15f
            setTextColor(Color.rgb(95, 103, 117))
            setPadding(0, dp(10), 0, dp(14))
        }

        val add = Button(this).apply {
            text = "Añadir al carrito"
            textSize = 17f
            setAllCaps(false)
            setTextColor(Color.WHITE)
            setBackgroundResource(R.drawable.btn_primary_modern)
        }

        root.addView(back, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(48)))
        root.addView(image, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(260)))
        root.addView(name)
        root.addView(category)
        root.addView(price)
        root.addView(stock)
        root.addView(suggestion)
        root.addView(add, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(56)))

        setContentView(root)

        back.setOnClickListener {
            finish()
        }

        db.collection("products").document(productId).get()
            .addOnSuccessListener { d ->
                val product = Product(
                    id = d.id,
                    name = d.getString("name") ?: "",
                    category = d.getString("category") ?: "",
                    price = d.getDouble("price") ?: 0.0,
                    stock = (d.getLong("stock") ?: 0).toInt(),
                    lowStock = (d.getLong("lowStock") ?: 5).toInt(),
                    imageUrl = d.getString("imageUrl") ?: "",
                    suggestion = d.getString("suggestion") ?: ""
                )

                name.text = product.name
                category.text = product.category
                price.text = "$${product.price}"
                stock.text = if (product.stock > 0) {
                    "Disponible: ${product.stock}"
                } else {
                    "Producto agotado"
                }

                suggestion.text = "También puedes llevar: ${product.suggestion.ifBlank { "lapicero o libreta" }}"

                if (product.imageUrl.isNotBlank()) {
                    Glide.with(this)
                        .load(product.imageUrl)
                        .centerCrop()
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .error(android.R.drawable.ic_menu_gallery)
                        .into(image)
                } else {
                    image.setImageResource(android.R.drawable.ic_menu_gallery)
                }

                add.setOnClickListener {
                    if (product.stock <= 0) {
                        toast("Producto sin stock")
                    } else {
                        CartStore.add(product)
                        toast("Producto agregado al carrito")
                    }
                }
            }
            .addOnFailureListener {
                toast("Error al cargar producto")
            }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}