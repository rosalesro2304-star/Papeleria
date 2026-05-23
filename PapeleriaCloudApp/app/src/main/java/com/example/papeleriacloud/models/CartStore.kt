package com.example.papeleriacloud.models

object CartStore {
    val items = mutableListOf<CartItem>()
    fun add(product: Product) {
        val found = items.find { it.product.id == product.id }
        if (found == null) items.add(CartItem(product, 1)) else found.qty++
    }
    fun total(): Double = items.sumOf { it.product.price * it.qty }
    fun clear() = items.clear()
}
