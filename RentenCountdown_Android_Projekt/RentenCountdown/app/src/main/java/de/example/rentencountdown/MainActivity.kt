package de.example.rentencountdown

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val retirementDate = LocalDate.of(2028, 8, 1)
private val germanDate = DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.GERMANY)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RentenCountdownApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RentenCountdownApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("settings", 0) }
    var vacationText by remember { mutableStateOf(prefs.getInt("vacation", 0).toString()) }
    var vacationSaved by remember { mutableIntStateOf(prefs.getInt("vacation", 0)) }
    var assumptionDay by remember { mutableStateOf(prefs.getBoolean("assumption", true)) }
    var message by remember { mutableStateOf("") }

    val today = LocalDate.now()
    val days = remember(today, assumptionDay) {
        countWorkdays(today, retirementDate, assumptionDay)
    }
    val netDays = (days - vacationSaved).coerceAtLeast(0)
    val progressTotal = countWorkdays(LocalDate.of(2026, 1, 1), retirementDate, assumptionDay)
    val remainingRatio = if (progressTotal > 0) netDays.toFloat() / progressTotal else 0f

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Color(0xFF17445B),
            secondary = Color(0xFFE0A84B),
            background = Color(0xFFF3F6F8),
            surface = Color.White
        )
    ) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text("Renten-Countdown", fontWeight = FontWeight.Bold) }
                )
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF17445B)),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("NOCH BIS ZUR RENTE", color = Color(0xFFD8E7EF), fontSize = 13.sp, letterSpacing = 1.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(netDays.toString(), color = Color.White, fontSize = 58.sp, fontWeight = FontWeight.ExtraBold)
                        Text("Netto-Arbeitstage", color = Color.White, fontSize = 18.sp)
                        Spacer(Modifier.height(18.dp))
                        HorizontalDivider(color = Color(0x557FA0B2))
                        Spacer(Modifier.height(14.dp))
                        Text("Dein Rentenbeginn", color = Color(0xFFD8E7EF), fontSize = 13.sp)
                        Text("01. August 2028", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text("Letzter möglicher Arbeitstag: 31.07.2028", color = Color(0xFFD8E7EF), fontSize = 12.sp)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard("Arbeitstage\nohne Urlaub", days.toString(), Modifier.weight(1f), Icons.Default.EventAvailable)
                    StatCard("Abgezogener\nResturlaub", vacationSaved.toString(), Modifier.weight(1f), Icons.Default.Savings)
                }

                Card(shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Dein Resturlaub", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Trage hier die Urlaubstage ein, die du ab heute noch nehmen kannst. Sie werden einmalig vom Countdown abgezogen – nicht automatisch jedes Jahr erneut.")
                        OutlinedTextField(
                            value = vacationText,
                            onValueChange = { input -> vacationText = input.filter { it.isDigit() }.take(3) },
                            label = { Text("Verbleibende Urlaubstage") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                val value = vacationText.toIntOrNull()
                                if (value != null && value in 0..365) {
                                    vacationSaved = value
                                    prefs.edit().putInt("vacation", value).apply()
                                    message = "Resturlaub gespeichert."
                                } else {
                                    message = "Bitte eine Zahl zwischen 0 und 365 eingeben."
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Resturlaub speichern") }
                        if (message.isNotBlank()) Text(message, color = MaterialTheme.colorScheme.primary, fontSize = 13.sp)
                    }
                }

                Card(shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Feiertage & Berechnung", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("✓ Montag bis Freitag als Arbeitstage")
                        Text("✓ Gesetzliche Feiertage in ganz Deutschland")
                        Text("✓ Zusätzliche Feiertage in Bayern: Heilige Drei Könige, Fronleichnam und Allerheiligen")
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Mariä Himmelfahrt (15. August)", fontWeight = FontWeight.Medium)
                                Text("Gilt in Bayern nur in bestimmten Gemeinden.", fontSize = 12.sp, color = Color.Gray)
                            }
                            Switch(
                                checked = assumptionDay,
                                onCheckedChange = {
                                    assumptionDay = it
                                    prefs.edit().putBoolean("assumption", it).apply()
                                }
                            )
                        }
                        HorizontalDivider()
                        Text("Berechnungszeitraum: ${today.format(germanDate)} bis 31.07.2028")
                        Text("Der Zähler aktualisiert sich automatisch beim Öffnen der App.")
                    }
                }

                Text(
                    "Hinweis: Die App zählt heutige und künftige Werktage bis einschließlich 31.07.2028. Urlaub wird als von dir eingegebene Gesamtzahl abgezogen. Individuelle betriebliche Schließtage oder zusätzliche freie Tage sind nicht enthalten.",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Card(modifier = modifier, shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(icon, contentDescription = null, tint = Color(0xFF17445B))
            Text(value, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF17445B))
            Text(label, fontSize = 12.sp, color = Color.DarkGray)
        }
    }
}

private fun countWorkdays(start: LocalDate, endExclusive: LocalDate, includeAssumptionDay: Boolean): Int {
    if (!start.isBefore(endExclusive)) return 0
    var date = start
    var count = 0
    while (date.isBefore(endExclusive)) {
        if (date.dayOfWeek != DayOfWeek.SATURDAY &&
            date.dayOfWeek != DayOfWeek.SUNDAY &&
            !holidays(date.year, includeAssumptionDay).contains(date)
        ) {
            count++
        }
        date = date.plusDays(1)
    }
    return count
}

private fun holidays(year: Int, includeAssumptionDay: Boolean): Set<LocalDate> {
    val easter = easterSunday(year)
    val dates = mutableSetOf(
        LocalDate.of(year, 1, 1),       // Neujahr
        LocalDate.of(year, 5, 1),       // Tag der Arbeit
        LocalDate.of(year, 10, 3),      // Deutsche Einheit
        LocalDate.of(year, 12, 25),     // 1. Weihnachtstag
        LocalDate.of(year, 12, 26),     // 2. Weihnachtstag
        LocalDate.of(year, 1, 6),       // Heilige Drei Könige (Bayern)
        LocalDate.of(year, 11, 1),      // Allerheiligen (Bayern)
        easter.minusDays(2),            // Karfreitag
        easter.plusDays(1),             // Ostermontag
        easter.plusDays(39),            // Christi Himmelfahrt
        easter.plusDays(50),            // Pfingstmontag
        easter.plusDays(60)             // Fronleichnam (Bayern)
    )
    if (includeAssumptionDay) dates.add(LocalDate.of(year, 8, 15))
    return dates
}

// Gregorian computus: calculates Easter Sunday for the given year.
private fun easterSunday(year: Int): LocalDate {
    val a = year % 19
    val b = year / 100
    val c = year % 100
    val d = b / 4
    val e = b % 4
    val f = (b + 8) / 25
    val g = (b - f + 1) / 3
    val h = (19 * a + b - d - g + 15) % 30
    val i = c / 4
    val k = c % 4
    val l = (32 + 2 * e + 2 * i - h - k) % 7
    val m = (a + 11 * h + 22 * l) / 451
    val month = (h + l - 7 * m + 114) / 31
    val day = ((h + l - 7 * m + 114) % 31) + 1
    return LocalDate.of(year, month, day)
}
