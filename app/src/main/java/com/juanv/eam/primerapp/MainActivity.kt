package com.juanv.eam.primerapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.juanv.eam.primerapp.ui.theme.MyApplicationTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                DatosBasicosScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatosBasicosScreen() {

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var nombre by remember { mutableStateOf("") }
    var nacimientoYear by remember { mutableStateOf("") }
    var actualYear by remember { mutableStateOf("") }
    var mostrarDatos by remember { mutableStateOf("") }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            MiTopBar()
        },
        floatingActionButton = {
            BotonCalcular(
                onClick = {
                    calcularEdad(
                        nombre = nombre,
                        nacimientoYear = nacimientoYear,
                        actualYear = actualYear,
                        onResultado = { mostrarDatos = it },
                        onMensaje = { mensaje ->
                            scope.launch { snackbarHostState.showSnackbar(mensaje) }
                        }
                    )
                }
            )
        }
    ) { innerPadding ->
        FormularioDatos(
            nombre = nombre,
            onNombreChange = { nombre = it },
            nacimientoYear = nacimientoYear,
            onNacimientoChange = { nacimientoYear = it },
            actualYear = actualYear,
            onActualChange = { actualYear = it },
            mostrarDatos = mostrarDatos,
            modifier = Modifier
                .padding(innerPadding)
                .padding(19.dp)
        )
    }
}

fun calcularEdad(
    nombre: String,
    nacimientoYear: String,
    actualYear: String,
    onResultado: (String) -> Unit,
    onMensaje: (String) -> Unit
) {
    if (nombre.isEmpty() || nacimientoYear.isEmpty() || actualYear.isEmpty()) {
        onMensaje("Se deben llenar todos los campos")
        return
    }

    val nacimiento = nacimientoYear.toIntOrNull()
    val actual = actualYear.toIntOrNull()

    if (nacimiento == null || actual == null) {
        onMensaje("Formato incorrecto ingresado en los campos")
        return
    }
    if (actual < nacimiento) {
        onMensaje("El año actual no puede ser menor al año de nacimiento")
        return
    }

    val edad = actual - nacimiento
    onResultado(
        "Nombre del usuario: $nombre\n" +
                "Año de nacimiento: $nacimientoYear\n" +
                "Año actual: $actualYear\n" +
                "Edad: $edad"
    )
    onMensaje("Se calculó satisfactoriamente")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MiTopBar() {
    TopAppBar(
        title = { Text("Datos Básicos =)") },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Cyan,
            titleContentColor = Color.White,
            navigationIconContentColor = Color.Green,
            actionIconContentColor = Color.Cyan
        ),
        navigationIcon = {
            IconButton(onClick = { }) {
                Icon(imageVector = Icons.Default.Menu, contentDescription = "Menu")
            }
        }
    )
}

@Composable
fun BotonCalcular(onClick: () -> Unit) {
    FloatingActionButton(
        onClick = onClick,
        containerColor = Color.Cyan,
        contentColor = Color.Green
    ) {
        Icon(imageVector = Icons.Default.Add, contentDescription = "Calculando")
    }
}

@Composable
fun FormularioDatos(
    nombre: String,
    onNombreChange: (String) -> Unit,
    nacimientoYear: String,
    onNacimientoChange: (String) -> Unit,
    actualYear: String,
    onActualChange: (String) -> Unit,
    mostrarDatos: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top
    ) {
        CampoTexto(valor = nombre, onValorChange = onNombreChange, etiqueta = "Nombre del usuario")
        Spacer(modifier = Modifier.height(10.dp))
        CampoTexto(valor = nacimientoYear, onValorChange = onNacimientoChange, etiqueta = "Año nacimiento")
        Spacer(modifier = Modifier.height(10.dp))
        CampoTexto(valor = actualYear, onValorChange = onActualChange, etiqueta = "Año actual vigente")
        Spacer(modifier = Modifier.height(19.dp))
        ResultadoDatos(datos = mostrarDatos)
    }
}

@Composable
fun CampoTexto(
    valor: String,
    onValorChange: (String) -> Unit,
    etiqueta: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onValorChange,
        label = { Text(etiqueta) },
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun ResultadoDatos(datos: String) {
    if (datos.isNotEmpty()) {
        Text(text = datos)
    }
}

