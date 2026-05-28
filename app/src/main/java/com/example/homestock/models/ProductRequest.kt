package com.example.homestock.models

data class ProductRequest(
    val title: String,
    val price: Int = 10,
    val description: String = "A description",
    val categoryId: Int = 1,
    val images: List<String> = listOf("https://placehold.co/600x400")
)