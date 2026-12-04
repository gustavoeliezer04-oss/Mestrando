package com.mestrando.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.json.JSONObject
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.mestrando.app.data.Campaign
import com.mestrando.app.data.GameSession
import com.mestrando.app.data.SessionEntry
import com.mestrando.app.data.SrdCatalog
import com.mestrando.app.data.SrdCatalogData
import com.mestrando.app.data.SrdCreature

private val Ink = Color(0xFF11151B)
private val Panel = Color(0xFF1B222C)
private val Gold = Color(0xFFD6AD62)
private val Parchment = Color(0xFFE9DFC9)
private val Muted = Color(0xFF9AA5B3)
private val Palette = darkColorScheme(primary = Gold, onPrimary = Ink, secondary = Parchment,
    background = Ink, surface = Panel, onBackground = Parchment, onSurface = Parchment, onSurfaceVariant = Muted)

@Composable
fun MestrandoApp(vm: MestrandoViewModel) {
    val context = LocalContext.current
    val preferences = remember { context.getSharedPreferences("mestrando_preferences", android.content.Context.MODE_PRIVATE) }
    var language by remember { mutableStateOf(preferences.getString("language", "pt-BR") ?: "pt-BR") }
    MaterialTheme(colorScheme = Palette) {
        Surface(Modifier.fillMaxSize(), color = Ink) {
            val nav = rememberNavController()
            NavHost(navController = nav, startDestination = "home") {
                composable("home") { HomeScreen(
                    onMaster = { nav.navigate("campaigns") },
                    onPlayer = { },
                    onSettings = { nav.navigate("settings") }
                ) }
                composable("settings") { SettingsScreen(language, { selected ->
                    language = selected
                    preferences.edit().putString("language", selected).apply()
                }) { nav.popBackStack() } }
                composable("campaigns") { CampaignsScreen(vm) { nav.navigate("campaign/${it.id}") } }
                composable("campaign/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                    val id = entry.arguments?.getLong("id") ?: return@composable
                    val campaigns by vm.campaigns.collectAsState(initial = emptyList())
                    campaigns.firstOrNull { it.id == id }?.let { campaign ->
                        CampaignScreen(campaign, vm, { nav.popBackStack() }, { nav.navigate("campaign_world/$id") }) {
                            nav.navigate("session/${it.id}")
                        }
                    }
                }
                composable("campaign_world/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                    val id = entry.arguments?.getLong("id") ?: return@composable
                    val campaigns by vm.campaigns.collectAsState(initial = emptyList())
                    campaigns.firstOrNull { it.id == id }?.let { campaign ->
                        CampaignWorldScreen(campaign, vm, language) { nav.popBackStack() }
                    }
                }
                composable("session/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                    val id = entry.arguments?.getLong("id") ?: return@composable
                    SessionScreen(id, vm, language) { nav.popBackStack() }
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(onMaster: () -> Unit, onPlayer: () -> Unit, onSettings: () -> Unit) {
    var playerNotice by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp),
        contentAlignment = Alignment.Center
    ) {
        IconButton(onClick = onSettings, modifier = Modifier.align(Alignment.TopEnd).padding(top = 12.dp)) {
            Icon(Icons.Default.Settings, contentDescription = "Configurações", tint = Gold)
        }
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                "MESTRANDO",
                color = Gold,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black
            )
            Text(
                "Sua próxima aventura começa aqui",
                color = Muted,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(14.dp))
            RoleTile(
                symbol = "♛",
                title = "MESTRE",
                subtitle = "Prepare campanhas e conduza aventuras",
                onClick = onMaster
            )
            RoleTile(
                symbol = "⚔",
                title = "JOGADOR",
                subtitle = "Acesse sua ficha e acompanhe sua jornada",
                onClick = { playerNotice = true }
            )
        }
    }
    if (playerNotice) {
        AlertDialog(
            onDismissRequest = { playerNotice = false },
            title = { Text("Área do jogador") },
            text = { Text("Essa área ainda está em desenvolvimento. Por enquanto, o Mestrando está focado nas ferramentas do mestre.") },
            confirmButton = {
                TextButton(onClick = { playerNotice = false }) { Text("Entendi") }
            },
            containerColor = Panel,
            titleContentColor = Parchment,
            textContentColor = Muted
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsScreen(language: String, onLanguageChange: (String) -> Unit, onBack: () -> Unit) {
    Scaffold(
        containerColor = Ink,
        topBar = { TopAppBar(
            title = { Text("Configurações", color = Parchment, fontWeight = FontWeight.Bold) },
            navigationIcon = { IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
            } },
            colors = barColors()
        ) }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Heading("Idioma do catálogo", "Escolha como os nomes e termos do compêndio serão exibidos.")
            Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Português (Brasil)", color = Parchment, fontWeight = FontWeight.SemiBold)
                            Text("Idioma padrão", color = Muted, style = MaterialTheme.typography.bodySmall)
                        }
                        RadioButton(selected = language == "pt-BR", onClick = { onLanguageChange("pt-BR") })
                    }
                    Divider(color = Muted.copy(alpha = .25f))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("English", color = Parchment, fontWeight = FontWeight.SemiBold)
                            Text("English language", color = Muted, style = MaterialTheme.typography.bodySmall)
                        }
                        RadioButton(selected = language == "en", onClick = { onLanguageChange("en") })
                    }
                }
            }
            Text(
                "A preferência fica salva neste dispositivo e funciona offline. A interface permanece em português; esta opção altera o idioma do catálogo. Descrições extensas ainda não traduzidas são exibidas no inglês original.",
                color = Muted,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun RoleTile(symbol: String, title: String, subtitle: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().height(154.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Panel),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(symbol, color = Gold, style = MaterialTheme.typography.displayMedium)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(title, color = Parchment, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                Text(subtitle, color = Muted, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.weight(1f))
            Icon(Icons.Default.ChevronRight, contentDescription = "Abrir", tint = Gold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CampaignsScreen(vm: MestrandoViewModel, onOpen: (Campaign) -> Unit) {
    val campaigns by vm.campaigns.collectAsState(initial = emptyList())
    var create by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Campaign?>(null) }
    var deleting by remember { mutableStateOf<Campaign?>(null) }
    Scaffold(containerColor = Ink,
        topBar = { TopAppBar(title = { Column {
            Text("MESTRANDO", color = Gold, fontWeight = FontWeight.Black)
            Text("Seu grimório de campanhas", color = Muted, style = MaterialTheme.typography.labelSmall)
        } }, colors = barColors()) },
        floatingActionButton = { FloatingActionButton(onClick = { create = true }, containerColor = Gold, contentColor = Ink) {
            Icon(Icons.Default.Add, "Nova campanha")
        } }
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item { Heading("Suas campanhas", "${campaigns.size} aventuras") }
            if (campaigns.isEmpty()) item { Empty("Nenhuma campanha por aqui", "Crie sua primeira campanha e comece a preparar a próxima aventura.") }
            items(campaigns, key = { it.id }) { item ->
                CampaignCard(item, { onOpen(item) }, { editing = item }, { deleting = item })
            }
        }
    }
    if (create) CampaignDialog(null, { create = false }) { name, desc, ruleset ->
        vm.addCampaign(name, desc, ruleset); create = false
    }
    editing?.let { item -> CampaignDialog(item, { editing = null }) { name, desc, ruleset ->
        vm.updateCampaign(item.copy(name = name, description = desc, ruleset = ruleset)); editing = null
    } }
    deleting?.let { item -> ConfirmDeleteDialog("Excluir campanha?", "A campanha e todas as sessões e registros vinculados serão apagados.",
        { deleting = null }) { vm.removeCampaign(item); deleting = null } }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CampaignScreen(campaign: Campaign, vm: MestrandoViewModel, onBack: () -> Unit, onOpenWorld: () -> Unit, onOpen: (GameSession) -> Unit) {
    val sessions by vm.sessions(campaign.id).collectAsState(initial = emptyList())
    var create by remember { mutableStateOf(false) }
    var editCampaign by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<GameSession?>(null) }
    var deleting by remember { mutableStateOf<GameSession?>(null) }
    Scaffold(containerColor = Ink,
        topBar = { TopAppBar(title = { Text(campaign.name, color = Parchment, fontWeight = FontWeight.Bold) },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar") } },
            actions = { IconButton(onClick = { editCampaign = true }) { Icon(Icons.Default.Edit, "Editar campanha") } },
            colors = barColors()) },
        floatingActionButton = { FloatingActionButton(onClick = { create = true }, containerColor = Gold, contentColor = Ink) {
            Icon(Icons.Default.Add, "Nova sessão")
        } }
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Text("CAMPANHA", color = Gold, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text(campaign.description.ifBlank { "Sem descrição cadastrada." }, color = Muted)
                Spacer(Modifier.height(8.dp))
                RulesetLabel(campaign.ruleset)
                Spacer(Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenWorld),
                    colors = CardDefaults.cardColors(containerColor = Panel),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Public, null, tint = Gold, modifier = Modifier.size(30.dp))
                        Column(Modifier.weight(1f).padding(start = 12.dp)) {
                            Text("Mundo da campanha", color = Parchment, fontWeight = FontWeight.Bold)
                            Text("NPCs, cidades e dungeons que permanecem entre sessões", color = Muted, style = MaterialTheme.typography.bodySmall)
                        }
                        Icon(Icons.Default.ChevronRight, null, tint = Gold)
                    }
                }
                Spacer(Modifier.height(20.dp))
                Heading("Sessões", "${sessions.size} registradas")
            }
            if (sessions.isEmpty()) item { Empty("A aventura ainda não começou", "Adicione uma sessão para organizar os acontecimentos.") }
            items(sessions, key = { it.id }) { item ->
                SessionCard(item, { onOpen(item) }, { editing = item }, { deleting = item })
            }
        }
    }
    if (create) EditFieldsDialog("Nova sessão", "Título da sessão", "Resumo ou preparação", "", "",
        { create = false }) { title, summary -> vm.addSession(campaign.id, title, summary); create = false }
    if (editCampaign) CampaignDialog(campaign, { editCampaign = false }) { name, desc, ruleset ->
        vm.updateCampaign(campaign.copy(name = name, description = desc, ruleset = ruleset))
        editCampaign = false
    }
    editing?.let { item -> EditFieldsDialog("Editar sessão", "Título da sessão", "Resumo ou preparação",
        item.title, item.summary, { editing = null }) { title, summary ->
        vm.updateSession(item.copy(title = title, summary = summary)); editing = null
    } }
    deleting?.let { item -> ConfirmDeleteDialog("Excluir sessão?", "Todos os registros desta sessão também serão apagados.",
        { deleting = null }) { vm.removeSession(item); deleting = null } }
}

private data class Category(val name: String, val icon: ImageVector)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SessionScreen(sessionId: Long, vm: MestrandoViewModel, language: String, onBack: () -> Unit) {
    val entries by vm.entries(sessionId).collectAsState(initial = emptyList())
    val ruleset by vm.rulesetForSession(sessionId).collectAsState(initial = "2024")
    val categories = listOf(Category("Inimigos", Icons.Default.Gavel),
        Category("Loots", Icons.Default.Diamond), Category("Anotações", Icons.Default.Notes))
    var selected by remember { mutableStateOf("Inimigos") }
    var create by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<SessionEntry?>(null) }
    var deleting by remember { mutableStateOf<SessionEntry?>(null) }
    val filtered = entries.filter { it.category == selected }
    Scaffold(containerColor = Ink,
        topBar = { TopAppBar(title = { Text("Preparação da sessão", color = Parchment) },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar") } },
            colors = barColors()) },
        floatingActionButton = { FloatingActionButton(onClick = { create = true }, containerColor = Gold, contentColor = Ink) {
            Icon(Icons.Default.Add, "Adicionar item")
        } }
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Heading("Categorias", "Registros exclusivos desta sessão")
                Spacer(Modifier.height(8.dp))
                categories.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                        pair.forEach { category -> CategoryTile(category, selected == category.name, Modifier.weight(1f)) { selected = category.name } }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Heading(selected, "${filtered.size} itens")
            }
            if (filtered.isEmpty()) item { Empty("Nada registrado ainda", "Toque em + para adicionar o primeiro item.") }
            items(filtered, key = { it.id }) { item ->
                EntryCard(item, { editing = item }, { deleting = item })
            }
        }
    }
    if (create) EntryEditorDialog(selected, ruleset ?: "2024", language, null, { create = false }) { title, description, detailsJson ->
        vm.addEntry(sessionId, selected, title, description, detailsJson); create = false
    }
    editing?.let { item -> EntryEditorDialog(item.category, ruleset ?: "2024", language, item, { editing = null }) { title, desc, detailsJson ->
        vm.updateEntry(item.copy(title = title, description = desc, detailsJson = detailsJson)); editing = null
    } }
    deleting?.let { item -> ConfirmDeleteDialog("Excluir item?", "${item.title} será removido desta sessão.",
        { deleting = null }) { vm.removeEntry(item); deleting = null } }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CampaignWorldScreen(campaign: Campaign, vm: MestrandoViewModel, language: String, onBack: () -> Unit) {
    val entries by vm.campaignEntries(campaign.id).collectAsState(initial = emptyList())
    val categories = listOf(
        Category("NPCs", Icons.Default.Groups),
        Category("Dungeons", Icons.Default.Shield),
        Category("Cidades", Icons.Default.LocationOn),
        Category("Mapa", Icons.Default.Map)
    )
    var selected by remember { mutableStateOf("NPCs") }
    var create by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<SessionEntry?>(null) }
    var deleting by remember { mutableStateOf<SessionEntry?>(null) }
    val filtered = entries.filter { it.category == selected }

    Scaffold(
        containerColor = Ink,
        topBar = { TopAppBar(
            title = { Column {
                Text("Mundo da campanha", color = Parchment, fontWeight = FontWeight.Bold)
                Text(campaign.name, color = Muted, style = MaterialTheme.typography.labelSmall)
            } },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar") } },
            colors = barColors()
        ) },
        floatingActionButton = {
            if (selected != "Mapa") FloatingActionButton(onClick = { create = true }, containerColor = Gold, contentColor = Ink) {
                Icon(Icons.Default.Add, "Adicionar elemento")
            }
        }
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Heading("Elementos persistentes", "Tudo aqui pertence à campanha e continua disponível em todas as sessões.")
                Spacer(Modifier.height(10.dp))
                categories.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                        pair.forEach { category ->
                            CategoryTile(category, selected == category.name, Modifier.weight(1f)) { selected = category.name }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
                Spacer(Modifier.height(8.dp))
                Heading(selected, "${filtered.size} registrados na campanha")
            }
            if (selected == "Mapa") {
                item { CampaignMapContent(campaign, entries, vm) }
            } else {
                if (filtered.isEmpty()) item {
                    Empty("Nada registrado ainda", "Toque em + para adicionar o primeiro elemento ao mundo da campanha.")
                }
                items(filtered, key = { it.id }) { item ->
                    EntryCard(item, { editing = item }, { deleting = item })
                }
            }
        }
    }
    if (create) EntryEditorDialog(selected, campaign.ruleset, language, null, { create = false }) { title, description, detailsJson ->
        vm.addCampaignEntry(campaign.id, selected, title, description, detailsJson)
        create = false
    }
    editing?.let { item ->
        EntryEditorDialog(item.category, campaign.ruleset, language, item, { editing = null }) { title, description, detailsJson ->
            vm.updateEntry(item.copy(title = title, description = description, detailsJson = detailsJson))
            editing = null
        }
    }
    deleting?.let { item ->
        ConfirmDeleteDialog("Excluir elemento?", "${item.title} será removido do mundo desta campanha.", { deleting = null }) {
            vm.removeEntry(item)
            deleting = null
        }
    }
}

@Composable
private fun CategoryTile(category: Category, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Card(modifier.clickable(onClick = onClick), shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = if (selected) Gold.copy(alpha = .18f) else Panel)) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(category.icon, null, tint = if (selected) Gold else Muted)
            Text(category.name, color = if (selected) Gold else Parchment, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun CampaignCard(item: Campaign, onClick: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick), shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Panel)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.AutoStories, null, tint = Gold, modifier = Modifier.size(30.dp))
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                Text(item.name, color = Parchment, fontWeight = FontWeight.Bold)
                Text(item.description.ifBlank { "Uma nova aventura aguarda." }, color = Muted,
                    style = MaterialTheme.typography.bodySmall, maxLines = 2)
                Spacer(Modifier.height(5.dp))
                RulesetLabel(item.ruleset)
            }
            IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, "Editar", tint = Muted) }
            IconButton(onClick = onDelete) { Icon(Icons.Default.DeleteOutline, "Excluir", tint = Muted) }
        }
    }
}

@Composable
private fun SessionCard(item: GameSession, onClick: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick), shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Panel)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(item.title, color = Parchment, fontWeight = FontWeight.Bold)
                Text(item.summary.ifBlank { "Sessão sem resumo." }, color = Muted, style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, "Editar", tint = Muted) }
            IconButton(onClick = onDelete) { Icon(Icons.Default.DeleteOutline, "Excluir", tint = Muted) }
        }
    }
}

@Composable
private fun EntryCard(item: SessionEntry, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(item.title, color = Parchment, fontWeight = FontWeight.SemiBold)
                if (item.description.isNotBlank()) Text(item.description, color = Muted, style = MaterialTheme.typography.bodySmall)
                val details = detailsSummary(item.detailsJson)
                if (details.isNotBlank()) Text(details, color = Gold.copy(alpha = .85f), style = MaterialTheme.typography.labelSmall)
            }
            IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, "Editar", tint = Muted) }
            IconButton(onClick = onDelete) { Icon(Icons.Default.DeleteOutline, "Excluir", tint = Muted) }
        }
    }
}

@Composable
private fun Heading(title: String, subtitle: String) {
    Column {
        Text(title, color = Parchment, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Muted, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun Empty(title: String, message: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.AutoStories, null, tint = Gold, modifier = Modifier.size(38.dp))
        Spacer(Modifier.height(12.dp))
        Text(title, color = Parchment, fontWeight = FontWeight.Bold)
        Text(message, color = Muted, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun CampaignDialog(
    campaign: Campaign?,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var name by remember(campaign?.id) { mutableStateOf(campaign?.name.orEmpty()) }
    var description by remember(campaign?.id) { mutableStateOf(campaign?.description.orEmpty()) }
    var ruleset by remember(campaign?.id) { mutableStateOf(campaign?.ruleset ?: "2024") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (campaign == null) "Nova campanha" else "Editar campanha") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Nome da campanha") }, singleLine = true)
                OutlinedTextField(description, { description = it }, label = { Text("Premissa ou descrição") }, minLines = 2)
                Text("VERSÃO DAS REGRAS", color = Gold, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Text("Escolha a edição usada nesta campanha. Isso orientará as sugestões e ferramentas do mestre.", color = Muted, style = MaterialTheme.typography.bodySmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = ruleset == "2014",
                        onClick = { ruleset = "2014" },
                        label = { Text("D&D 5e · 2014") }
                    )
                    FilterChip(
                        selected = ruleset == "2024",
                        onClick = { ruleset = "2024" },
                        label = { Text("D&D 5e · 2024") }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name.trim(), description.trim(), ruleset) }, enabled = name.isNotBlank()) { Text("Salvar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
        containerColor = Panel, titleContentColor = Parchment, textContentColor = Parchment
    )
}

@Composable
private fun RulesetLabel(ruleset: String) {
    val label = if (ruleset == "2014") "D&D 5e · 2014" else "D&D 5e revisado · 2024"
    Surface(color = Gold.copy(alpha = .14f), shape = RoundedCornerShape(50)) {
        Text(label, modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun EditFieldsDialog(title: String, nameLabel: String, descriptionLabel: String,
    initialName: String, initialDescription: String, onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    var name by remember(title, initialName) { mutableStateOf(initialName) }
    var description by remember(title, initialDescription) { mutableStateOf(initialDescription) }
    AlertDialog(onDismissRequest = onDismiss, title = { Text(title) }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(name, { name = it }, label = { Text(nameLabel) }, singleLine = true)
            OutlinedTextField(description, { description = it }, label = { Text(descriptionLabel) }, minLines = 2)
        }
    }, confirmButton = { TextButton(onClick = { onSave(name.trim(), description.trim()) }, enabled = name.isNotBlank()) { Text("Salvar") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
        containerColor = Panel, titleContentColor = Parchment, textContentColor = Parchment)
}

@Composable
private fun ConfirmDeleteDialog(title: String, message: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(onDismissRequest = onDismiss, title = { Text(title) }, text = { Text(message) },
        confirmButton = { TextButton(onClick = onConfirm) { Text("Excluir", color = MaterialTheme.colorScheme.error) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
        containerColor = Panel, titleContentColor = Parchment, textContentColor = Muted)
}


private data class EntryFieldSpec(val key: String, val label: String, val options: List<String> = emptyList(), val hint: String = "")

private fun entryFieldSpecs(category: String, ruleset: String): List<EntryFieldSpec> {
    val species = if (ruleset == "2014") listOf("Anão", "Elfo", "Halfling", "Humano", "Draconato", "Gnomo", "Meio-elfo", "Meio-orc", "Tiefling")
        else listOf("Draconato", "Anão", "Elfo", "Gnomo", "Golias", "Halfling", "Humano", "Orc", "Tiefling")
    return when (category) {
        "NPCs" -> listOf(
            EntryFieldSpec("kind", "Tipo de NPC", listOf("Aliado", "Neutro", "Antagonista", "Comerciante", "Informante", "Contratante", "Autoridade", "Mentor", "Acompanhante", "Civil")),
            EntryFieldSpec("relationship", "Relação com o grupo", listOf("Aliado", "Amigo", "Parente", "Rival", "Inimigo", "Empregador", "Patrono", "Desconhecido", "Devedor", "Credor")),
            EntryFieldSpec("attitude", "Atitude inicial", listOf("Prestativo", "Amigável", "Indiferente", "Desconfiado", "Hostil")),
            EntryFieldSpec("species", "Espécie", species),
            EntryFieldSpec("role", "Ocupação ou papel", listOf("Nobre", "Guarda", "Mercador", "Sacerdote", "Artesão", "Líder", "Aventureiro", "Criminoso", "Erudito", "Camponês", "Outro")),
            EntryFieldSpec("appearance", "Aparência", hint = "Traços físicos, roupas, marcas, postura..."),
            EntryFieldSpec("personality", "Personalidade", hint = "Como fala e age?"),
            EntryFieldSpec("motivation", "Motivação", hint = "O que deseja alcançar?"),
            EntryFieldSpec("ideal", "Ideal ou princípio", hint = "O que não está disposto a abandonar?"),
            EntryFieldSpec("bond", "Vínculo", hint = "Pessoa, lugar ou objeto importante..."),
            EntryFieldSpec("flaw", "Defeito ou fraqueza", hint = "Medo, vício, contradição..."),
            EntryFieldSpec("secret", "Segredo", hint = "Informação que pode mudar a relação com o grupo..."),
            EntryFieldSpec("location", "Local onde pode ser encontrado")
        )
        "Inimigos" -> listOf(
            EntryFieldSpec("creature", "Buscar criatura no catálogo SRD"),
            EntryFieldSpec("creatureType", "Tipo de criatura", listOf("Aberração", "Besta", "Celestial", "Constructo", "Dragão", "Elemental", "Fada", "Ínfero", "Gigante", "Humanoide", "Monstruosidade", "Limo", "Planta", "Morto-vivo")),
            EntryFieldSpec("size", "Tamanho", listOf("Miúdo", "Pequeno", "Médio", "Grande", "Enorme", "Imenso")),
            EntryFieldSpec("challenge", "Nível de desafio (ND)", listOf("0", "1/8", "1/4", "1/2", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20+")),
            EntryFieldSpec("armorClass", "Classe de Armadura (CA)", hint = "Número"),
            EntryFieldSpec("hitPoints", "Pontos de Vida (PV)", hint = "Valor ou fórmula de dados"),
            EntryFieldSpec("speed", "Deslocamento", hint = "Ex.: 9 m, voo 18 m"),
            EntryFieldSpec("abilities", "Atributos", hint = "FOR / DES / CON / INT / SAB / CAR"),
            EntryFieldSpec("senses", "Sentidos", hint = "Visão no escuro, percepção passiva..."),
            EntryFieldSpec("resistances", "Resistências e imunidades"),
            EntryFieldSpec("actions", "Ações e ataques", hint = "Ataques, bônus e dano"),
            EntryFieldSpec("traits", "Características especiais"),
            EntryFieldSpec("tactics", "Tática de combate", hint = "Como age durante o encontro?"),
            EntryFieldSpec("treasure", "Tesouro ou saque")
        )
        "Loots" -> listOf(
            EntryFieldSpec("catalogItem", "Buscar equipamento ou item mágico no SRD"),
            EntryFieldSpec("lootType", "Categoria", listOf("Moedas", "Gemas", "Obra de arte", "Arma", "Armadura", "Equipamento", "Poção", "Pergaminho", "Item mágico", "Relíquia", "Material raro", "Outro")),
            EntryFieldSpec("rarity", "Raridade", listOf("Comum", "Incomum", "Raro", "Muito raro", "Lendário", "Artefato", "Não se aplica")),
            EntryFieldSpec("value", "Valor estimado", hint = "Em PO, PP, PC ou outra moeda"),
            EntryFieldSpec("weight", "Peso", hint = "Em kg ou lb"),
            EntryFieldSpec("attunement", "Sintonia", listOf("Não", "Sim", "Condicional")),
            EntryFieldSpec("properties", "Propriedades e efeitos", hint = "Dano, bônus, cargas, usos, duração..."),
            EntryFieldSpec("curse", "Maldição ou risco"),
            EntryFieldSpec("origin", "Origem ou procedência"),
            EntryFieldSpec("condition", "Estado do item", listOf("Intacto", "Danificado", "Quebrado", "Desgastado", "Misterioso")),
            EntryFieldSpec("holder", "Quem possui ou guarda?")
        )
        "Dungeons" -> listOf(
            EntryFieldSpec("dungeonType", "Tipo de local", listOf("Masmorra", "Ruínas", "Caverna", "Templo", "Cripta", "Mina", "Fortaleza", "Esgoto", "Laboratório", "Nave", "Outro")),
            EntryFieldSpec("environment", "Ambiente", listOf("Subterrâneo", "Montanha", "Floresta", "Deserto", "Pântano", "Gelo", "Vulcânico", "Aquático", "Urbano", "Outro")),
            EntryFieldSpec("purpose", "Propósito original", hint = "Por que foi construído?"),
            EntryFieldSpec("scale", "Dimensão", listOf("Pequena (1–5 áreas)", "Média (6–12 áreas)", "Grande (13–25 áreas)", "Extensa (26+ áreas)")),
            EntryFieldSpec("danger", "Periculosidade", listOf("Baixa", "Moderada", "Alta", "Extrema", "Mortal")),
            EntryFieldSpec("entrances", "Entradas e saídas", hint = "Rotas, portas secretas, passagens..."),
            EntryFieldSpec("rooms", "Áreas importantes", hint = "Salas, corredores e conexões"),
            EntryFieldSpec("hazards", "Perigos ambientais", hint = "Gases, desabamentos, água, calor..."),
            EntryFieldSpec("traps", "Armadilhas", hint = "Gatilho, efeito e forma de desarmar"),
            EntryFieldSpec("puzzles", "Enigmas e mecanismos"),
            EntryFieldSpec("factions", "Facções presentes"),
            EntryFieldSpec("encounters", "Encontros e criaturas"),
            EntryFieldSpec("boss", "Chefe ou ameaça principal"),
            EntryFieldSpec("treasure", "Recompensas e tesouros"),
            EntryFieldSpec("atmosphere", "Atmosfera", hint = "Sons, cheiros, iluminação, sensação...")
        )
        "Cidades" -> listOf(
            EntryFieldSpec("settlement", "Porte do assentamento", listOf("Aldeia", "Vila", "Cidade pequena", "Cidade grande", "Metrópole", "Fortificação", "Acampamento")),
            EntryFieldSpec("population", "População estimada", hint = "Número ou faixa"),
            EntryFieldSpec("government", "Governo", listOf("Monarquia", "Conselho", "Teocracia", "Oligarquia", "República", "Chefia tribal", "Sem governo", "Outro")),
            EntryFieldSpec("economy", "Economia", listOf("Agricultura", "Comércio", "Mineração", "Pesca", "Artesanato", "Magia", "Militar", "Mista")),
            EntryFieldSpec("law", "Leis e ordem", hint = "Leis incomuns, punições, corrupção..."),
            EntryFieldSpec("defense", "Defesa", hint = "Guardas, muralhas, exército, magia..."),
            EntryFieldSpec("districts", "Bairros e distritos", hint = "Centro, mercado, porto, área nobre..."),
            EntryFieldSpec("landmarks", "Pontos de interesse", hint = "Monumentos, templos, tavernas..."),
            EntryFieldSpec("factions", "Facções e organizações"),
            EntryFieldSpec("leader", "Liderança e figuras importantes"),
            EntryFieldSpec("problems", "Conflitos e problemas atuais"),
            EntryFieldSpec("hooks", "Ganchos de aventura"),
            EntryFieldSpec("services", "Serviços disponíveis", hint = "Comércio, hospedagem, cura, transporte...")
        )
        else -> listOf(
            EntryFieldSpec("noteType", "Tipo de anotação", listOf("Ideia", "Pista", "Gancho de aventura", "Regra", "NPC", "Encontro", "Recompensa", "Pendência", "Resumo", "Outro")),
            EntryFieldSpec("priority", "Prioridade", listOf("Baixa", "Normal", "Alta", "Urgente")),
            EntryFieldSpec("visibility", "Visibilidade", listOf("Somente mestre", "Pode ser revelado aos jogadores")),
            EntryFieldSpec("related", "Relacionado a", hint = "NPC, local, personagem, missão...")
        )
    }
}

private val monsterAbilityCodes = listOf("str", "dex", "con", "int", "wis", "cha")
private val monsterAbilityLabels = listOf("FOR", "DES", "CON", "INT", "SAB", "CAR")
private val characterPointBuyCosts = mapOf(8 to 0, 9 to 1, 10 to 2, 11 to 3, 12 to 4, 13 to 5, 14 to 7, 15 to 9)

private fun parseMonsterAbilities(summary: String): Map<String, Int> {
    val aliases = listOf(
        "STR|FOR", "DEX|DES", "CON", "INT", "WIS|SAB", "CHA|CAR"
    )
    return monsterAbilityCodes.mapIndexedNotNull { index, code ->
        Regex("\\b(?:${aliases[index]})\\s+(\\d+)", RegexOption.IGNORE_CASE)
            .find(summary)?.groupValues?.getOrNull(1)?.toIntOrNull()?.let { code to it }
    }.toMap()
}

private fun monsterPointBuySpent(values: Map<String, String>): Int =
    monsterAbilityCodes.sumOf { code ->
        characterPointBuyCosts[values["ability_$code"]?.toIntOrNull() ?: 8] ?: 99
    }

@Composable
private fun EntryEditorDialog(
    category: String, ruleset: String, language: String, existing: SessionEntry?, onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    val context = LocalContext.current
    val catalog by produceState(initialValue = SrdCatalogData(emptyList(), emptyList(), emptyList()), key1 = ruleset, key2 = language) {
        value = withContext(Dispatchers.IO) { SrdCatalog.load(context, ruleset, language) }
    }
    val specs = remember(category, ruleset) { entryFieldSpecs(category, ruleset) }
    var title by remember(existing?.id) { mutableStateOf(existing?.title.orEmpty()) }
    var description by remember(existing?.id) { mutableStateOf(existing?.description.orEmpty()) }
    var attributeMethod by remember(existing?.id, category) {
        mutableStateOf(
            if (category != "Inimigos") "NONE"
            else runCatching {
                JSONObject(existing?.detailsJson ?: "{}").optString("attributeMethod", "ND_GUIDE")
            }.getOrDefault("ND_GUIDE")
        )
    }
    val values = remember(existing?.id, category, ruleset) {
        val map = androidx.compose.runtime.mutableStateMapOf<String, String>()
        val json = runCatching { JSONObject(existing?.detailsJson ?: "{}") }.getOrDefault(JSONObject())
        specs.forEach { map[it.key] = json.optString(it.key, "") }
        if (category == "Inimigos") {
            val importedScores = parseMonsterAbilities(json.optString("abilities", ""))
            monsterAbilityCodes.forEach { code ->
                val initial = if (existing == null && attributeMethod == "POINT_BUY") "8" else "10"
                map["ability_$code"] = json.optString(
                    "ability_$code",
                    (importedScores[code] ?: initial.toInt()).toString()
                )
            }
        }
        map
    }

    fun setManualAbilityMethod(method: String) {
        attributeMethod = method
        values["creature"] = ""
        monsterAbilityCodes.forEach { code ->
            values["ability_$code"] = if (method == "POINT_BUY") "8" else "10"
        }
        values["abilities"] = ""
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Criar $category" else "Editar $category") },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("D&D 5e · $ruleset", color = Gold, style = MaterialTheme.typography.labelMedium)
                OutlinedTextField(
                    title, { title = it }, label = { Text("Nome (livre)") },
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )

                if (category == "Inimigos" && existing == null) {
                    Text("ORIGEM DOS ATRIBUTOS", color = Gold, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = attributeMethod == "POINT_BUY",
                            onClick = { setManualAbilityMethod("POINT_BUY") },
                            label = { Text("27 pontos") }
                        )
                        FilterChip(
                            selected = attributeMethod == "ND_GUIDE",
                            onClick = { setManualAbilityMethod("ND_GUIDE") },
                            label = { Text("Referência por ND") }
                        )
                    }
                    Text(
                        when (attributeMethod) {
                            "CATALOG" -> "Ao selecionar uma criatura do SRD, os seis atributos originais dela serão importados automaticamente."
                            "POINT_BUY" -> "A ficha começa com todos os atributos em 8. Após salvar o inimigo, distribua até 27 pontos, respeitando os custos e o limite 15. Essa é a regra oficial de compra de pontos de personagens, oferecida aqui como método opcional de criação de monstros."
                            else -> "A ficha começa com atributos 10. Após salvar, você poderá ajustá-los livremente. Use o ND e as diretrizes de criação de monstros do D&D $ruleset como referência; essas diretrizes não estabelecem um orçamento de pontos para os seis atributos."
                        },
                        color = Muted, style = MaterialTheme.typography.bodySmall
                    )
                }

                specs.forEach { spec ->
                    if (category == "Inimigos" && spec.key == "abilities") {
                        // Os atributos só são editáveis depois que o inimigo for salvo.
                    } else if (spec.key == "creature") {
                        var expanded by remember(spec.key) { mutableStateOf(false) }
                        val query = values[spec.key].orEmpty()
                        val normalizedQuery = query.trim()
                        val matches = catalog.creatures
                            .filter { creature ->
                                normalizedQuery.isBlank() ||
                                    listOf(creature.name, creature.localizedName.orEmpty(), creature.type, creature.originalType, creature.size, creature.originalSize, creature.challenge)
                                        .any { it.contains(normalizedQuery, ignoreCase = true) }
                            }
                            .sortedWith(
                                compareBy<SrdCreature> {
                                    when {
                                        normalizedQuery.isBlank() -> 2
                                        it.displayName.equals(normalizedQuery, ignoreCase = true) || it.name.equals(normalizedQuery, ignoreCase = true) -> 0
                                        it.displayName.startsWith(normalizedQuery, ignoreCase = true) || it.name.startsWith(normalizedQuery, ignoreCase = true) -> 1
                                        else -> 2
                                    }
                                }.thenBy { it.displayName }
                            )
                        Column(
                            Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedTextField(
                                value = query,
                                onValueChange = {
                                    values[spec.key] = it
                                    expanded = true
                                },
                                label = { Text(spec.label) },
                                placeholder = { Text("Nome, tipo, tamanho ou ND") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                trailingIcon = {
                                    if (query.isNotEmpty()) {
                                        IconButton(onClick = { values[spec.key] = ""; expanded = true }) {
                                            Icon(Icons.Default.Close, contentDescription = "Limpar pesquisa")
                                        }
                                    } else {
                                        Icon(Icons.Default.Search, contentDescription = null)
                                    }
                                }
                            )
                            if (language == "pt-BR") {
                                Text("Nomes e termos localizados quando disponíveis; descrições de ações e características permanecem no inglês original.", color = Muted, style = MaterialTheme.typography.labelSmall)
                            }
                            Text(
                                if (normalizedQuery.isBlank()) "Catálogo SRD $ruleset · ${catalog.creatures.size} criaturas"
                                else "${matches.size} resultado(s) · buscando por nome, tipo, tamanho ou ND",
                                color = Muted,
                                style = MaterialTheme.typography.labelSmall
                            )
                            if (expanded) {
                                if (matches.isEmpty()) {
                                    Text(
                                        "Nenhuma criatura encontrada. Tente outro nome, tipo ou ND.",
                                        color = Muted,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                } else {
                                    Column(
                                        Modifier.fillMaxWidth().heightIn(max = 260.dp)
                                            .verticalScroll(rememberScrollState())
                                            .padding(vertical = 2.dp)
                                    ) {
                                        matches.take(if (normalizedQuery.isBlank()) 8 else 20).forEach { creature ->
                                            Column(
                                                Modifier.fillMaxWidth()
                                                    .clickable {
                                                        values[spec.key] = creature.displayName
                                                        expanded = false
                                                        values["creatureType"] = creature.type
                                                        values["size"] = creature.size
                                                        values["challenge"] = creature.challenge
                                                        values["armorClass"] = creature.armorClass
                                                        values["hitPoints"] = creature.hitPoints
                                                        values["speed"] = creature.speed
                                                        values["abilities"] = creature.abilities
                                                        val scores = parseMonsterAbilities(creature.abilities)
                                                        monsterAbilityCodes.forEach { code ->
                                                            values["ability_$code"] = (scores[code] ?: 10).toString()
                                                        }
                                                        attributeMethod = "CATALOG"
                                                        values["senses"] = creature.senses
                                                        values["resistances"] = creature.resistances
                                                        values["traits"] = creature.traits
                                                        values["actions"] = creature.actions
                                                    }
                                                    .padding(horizontal = 10.dp, vertical = 9.dp)
                                            ) {
                                                Text(creature.displayName, color = Parchment, fontWeight = FontWeight.SemiBold)
                                                Text(
                                                    "${creature.size} · ${creature.type} · ND ${creature.challenge.ifBlank { "—" }}",
                                                    color = Gold,
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                                Text(
                                                    "CA ${creature.armorClass.ifBlank { "—" }} · PV ${creature.hitPoints.ifBlank { "—" }}",
                                                    color = Muted,
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                            }
                                            Divider(color = Muted.copy(alpha = .18f))
                                        }
                                    }
                                }
                            }
                        }
                    } else if (spec.key == "catalogItem") {
                        var expanded by remember(spec.key) { mutableStateOf(false) }
                        val query = values[spec.key].orEmpty()
                        val normalizedQuery = query.trim()
                        val matches = catalog.items
                            .filter { item ->
                                normalizedQuery.isBlank() ||
                                    listOf(item.name, item.localizedName.orEmpty(), item.displayName,
                                        item.category, item.originalCategory, item.rarity)
                                        .any { it.contains(normalizedQuery, ignoreCase = true) }
                            }
                            .sortedWith(
                                compareBy<com.mestrando.app.data.SrdItem> {
                                    when {
                                        normalizedQuery.isBlank() -> 2
                                        it.displayName.equals(normalizedQuery, ignoreCase = true) ||
                                            it.name.equals(normalizedQuery, ignoreCase = true) -> 0
                                        it.displayName.startsWith(normalizedQuery, ignoreCase = true) ||
                                            it.name.startsWith(normalizedQuery, ignoreCase = true) -> 1
                                        else -> 2
                                    }
                                }.thenBy { it.displayName }
                            )
                        if (language == "pt-BR") {
                            Text("Nomes de itens traduzidos quando disponíveis; descrições detalhadas permanecem no inglês original.", color = Muted, style = MaterialTheme.typography.labelSmall)
                        }
                        Column(
                            Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedTextField(
                                value = query,
                                onValueChange = {
                                    values[spec.key] = it
                                    expanded = true
                                },
                                label = { Text(spec.label) },
                                placeholder = { Text("Nome, categoria ou raridade") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                trailingIcon = {
                                    if (query.isNotEmpty()) {
                                        IconButton(onClick = { values[spec.key] = ""; expanded = true }) {
                                            Icon(Icons.Default.Close, contentDescription = "Limpar pesquisa")
                                        }
                                    } else {
                                        Icon(Icons.Default.Search, contentDescription = null)
                                    }
                                }
                            )
                            Text(
                                if (normalizedQuery.isBlank()) "Catálogo SRD $ruleset · ${catalog.items.size} itens"
                                else "${matches.size} resultado(s) · buscando por nome, categoria ou raridade",
                                color = Muted,
                                style = MaterialTheme.typography.labelSmall
                            )
                            if (expanded) {
                                if (matches.isEmpty()) {
                                    Text(
                                        "Nenhum item encontrado. Tente outro nome ou categoria.",
                                        color = Muted,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                } else {
                                    Column(
                                        Modifier.fillMaxWidth().heightIn(max = 260.dp)
                                            .verticalScroll(rememberScrollState())
                                            .padding(vertical = 2.dp)
                                    ) {
                                        matches.take(if (normalizedQuery.isBlank()) 8 else 20).forEach { item ->
                                            Column(
                                                Modifier.fillMaxWidth()
                                                    .clickable {
                                                        values[spec.key] = item.displayName
                                                        expanded = false
                                                        values["rarity"] = item.rarity
                                                        values["properties"] = item.description
                                                        values["attunement"] = item.attunement
                                                        values["value"] = item.cost
                                                        values["weight"] = item.weight
                                                        values["lootType"] = translateItemCategory(item.category, item.rarity)
                                                    }
                                                    .padding(horizontal = 10.dp, vertical = 9.dp)
                                            ) {
                                                Text(item.displayName, color = Parchment, fontWeight = FontWeight.SemiBold)
                                                Text(
                                                    "${item.category} · ${item.rarity}",
                                                    color = Gold,
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                                Text(
                                                    listOfNotNull(
                                                        item.cost.takeIf { it.isNotBlank() },
                                                        item.weight.takeIf { it.isNotBlank() }?.let { "Peso $it" }
                                                    ).joinToString(" · ").ifBlank { "Sem valor ou peso informado" },
                                                    color = Muted,
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                            }
                                            Divider(color = Muted.copy(alpha = .18f))
                                        }
                                    }
                                }
                            }
                        }
                    } else if (spec.options.isEmpty()) {
                        OutlinedTextField(
                            values[spec.key].orEmpty(), { values[spec.key] = it },
                            label = { Text(spec.label) },
                            placeholder = { if (spec.hint.isNotBlank()) Text(spec.hint) },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = if (spec.hint.length > 28) 2 else 1
                        )
                    } else {
                        var expanded by remember(spec.key) { mutableStateOf(false) }
                        Box(Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = values[spec.key].orEmpty(),
                                onValueChange = {},
                                readOnly = true,
                                label = { Text(spec.label) },
                                placeholder = { Text("Selecionar") },
                                trailingIcon = { Icon(Icons.Default.ArrowDropDown, null) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Box(Modifier.matchParentSize().clickable { expanded = true })
                            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                DropdownMenuItem(
                                    text = { Text("Não definido") },
                                    onClick = { values[spec.key] = ""; expanded = false }
                                )
                                spec.options.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option) },
                                        onClick = { values[spec.key] = option; expanded = false }
                                    )
                                }
                            }
                        }
                    }
                }

                if (category == "Inimigos" && existing != null) {
                    Divider(color = Muted.copy(alpha = 0.35f))
                    Text("ATRIBUTOS DO INIMIGO", color = Gold, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Text(
                        when (attributeMethod) {
                            "POINT_BUY" -> "Compra de pontos: orçamento de 27; valores entre 8 e 15. A tabela de custos é a mesma nas regras 2014 e 2024."
                            "CATALOG" -> "Atributos importados do SRD $ruleset. As alterações abaixo afetam somente esta ficha, não o catálogo."
                            else -> "Referência por ND: edição livre. O ND deve ser avaliado pelas diretrizes de criação de monstros da versão $ruleset; não há orçamento oficial de pontos para atributos de monstros."
                        },
                        color = Muted, style = MaterialTheme.typography.bodySmall
                    )
                    if (attributeMethod == "POINT_BUY") {
                        val spent = monsterPointBuySpent(values)
                        val remaining = 27 - spent
                        Text(
                            if (remaining >= 0) "Pontos restantes: $remaining / 27" else "Orçamento excedido em ${-remaining} ponto(s). Reduza algum atributo.",
                            color = if (remaining >= 0) Gold else MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    monsterAbilityCodes.forEachIndexed { index, code ->
                        val score = values["ability_$code"]?.toIntOrNull() ?: 10
                        val pointBuy = attributeMethod == "POINT_BUY"
                        val currentCost = characterPointBuyCosts[score]
                        val nextCost = characterPointBuyCosts[score + 1]
                        val canDecrease = if (pointBuy) score > 8 && currentCost != null else score > 1
                        val canIncrease = if (pointBuy) {
                            score < 15 && currentCost != null && nextCost != null &&
                                monsterPointBuySpent(values) + (nextCost - currentCost) <= 27
                        } else {
                            score < 30
                        }
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(monsterAbilityLabels[index], color = Parchment, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            TextButton(
                                onClick = { values["ability_$code"] = (score - 1).toString() },
                                enabled = canDecrease
                            ) { Text("−") }
                            Text(score.toString(), color = Parchment, fontWeight = FontWeight.Bold)
                            TextButton(
                                onClick = { values["ability_$code"] = (score + 1).toString() },
                                enabled = canIncrease
                            ) { Text("+") }
                        }
                    }
                }

                OutlinedTextField(
                    description, { description = it },
                    label = { Text("Descrição livre / observações") },
                    modifier = Modifier.fillMaxWidth(), minLines = 3
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val json = JSONObject()
                specs.forEach { json.put(it.key, values[it.key].orEmpty()) }
                if (category == "Inimigos") {
                    json.put("attributeMethod", attributeMethod)
                    val summary = monsterAbilityCodes.mapIndexed { index, code ->
                        "${monsterAbilityLabels[index]} ${values["ability_$code"]?.toIntOrNull() ?: 10}"
                    }.joinToString(" · ")
                    json.put("abilities", summary)
                    monsterAbilityCodes.forEach { code ->
                        json.put("ability_$code", values["ability_$code"]?.toIntOrNull() ?: 10)
                    }
                }
                onSave(title.trim(), description.trim(), json.toString())
            }, enabled = title.isNotBlank()) { Text("Salvar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
        containerColor = Panel, titleContentColor = Parchment, textContentColor = Parchment
    )
}

private fun translateCreatureType(value: String): String = when (value.lowercase()) {
    "aberration" -> "Aberração"; "beast" -> "Besta"; "celestial" -> "Celestial"
    "construct" -> "Constructo"; "dragon" -> "Dragão"; "elemental" -> "Elemental"
    "fey" -> "Fada"; "fiend" -> "Ínfero"; "giant" -> "Gigante"
    "humanoid" -> "Humanoide"; "monstrosity" -> "Monstruosidade"; "ooze" -> "Limo"
    "plant" -> "Planta"; "undead" -> "Morto-vivo"; else -> value
}
private fun translateCreatureSize(value: String): String = when (value.lowercase()) {
    "tiny" -> "Miúdo"; "small" -> "Pequeno"; "medium" -> "Médio"
    "large" -> "Grande"; "huge" -> "Enorme"; "gargantuan" -> "Imenso"; else -> value
}
private fun translateItemCategory(category: String, rarity: String): String {
    if (rarity.isNotBlank() && rarity != "Comum") return "Item mágico"
    return when (category.lowercase()) {
        "weapon" -> "Arma"; "armor" -> "Armadura"; "potion" -> "Poção"
        "adventuring gear" -> "Equipamento"; "tools" -> "Equipamento"
        "mounts and vehicles" -> "Equipamento"; "ammunition" -> "Equipamento"
        else -> "Equipamento"
    }
}
private fun translateRarity(value: String): String = when (value.lowercase()) {
    "common" -> "Comum"; "uncommon" -> "Incomum"; "rare" -> "Raro"
    "very rare" -> "Muito raro"; "legendary" -> "Lendário"; "artifact" -> "Artefato"; else -> value
}

private fun detailsSummary(jsonText: String): String {
    val json = runCatching { JSONObject(jsonText) }.getOrDefault(JSONObject())
    return json.keys().asSequence().mapNotNull { key -> json.optString(key).takeIf { it.isNotBlank() } }
        .take(3).toList().joinToString("  ·  ")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun barColors() = TopAppBarDefaults.topAppBarColors(containerColor = Ink,
    titleContentColor = Parchment, navigationIconContentColor = Parchment, actionIconContentColor = Gold)
