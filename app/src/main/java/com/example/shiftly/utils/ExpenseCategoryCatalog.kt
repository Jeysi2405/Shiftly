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

    val TOGGLEABLE_DEFAULT_CATEGORIES: List<String> = DEFAULT_CATEGORIES.filterNot {
        it.equals("Other", ignoreCase = true)
    }

    val QUICK_SUGGESTIONS: List<String> = listOf(
        "Coffee",
        "Groceries",
        "Health",
        "Load & Data",
        "Shopping",
        "Pets"
    )

    private val defaultSetLower: Set<String> = DEFAULT_CATEGORIES.map { it.lowercase() }.toSet()
    private val canonicalDefaultByLower: Map<String, String> = DEFAULT_CATEGORIES.associateBy { it.lowercase() }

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

    fun sanitizeHiddenDefaultCategories(raw: List<String>): List<String> {
        val seen = LinkedHashSet<String>()
        val result = mutableListOf<String>()
        raw.forEach { entry ->
            val key = entry.trim().lowercase()
            val canonical = canonicalDefaultByLower[key]
            if (canonical != null && !canonical.equals("Other", ignoreCase = true) && seen.add(key)) {
                result.add(canonical)
            }
        }
        return result
    }

    /**
     * Merges active built-in categories with user-defined custom categories, keeping "Other" at the end.
     */
    fun mergedCategories(
        customCategories: List<String>,
        hiddenDefaultCategories: List<String> = emptyList()
    ): List<String> {
        val hiddenLower = sanitizeHiddenDefaultCategories(hiddenDefaultCategories)
            .map { it.lowercase() }
            .toSet()
        val cleanCustom = sanitizeCustomCategories(customCategories)
        val activeDefaultsBeforeOther = DEFAULT_CATEGORIES.filter {
            !it.equals("Other", ignoreCase = true) && it.lowercase() !in hiddenLower
        }
        return activeDefaultsBeforeOther + cleanCustom + "Other"
    }

    fun mergedFilterCategories(
        customCategories: List<String>,
        hiddenDefaultCategories: List<String> = emptyList()
    ): List<String> =
        listOf("All") + mergedCategories(customCategories, hiddenDefaultCategories)
}
