package com.mestrando.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class SrdCreature(
    val name: String,
    val size: String,
    val type: String,
    val armorClass: String,
    val hitPoints: String,
    val speed: String,
    val challenge: String,
    val abilities: String,
    val senses: String,
    val resistances: String,
    val traits: String,
    val actions: String
)

data class SrdItem(
    val name: String,
    val rarity: String,
    val category: String,
    val description: String,
    val attunement: String,
    val cost: String,
    val weight: String
)

data class SrdCatalogData(
    val creatures: List<SrdCreature>,
    val items: List<SrdItem>,
    val species: List<String>
)

object SrdCatalog {
    private val cache = mutableMapOf<String, SrdCatalogData>()

    @Synchronized
    fun load(context: Context, ruleset: String): SrdCatalogData {
        cache[ruleset]?.let { return it }
        val raw = context.applicationContext.assets.open("srd_${if (ruleset == "2014") "2014" else "2024"}.json")
            .bufferedReader().use { it.readText() }
        val root = JSONObject(raw)
        val creatures = root.optJSONArray("monsters").toObjectList().map { monster ->
            val ac = monster.optJSONArray("armor_class").toObjectList()
                .joinToString(" / ") { it.optString("value") }
            val speed = monster.optJSONObject("speed").toFlatText()
            val abilities = listOf("strength", "dexterity", "constitution", "intelligence", "wisdom", "charisma")
                .joinToString(" · ") { key -> "${key.take(3).uppercase()} ${monster.optInt(key, 10)}" }
            SrdCreature(
                name = monster.optString("name"),
                size = monster.optString("size"),
                type = monster.optString("type"),
                armorClass = ac,
                hitPoints = monster.optString("hit_points"),
                speed = speed,
                challenge = monster.optString("challenge_rating"),
                abilities = abilities,
                senses = monster.optJSONObject("senses").toFlatText(),
                resistances = listOf("damage_resistances", "damage_immunities", "damage_vulnerabilities", "condition_immunities")
                    .map { key -> monster.optJSONArray(key).toTextList().takeIf { it.isNotEmpty() }?.let { "${key.removePrefix("damage_").replace('_', ' ')}: ${it.joinToString()}" } }
                    .filterNotNull().joinToString("; "),
                traits = monster.optJSONArray("special_abilities").toObjectList()
                    .joinToString("\n") { "${it.optString("name")}: ${it.optString("desc")}" },
                actions = monster.optJSONArray("actions").toObjectList()
                    .joinToString("\n") { "${it.optString("name")}: ${it.optString("desc")}" }
            )
        }.filter { it.name.isNotBlank() }.sortedBy { it.name }

        val magicItems = root.optJSONArray("magicItems").toObjectList().map { item ->
            SrdItem(
                name = item.optString("name"),
                rarity = item.optJSONObject("rarity")?.optString("name").orEmpty(),
                category = item.optJSONObject("equipment_category")?.optString("name").orEmpty(),
                description = item.opt("desc").toDisplayText(),
                attunement = if (item.optBoolean("attunement")) "Sim" else "Ver descrição",
                cost = item.optJSONObject("cost")?.let { "${it.optString("quantity")} ${it.optString("unit")}" }.orEmpty(),
                weight = item.optString("weight")
            )
        }
        val equipment = root.optJSONArray("equipment").toObjectList().map { item ->
            SrdItem(
                name = item.optString("name"),
                rarity = "Comum",
                category = item.optJSONObject("equipment_category")?.optString("name")
                    ?: item.optJSONObject("gear_category")?.optString("name").orEmpty(),
                description = item.opt("desc").toDisplayText(),
                attunement = "Não",
                cost = item.optJSONObject("cost")?.let { "${it.optString("quantity")} ${it.optString("unit")}" }.orEmpty(),
                weight = item.optString("weight")
            )
        }
        val species = root.optJSONArray("species").toObjectList().map { it.optString("name") }.filter { it.isNotBlank() }
        return SrdCatalogData(creatures, (magicItems + equipment).distinctBy { it.name }.sortedBy { it.name }, species)
            .also { cache[ruleset] = it }
    }

    private fun JSONArray?.toObjectList(): List<JSONObject> =
        if (this == null) emptyList() else (0 until length()).mapNotNull { optJSONObject(it) }

    private fun JSONArray?.toTextList(): List<String> =
        if (this == null) emptyList() else (0 until length()).map { optString(it) }.filter { it.isNotBlank() }

    private fun JSONObject?.toFlatText(): String =
        this?.keys()?.asSequence()?.map { key -> "$key ${optString(key)}" }?.joinToString(", ").orEmpty()

    private fun Any?.toDisplayText(): String = when (this) {
        is JSONArray -> (0 until length()).joinToString("\n") { optString(it) }
        is String -> this
        null -> ""
        else -> toString()
    }
}
