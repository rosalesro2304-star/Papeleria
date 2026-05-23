package com.example.papeleriacloud.activities

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.papeleriacloud.R
import com.example.papeleriacloud.models.CartItem
import com.example.papeleriacloud.models.CartStore
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class CartActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private lateinit var listBox: LinearLayout
    private lateinit var subtotalText: TextView
    private lateinit var totalText: TextView

    private var paymentMethod = "Efectivo"
    private val shipping = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(10))
            setBackgroundColor(Color.rgb(245, 248, 253))
        }

        val title = TextView(this).apply {
            text = "Mi carrito"
            textSize = 26f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.rgb(10, 31, 68))
        }

        val subtitle = TextView(this).apply {
            text = "Revisa tus productos y confirma tu pago"
            textSize = 15f
            setTextColor(Color.rgb(95, 103, 117))
            setPadding(0, dp(4), 0, dp(12))
        }

        val scroll = ScrollView(this)

        listBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        scroll.addView(listBox)

        subtotalText = TextView(this).apply {
            textSize = 17f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.rgb(20, 30, 45))
        }

        val envioText = TextView(this).apply {
            text = "Pick Up: $0.00"
            textSize = 15f
            setTextColor(Color.rgb(80, 90, 105))
        }

        totalText = TextView(this).apply {
            textSize = 24f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.rgb(92, 45, 145))
            setPadding(0, dp(6), 0, dp(10))
        }

        val paymentTitle = TextView(this).apply {
            text = "Método de pago"
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.rgb(10, 31, 68))
            setPadding(0, dp(8), 0, dp(6))
        }

        val payments = RadioGroup(this).apply {
            orientation = RadioGroup.VERTICAL
        }

        val efectivo = radio("💵 Efectivo", true)
        val tarjeta = radio("💳 Tarjeta simulada", false)
        val transferencia = radio("🏦 Transferencia", false)

        payments.addView(efectivo)
        payments.addView(tarjeta)
        payments.addView(transferencia)

        payments.setOnCheckedChangeListener { _, checkedId ->
            paymentMethod = when (checkedId) {
                efectivo.id -> "Efectivo"
                tarjeta.id -> "Tarjeta simulada"
                transferencia.id -> "Transferencia"
                else -> "Efectivo"
            }
        }

        val finishBuy = Button(this).apply {
            text = "Finalizar compra"
            textSize = 17f
            setAllCaps(false)
            setTextColor(Color.WHITE)
            setBackgroundResource(R.drawable.btn_primary_modern)
        }

        val back = Button(this).apply {
            text = "Seguir comprando"
            setAllCaps(false)
            setBackgroundResource(R.drawable.btn_light_modern)
        }

        root.addView(title)
        root.addView(subtitle)
        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )
        root.addView(subtotalText)
        root.addView(envioText)
        root.addView(totalText)
        root.addView(paymentTitle)
        root.addView(payments)
        root.addView(finishBuy, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(56)))
        root.addView(back, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(52)))

        setContentView(root)

        renderCart()

        finishBuy.setOnClickListener {
            confirmPurchase()
        }

        back.setOnClickListener {
            finish()
        }
    }

    private fun renderCart() {
        listBox.removeAllViews()

        if (CartStore.items.isEmpty()) {
            val empty = TextView(this).apply {
                text = "Tu carrito está vacío"
                textSize = 18f
                gravity = Gravity.CENTER
                setTextColor(Color.rgb(95, 103, 117))
                setPadding(0, dp(30), 0, dp(30))
            }

            listBox.addView(empty)
        } else {
            CartStore.items.forEach { item: CartItem ->
                val product = item.product

                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(dp(12), dp(12), dp(12), dp(12))
                    setBackgroundResource(R.drawable.login_card)
                }

                val info = TextView(this).apply {
                    text = "${product.name}\n${item.qty}x  $${String.format("%.2f", product.price * item.qty)}"
                    textSize = 15f
                    setTextColor(Color.rgb(20, 30, 45))
                    setTypeface(null, Typeface.BOLD)
                }

                val minus = Button(this).apply {
                    text = "-"
                    setAllCaps(false)
                }

                val plus = Button(this).apply {
                    text = "+"
                    setAllCaps(false)
                }

                val remove = Button(this).apply {
                    text = "X"
                    setAllCaps(false)
                }

                row.addView(info, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
                row.addView(minus, LinearLayout.LayoutParams(dp(45), dp(45)))
                row.addView(plus, LinearLayout.LayoutParams(dp(45), dp(45)))
                row.addView(remove, LinearLayout.LayoutParams(dp(45), dp(45)))

                listBox.addView(
                    row,
                    LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        bottomMargin = dp(8)
                    }
                )

                minus.setOnClickListener {
                    if (item.qty > 1) {
                        item.qty--
                    } else {
                        CartStore.items.remove(item)
                    }
                    renderCart()
                }

                plus.setOnClickListener {
                    item.qty++
                    renderCart()
                }

                remove.setOnClickListener {
                    CartStore.items.remove(item)
                    renderCart()
                }
            }
        }

        val subtotal = CartStore.total()
        val total = subtotal + shipping

        subtotalText.text = "Subtotal: $${String.format("%.2f", subtotal)}"
        totalText.text = "Total a pagar: $${String.format("%.2f", total)}"
    }

    private fun confirmPurchase() {
        if (CartStore.items.isEmpty()) {
            toast("El carrito está vacío")
            return
        }

        val batch = db.batch()

        CartStore.items.forEach { item: CartItem ->
            val ref = db.collection("products").document(item.product.id)
            batch.update(ref, "stock", FieldValue.increment(-item.qty.toLong()))
        }

        val saleItems = CartStore.items.map { item: CartItem ->
            mapOf(
                "id" to item.product.id,
                "name" to item.product.name,
                "price" to item.product.price,
                "category" to item.product.category,
                "qty" to item.qty
            )
        }

        val subtotal = CartStore.total()
        val total = subtotal + shipping

        val sale = mapOf(
            "user" to (auth.currentUser?.email ?: "usuario"),
            "items" to saleItems,
            "subtotal" to subtotal,
            "shipping" to shipping,
            "total" to total,
            "paymentMethod" to paymentMethod,
            "pickup" to true,
            "createdAt" to FieldValue.serverTimestamp()
        )

        val saleRef = db.collection("sales").document()
        batch.set(saleRef, sale)

        batch.commit()
            .addOnSuccessListener {
                CartStore.clear()

                AlertDialog.Builder(this)
                    .setTitle("Compra realizada")
                    .setMessage("Pago registrado con $paymentMethod.\nPedido listo para Pick Up.")
                    .setPositiveButton("Aceptar") { _, _ ->
                        val intent = Intent()
                        intent.setClassName(this, "com.example.papeleriacloud.activities.SellerActivity")
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        finish()
                    }
                    .show()
            }
            .addOnFailureListener {
                toast("Error al finalizar: ${it.message}")
            }
    }

    private fun radio(textValue: String, checked: Boolean): RadioButton {
        return RadioButton(this).apply {
            text = textValue
            textSize = 16f
            id = RadioButton.generateViewId()
            isChecked = checked
            setTextColor(Color.rgb(20, 30, 45))
            setPadding(dp(8), dp(8), dp(8), dp(8))
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}