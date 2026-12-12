package com.example.data

import android.content.Context
import com.example.model.College
import com.example.model.CollegesData
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class CollegeRepository(private val context: Context) {
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val adapter = moshi.adapter(CollegesData::class.java)

    private var cachedColleges: List<College>? = null

    fun getColleges(): List<College> {
        cachedColleges?.let { return it }

        val json = try {
            context.assets.open("data/colleges.json").bufferedReader().use { it.readText() }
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

        val list = data?.colleges ?: emptyList()
        cachedColleges = list
        return list
    }

    fun getCollegeById(id: String): College? {
        return getColleges().firstOrNull { it.id == id }
    }
}
