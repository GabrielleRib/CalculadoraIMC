package com.gabriellerib.mycalculatorimc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gabriellerib.mycalculatorimc.ui.theme.CalculatorIMCTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CalculatorIMCTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CalculatorIMCScreen()
                }
            }
        }
    }
}

@Composable
fun CalculatorIMCScreen() {
    var peso by remember { mutableStateOf("") }
    var altura by remember { mutableStateOf("") }
    var resultado by remember { mutableStateOf("") }

    var erroPeso by remember { mutableStateOf<String?>(null) }
    var erroAltura by remember { mutableStateOf<String?>(null) }

    val isDark = isSystemInDarkTheme()
    val backgroundColor = if (isDark) Color(0xFF121212) else Color(0xFFF3F6F9)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Calculadora de IMC",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        OutlinedTextField(
            value = peso,
            onValueChange = {
                peso = it
                erroPeso = validateNumericField(it)
            },
            label = { Text("Peso (kg) — ex: 70.5 ou 70,5") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
            // A linha keyboardOptions foi removida daqui
        )
        if (erroPeso != null) {
            Text(text = erroPeso ?: "", color = MaterialTheme.colorScheme.error, modifier = Modifier.align(Alignment.Start).padding(top = 4.dp))
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = altura,
            onValueChange = {
                altura = it
                erroAltura = validateNumericField(it)
            },
            label = { Text("Altura (m) — ex: 1.75") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
            // A linha keyboardOptions foi removida daqui
        )
        if (erroAltura != null) {
            Text(text = erroAltura ?: "", color = MaterialTheme.colorScheme.error, modifier = Modifier.align(Alignment.Start).padding(top = 4.dp))
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                erroPeso = validateNumericField(peso)
                erroAltura = validateNumericField(altura)

                if (erroPeso == null && erroAltura == null && peso.isNotBlank() && altura.isNotBlank()) {
                    val pesoClean = peso.replace(',', '.').trim()
                    val alturaClean = altura.replace(',', '.').trim()

                    val imc = try {
                        pesoClean.toFloat() / (alturaClean.toFloat() * alturaClean.toFloat())
                    } catch (e: Exception) {
                        resultado = "Erro ao calcular. Verifique os valores."
                        null
                    }

                    if (imc != null) {
                        resultado = "Seu IMC: %.2f\n%s".format(imc, classificarIMC(imc))
                    }
                } else {
                    if (peso.isBlank() || altura.isBlank()) {
                        resultado = "Preencha todos os campos!"
                    } else {
                        resultado = ""
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black)
        ) {
            Text(text = "Calcular IMC", fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = resultado,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

fun validateNumericField(input: String): String? {
    val s = input.trim()
    if (s.isEmpty()) return null
    val converted = s.replace(',', '.')
    val regex = Regex("""^\d+(\.\d+)?$""")
    return if (!regex.matches(converted)) {
        "Insira apenas um valor numérico válido (ex: 88.5). Não insira texto ou scripts."
    } else {
        return try {
            val v = converted.toFloat()
            if (v <= 0f) "Valor deve ser maior que zero."
            else null
        } catch (e: Exception) {
            "Valor numérico inválido."
        }
    }
}

private fun classificarIMC(imc: Float): String {
    return when {
        imc < 18.5f -> "Abaixo do peso"
        imc < 24.9f -> "Peso normal"
        imc < 29.9f -> "Sobrepeso"
        imc < 34.9f -> "Obesidade Grau I"
        imc < 39.9f -> "Obesidade Grau II"
        else -> "Obesidade Grau III"
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewCalculadoraIMC() {
    CalculatorIMCTheme {
        CalculatorIMCScreen()
    }
}