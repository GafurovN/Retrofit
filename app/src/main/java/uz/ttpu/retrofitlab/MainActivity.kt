package uz.ttpu.retrofitlab

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { Surface(Modifier.fillMaxSize()) { UsersScreen() } } }
    }
}

@Composable
fun UsersScreen(vm: UsersViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val users by vm.users.collectAsStateWithLifecycle()
    val detail by vm.detail.collectAsStateWithLifecycle()
    val detailError by vm.detailError.collectAsStateWithLifecycle()
    val attempts by vm.attempts.collectAsStateWithLifecycle()
    val detailBusy by vm.detailBusy.collectAsStateWithLifecycle()
    val settings = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        vm.allowRecovery()
    }
    LaunchedEffect(Unit) { vm.load() }
    Column(Modifier.fillMaxSize().systemBarsPadding().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("GitHub users", style = MaterialTheme.typography.headlineMedium)
        Text("Retrofit lab · 5 users per request", style = MaterialTheme.typography.bodyMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = vm::refresh, enabled = state is UiState.Success && !detailBusy && detailError == null) { Text("Refresh") }
            if (BuildConfig.DEBUG) OutlinedButton(onClick = { vm.select("no-such-login-xyz") }, enabled = state is UiState.Success && !detailBusy && attempts < 3) { Text("Test 404") }
        }
        when (val current = state) {
            UiState.Loading -> Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            is UiState.Error -> ErrorPanel(current.message, attempts, vm::retry) { settings.launch(Intent(Settings.ACTION_WIFI_SETTINGS)) }
            is UiState.Success -> {
                LazyColumn(Modifier.weight(1f, fill = false), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(users, key = { it.id }) { user ->
                        Card(Modifier.fillMaxWidth(), onClick = { vm.select(user.login) }, enabled = !detailBusy && attempts < 3) {
                            Column(Modifier.padding(16.dp)) {
                                Text(user.login, style = MaterialTheme.typography.titleMedium)
                                if (detail?.login == user.login) {
                                    Text("ID: ${detail?.id}")
                                    Text("Avatar URL: ${detail?.avatarUrl ?: "null"}", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
                if (detailBusy) CircularProgressIndicator(Modifier.size(28.dp))
                detailError?.let { message -> ErrorPanel(message, attempts, vm::retry) { settings.launch(Intent(Settings.ACTION_WIFI_SETTINGS)) } }
            }
        }
    }
}

@Composable
private fun ErrorPanel(message: String, attempts: Int, retry: () -> Unit, wifi: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(message, color = MaterialTheme.colorScheme.error)
        Text("Failed attempts: $attempts / 3")
        if (attempts < 3) Button(onClick = retry) { Text("Retry") }
        else Button(onClick = wifi) { Text("Open Wi-Fi settings") }
    }
}
