package com.example.civica.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.civica.R
import com.example.civica.ui.theme.CivicaGreen
import com.example.civica.ui.theme.CivicaTheme
import java.text.SimpleDateFormat
import java.util.*

data class Movement(val date: String, val station: String, val amount: String)

@Composable
fun DashboardScreen(onLogout: () -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var balance by remember { mutableIntStateOf(12500) }
    val movements = remember { mutableStateListOf(
        Movement("14/03/2026", "San Antonio", "$3.210"),
        Movement("14/03/2026", "Poblado", "$3.210"),
        Movement("13/03/2026", "Acevedo", "$3.210")
    ) }

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.CreditCard, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_civica)) },
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.School, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_benefits)) },
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Notifications, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_notifications)) },
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Person, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_profile)) },
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 }
                )
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (selectedTab) {
                0 -> CivicaModule(balance, { balance = it }, movements)
                1 -> BenefitsModule()
                2 -> NotificationsModule()
                3 -> ProfileModule(onLogout)
            }
        }
    }
}

@Composable
fun CivicaModule(balance: Int, onBalanceChange: (Int) -> Unit, movements: MutableList<Movement>) {
    Column(modifier = Modifier.padding(16.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CivicaGreen)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(stringResource(R.string.dashboard_balance), color = Color.White)
                val formattedBalance = String.format(Locale("es", "CO"), "%,d", balance).replace(',', '.')
                Text("$" + formattedBalance, fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White)
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onBalanceChange(balance + 20000) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = CivicaGreen)
                    ) {
                        Text(stringResource(R.string.dashboard_recharge))
                    }
                    
                    Button(
                        onClick = { 
                            if (balance >= 3210) {
                                onBalanceChange(balance - 3210)
                                val date = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
                                movements.add(0, Movement(date, "Estación Parque Berrio", "$3.210"))
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f), contentColor = Color.White)
                    ) {
                        Text(stringResource(R.string.dashboard_simulate_travel), fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text(stringResource(R.string.dashboard_movements), fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn {
            items(movements) { move ->
                ListItem(
                    headlineContent = { Text(move.station) },
                    supportingContent = { Text(move.date) },
                    trailingContent = { Text("- " + move.amount, color = Color.Red) },
                    leadingContent = { Icon(Icons.Default.DirectionsTransit, contentDescription = null) }
                )
            }
        }
    }
}

@Composable
fun BenefitsModule() {
    Column(modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState())) {
        Text(stringResource(R.string.benefits_title), fontWeight = FontWeight.Bold, fontSize = 22.sp)
        Text(stringResource(R.string.benefits_subtitle), color = Color.Gray)
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(stringResource(R.string.benefits_profile_check), fontWeight = FontWeight.Bold)
                ConditionRow(stringResource(R.string.benefits_condition_stratum), true)
                ConditionRow(stringResource(R.string.benefits_condition_age), true)
                ConditionRow(stringResource(R.string.benefits_condition_edu), false)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        
        Text("Tus Beneficios Activos", fontWeight = FontWeight.Bold)
        ListItem(headlineContent = { Text(stringResource(R.string.benefits_list_transport)) }, leadingContent = { Icon(Icons.Default.Check, tint = CivicaGreen, contentDescription = null) })
        ListItem(headlineContent = { Text(stringResource(R.string.benefits_list_spaces)) }, leadingContent = { Icon(Icons.Default.Check, tint = CivicaGreen, contentDescription = null) })
    }
}

@Composable
fun ProfileModule(onLogout: () -> Unit) {
    var isCardActive by remember { mutableStateOf(false) }
    var cardColor by remember { mutableStateOf(CivicaGreen) }

    Column(modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState())) {
        Text(stringResource(R.string.profile_title), fontWeight = FontWeight.Bold, fontSize = 22.sp)
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CreditCard, contentDescription = null, tint = cardColor, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(stringResource(R.string.profile_card_type), fontWeight = FontWeight.Bold)
                        Text("Cívica Estudiantil Personalizada")
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                val statusText = if(isCardActive) stringResource(R.string.profile_status_active) else stringResource(R.string.profile_status_inactive)
                Text(stringResource(R.string.profile_card_status) + ": " + statusText)
                
                if (!isCardActive) {
                    Button(
                        onClick = { isCardActive = true },
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Text(stringResource(R.string.profile_activate_btn))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        
        Text(stringResource(R.string.profile_personalization), fontWeight = FontWeight.Bold)
        Row(modifier = Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val colors = listOf(CivicaGreen, Color.Blue, Color.DarkGray)
            colors.forEach { color ->
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = androidx.compose.foundation.shape.CircleShape,
                    color = color,
                    onClick = { cardColor = color },
                    border = if (cardColor == color) androidx.compose.foundation.BorderStroke(2.dp, Color.Black) else null
                ) {}
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = { /* Simulated update */ }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.profile_update))
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = { /* Simulated delete */ },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
        ) {
            Text(stringResource(R.string.profile_delete_account))
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Botón de Cerrar Sesión
        Button(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
        ) {
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Cerrar Sesión")
        }
    }
}

@Composable
fun ConditionRow(text: String, isMet: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
        Icon(
            if (isMet) Icons.Default.CheckCircle else Icons.Default.Cancel,
            contentDescription = null,
            tint = if (isMet) CivicaGreen else Color.Red,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text, fontSize = 14.sp)
    }
}

@Composable
fun NotificationsModule() {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(stringResource(R.string.notif_title), fontWeight = FontWeight.Bold, fontSize = 22.sp)
        Spacer(modifier = Modifier.height(16.dp))

        ListItem(
            headlineContent = { Text(stringResource(R.string.notif_low_balance)) },
            supportingContent = { Text(stringResource(R.string.notif_low_balance_desc)) },
            leadingContent = { Icon(Icons.Default.Warning, tint = Color(0xFFFFA500), contentDescription = null) }
        )
        HorizontalDivider()
        ListItem(
            headlineContent = { Text(stringResource(R.string.notif_new_benefit)) },
            supportingContent = { Text(stringResource(R.string.notif_new_benefit_desc)) },
            leadingContent = { Icon(Icons.Default.CardGiftcard, tint = CivicaGreen, contentDescription = null) }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DashboardScreenPreview() {
    CivicaTheme {
        DashboardScreen(onLogout = {})
    }
}
