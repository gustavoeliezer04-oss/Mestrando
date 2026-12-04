package com.mestrando.app.data

/** Camada estática de localização. Os dados-fonte do SRD não são alterados. */
object SrdLocalization {
    private val creatures = mapOf(
        "animated-flying-sword" to "Espada Voadora Animada",
        "animated-rug-of-smothering" to "Tapete Sufocante Animado",
        "azer-sentinel" to "Sentinela Azer", "bugbear-stalker" to "Perseguidor Bugbear",
        "bugbear-warrior" to "Guerreiro Bugbear", "centaur-trooper" to "Centauro Combatente",
        "swarm-of-crawling-claws" to "Enxame de Garras Rastejantes",
        "cultist-fanatic" to "Fanático de Culto", "shrieker-fungus" to "Fungo Guincho",
        "gnoll-warrior" to "Guerreiro Gnoll", "goblin-minion" to "Goblin Serviçal",
        "goblin-warrior" to "Guerreiro Goblin", "goblin-boss" to "Chefe Goblin",
        "guard-captain" to "Capitão da Guarda", "half-dragon" to "Meio-Dragão",
        "hobgoblin-warrior" to "Guerreiro Hobgoblin", "hobgoblin-captain" to "Capitão Hobgoblin",
        "incubus" to "Íncubo", "kobold-warrior" to "Guerreiro Kobold",
        "merfolk-skirmisher" to "Combatente do Povo-do-Mar", "pirate" to "Pirata",
        "pirate-captain" to "Capitão Pirata", "priest-acolyte" to "Acólito Sacerdote",
        "sahuagin-warrior" to "Guerreiro Sahuagin", "sphinx-of-wonder" to "Esfinge da Maravilha",
        "sphinx-of-lore" to "Esfinge do Conhecimento", "sphinx-of-valor" to "Esfinge do Valor",
        "succubus" to "Súcubo", "tough" to "Resistente", "tough-boss" to "Chefe Resistente",
        "troll-limb" to "Membro de Troll", "vampire-familiar" to "Familiar Vampírico",
        "warrior-infantry" to "Guerreiro de Infantaria", "warrior-veteran" to "Guerreiro Veterano",
        "allosaurus" to "Alossauro", "ankylosaurus" to "Anquilossauro",
        "giant-seahorse" to "Cavalo-Marinho Gigante", "giant-venomous-snake" to "Cobra Venenosa Gigante",
        "hippopotamus" to "Hipopótamo", "piranha" to "Piranha", "pteranodon" to "Pteranodonte",
        "seahorse" to "Cavalo-Marinho", "swarm-of-piranhas" to "Enxame de Piranhas",
        "swarm-of-venomous-snakes" to "Enxame de Cobras Venenosas", "venomous-snake" to "Cobra Venenosa",
        "androsphinx" to "Androesfinge", "barbed-devil" to "Diabo Espinhoso",
        "bearded-devil" to "Diabo Barbudo", "bone-devil" to "Diabo Ósseo",
        "deep-gnome-svirfneblin" to "Gnomo das Profundezas (Svirfneblin)",
        "dust-mephit" to "Mefit da Poeira", "erinyes" to "Erínia",
        "giant-constrictor-snake" to "Cobra Constritora Gigante",
        "giant-fire-beetle" to "Besouro-de-Fogo Gigante",
        "giant-poisonous-snake" to "Cobra Venenosa Gigante",
        "giant-rat-diseased" to "Rato Gigante (Doente)", "giant-sea-horse" to "Cavalo-Marinho Gigante",
        "giant-wolf-spider" to "Aranha-Lobo Gigante", "guardian-naga" to "Naga Guardiã",
        "gynosphinx" to "Ginoesfinge", "half-red-dragon-veteran" to "Veterano Meio-Dragão Vermelho",
        "horned-devil" to "Diabo Chifrudo", "hunter-shark" to "Tubarão Caçador",
        "ice-devil" to "Diabo do Gelo", "ice-mephit" to "Mefit do Gelo",
        "lizardfolk" to "Povo-Lagarto", "magma-mephit" to "Mefit do Magma",
        "merfolk" to "Povo-do-Mar", "minotaur-skeleton" to "Esqueleto de Minotauro",
        "mummy-lord" to "Senhor Múmia", "night-hag" to "Bruxa Noturna",
        "ochre-jelly" to "Geleia Ocre", "ogre-zombie" to "Ogro Zumbi",
        "phase-spider" to "Aranha Fásica", "pit-fiend" to "Diabo Ancião",
        "poisonous-snake" to "Cobra Venenosa", "polar-bear" to "Urso Polar", "pony" to "Pônei",
        "reef-shark" to "Tubarão de Recife", "roc" to "Roca", "roper" to "Roper",
        "rug-of-smothering" to "Tapete Sufocante", "shrieker" to "Guincho",
        "spirit-naga" to "Naga Espiritual", "steam-mephit" to "Mefit do Vapor",
        "swarm-of-bats" to "Enxame de Morcegos", "swarm-of-beetles" to "Enxame de Besouros",
        "swarm-of-centipedes" to "Enxame de Centopeias", "swarm-of-insects" to "Enxame de Insetos",
        "swarm-of-poisonous-snakes" to "Enxame de Cobras Venenosas",
        "swarm-of-quippers" to "Enxame de Quippers", "swarm-of-rats" to "Enxame de Ratos",
        "swarm-of-ravens" to "Enxame de Corvos", "swarm-of-spiders" to "Enxame de Aranhas",
        "swarm-of-wasps" to "Enxame de Vespas", "vampire-vampire" to "Vampiro, Forma de Vampiro",
        "vampire-bat" to "Vampiro, Forma de Morcego", "vampire-mist" to "Vampiro, Forma de Névoa",
        "warhorse-skeleton" to "Esqueleto de Cavalo de Guerra",
        "werebear-bear" to "Urso-Licantropo, Forma de Urso",
        "werebear-human" to "Urso-Licantropo, Forma Humana",
        "werebear-hybrid" to "Urso-Licantropo, Forma Híbrida",
        "wereboar-boar" to "Javali-Licantropo, Forma de Javali",
        "wereboar-human" to "Javali-Licantropo, Forma Humana",
        "wereboar-hybrid" to "Javali-Licantropo, Forma Híbrida",
        "wererat-human" to "Rato-Licantropo, Forma Humana",
        "wererat-hybrid" to "Rato-Licantropo, Forma Híbrida",
        "wererat-rat" to "Rato-Licantropo, Forma de Rato",
        "weretiger-human" to "Tigre-Licantropo, Forma Humana",
        "weretiger-hybrid" to "Tigre-Licantropo, Forma Híbrida",
        "weretiger-tiger" to "Tigre-Licantropo, Forma de Tigre",
        "werewolf-human" to "Lobisomem, Forma Humana",
        "werewolf-hybrid" to "Lobisomem, Forma Híbrida",
        "werewolf-wolf" to "Lobisomem, Forma de Lobo",
        "wight" to "Carniça", "will-o-wisp" to "Fogo-Fátuo",
        "winter-wolf" to "Lobo do Inverno",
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
        "large" to "Grande", "huge" to "Enorme", "gargantuan" to "Imenso")
    private val types = mapOf("aberration" to "Aberração", "beast" to "Besta", "celestial" to "Celestial",
        "construct" to "Constructo", "dragon" to "Dragão", "elemental" to "Elemental", "fey" to "Fada",
        "fiend" to "Ínfero", "giant" to "Gigante", "humanoid" to "Humanoide",
        "monstrosity" to "Monstruosidade", "ooze" to "Limo", "plant" to "Planta", "undead" to "Morto-vivo")
    private val items = mapOf(
        "handaxe" to "Machadinha", "light-hammer" to "Martelo Leve",
        "battleaxe" to "Machado de Batalha", "glaive" to "Glaive", "greataxe" to "Machado Grande",
        "halberd" to "Alabarda", "lance" to "Lança de Montaria", "pike" to "Pique",
        "whip" to "Chicote", "blowgun" to "Zarabatana", "padded-armor" to "Armadura Acolchoada",
        "studded-leather-armor" to "Armadura de Couro Batido", "breastplate" to "Peitoral",
        "half-plate-armor" to "Meia-Armadura", "ring-mail" to "Cota de Anéis",
        "splint-armor" to "Armadura de Talas", "shield" to "Escudo",
        "abacus" to "Ábaco", "alchemists-fire-flask" to "Fogo Alquímico (frasco)",
        "alms-box" to "Caixa de Esmolas", "arrow" to "Flecha", "block-of-incense" to "Bloco de Incenso",
        "blowgun-needle" to "Agulha de Zarabatana", "censer" to "Incensário",
        "crossbow-bolt" to "Virote de Besta", "sling-bullet" to "Bala de Funda",
        "antitoxin-vial" to "Antitoxina (frasco)", "crystal" to "Cristal", "orb" to "Orbe",
        "rod" to "Bastão", "staff" to "Cajado", "wand" to "Varinha",
        "basket" to "Cesta", "book" to "Livro", "bottle-glass" to "Garrafa de Vidro",
        "bucket" to "Balde", "caltrops" to "Estrepes", "candle" to "Vela",
        "case-crossbow-bolt" to "Estojo de Virotes", "case-map-or-scroll" to "Estojo de Mapas ou Pergaminhos",
        "chain-10-feet" to "Corrente (3 m)", "chalk-1-piece" to "Giz (1 unidade)", "chest" to "Baú",
        "clothes-common" to "Roupas Comuns", "clothes-costume" to "Fantasia", "clothes-fine" to "Roupas Finas",
        "clothes-travelers" to "Roupas de Viajante", "crowbar" to "Pé de Cabra",
        "sprig-of-mistletoe" to "Ramo de Visco", "totem" to "Totem", "wooden-staff" to "Cajado de Madeira",
        "yew-wand" to "Varinha de Teixo", "emblem" to "Emblema", "fishing-tackle" to "Equipamento de Pesca",
        "flask-or-tankard" to "Frasco ou Caneca", "hammer" to "Martelo", "hammer-sledge" to "Marreta",
        "holy-water-flask" to "Água Benta (frasco)", "hourglass" to "Ampulheta",
        "ink-1-ounce-bottle" to "Tinta (frasco de 30 ml)", "ink-pen" to "Caneta Tinteiro",
        "jug-or-pitcher" to "Jarro", "disguise-kit" to "Kit de Disfarce", "forgery-kit" to "Kit de Falsificação",
        "herbalism-kit" to "Kit de Herbalismo", "mess-kit" to "Kit de Refeição",
        "poisoners-kit" to "Kit de Venenos", "ladder-10-foot" to "Escada (3 m)", "lamp" to "Lâmpada",
        "lantern-bullseye" to "Lanterna Focal", "lantern-hooded" to "Lanterna Coberta",
        "lock" to "Fechadura", "magnifying-glass" to "Lupa", "manacles" to "Algemas",
        "mirror-steel" to "Espelho de Aço", "oil-flask" to "Óleo (frasco)", "paper-one-sheet" to "Papel (uma folha)",
        "parchment-one-sheet" to "Pergaminho (uma folha)", "perfume-vial" to "Perfume (frasco)",
        "pick-miners" to "Picareta de Mineiro", "piton" to "Pitão", "poison-basic-vial" to "Veneno Básico (frasco)",
        "pole-10-foot" to "Vara (3 m)", "pot-iron" to "Panela de Ferro", "pouch" to "Bolsa",
        "quiver" to "Aljava", "ram-portable" to "Ariete Portátil", "rations-1-day" to "Rações (1 dia)",
        "reliquary" to "Relicário", "robes" to "Vestes", "rope-hempen-50-feet" to "Corda de Cânhamo (15 m)",
        "rope-silk-50-feet" to "Corda de Seda (15 m)", "sack" to "Saco",
        "scale-merchants" to "Balança de Mercador", "sealing-wax" to "Lacre", "shovel" to "Pá",
        "signal-whistle" to "Apito Sinalizador", "signet-ring" to "Anel de Sinete", "small-knife" to "Canivete",
        "soap" to "Sabão", "spike-iron" to "Espigão de Ferro", "spyglass" to "Luneta",
        "string-10-feet" to "Barbante (3 m)", "tent-two-person" to "Barraca para Duas Pessoas",
        "tinderbox" to "Pederneira", "torch" to "Tocha", "vestments" to "Paramentos",
        "vial" to "Frasco", "waterskin" to "Odre", "whetstone" to "Pedra de Amolar",
        "burglars-pack" to "Pacote de Ladrão", "diplomats-pack" to "Pacote de Diplomata",
        "dungeoneers-pack" to "Pacote de Explorador de Masmorras", "entertainers-pack" to "Pacote de Artista",
        "priests-pack" to "Pacote de Sacerdote", "scholars-pack" to "Pacote de Estudioso",
        "alchemists-supplies" to "Suprimentos de Alquimista", "brewers-supplies" to "Suprimentos de Cervejeiro",
        "calligraphers-supplies" to "Suprimentos de Calígrafo", "carpenters-tools" to "Ferramentas de Carpinteiro",
        "cartographers-tools" to "Ferramentas de Cartógrafo", "cobblers-tools" to "Ferramentas de Sapateiro",
        "cooks-utensils" to "Utensílios de Cozinheiro", "glassblowers-tools" to "Ferramentas de Soprador de Vidro",
        "jewelers-tools" to "Ferramentas de Joalheiro", "leatherworkers-tools" to "Ferramentas de Curtidor",
        "masons-tools" to "Ferramentas de Pedreiro", "painters-supplies" to "Suprimentos de Pintor",
        "potters-tools" to "Ferramentas de Oleiro", "smiths-tools" to "Ferramentas de Ferreiro",
        "tinkers-tools" to "Ferramentas de Funileiro", "weavers-tools" to "Ferramentas de Tecelão",
        "woodcarvers-tools" to "Ferramentas de Entalhador", "dice-set" to "Conjunto de Dados",
        "playing-card-set" to "Baralho", "bagpipes" to "Gaita de Foles", "drum" to "Tambor",
        "dulcimer" to "Saltério", "flute" to "Flauta", "lute" to "Alaúde", "lyre" to "Lira",
        "horn" to "Trompa", "pan-flute" to "Flauta de Pã", "shawm" to "Charamela", "viol" to "Viola da Gamba",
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

    private val featureNames = mapOf(
        "amphibious" to "Anfíbio", "multiattack" to "Multiataque", "bite" to "Mordida",
        "claw" to "Garra", "slam" to "Pancada", "tentacle" to "Tentáculo", "tail" to "Cauda",
        "detect" to "Detectar", "telepathy" to "Telepatia", "regeneration" to "Regeneração",
        "legendary resistance" to "Resistência Lendária", "magic resistance" to "Resistência à Magia",
        "magic weapons" to "Armas Mágicas", "shapechanger" to "Metamorfo", "charge" to "Investida",
        "pounce" to "Bote", "breath weapon" to "Arma de Sopro", "frightful presence" to "Presença Aterradora",
        "keen smell" to "Faro Aguçado", "keen hearing and smell" to "Audição e Olfato Aguçados",
        "pack tactics" to "Táticas de Matilha", "darkvision" to "Visão no Escuro",
        "innate spellcasting" to "Conjuração Inata", "spellcasting" to "Conjuração",
        "web" to "Teia", "poison breath" to "Sopro Venenoso", "fire breath" to "Sopro de Fogo",
        "cold breath" to "Sopro Gélido", "lightning breath" to "Sopro Elétrico",
        "swallow" to "Engolir", "engulf" to "Envolver", "frenzy" to "Frenesi",
        "invisibility" to "Invisibilidade", "turn resistance" to "Resistência à Expulsão",
        "undead fortitude" to "Fortitude de Morto-vivo", "sunlight sensitivity" to "Sensibilidade à Luz Solar"
    )
    fun featureName(value: String): String = featureNames[value.lowercase()] ?: value

    fun creatureName(index: String): String? {
        creatures[index]?.let { return it }
        val parts = index.split('-')
        if (parts.size >= 3 && parts.last() == "dragon") {
            val stage = parts.firstOrNull()?.takeIf { it in setOf("adult", "ancient", "young") }
            val color = parts.getOrNull(if (stage == null) 0 else 1) ?: return null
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
