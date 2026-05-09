package com.efficio.classflow

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.lifecycle.*
import androidx.navigation.*
import androidx.navigation.compose.*
import com.efficio.classflow.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate

val MatteBlack = Color(0xFF121212)
val Ivory = Color(0xFFFFFFF0)

data class Teacher(
    val name: String, val desig: String, val qual: String,
    val email: String, val interest: String, val vidwan: String,
    val initials: String, val color: Long
)

class MainViewModel(private val repo: ScheduleRepository) : ViewModel() {
    private val _today = MutableStateFlow<List<ScheduleEntity>>(emptyList())
    val today: StateFlow<List<ScheduleEntity>> = _today
    private val _weekly = MutableStateFlow<List<ScheduleEntity>>(emptyList())
    val weekly: StateFlow<List<ScheduleEntity>> = _weekly
    init {
        viewModelScope.launch { repo.prefillDatabase() }
        refresh()
    }
    fun refresh() {
        val currentDay = LocalDate.now().dayOfWeek.name
        viewModelScope.launch { repo.getTodaysSchedule(currentDay).collect { _today.value = it } }
        viewModelScope.launch { repo.getAllSchedules().collect { _weekly.value = it } }
    }
}

class MainViewModelFactory(private val repo: ScheduleRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T = MainViewModel(repo) as T
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = ClassFlowDatabase.getDatabase(this)
        val repo = ScheduleRepository(db.scheduleDao())
        val vm = ViewModelProvider(this, MainViewModelFactory(repo))[MainViewModel::class.java]
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Ivory, background = MatteBlack)) {
                val navController = rememberNavController()
                Scaffold(bottomBar = { BottomNav(navController) }) { p ->
                    Box(modifier = Modifier.padding(p)) {
                        NavHost(navController, startDestination = "home") {
                            composable("home") { HomeTab(vm) }
                            composable("weekly") { WeeklyTab(vm) }
                            composable("faculty") { FacultyTab() }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BottomNav(navController: NavController) {
    NavigationBar(containerColor = Color(0xFF1A1A1A)) {
        val items = listOf("home" to Icons.Default.Home, "weekly" to Icons.Default.DateRange, "faculty" to Icons.Default.Person)
        items.forEach { (route, icon) ->
            NavigationBarItem(icon = { Icon(icon, null) }, selected = false, onClick = { navController.navigate(route) })
        }
    }
}

@Composable
fun FacultyTab() {
    val ctx = LocalContext.current
    val faculty = listOf(
        Teacher("Dr. Milap Sharma", "Assistant Professor", "Ph.D., M.Tech.", "milapsharma25@gmail.com", "CAD, Sensors", "682368", "MS", 0xFF7B1FA2),
        Teacher("Mrs. Ankita Jiwan", "Assistant Professor", "M.Tech.", "jiwan.soloman.ankita@gmail.com", "OOP, Python", "682850", "AJ", 0xFF1976D2),
        Teacher("Dr. Divya Garg", "Assistant Professor", "Ph.D.", "divya29garg@gmail.com", "AI, HCI", "682325", "DG", 0xFFD32F2F)
    )
    Column(modifier = Modifier.fillMaxSize().background(MatteBlack)) {
        Text("Faculty Profiles", color = Ivory, modifier = Modifier.padding(24.dp), fontWeight = FontWeight.Bold)
        Surface(modifier = Modifier.fillMaxSize(), shape = RoundedCornerShape(topStart = 32.dp), color = Ivory) {
            LazyColumn(contentPadding = PaddingValues(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items(faculty) { t ->
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9))) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(48.dp).background(Color(t.color), CircleShape), Alignment.Center) { Text(t.initials, color = Ivory) }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(t.name, fontWeight = FontWeight.Bold, color = MatteBlack)
                                    Text("Designation: ${t.desig}", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                }
                                IconButton(onClick = { ctx.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${t.email}"))) }) {
                                    Icon(Icons.Default.Email, null, tint = Color(t.color))
                                }
                            }
                            Divider(Modifier.padding(vertical = 12.dp))
                            Text("QUALIFICATION: ${t.qual}", color = MatteBlack, style = MaterialTheme.typography.bodySmall)
                            Text("AREA OF INTEREST: ${t.interest}", color = MatteBlack, style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(8.dp))
                            Surface(color = Color(t.color).copy(0.1f), shape = RoundedCornerShape(4.dp)) {
                                Text("VIDWAN ID: ${t.vidwan}", modifier = Modifier.padding(4.dp), color = Color(t.color), style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HomeTab(vm: MainViewModel) {
    val items by vm.today.collectAsState()
    Column(modifier = Modifier.fillMaxSize().background(MatteBlack)) {
        Text("Today's Schedule", color = Ivory, modifier = Modifier.padding(24.dp), fontWeight = FontWeight.Bold)
        Surface(modifier = Modifier.fillMaxSize(), shape = RoundedCornerShape(topStart = 32.dp), color = Ivory) {
            LazyColumn(contentPadding = PaddingValues(24.dp)) {
                items(items) { t ->
                    Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), colors = CardDefaults.cardColors(containerColor = Color(t.hexColor).copy(0.1f))) {
                        Text("${t.startTime} - ${t.subjectName}", modifier = Modifier.padding(16.dp), color = MatteBlack)
                    }
                }
            }
        }
    }
}

@Composable
fun WeeklyTab(vm: MainViewModel) {
    val items by vm.weekly.collectAsState()
    val grouped = items.groupBy { it.dayOfWeek }
    Column(modifier = Modifier.fillMaxSize().background(MatteBlack)) {
        Text("Full Week", color = Ivory, modifier = Modifier.padding(24.dp), fontWeight = FontWeight.Bold)
        Surface(modifier = Modifier.fillMaxSize(), shape = RoundedCornerShape(topStart = 32.dp), color = Ivory) {
            LazyColumn(contentPadding = PaddingValues(24.dp)) {
                grouped.forEach { (day, list) ->
                    item { Text(day, fontWeight = FontWeight.Black, color = Color(0xFF1976D2), modifier = Modifier.padding(vertical = 8.dp)) }
                    items(list) { Text("${it.startTime} - ${it.subjectName}", color = MatteBlack) }
                }
            }
        }
    }
}