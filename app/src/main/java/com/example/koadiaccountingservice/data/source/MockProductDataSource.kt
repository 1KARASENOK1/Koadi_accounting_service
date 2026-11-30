package com.example.koadiaccountingservice.data.source

import com.example.koadiaccountingservice.data.model.Product

/**
 * Локальный источник данных; позже можно заменить на [ProductApi].
 */
object MockProductDataSource {

    fun getCatalog(): List<Product> = listOf(
        Product(
            id = "1",
            name = "Наушники Pro X",
            article = "HPX-001",
            priceRub = 24_990,
            quantity = 240,
            warehouseName = "Основной склад",
        ),
        Product(
            id = "2",
            name = "Клавиатура MX",
            article = "KMX-204",
            priceRub = 12_450,
            quantity = 85,
            warehouseName = "Склад №2",
        ),
        Product(
            id = "3",
            name = "Монитор 27\"",
            article = "MN-2701",
            priceRub = 34_900,
            quantity = 42,
            warehouseName = "Основной склад",
        ),
        Product(
            id = "4",
            name = "Мышь беспроводная",
            article = "MS-W100",
            priceRub = 3_290,
            quantity = 512,
            warehouseName = "Склад №2",
        ),
        Product(
            id = "5",
            name = "Док-станция USB-C",
            article = "DK-015",
            priceRub = 8_750,
            quantity = null,
            warehouseName = "Основной склад",
        ),
    )
}