package com.fridgely.app.domain.model

import java.time.LocalDate

enum class Role { USER, ADMIN }
enum class Compartment { FRIDGE, FREEZER }
enum class Category { VEGETABLE, FRUIT, DAIRY, MEAT, GRAIN, OTHER }
enum class Freshness { FRESH, GOOD, WILTING }

data class User(val id: String, val fullName: String, val email: String, val role: Role)

data class FoodItem(
    val id: String,
    val ownerId: String,
    val name: String,
    val category: Category,
    val compartment: Compartment,
    val purchasedAt: LocalDate,
    val expiresAt: LocalDate?,
    val usedPercent: Int = 0,
    val freshness: Freshness? = null // null: bu üründe tazelik gösterilmez
)

data class AppSettings(val expiryWarningDays: Int = 2, val registrationOpen: Boolean = true)
