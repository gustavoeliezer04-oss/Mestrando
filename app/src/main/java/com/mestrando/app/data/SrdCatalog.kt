package com.mestrando.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class SrdCreature(
    val name: String,
    val localizedName: String?,
    val size: String,
    val originalSize: String,
    val type: String,
    val originalType: String,
    val armorClass: String,
    val hitPoints: String,
    val speed: String,
    val challenge: String,
    val abilities: String,
    val senses: String,
    val resistances: String,
    val traits: String,
    val actions: String
) {
    val displayName: String get() = localizedName ?: name
}

data class SrdItem(
    val name: String,
    val localizedName: String?,
    val category: String,
    val originalCategory: String,
    val rarity: String,
    val description: String,
    val attunement: String,
    val cost: String,
    val weight: String
) {
    val displayName: String get() = localizedName ?: name
}

data class SrdCatalogData(
    val creatures: List<SrdCreature>,
    val items: List<SrdItem>,
    val species: List<String>
)

object SrdCatalog {
    private val cache = mutableMapOf<String, SrdCatalogData>()

    @Synchronized
    fun load(context: Context, ruleset: String, language: String = "pt-BR"): SrdCatalogData {
        val cacheKey = "$ruleset:$language"
        cache[cacheKey]?.let { return it }
        val portuguese = language == "pt-BR"
        val raw = context.applicationContext.assets.open("srd_${if (ruleset == "2014") "2014" else "2024"}.json")
            .bufferedReader().use { it.readText() }
        val root = JSONObject(raw)
        val creatures = root.optJSONArray("monsters").toObjectList().map { monster ->
            val originalSize = monster.optString("size")
            val originalType = monster.optString("type")
            val ac = monster.optJSONArray("armor_class").toObjectList()
                .joinToString(" / ") { it.optString("value") }
            val speed = monster.optJSONObject("speed")?.let { speedObject ->
                speedObject.keys().asSequence().map { key ->
                    val label = if (portuguese) SrdLocalization.movementLabel(key) else key
                    val value = speedObject.opt(key).toString().replace(" ft.", if (portuguese) " pés" else " ft.")
                    "$label $value"
                }.joinToString(", ")
            }.orEmpty()
            val abilities = listOf("strength", "dexterity", "constitution", "intelligence", "wisdom", "charisma")
                .joinToString(" · ") { key ->
                    val label = if (portuguese) SrdLocalization.abilityLabel(key) else key.take(3).uppercase()
                    "$label ${monster.optInt(key, 10)}"
                }
            val senses = monster.optJSONObject("senses")?.let { sensesObject ->
                sensesObject.keys().asSequence().map { key ->
                    val label = if (portuguese) SrdLocalization.senseLabel(key) else key.replace('_', ' ')
                    val value = sensesObject.opt(key).toString().replace(" ft.", if (portuguese) " pés" else " ft.")
                    "$label $value"
                }.joinToString(", ")
            }.orEmpty()
            val resistanceFields = listOf(
                "damage_resistances" to if (portuguese) "resistências" else "damage resistances",
                "damage_immunities" to if (portuguese) "imunidades a dano" else "damage immunities",
                "damage_vulnerabilities" to if (portuguese) "vulnerabilidades" else "damage vulnerabilities",
                "condition_immunities" to if (portuguese) "imunidades a condições" else "condition immunities"
            )
            val resistances = resistanceFields.mapNotNull { (key, label) ->
                val entries = monster.optJSONArray(key).toTextList()
                entries.takeIf { it.isNotEmpty() }?.let { values ->
                    val localized = if (portuguese && key != "condition_immunities") values.map { SrdLocalization.damage(it) } else values
                    "$label: ${localized.joinToString()}"
                }
            }.joinToString("; ")
            SrdCreature(
                name = monster.optString("name"),
                localizedName = if (portuguese) SrdLocalization.creatureName(monster.optString("index")) else null,
                size = if (portuguese) SrdLocalization.size(originalSize) else originalSize,
                originalSize = originalSize,
                type = if (portuguese) SrdLocalization.creatureType(originalType) else originalType,
                originalType = originalType,
                armorClass = ac,
                hitPoints = monster.optString("hit_points"),
                speed = speed,
                challenge = monster.optString("challenge_rating"),
                abilities = abilities,
                senses = senses,
                resistances = resistances,
                traits = monster.optJSONArray("special_abilities").toObjectList()
                    .joinToString("\n") { "${if (portuguese) SrdLocalization.featureName(it.optString("name")) else it.optString("name")}: ${it.optString("desc")}" },
                actions = monster.optJSONArray("actions").toObjectList()
                    .joinToString("\n") { "${if (portuguese) SrdLocalization.featureName(it.optString("name")) else it.optString("name")}: ${it.optString("desc")}" }
            )
        }.filter { it.name.isNotBlank() }.sortedBy { it.displayName }

        val magicItems = root.optJSONArray("magicItems").toObjectList().map { item ->
            val originalCategory = item.optJSONObject("equipment_category")?.optString("name").orEmpty()
            val originalRarity = item.optJSONObject("rarity")?.optString("name").orEmpty()
            SrdItem(
                name = item.optString("name"),
                localizedName = if (portuguese) SrdLocalization.itemName(item.optString("index")) else null,
                category = if (portuguese) SrdLocalization.itemCategory(originalCategory) else originalCategory,
                originalCategory = originalCategory,
                rarity = if (portuguese) SrdLocalization.rarity(originalRarity) else originalRarity,
                description = item.opt("desc").toDisplayText(),
                attunement = if (item.optBoolean("attunement")) "Sim" else if (portuguese) "Ver descrição" else "See description",
                cost = item.optJSONObject("cost")?.let { "${it.optString("quantity")} ${if (portuguese) translateCoin(it.optString("unit")) else it.optString("unit")}" }.orEmpty(),
                weight = item.optString("weight")
            )
        }
        val equipment = root.optJSONArray("equipment").toObjectList().map { item ->
            val originalCategory = item.optJSONObject("equipment_category")?.optString("name")
                ?: item.optJSONObject("gear_category")?.optString("name").orEmpty()
            SrdItem(
                name = item.optString("name"),
                localizedName = if (portuguese) SrdLocalization.itemName(item.optString("index")) else null,
                category = if (portuguese) SrdLocalization.itemCategory(originalCategory) else originalCategory,
                originalCategory = originalCategory,
                rarity = if (portuguese) "Comum" else "Common",
                description = item.opt("desc").toDisplayText(),
                attunement = if (portuguese) "Não" else "No",
                cost = item.optJSONObject("cost")?.let { "${it.optString("quantity")} ${if (portuguese) translateCoin(it.optString("unit")) else it.optString("unit")}" }.orEmpty(),
                weight = item.optString("weight")
            )
        }
        val species = root.optJSONArray("species").toObjectList().map { it.optString("name") }.filter { it.isNotBlank() }
        return SrdCatalogData(creatures, (magicItems + equipment).distinctBy { it.name }.sortedBy { it.displayName }, species)
            .also { cache[cacheKey] = it }
    }

    private fun translateCoin(unit: String): String = when (unit.lowercase()) {
        "gp" -> "PO"; "sp" -> "PP"; "cp" -> "PC"; "ep" -> "PE"; "pp" -> "PL"; else -> unit
    }

    private fun JSONArray?.toObjectList(): List<JSONObject> =
        if (this == null) emptyList() else (0 until length()).mapNotNull { optJSONObject(it) }

    private fun JSONArray?.toTextList(): List<String> =
        if (this == null) emptyList() else (0 until length()).map { optString(it) }.filter { it.isNotBlank() }

    private fun Any?.toDisplayText(): String = when (this) {
        is JSONArray -> (0 until length()).joinToString("\n") { optString(it) }
        is String -> this
        null -> ""
        else -> toString()
    }
}
