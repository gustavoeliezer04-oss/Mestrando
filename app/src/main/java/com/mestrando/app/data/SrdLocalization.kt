package com.mestrando.app.data

/** Camada estática de localização. Os dados-fonte do SRD não são alterados. */
object SrdLocalization {
    private val creatures = mapOf(
        "acolyte" to "Acólito", "air-elemental" to "Elemental do Ar", "animated-armor" to "Armadura Animada",
        "ape" to "Macaco", "archmage" to "Arquimago", "assassin" to "Assassino",
        "awakened-shrub" to "Arbusto Desperto", "awakened-tree" to "Árvore Desperta",
        "axe-beak" to "Bico-de-Machado", "baboon" to "Babuíno", "badger" to "Texugo",
        "bandit" to "Bandido", "bandit-captain" to "Capitão Bandido", "basilisk" to "Basilisco",
        "bat" to "Morcego", "black-bear" to "Urso-Negro", "black-pudding" to "Pudim Negro",
        "blink-dog" to "Cão Intermitente", "blood-hawk" to "Falcão Sanguinário", "boar" to "Javali",
        "brown-bear" to "Urso-Pardo", "camel" to "Camelo", "cat" to "Gato", "centaur" to "Centauro",
        "chain-devil" to "Diabo Acorrentado", "chimera" to "Quimera", "clay-golem" to "Golem de Argila",
        "cloud-giant" to "Gigante das Nuvens", "cockatrice" to "Cocatriz", "commoner" to "Plebeu",
        "constrictor-snake" to "Cobra Constritora", "crab" to "Caranguejo", "crocodile" to "Crocodilo",
        "cult-fanatic" to "Fanático de Culto", "cultist" to "Cultista", "darkmantle" to "Manto Negro",
        "death-dog" to "Cão da Morte", "deer" to "Cervo", "deva" to "Deva", "dire-wolf" to "Lobo Atroz",
        "djinni" to "Djinn", "draft-horse" to "Cavalo de Carga", "dragon-turtle" to "Tartaruga-Dragão",
        "druid" to "Druida", "dryad" to "Dríade", "eagle" to "Águia", "earth-elemental" to "Elemental da Terra",
        "efreeti" to "Efreeti", "elephant" to "Elefante", "elk" to "Alce", "ettercap" to "Ettercap",
        "ettin" to "Ettin", "fire-elemental" to "Elemental do Fogo", "fire-giant" to "Gigante do Fogo",
        "flesh-golem" to "Golem de Carne", "flying-snake" to "Cobra Voadora", "flying-sword" to "Espada Voadora",
        "frog" to "Rã", "frost-giant" to "Gigante do Gelo", "gargoyle" to "Gárgula",
        "gelatinous-cube" to "Cubo Gelatinoso", "ghost" to "Fantasma", "ghoul" to "Carniçal",
        "giant-ape" to "Macaco Gigante", "giant-badger" to "Texugo Gigante", "giant-bat" to "Morcego Gigante",
        "giant-boar" to "Javali Gigante", "giant-centipede" to "Centopeia Gigante", "giant-crab" to "Caranguejo Gigante",
        "giant-crocodile" to "Crocodilo Gigante", "giant-eagle" to "Águia Gigante", "giant-elk" to "Alce Gigante",
        "giant-frog" to "Rã Gigante", "giant-goat" to "Cabra Gigante", "giant-hyena" to "Hiena Gigante",
        "giant-lizard" to "Lagarto Gigante", "giant-octopus" to "Polvo Gigante", "giant-owl" to "Coruja Gigante",
        "giant-rat" to "Rato Gigante", "giant-scorpion" to "Escorpião Gigante", "giant-shark" to "Tubarão Gigante",
        "giant-spider" to "Aranha Gigante", "giant-toad" to "Sapo Gigante", "giant-vulture" to "Abutre Gigante",
        "giant-wasp" to "Vespa Gigante", "giant-weasel" to "Doninha Gigante", "gibbering-mouther" to "Tagarela",
        "gladiator" to "Gladiador", "gnoll" to "Gnoll", "goat" to "Cabra", "goblin" to "Goblin",
        "gorgon" to "Górgona", "gray-ooze" to "Limo Cinzento", "green-hag" to "Bruxa Verde",
        "griffon" to "Grifo", "guard" to "Guarda", "harpy" to "Harpia", "hawk" to "Falcão",
        "hell-hound" to "Cão Infernal", "hill-giant" to "Gigante da Colina", "hippogriff" to "Hipogrifo",
        "hobgoblin" to "Hobgoblin", "homunculus" to "Homúnculo", "hydra" to "Hidra", "hyena" to "Hiena",
        "imp" to "Diabrete", "invisible-stalker" to "Perseguidor Invisível", "iron-golem" to "Golem de Ferro",
        "jackal" to "Chacal", "killer-whale" to "Baleia-Assassina", "knight" to "Cavaleiro", "kobold" to "Kobold",
        "lamia" to "Lâmia", "lion" to "Leão", "lizard" to "Lagarto", "mage" to "Mago", "mammoth" to "Mamute",
        "manticore" to "Mantícora", "mastiff" to "Mastim", "medusa" to "Medusa", "mimic" to "Mímico",
        "minotaur" to "Minotauro", "mule" to "Mula", "mummy" to "Múmia", "nightmare" to "Pesadelo",
        "noble" to "Nobre", "octopus" to "Polvo", "ogre" to "Ogro", "oni" to "Oni", "orc" to "Orc",
        "owl" to "Coruja", "owlbear" to "Coruja-Urso", "panther" to "Pantera", "pegasus" to "Pégaso",
        "priest" to "Sacerdote", "pseudodragon" to "Pseudodragão", "purple-worm" to "Verme Púrpura",
        "quasit" to "Quasit", "rat" to "Rato", "raven" to "Corvo", "rhinoceros" to "Rinoceronte",
        "riding-horse" to "Cavalo de Montaria", "rust-monster" to "Monstro Enferrujante",
        "saber-toothed-tiger" to "Tigre-Dentes-de-Sabre", "salamander" to "Salamandra", "satyr" to "Sátiro",
        "scorpion" to "Escorpião", "scout" to "Batedor", "sea-hag" to "Bruxa do Mar", "sea-horse" to "Cavalo-Marinho",
        "shadow" to "Sombra", "shambling-mound" to "Monte Ambulante", "shield-guardian" to "Guardião de Escudo",
        "skeleton" to "Esqueleto", "specter" to "Espectro", "spider" to "Aranha", "sprite" to "Sprite",
        "spy" to "Espião", "stirge" to "Stirge", "stone-giant" to "Gigante da Pedra", "stone-golem" to "Golem de Pedra",
        "storm-giant" to "Gigante da Tempestade", "succubus-incubus" to "Súcubo/Íncubo", "tarrasque" to "Tarrasque",
        "thug" to "Capanga", "tiger" to "Tigre", "treant" to "Ente", "tribal-warrior" to "Guerreiro Tribal",
        "triceratops" to "Tricerátops", "troll" to "Troll", "tyrannosaurus-rex" to "Tiranossauro Rex",
        "unicorn" to "Unicórnio", "vampire-spawn" to "Prole de Vampiro", "veteran" to "Veterano",
        "violet-fungus" to "Fungo Violeta", "vulture" to "Abutre", "warhorse" to "Cavalo de Guerra",
        "water-elemental" to "Elemental da Água", "weasel" to "Doninha", "wolf" to "Lobo", "worg" to "Worg",
        "wraith" to "Aparição", "wyvern" to "Serpe", "zombie" to "Zumbi"
    )
    private val colors = mapOf("black" to "Negro", "blue" to "Azul", "brass" to "de Latão", "bronze" to "de Bronze",
        "copper" to "de Cobre", "gold" to "de Ouro", "green" to "Verde", "red" to "Vermelho",
        "silver" to "de Prata", "white" to "Branco")
    private val sizes = mapOf("tiny" to "Miúdo", "small" to "Pequeno", "medium" to "Médio",
        "large" to "Grande", "huge" to "Enorme", "gargantuan" to "Colossal")
    private val types = mapOf("aberration" to "Aberração", "beast" to "Besta", "celestial" to "Celestial",
        "construct" to "Constructo", "dragon" to "Dragão", "elemental" to "Elemental", "fey" to "Feérico",
        "fiend" to "Ínfero", "giant" to "Gigante", "humanoid" to "Humanoide",
        "monstrosity" to "Monstruosidade", "ooze" to "Limo", "plant" to "Planta", "undead" to "Morto-vivo")
    private val items = mapOf(
        "acid-vial" to "Frasco de Ácido", "alchemists-fire" to "Fogo Alquímico", "amulet" to "Amuleto",
        "antitoxin" to "Antitoxina", "backpack" to "Mochila", "bag-of-holding" to "Bolsa Prestativa",
        "ball-bearings" to "Esferas de Metal", "barrel" to "Barril", "bedroll" to "Saco de Dormir",
        "chain-mail" to "Cota de Malha", "chain-shirt" to "Camisa de Cota de Malha", "climbers-kit" to "Kit de Escalada",
        "club" to "Clava", "component-pouch" to "Bolsa de Componentes", "crossbow-hand" to "Besta de Mão",
        "crossbow-heavy" to "Besta Pesada", "crossbow-light" to "Besta Leve", "dagger" to "Adaga",
        "dart" to "Dardo", "explorers-pack" to "Pacote de Explorador", "flail" to "Mangual",
        "grappling-hook" to "Arpéu", "greatclub" to "Clava Grande", "greatsword" to "Montante",
        "half-plate" to "Meia-Armadura", "healers-kit" to "Kit de Curandeiro", "hide-armor" to "Armadura de Peles",
        "holy-water" to "Água Benta", "holy-symbol" to "Símbolo Sagrado", "hunting-trap" to "Armadilha de Caça",
        "javelin" to "Azagaia", "leather-armor" to "Armadura de Couro", "longbow" to "Arco Longo",
        "longsword" to "Espada Longa", "mace" to "Maça", "maul" to "Malho", "morningstar" to "Estrela da Manhã",
        "net" to "Rede", "plate-armor" to "Armadura de Placas", "potion-of-healing" to "Poção de Cura",
        "quarterstaff" to "Bordão", "rapier" to "Rapieira", "rope-hempen" to "Corda de Cânhamo",
        "scimitar" to "Cimitarra", "scale-mail" to "Brunea", "shortbow" to "Arco Curto",
        "shortsword" to "Espada Curta", "sickle" to "Foice", "sling" to "Funda", "spear" to "Lança",
        "spellbook" to "Livro de Magias", "trident" to "Tridente", "war-pick" to "Picareta de Guerra",
        "warhammer" to "Martelo de Guerra"
    )

    fun creatureName(index: String): String? {
        creatures[index]?.let { return it }
        val parts = index.split('-')
        if (parts.size >= 3 && parts.last() == "dragon") {
            val stage = parts.firstOrNull()?.takeIf { it in setOf("adult", "ancient", "young") }
            val color = parts.getOrNull(if (stage == null) 0 else 1)
            val translatedColor = colors[color] ?: return null
            val translatedStage = when (stage) { "adult" -> "Adulto"; "ancient" -> "Ancião"; "young" -> "Jovem"; else -> "" }
            return listOf("Dragão", translatedColor, translatedStage).filter { it.isNotBlank() }.joinToString(" ")
        }
        if (parts.size == 3 && parts[1] == "dragon" && parts[2] == "wyrmling") {
            return "Filhote de Dragão ${colors[parts[0]] ?: return null}"
        }
        return null
    }
    fun itemName(index: String): String? = items[index]
    fun size(value: String): String = sizes[value.lowercase()] ?: value
    fun creatureType(value: String): String = types[value.lowercase()] ?: value
    fun rarity(value: String): String = when (value.lowercase()) {
        "common" -> "Comum"; "uncommon" -> "Incomum"; "rare" -> "Raro"; "very rare" -> "Muito raro"
        "legendary" -> "Lendário"; "artifact" -> "Artefato"; else -> value
    }
    fun itemCategory(value: String): String = when (value.lowercase()) {
        "weapon" -> "Arma"; "armor" -> "Armadura"; "potion" -> "Poção"
        "adventuring gear", "gear", "tools", "mounts and vehicles", "ammunition" -> "Equipamento"
        "wondrous items" -> "Item maravilhoso"; else -> value
    }
    fun abilityLabel(key: String): String = when (key) {
        "strength" -> "FOR"; "dexterity" -> "DES"; "constitution" -> "CON"
        "intelligence" -> "INT"; "wisdom" -> "SAB"; "charisma" -> "CAR"; else -> key.take(3).uppercase()
    }
    fun senseLabel(key: String): String = when (key) {
        "darkvision" -> "visão no escuro"; "blindsight" -> "visão cega"; "truesight" -> "visão verdadeira"
        "tremorsense" -> "sentido sísmico"; "passive_perception" -> "percepção passiva"; else -> key.replace('_', ' ')
    }
    fun movementLabel(key: String): String = when (key) {
        "walk" -> "caminhada"; "fly" -> "voo"; "swim" -> "natação"; "climb" -> "escalada"
        "burrow" -> "escavação"; "hover" -> "pairar"; else -> key
    }
    fun damage(value: String): String = when (value.lowercase()) {
        "acid" -> "Ácido"; "bludgeoning" -> "Concussão"; "cold" -> "Frio"; "fire" -> "Fogo"
        "force" -> "Energia"; "lightning" -> "Elétrico"; "necrotic" -> "Necrótico"
        "piercing" -> "Perfurante"; "poison" -> "Veneno"; "psychic" -> "Psíquico"
        "radiant" -> "Radiante"; "slashing" -> "Cortante"; "thunder" -> "Trovejante"; else -> value
    }
}
