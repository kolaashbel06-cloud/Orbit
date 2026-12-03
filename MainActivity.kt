package com.elan.app

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.elan.app.auth.OAuth
import com.elan.app.data.ElanStore
import com.elan.app.notifications.ReminderScheduler
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds
import androidx.compose.ui.viewinterop.AndroidView
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Ink = Color(0xFF08111F)
private val Panel = Color(0xFF111E30)
private val Mint = Color(0xFF35C6A0)
private val Gold = Color(0xFFFFB642)
private val Muted = Color(0xFF9BA9BB)
private val Paper = Color(0xFFF4F7FA)

class MainActivity : ComponentActivity() {
    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) {}
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MobileAds.initialize(this) {}
        ReminderScheduler.schedule(this)
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent { ElanApp(intent?.data) }
    }
}

@Composable
fun ElanApp(deepLink: Uri?) {
    val context = LocalContext.current
    val store = remember { ElanStore(context) }
    var name by remember { mutableStateOf(store.displayName()) }
    var selectedTab by remember { mutableStateOf(0) }
    var checked by remember { mutableStateOf(store.completed()) }
    var toast by remember { mutableStateOf("") }
    var showSetup by remember { mutableStateOf(name.isBlank()) }
    val progress = checked.size.toFloat() / store.habits.size
    val dateLabel = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.FRENCH))

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Mint, secondary = Gold, background = Ink, surface = Panel,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Surface(modifier = Modifier.fillMaxSize(), color = Ink) {
            if (showSetup) {
                SetupScreen(name, { name = it }, {
                    store.setDisplayName(name)
                    showSetup = false
                })
            } else {
                Scaffold(
                    containerColor = Ink,
                    bottomBar = {
                        NavigationBar(containerColor = Panel, contentColor = Color.White) {
                            NavigationBarItem(selectedTab == 0, { selectedTab = 0 }, icon = { Icon(Icons.Default.Today, null) }, label = { Text("Aujourd'hui") })
                            NavigationBarItem(selectedTab == 1, { selectedTab = 1 }, icon = { Icon(Icons.Default.Insights, null) }, label = { Text("Progrès") })
                            NavigationBarItem(selectedTab == 2, { selectedTab = 2 }, icon = { Icon(Icons.Default.Person, null) }, label = { Text("Profil") })
                        }
                    }
                ) { padding ->
                    when (selectedTab) {
                        0 -> HomeScreen(name, dateLabel, store, checked, progress, { id, value ->
                            store.setCompleted(id, value)
                            checked = store.completed()
                        }, Modifier.padding(padding))
                        1 -> ProgressScreen(store, checked, Modifier.padding(padding))
                        else -> ProfileScreen(name, { name = it; store.setDisplayName(it) }, store, toast = { toast = it }, modifier = Modifier.padding(padding))
                    }
                }
            }
        }
    }
}

@Composable
fun SetupScreen(name: String, onName: (String) -> Unit, onContinue: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Ink).padding(26.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("ÉLAN", color = Mint, fontSize = 34.sp, fontWeight = FontWeight.Black, letterSpacing = 5.sp)
        Spacer(Modifier.height(12.dp))
        Text("Chaque jour te rapproche de ta meilleure version.", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(28.dp))
        OutlinedTextField(value = name, onValueChange = onName, label = { Text("Comment tu t'appelles ?") }, singleLine = true)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onContinue, enabled = name.isNotBlank(), colors = ButtonDefaults.buttonColors(containerColor = Mint)) { Text("Commencer", color = Ink) }
        Spacer(Modifier.height(28.dp))
        Text("Tu pourras connecter ton compte Google ou Discord depuis ton profil après la configuration.", color = Muted, fontSize = 12.sp)
    }
}

@Composable
fun HomeScreen(name: String, date: String, store: ElanStore, checked: Set<String>, progress: Float, onCheck: (String, Boolean) -> Unit, modifier: Modifier = Modifier) {
    LazyColumn(modifier.fillMaxSize().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp), contentPadding = PaddingValues(top = 24.dp, bottom = 24.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("BONJOUR, ${name.uppercase()}", color = Mint, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Text("Construis ton élan.", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                    Text(date.replaceFirstChar { it.uppercase() }, color = Muted, fontSize = 13.sp)
                }
                Box(Modifier.size(46.dp).clip(CircleShape).background(Panel), contentAlignment = Alignment.Center) {
                    Text("É", color = Gold, fontSize = 26.sp, fontWeight = FontWeight.Black)
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("TA ROUTINE DU JOUR", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            Text("${checked.size} / ${store.habits.size} habitudes", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        }
                        Text("${(progress * 100).toInt()}%", color = Mint, fontSize = 25.sp, fontWeight = FontWeight.Black)
                    }
                    Spacer(Modifier.height(14.dp))
                    LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(9.dp).clip(CircleShape), color = Mint, trackColor = Color(0xFF29384A))
                    Spacer(Modifier.height(8.dp))
                    Text(if (progress >= 1f) "Routine terminée. Bravo !" else "Chaque petite action compte.", color = Muted, fontSize = 12.sp)
                }
            }
        }
        item { Text("TES HABITUDES", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp) }
        items(store.habits) { habit ->
            val done = habit.id in checked
            Card(colors = CardDefaults.cardColors(containerColor = if (done) Color(0xFF12372F) else Panel), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().clickable { onCheck(habit.id, !done) }) {
                Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = done, onCheckedChange = { onCheck(habit.id, it) }, colors = CheckboxDefaults.colors(checkedColor = Mint, uncheckedColor = Muted))
                    Column(Modifier.weight(1f)) {
                        Text(habit.title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text("${habit.category} • ${habit.minutes} min", color = Muted, fontSize = 11.sp)
                    }
                    if (done) Icon(Icons.Default.CheckCircle, null, tint = Mint)
                }
            }
        }
        item { AdBanner() }
        item { Text("Rappelle-toi : la constance compte davantage que la perfection.", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(vertical = 8.dp)) }
    }
}

@Composable
fun ProgressScreen(store: ElanStore, checked: Set<String>, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Tes progrès", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.padding(20.dp)) {
                Text("AUJOURD'HUI", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text("${checked.size}/${store.habits.size}", color = Mint, fontSize = 38.sp, fontWeight = FontWeight.Black)
                Text("habitudes accomplies", color = Muted)
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
            Row(Modifier.fillMaxWidth().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocalFireDepartment, null, tint = Gold, modifier = Modifier.size(34.dp))
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("${store.streak()} jour(s)", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    Text("Série actuelle (journées avec activité)", color = Muted, fontSize = 12.sp)
                }
            }
        }
        Text("La progression se construit sur la durée. Reviens chaque jour pour alimenter ton historique.", color = Muted)
        AdBanner()
    }
}

@Composable
fun ProfileScreen(name: String, onName: (String) -> Unit, store: ElanStore, toast: (String) -> Unit, modifier: Modifier = Modifier) {
    var reminder by remember { mutableStateOf(store.reminderEnabled()) }
    var editName by remember { mutableStateOf(name) }
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Ton profil", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(value = editName, onValueChange = { editName = it }, label = { Text("Prénom") }, singleLine = true)
        Button(onClick = { onName(editName); toast("Profil mis à jour") }, colors = ButtonDefaults.buttonColors(containerColor = Mint)) { Text("Enregistrer", color = Ink) }
        Divider(color = Color(0xFF344255))
        Text("COMPTE", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        val context = LocalContext.current
        OutlinedButton(onClick = { try { OAuth.start(context, "google") } catch (e: Exception) { toast(e.message ?: "Configuration manquante") } }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.AccountCircle, null); Spacer(Modifier.width(8.dp)); Text("Continuer avec Google") }
        OutlinedButton(onClick = { try { OAuth.start(context, "discord") } catch (e: Exception) { toast(e.message ?: "Configuration manquante") } }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Chat, null); Spacer(Modifier.width(8.dp)); Text("Continuer avec Discord") }
        Divider(color = Color(0xFF344255))
        val contextForReminder = LocalContext.current
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Rappels quotidiens", color = Color.White, fontWeight = FontWeight.SemiBold)
                Text("Un rappel doux pour garder le rythme", color = Muted, fontSize = 12.sp)
            }
            Switch(checked = reminder, onCheckedChange = {
                reminder = it
                store.setReminderEnabled(it)
                if (it) ReminderScheduler.schedule(contextForReminder) else ReminderScheduler.cancel(contextForReminder)
            })
        }
        Text("Confidentialité : tes habitudes sont enregistrées localement sur cet appareil dans cette version.", color = Muted, fontSize = 12.sp)
        Text("Élan 1.0.0 • Construis ton élan, un jour à la fois.", color = Muted, fontSize = 11.sp)
        AdBanner()
    }
}

@Composable
fun AdBanner() {
    AndroidView(
        modifier = Modifier.fillMaxWidth().height(55.dp),
        factory = { context ->
            AdView(context).apply {
                setAdSize(AdSize.BANNER)
                // Google demo banner unit ID. Replace with your own AdMob unit before release.
                adUnitId = BuildConfig.ADMOB_BANNER_ID
                loadAd(AdRequest.Builder().build())
            }
        }
    )
}
