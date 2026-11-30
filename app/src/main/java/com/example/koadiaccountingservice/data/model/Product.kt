package com.example.koadiaccountingservice.data.model

/**
 * Модель товара каталога (совместима с будущим API).
 */
data class Product(
    val id: String,
    val name: String,
    val article: String,
    val priceRub: Long,
    val quantity: Int?,
    val warehouseName: String?,
    val imageUrl: String? = null,
)