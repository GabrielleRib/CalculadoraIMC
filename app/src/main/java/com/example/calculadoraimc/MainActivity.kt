package com.example.calculadoraimc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculadoraimc.ui.theme.CalculadoraIMCTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CalculadoraIMCTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CalculadoraIMCScreen()
                }
            }
        }
    }
}

@Composable
fun CalculadoraIMCScreen() {
    var peso by remember { mutableStateOf("") }
    var altura by remember { mutableStateOf("") }
    var resultado by remember { mutableStateOf("") }

    // mensagens de erro separadas para cada campo
    var erroPeso by remember { mutableStateOf<String?>(null) }
    var erroAltura by remember { mutableStateOf<String?>(null) }

    // detecta dark mode para ajustar background principal (opcional)
    val isDark = MaterialTheme.colorScheme.isLight.not()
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

        // Exemplo de logo (opcional) - deixe comentado se não tiver imagem
        // Image(painter = painterResource(id = R.drawable.ic_launcher_foreground), contentDescription = "Logo", modifier = Modifier.size(96.dp))

        OutlinedTextField(
            value = peso,
            onValueChange = {
                peso = it
                erroPeso = validateNumericField(it) // valida em tempo real
            },
            label = { Text("Peso (kg) — ex: 70.5 ou 70,5") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next)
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
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done)
        )
        if (erroAltura != null) {
            Text(text = erroAltura ?: "", color = MaterialTheme.colorScheme.error, modifier = Modifier.align(Alignment.Start).padding(top = 4.dp))
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Botão branco com texto preto e bordas arredondadas
        Button(
            onClick = {
                // limpa mensagens anteriores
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
                        resultado = "" // se houver erros de campo, já estão mostrados embaixo dos inputs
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

        // Resultado ou mensagem
        Text(
            text = resultado,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

/**
 * Valida se o texto inserido é um número decimal válido (aceita vírgula ou ponto).
 * Retorna null se OK, ou a mensagem de erro a ser exibida.
 */
fun validateNumericField(input: String): String? {
    val s = input.trim()
    if (s.isEmpty()) return null // sem texto ainda — trata-se em clique do botão
    // converte vírgula para ponto
    val converted = s.replace(',', '.')
    // regex para número positivo com opcional parte decimal
    val regex = Regex("""^\d+(\.\d+)?$""")
    return if (!regex.matches(converted)) {
        // contém letras, símbolos ou múltiplos pontos => inválido
        "Insira apenas um valor numérico válido (ex: 88.5). Não insira texto ou scripts."
    } else {
        // tenta converter para float e valida > 0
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
    CalculadoraIMCTheme {
        CalculadoraIMCScreen()
    }
}
