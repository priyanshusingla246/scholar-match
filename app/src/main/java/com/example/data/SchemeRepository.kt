package com.example.data

import android.content.Context
import com.example.model.Scheme
import com.example.model.SchemesData
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class SchemeRepository(private val context: Context) {
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val adapter = moshi.adapter(SchemesData::class.java)

    private var cachedSchemes: List<Scheme>? = null

    fun getSchemes(): List<Scheme> {
        cachedSchemes?.let { return it }

        val json = try {
            context.assets.open("data/schemes.json").bufferedReader().use { it.readText() }
        } catch (_: Exception) {
            ""
        }

        val data = if (json.isNotBlank()) {
            try {
                adapter.fromJson(json)
            } catch (_: Exception) {
                null
            }
        } else null

        val list = data?.schemes ?: emptyList()
        cachedSchemes = list
        return list
    }

    fun getSchemeById(id: String): Scheme? {
        return getSchemes().firstOrNull { it.id == id }
    }
}
