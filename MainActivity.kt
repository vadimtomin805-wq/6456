package com.nexus.messenger

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFF0D1018)
private val Surface = Color(0xFF171B27)
private val Surface2 = Color(0xFF202638)
private val Accent = Color(0xFF927CFF)
private val MainText = Color(0xFFF4F3FA)
private val SubText = Color(0xFF9299AE)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NexusApp() }
    }
}

private data class Chat(val id: Int, val name: String, val preview: String, val time: String, val initials: String, val unread: Int = 0)
private data class Message(val text: String, val mine: Boolean, val time: String)

@Composable
private fun NexusApp() {
    var tab by remember { mutableStateOf("Чаты") }
    var search by remember { mutableStateOf("") }
    var openedChat by remember { mutableStateOf<Chat?>(null) }
    var dark by remember { mutableStateOf(true) }
    var accent by remember { mutableStateOf(Accent) }
    val chats = remember {
        mutableStateListOf(
            Chat(1, "Избранное", "Здесь будут ваши сохранённые сообщения", "", "★"),
            Chat(2, "NEXUS Community", "Добро пожаловать в сообщество", "", "N"),
            Chat(3, "Новый чат", "Найдите человека и начните общение", "", "+")
        )
    }
    MaterialTheme(colorScheme = darkScheme(accent)) {
        if (openedChat != null) {
            ChatScreen(chat = openedChat!!, accent = accent, onBack = { openedChat = null })
        } else {
            Scaffold(
                containerColor = Background,
                bottomBar = {
                    NavigationBar(containerColor = Surface, tonalElevation = 0.dp) {
                        val entries = listOf("Чаты", "Сообщества", "Звонки", "Профиль")
                        val icons = listOf(Icons.Default.ChatBubble, Icons.Default.Groups, Icons.Default.Call, Icons.Default.Person)
                        entries.forEachIndexed { i, name ->
                            NavigationBarItem(
                                selected = tab == name,
                                onClick = { tab = name },
                                icon = { Icon(icons[i], contentDescription = name) },
                                label = { Text(name, fontSize = 10.sp) },
                                colors = NavigationBarItemDefaults.colors(selectedIconColor = accent, indicatorColor = accent.copy(alpha = .16f), unselectedIconColor = SubText)
                            )
                        }
                    }
                }
            ) { padding ->
                Column(Modifier.fillMaxSize().padding(padding).background(Background)) {
                    Header(tab)
                    when (tab) {
                        "Чаты" -> {
                            SearchBox(search, { search = it }, accent)
                            Spacer(Modifier.height(14.dp))
                            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("Сообщения", color = MainText, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.weight(1f))
                                Text("＋", color = accent, fontSize = 27.sp, modifier = Modifier.clickable { openedChat = Chat(99, "Новый диалог", "", "", "N") })
                            }
                            Spacer(Modifier.height(8.dp))
                            LazyColumn(contentPadding = PaddingValues(bottom = 18.dp)) {
                                items(chats.filter { it.name.contains(search, true) || it.preview.contains(search, true) }, key = { it.id }) { chat ->
                                    ChatRow(chat, accent) { openedChat = chat }
                                }
                            }
                        }
                        "Сообщества" -> CommunitiesScreen(accent)
                        "Звонки" -> CallsScreen()
                        else -> ProfileScreen(accent, dark, { dark = it }, { accent = it })
                    }
                }
            }
        }
    }
}

@Composable
private fun Header(tab: String) {
    Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 14.dp, top = 18.dp, bottom = 15.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("NEXUS", color = MainText, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.5.sp)
            Text(when (tab) { "Чаты" -> "Ваши разговоры"; "Сообщества" -> "Люди и пространства"; "Звонки" -> "Аудио и видео"; else -> "Ваш аккаунт" }, color = SubText, fontSize = 11.sp)
        }
        IconButton(onClick = {}) { Icon(Icons.Default.QrCode2, "QR", tint = SubText) }
        IconButton(onClick = {}) { Icon(Icons.Default.MoreVert, "Меню", tint = SubText) }
    }
}

@Composable
private fun SearchBox(value: String, onValue: (String) -> Unit, accent: Color) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp).clip(RoundedCornerShape(16.dp)).background(Surface).padding(horizontal = 14.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Search, null, tint = SubText)
        Spacer(Modifier.width(10.dp))
        BasicTextField(value, onValue, modifier = Modifier.weight(1f), singleLine = true, textStyle = androidx.compose.ui.text.TextStyle(color = MainText, fontSize = 14.sp), decorationBox = { inner ->
            if (value.isEmpty()) Text("Поиск сообщений и людей", color = SubText, fontSize = 14.sp)
            inner()
        })
    }
}

@Composable
private fun ChatRow(chat: Chat, accent: Color, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 18.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(54.dp).clip(CircleShape).background(accent.copy(alpha = .17f)), contentAlignment = Alignment.Center) {
            Text(chat.initials, color = accent, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(13.dp))
        Column(Modifier.weight(1f)) {
            Text(chat.name, color = MainText, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Spacer(Modifier.height(4.dp))
            Text(chat.preview, color = SubText, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (chat.unread > 0) Box(Modifier.clip(CircleShape).background(accent).padding(horizontal = 7.dp, vertical = 3.dp)) { Text(chat.unread.toString(), color = Color.White, fontSize = 10.sp) }
    }
    HorizontalDivider(color = Surface2.copy(alpha = .55f), modifier = Modifier.padding(start = 84.dp, end = 18.dp))
}

@Composable
private fun ChatScreen(chat: Chat, accent: Color, onBack: () -> Unit) {
    val messages = remember(chat.id) { mutableStateListOf<Message>() }
    var draft by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().background(Background)) {
        Row(Modifier.fillMaxWidth().background(Surface).padding(horizontal = 8.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Назад", tint = MainText) }
            Column(Modifier.weight(1f)) {
                Text(chat.name, color = MainText, fontWeight = FontWeight.SemiBold)
                Text("Локальный режим · облако ещё не подключено", color = SubText, fontSize = 10.sp)
            }
            IconButton(onClick = {}) { Icon(Icons.Default.Call, "Позвонить", tint = SubText) }
            IconButton(onClick = {}) { Icon(Icons.Default.MoreVert, "Ещё", tint = SubText) }
        }
        if (messages.isEmpty()) {
            Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Box(Modifier.size(66.dp).clip(CircleShape).background(accent.copy(alpha = .15f)), contentAlignment = Alignment.Center) { Icon(Icons.Default.Forum, null, tint = accent, modifier = Modifier.size(30.dp)) }
                Spacer(Modifier.height(12.dp))
                Text("Начните разговор", color = MainText, fontWeight = FontWeight.SemiBold)
                Text("Отправленные здесь сообщения пока хранятся только на экране.", color = SubText, fontSize = 11.sp)
            }
        } else {
            LazyColumn(Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                items(messages) { msg ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (msg.mine) Arrangement.End else Arrangement.Start) {
                        Column(Modifier.widthIn(max = 285.dp).clip(RoundedCornerShape(18.dp)).background(if (msg.mine) accent.copy(alpha = .23f) else Surface).padding(horizontal = 14.dp, vertical = 10.dp)) {
                            Text(msg.text, color = MainText, fontSize = 14.sp)
                            Text(msg.time, color = SubText, fontSize = 9.sp, modifier = Modifier.align(Alignment.End))
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().background(Surface).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = {}) { Icon(Icons.Default.Add, "Вложение", tint = SubText) }
            BasicTextField(draft, { draft = it }, Modifier.weight(1f).clip(RoundedCornerShape(20.dp)).background(Surface2).padding(horizontal = 14.dp, vertical = 12.dp), textStyle = androidx.compose.ui.text.TextStyle(color = MainText, fontSize = 14.sp), decorationBox = { inner ->
                if (draft.isEmpty()) Text("Сообщение", color = SubText, fontSize = 14.sp)
                inner()
            })
            Spacer(Modifier.width(8.dp))
            IconButton(onClick = { if (draft.isNotBlank()) { messages.add(Message(draft.trim(), true, "сейчас")); draft = "" } }) {
                Icon(Icons.Default.Send, "Отправить", tint = accent)
            }
        }
    }
}

@Composable
private fun CommunitiesScreen(accent: Color) {
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        Text("Ваши сообщества", color = MainText, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        CommunityCard("NEXUS Community", "Общее пространство", listOf("# общий", "# новости", "# вопросы", "# творчество"), accent)
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = accent)) { Icon(Icons.Default.Add, null); Spacer(Modifier.width(8.dp)); Text("Создать или найти сообщество") }
        Text("Список демонстрационный. Реальные сообщества появятся после подключения сервера.", color = SubText, fontSize = 11.sp, modifier = Modifier.padding(top = 10.dp))
    }
}

@Composable
private fun CommunityCard(title: String, subtitle: String, channels: List<String>, accent: Color) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Surface).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).clip(RoundedCornerShape(15.dp)).background(accent.copy(alpha = .18f)), contentAlignment = Alignment.Center) { Text("N", color = accent, fontSize = 22.sp, fontWeight = FontWeight.Bold) }
            Spacer(Modifier.width(12.dp))
            Column { Text(title, color = MainText, fontWeight = FontWeight.Bold); Text(subtitle, color = SubText, fontSize = 11.sp) }
        }
        Spacer(Modifier.height(14.dp))
        channels.forEach { channel -> Text(channel, color = SubText, fontSize = 13.sp, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(9.dp)).clickable { }.padding(vertical = 9.dp, horizontal = 10.dp)) }
    }
}

@Composable
private fun CallsScreen() {
    Column(Modifier.fillMaxSize().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(Icons.Default.Call, null, tint = Accent, modifier = Modifier.size(44.dp))
        Spacer(Modifier.height(14.dp))
        Text("Звонки NEXUS", color = MainText, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Text("История и аудио-/видеозвонки появятся после подключения серверной части и WebRTC.", color = SubText, fontSize = 12.sp)
    }
}

@Composable
private fun ProfileScreen(accent: Color, dark: Boolean, onDark: (Boolean) -> Unit, onAccent: (Color) -> Unit) {
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("Профиль", color = MainText, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(62.dp).clip(CircleShape).background(accent.copy(alpha = .2f)), contentAlignment = Alignment.Center) { Text("N", color = accent, fontSize = 26.sp, fontWeight = FontWeight.Bold) }
            Spacer(Modifier.width(14.dp))
            Column { Text("Аккаунт не подключён", color = MainText, fontWeight = FontWeight.SemiBold); Text("Регистрация появится после настройки Supabase", color = SubText, fontSize = 11.sp) }
        }
        Spacer(Modifier.height(25.dp))
        Text("Внешний вид", color = MainText, fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Text("Тёмная тема", color = MainText); Text("Оформление приложения", color = SubText, fontSize = 11.sp) }
            Switch(checked = dark, onCheckedChange = onDark)
        }
        Text("Акцентный цвет", color = SubText, fontSize = 12.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.padding(top = 12.dp)) {
            listOf(Accent, Color(0xFF399BFF), Color(0xFFFF765E), Color(0xFF37B98B)).forEach { c ->
                Box(Modifier.size(36.dp).clip(CircleShape).background(c).clickable { onAccent(c) }, contentAlignment = Alignment.Center) { if (accent == c) Icon(Icons.Default.Check, null, tint = Color.White) }
            }
        }
        Spacer(Modifier.height(22.dp))
        HorizontalDivider(color = Surface2)
        ProfileOption("Безопасность и устройства", Icons.Default.Security)
        ProfileOption("Уведомления", Icons.Default.Notifications)
        ProfileOption("О NEXUS", Icons.Default.Info)
        Spacer(Modifier.height(12.dp))
        Text("NEXUS · 0.2.0 · интерфейсный этап", color = SubText, fontSize = 10.sp)
    }
}

@Composable
private fun ProfileOption(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(Modifier.fillMaxWidth().clickable { }.padding(vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = SubText)
        Spacer(Modifier.width(13.dp))
        Text(title, color = MainText, fontSize = 14.sp)
        Spacer(Modifier.weight(1f))
        Icon(Icons.Default.ChevronRight, null, tint = SubText)
    }
}

private fun darkScheme(accent: Color) = darkColorScheme(primary = accent, onPrimary = Color.White, background = Background, surface = Surface, onSurface = MainText)
