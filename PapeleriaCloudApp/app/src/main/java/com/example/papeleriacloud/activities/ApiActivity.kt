package com.example.papeleriacloud.activities

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.papeleriacloud.R
import com.example.papeleriacloud.adapters.SimpleTextAdapter
import com.example.papeleriacloud.models.ApiPost
import com.example.papeleriacloud.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ApiActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(18))
            setBackgroundColor(Color.rgb(245, 248, 253))
        }

        val title = TextView(this).apply {
            text = "Catálogo externo"
            textSize = 26f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.rgb(10, 31, 68))
        }

        val subtitle = TextView(this).apply {
            text = "Productos sugeridos obtenidos desde una API JSON"
            textSize = 15f
            setTextColor(Color.rgb(95, 103, 117))
            setPadding(0, dp(4), 0, dp(14))
        }

        val banner = TextView(this).apply {
            text = "🌐 Consumidor de API\nDatos JSON parseados y mostrados en RecyclerView"
            textSize = 17f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.rgb(25, 103, 210))
            setPadding(dp(16), dp(16), dp(16), dp(16))
            setBackgroundResource(R.drawable.login_card)
        }

        val info = TextView(this).apply {
            text = "Lista dinámica de productos externos"
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.rgb(10, 31, 68))
            setPadding(0, dp(14), 0, dp(8))
        }

        val recyclerView = RecyclerView(this).apply {
            layoutManager = LinearLayoutManager(this@ApiActivity)
        }

        val adapter = SimpleTextAdapter(mutableListOf())
        recyclerView.adapter = adapter

        val back = Button(this).apply {
            text = "Regresar"
            setAllCaps(false)
            setTextColor(Color.WHITE)
            setBackgroundResource(R.drawable.btn_primary_modern)
        }

        root.addView(title)
        root.addView(subtitle)
        root.addView(banner)
        root.addView(info)
        root.addView(
            recyclerView,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )
        root.addView(
            back,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(52)
            )
        )

        setContentView(root)

        back.setOnClickListener {
            finish()
        }

        adapter.update(listOf("Cargando catálogo externo..."))

        RetrofitClient.api.getPosts().enqueue(object : Callback<List<ApiPost>> {

            override fun onResponse(
                call: Call<List<ApiPost>>,
                response: Response<List<ApiPost>>
            ) {
                val productos = response.body()
                    ?.take(20)
                    ?.mapIndexed { index, post ->

                        val categoria = when (index % 5) {
                            0 -> "Cuadernos"
                            1 -> "Oficina"
                            2 -> "Arte"
                            3 -> "Tecnología"
                            else -> "Impresiones"
                        }

                        val precio = when (index % 6) {
                            0 -> 25
                            1 -> 45
                            2 -> 80
                            3 -> 120
                            4 -> 150
                            else -> 199
                        }

                        val stock = when (index % 4) {
                            0 -> 12
                            1 -> 8
                            2 -> 20
                            else -> 5
                        }

                        val nombre = post.title
                            .replaceFirstChar { it.uppercase() }
                            .take(45)

                        "📦 Producto externo #${post.id}\n" +
                                "Nombre: $nombre\n" +
                                "Categoría: $categoria\n" +
                                "Precio estimado: $$precio MXN\n" +
                                "Stock externo: $stock piezas\n" +
                                "Descripción: ${post.body.take(70)}..."
                    }
                    ?: listOf("Sin datos disponibles")

                adapter.update(productos)
            }

            override fun onFailure(call: Call<List<ApiPost>>, t: Throwable) {
                adapter.update(
                    listOf(
                        "No se pudo cargar el catálogo externo.\n" +
                                "Revisa tu conexión a internet.\n\n" +
                                "Detalle: ${t.message}"
                    )
                )
            }
        })
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
