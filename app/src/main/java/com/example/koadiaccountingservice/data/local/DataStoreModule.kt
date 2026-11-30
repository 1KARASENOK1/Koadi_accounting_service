package com.example.koadiaccountingservice.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

val Context.koadiDataStore: DataStore<Preferences> by preferencesDataStore(name = "koadi_store")