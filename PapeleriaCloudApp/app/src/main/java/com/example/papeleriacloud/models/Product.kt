package com.example.papeleriacloud.models

data class Product(
    var id: String = "",
    var name: String = "",
    var category: String = "",
    var price: Double = 0.0,
    var stock: Int = 0,
    var lowStock: Int = 5,
    var imageUrl: String = "",
    var suggestion: String = ""
)
