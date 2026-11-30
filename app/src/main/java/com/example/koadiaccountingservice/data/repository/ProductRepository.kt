package com.example.koadiaccountingservice.data.repository

import com.example.koadiaccountingservice.data.model.Product
import com.example.koadiaccountingservice.data.source.MockProductDataSource

class ProductRepository {

    suspend fun getProducts(): List<Product> = MockProductDataSource.getCatalog()
}