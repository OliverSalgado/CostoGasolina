package com.mexiti.costogasolina

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mexiti.costogasolina.ui.theme.CostoGasolinaTheme
import java.text.NumberFormat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CostoGasolinaTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.LightGray
                ) {
                    CostGasLayout()
                }
            }
        }
    }
}

@Composable
fun CostGasLayout() {

    var precioLitroEntrada by remember { mutableStateOf("") }
    var cantLitroEntrada by remember { mutableStateOf("") }
    var propinaEntrada by remember { mutableStateOf("") }
    var incluirPropina by remember { mutableStateOf(false) }

    val precioLitro = precioLitroEntrada.toDoubleOrNull() ?: 0.0
    val cantLitro = cantLitroEntrada.toDoubleOrNull() ?: 0.0
    val propina = propinaEntrada.toDoubleOrNull() ?: 0.0

    val monto = calcularMonto(precioLitro, cantLitro, propina, incluirPropina)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.LightGray),
        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth(0.85f)
        ) {

            Text(
                text = stringResource(R.string.calcular_monto),
                style = MaterialTheme.typography.titleLarge
            )

            EditNumberField(
                label = R.string.ingresa_gasolina,
                leadingIcon = R.drawable.money_gas,
                keyboardOptions = KeyboardOptions.Default.copy(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next
                ),
                value = precioLitroEntrada,
                onValueChanged = { precioLitroEntrada = it }
            )

            EditNumberField(
                label = R.string.litros,
                leadingIcon = R.drawable.gas,
                keyboardOptions = KeyboardOptions.Default.copy(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next
                ),
                value = cantLitroEntrada,
                onValueChanged = { cantLitroEntrada = it }
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Agregar propina")
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = incluirPropina,
                    onCheckedChange = {
                        incluirPropina = it
                        if (!it) propinaEntrada = ""
                    }
                )
            }

            if (incluirPropina) {
                EditNumberField(
                    label = R.string.propina,
                    leadingIcon = R.drawable.propinagas,
                    keyboardOptions = KeyboardOptions.Default.copy(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Done
                    ),
                    value = propinaEntrada,
                    onValueChanged = { propinaEntrada = it }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.monto_total),
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = monto,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun EditNumberField(
    @StringRes label: Int,
    @DrawableRes leadingIcon: Int,
    keyboardOptions: KeyboardOptions,
    value: String,
    onValueChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    TextField(
        label = { Text(text = stringResource(id = label)) },
        value = value,
        singleLine = true,
        leadingIcon = {
            Icon(
                painter = painterResource(id = leadingIcon),
                contentDescription = null
            )
        },
        keyboardOptions = keyboardOptions,
        modifier = modifier.fillMaxWidth(),
        onValueChange = onValueChanged
    )
}

@Preview(showBackground = true)
@Composable
fun CostGasLayoutPreview() {
    CostoGasolinaTheme {
        CostGasLayout()
    }
}

private fun calcularMonto(
    precio: Double,
    cantidadLitros: Double,
    propina: Double,
    incluirPropina: Boolean
): String {

    var monto = precio * cantidadLitros

    if (incluirPropina) {
        monto += propina
    }

    return NumberFormat.getCurrencyInstance().format(monto)
}