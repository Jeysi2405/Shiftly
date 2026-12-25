package com.example.shiftly.utils

object ExpenseCategoryCatalog {
    val DEFAULT_CATEGORIES: List<String> = listOf(
        "Food",
        "Transport",
        "Bills",
        "Supplies",
        "Savings",
        "Split Bill",
        "Other"
    )

    private val defaultSetLower: Set<String> = DEFAULT_CATEGORIES.map { it.lowercase() }.toSet()

    fun isDefaultCategory(name: String): Boolean =
        name.trim().lowercase() in defaultSetLower

    fun sanitizeCustomCategories(raw: List<String>): List<String> {
        val seen = LinkedHashSet<String>()
        val result = mutableListOf<String>()
        raw.forEach { entry ->
            val clean = entry.trim().replace(Regex("\\s+"), " ").take(24)
            val key = clean.lowercase()
            if (clean.isNotEmpty() && key !in defaultSetLower && seen.add(key)) {
                result.add(clean)
            }
        }
        return result
    }

    /**
     * Merges built-in categories with user-defined custom categories, keeping "Other" at the end.
     */
    fun mergedCategories(customCategories: List<String>): List<String> {
        val cleanCustom = sanitizeCustomCategories(customCategories)
        if (cleanCustom.isEmpty()) return DEFAULT_CATEGORIES
        val beforeOther = DEFAULT_CATEGORIES.filterNot { it.equals("Other", ignoreCase = true) }
        return beforeOther + cleanCustom + "Other"
    }

    fun mergedFilterCategories(customCategories: List<String>): List<String> =
        listOf("All") + mergedCategories(customCategories)
}
