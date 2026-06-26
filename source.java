package com.example.electricitybill

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            MaterialTheme {

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->

                    BillingAppUI(innerPadding)
                }
            }
        }
    }
}

@Composable
fun BillingAppUI(innerPadding: PaddingValues) {

    val scrollState = rememberScrollState()

    var sanctionedLoad by remember {
        mutableStateOf(TextFieldValue(""))
    }

    var entitlementUnits by remember {
        mutableStateOf(TextFieldValue(""))
    }

    var consumedUnits by remember {
        mutableStateOf(TextFieldValue(""))
    }

    var recordedLoad by remember {
        mutableStateOf(TextFieldValue(""))
    }

    var resultDetails by remember {
        mutableStateOf<Map<String, String>>(emptyMap())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFEFEFEF))
            .padding(innerPadding)
            .padding(16.dp)
            .verticalScroll(scrollState),

        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Bill Calculator",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = 24.sp
            ),
            color = Color(0xFF37474F),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        InputCard(
            label = "Sanctioned Load",
            img = R.drawable.sanctioned_load,
            value = sanctionedLoad
        ) {
            sanctionedLoad = it
        }

        InputCard(
            label = "Entitlement Units",
            img = R.drawable.entilelment_units,
            value = entitlementUnits
        ) {
            entitlementUnits = it
        }

        InputCard(
            label = "Consumed Units",
            img = R.drawable.consumed_load,
            value = consumedUnits
        ) {
            consumedUnits = it
        }

        InputCard(
            label = "Recorded Load",
            img = R.drawable.recorded_load,
            value = recordedLoad
        ) {
            recordedLoad = it
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {

                val sl = sanctionedLoad.text.toDoubleOrNull() ?: 0.0
                val eu = entitlementUnits.text.toDoubleOrNull() ?: 0.0
                val cu = consumedUnits.text.toDoubleOrNull() ?: 0.0
                val rl = recordedLoad.text.toDoubleOrNull() ?: 0.0

                resultDetails = calculateBill(sl, eu, cu, rl)
            },

            shape = RoundedCornerShape(12.dp),

            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF4CAF50)
            )

        ) {

            Text(
                text = "Calculate",
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (resultDetails.isNotEmpty()) {

            ResultCard(
                title = "Calculation Result",
                fixedCharge = resultDetails["fixedCharge"] ?: "",
                energyCharges = resultDetails["energyCharges"] ?: "",
                fppca = resultDetails["fppca"] ?: "",
                tax = resultDetails["tax"] ?: "",
                total = resultDetails["total"] ?: "",
                gruhajyothi = resultDetails["gruhajyothi"] ?: "",
                excessLoadCharge = resultDetails["excessLoad"] ?: "",
                finalAmount = resultDetails["finalAmount"] ?: ""
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputCard(
    label: String,
    value: TextFieldValue,
    img: Int,
    onValueChange: (TextFieldValue) -> Unit
) {

    var isExpanded by remember {
        mutableStateOf(false)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),

        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),

        elevation = CardDefaults.cardElevation(4.dp)
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = Color.Gray
                    ),
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = {
                        isExpanded = !isExpanded
                    }
                ) {

                    Icon(
                        imageVector =
                            if (isExpanded)
                                Icons.Default.KeyboardArrowUp
                            else
                                Icons.Default.KeyboardArrowDown,

                        contentDescription = "Expand"
                    )
                }
            }

            if (isExpanded) {

                Spacer(modifier = Modifier.height(8.dp))

                Image(
                    painter = painterResource(id = img),
                    contentDescription = "Image",

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .wrapContentHeight(),

                    contentScale = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            TextField(
                value = value,

                onValueChange = onValueChange,

                placeholder = {
                    Text("Enter $label")
                },

                singleLine = true,

                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),

                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFFF7F7F7),
                    unfocusedContainerColor = Color(0xFFF7F7F7)
                )
            )
        }
    }
}

@Composable
fun ResultCard(
    title: String,
    fixedCharge: String,
    energyCharges: String,
    fppca: String,
    tax: String,
    total: String,
    gruhajyothi: String,
    excessLoadCharge: String,
    finalAmount: String
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),

        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),

        elevation = CardDefaults.cardElevation(4.dp)
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF37474F)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text("Fixed Charge: ₹$fixedCharge")
            Text("Energy Charges: ₹$energyCharges")
            Text("FPPCA: ₹$fppca")
            Text("Tax: ₹$tax")
            Text("Total: ₹$total")

            Spacer(modifier = Modifier.height(8.dp))

            Text("GRUHA JYOTHI SUBSIDY: ₹$gruhajyothi")
            Text("Excess Load Charge: ₹$excessLoadCharge")

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Final Amount: ₹$finalAmount",
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = Color(0xFF4CAF50)
                )
            )
        }
    }
}

fun calculateBill(
    sanctionedLoad: Double,
    entitlementUnit: Double,
    consumedUnit: Double,
    recordedLoad: Double
): Map<String, String> {

    val fixedCharge = 120 * sanctionedLoad

    val energyCharges = consumedUnit * 5.90

    val fppca = consumedUnit * 0.30

    val tax = (energyCharges / 100) * 9

    val total = fixedCharge + energyCharges + fppca + tax

    val gruhajyothiFixedCharge =
        if (entitlementUnit == 0.0)
            0.0
        else
            120 * sanctionedLoad

    val gruhajyothiEnergyCharges = entitlementUnit * 5.90

    val gruhajyothiFppca = entitlementUnit * 0.30

    val gruhajyothiTax =
        (gruhajyothiEnergyCharges / 100) * 9

    val gruhajyothiTotal =
        gruhajyothiFixedCharge +
                gruhajyothiEnergyCharges +
                gruhajyothiFppca +
                gruhajyothiTax

    val excessLoad =
        if (recordedLoad > sanctionedLoad)
            (recordedLoad - sanctionedLoad) * 186.0
        else
            0.0

    val finalAmount =
        total - gruhajyothiTotal + excessLoad

    return mapOf(

        "fixedCharge" to
                String.format("%.2f", fixedCharge),

        "energyCharges" to
                String.format("%.2f", energyCharges),

        "fppca" to
                String.format("%.2f", fppca),

        "tax" to
                String.format("%.2f", tax),

        "total" to
                String.format("%.2f", total),

        "gruhajyothi" to
                String.format("%.2f", gruhajyothiTotal),

        "excessLoad" to
                String.format("%.2f", excessLoad),

        "finalAmount" to
                String.format("%.2f", finalAmount)
    )
}
