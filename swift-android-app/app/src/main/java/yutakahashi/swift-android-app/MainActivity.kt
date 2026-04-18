package yutakahashi.swift_android_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.swift.swiftkit.core.SwiftArena
import yutakahashi.LogicLib.APIHandler
import yutakahashi.LogicLib.Encoder
import yutakahashi.swift_android_app.ui.theme.SwiftandroidtestappTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SwiftandroidtestappTheme {
                DemoScreen()
            }
        }
    }
}

/**
 * Calls Swift's async throws APIHandler.get() via the synchronous jextract bridge.
 * Throws [Exception] if Swift returns nil (error or timeout).
 */
private suspend fun swiftGet(url: String): String = withContext(Dispatchers.IO) {
    val arena = SwiftArena.ofAuto()
    val handler = APIHandler.init(arena)
    try {
        // Swift's 'async throws' method is exported as returning CompletableFuture<Data>
        val data = handler.get(url, arena).get()
        String(data.toByteArray(), Charsets.UTF_8)
    } catch (e: Exception) {
        throw Exception("Swift APIHandler.get() failed: ${e.message}", e)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DemoScreen() {
    val scope = rememberCoroutineScope()

    var inputText by remember { mutableStateOf("Hello, Swift on Android!") }
    var encodedHex by remember { mutableStateOf("") }
    var apiResponse by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Swift on Android", fontWeight = FontWeight.Bold)
                        Text(
                            "Powered by Alamofire + swift-java",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // --- Encoder section ---
            SectionCard(title = "Swift Encoder") {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    label = { Text("Input string") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        SwiftArena.ofConfined().use { arena ->
                            val encoder = Encoder.init(arena)
                            val data = encoder.encode(inputText, arena)
                            encodedHex = data.map { swiftData ->
                                swiftData.toByteArray().joinToString(" ") { "%02X".format(it) }
                            }.orElse("(null)")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Encode with Swift")
                }
                if (encodedHex.isNotEmpty()) {
                    ResultBox(label = "UTF-8 bytes (hex)", value = encodedHex)
                }
            }

            // --- APIHandler section ---
            SectionCard(title = "Swift APIHandler (Alamofire GET)") {
                Text(
                    text = "GET https://httpbin.org/get",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        isLoading = true
                        apiResponse = ""
                        scope.launch {
                            apiResponse = try {
                                swiftGet("https://httpbin.org/get")
                            } catch (e: Exception) {
                                "Error: ${e.message}"
                            } finally {
                                isLoading = false
                            }
                        }
                    },
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(if (isLoading) "Fetching via Swift…" else "Fetch with Swift + Alamofire")
                }
                if (apiResponse.isNotEmpty()) {
                    ResultBox(label = "Response", value = apiResponse)
                }
            }
        }
    }
}

@Composable
fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
fun ResultBox(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    MaterialTheme.colorScheme.surfaceVariant,
                    RoundedCornerShape(8.dp)
                )
                .padding(12.dp)
        ) {
            Text(
                text = value,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
