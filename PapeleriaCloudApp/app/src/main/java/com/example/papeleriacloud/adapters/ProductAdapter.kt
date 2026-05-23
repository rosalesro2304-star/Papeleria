package com.example.papeleriacloud.adapters

import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.papeleriacloud.models.Product

class ProductAdapter(
    private val data: MutableList<Product>,
    private val onClick: (Product) -> Unit,
    private val onAdd: (Product) -> Unit
) : RecyclerView.Adapter<ProductAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(1001)
        val title: TextView = view.findViewById(1002)
        val category: TextView = view.findViewById(1003)
        val price: TextView = view.findViewById(1004)
        val stock: TextView = view.findViewById(1005)
        val button: Button = view.findViewById(1006)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val context = parent.context

        val card = CardView(context).apply {
            radius = 28f
            cardElevation = 8f
            useCompatPadding = true
            setCardBackgroundColor(Color.WHITE)
        }

        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(12, 12, 12, 14)
        }

        val image = ImageView(context).apply {
            id = 1001
            scaleType = ImageView.ScaleType.CENTER_CROP
            setBackgroundColor(Color.rgb(240, 244, 250))
            setImageResource(android.R.drawable.ic_menu_gallery)
        }

        val title = TextView(context).apply {
            id = 1002
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.rgb(20, 30, 45))
            maxLines = 2
            setPadding(0, 10, 0, 2)
        }

        val category = TextView(context).apply {
            id = 1003
            textSize = 12f
            setTextColor(Color.rgb(25, 103, 210))
        }

        val price = TextView(context).apply {
            id = 1004
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.rgb(25, 140, 80))
            setPadding(0, 6, 0, 2)
        }

        val stock = TextView(context).apply {
            id = 1005
            textSize = 12f
            setTextColor(Color.rgb(95, 103, 117))
            setPadding(0, 0, 0, 8)
        }

        val button = Button(context).apply {
            id = 1006
            text = "Agregar"
            textSize = 13f
            setAllCaps(false)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setBackgroundColor(Color.rgb(25, 103, 210))
        }

        container.addView(image, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 300))
        container.addView(title)
        container.addView(category)
        container.addView(price)
        container.addView(stock)
        container.addView(button, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 105))

        card.addView(container)

        return VH(card)
    }

    override fun getItemCount(): Int = data.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val product = data[position]

        holder.title.text = product.name
        holder.category.text = product.category
        holder.price.text = "$${product.price}"
        holder.stock.text = "Stock: ${product.stock}"

        if (product.stock <= product.lowStock) {
            holder.stock.text = "Últimas piezas: ${product.stock}"
            holder.stock.setTextColor(Color.rgb(190, 45, 45))
        }

        if (product.stock <= 0) {
            holder.button.text = "Agotado"
            holder.button.isEnabled = false
            holder.button.alpha = 0.5f
        } else {
            holder.button.text = "Agregar"
            holder.button.isEnabled = true
            holder.button.alpha = 1f
        }

        if (product.imageUrl.isNotBlank()) {
            Glide.with(holder.image.context)
                .load(product.imageUrl)
                .centerCrop()
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .into(holder.image)
        } else {
            holder.image.setImageResource(android.R.drawable.ic_menu_gallery)
        }

        holder.itemView.setOnClickListener {
            onClick(product)
        }

        holder.button.setOnClickListener {
            onAdd(product)
        }
    }

    fun update(list: List<Product>) {
        data.clear()
        data.addAll(list)
        notifyDataSetChanged()
    }
}