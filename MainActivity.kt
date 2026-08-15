package com.example.pesealcool // Remplacez par le nom de votre package

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

// --- Modèles de données ---
data class IngredientPreset(val name: String, val abv: Double)

data class CocktailLine(
    var selectedPreset: IngredientPreset? = null,
    var customName: String = "",
    var customAbv: String = "",
    var amountCl: String = ""
)

// --- Ingrédients prédéfinis ---
val PRESET_INGREDIENTS = listOf(
    // Sans alcool
    IngredientPreset("Eau / Eau gazeuse", 0.0),
    IngredientPreset("Jus de fruits (Orange, Pomme, Citron...)", 0.0),
    IngredientPreset("Soda (Cola, Tonic, Ginger Ale...)", 0.0),
    IngredientPreset("Sirop (Grenadine, Menthe, Cane...)", 0.0),
    IngredientPreset("Lait / Crème", 0.0),
    // Alcools
    IngredientPreset("Bière classique (5%)", 5.0),
    IngredientPreset("Bière forte (8%)", 8.0),
    IngredientPreset("Vin (12.5%)", 12.5),
    IngredientPreset("Champagne / Prosecco (12%)", 12.0),
    IngredientPreset("Aperol / Campari (11%)", 11.0),
    IngredientPreset("Vermouth / Martini (15%)", 15.0),
    IngredientPreset("Ricard / Pastis (45%)", 45.0),
    IngredientPreset("Rhum (40%)", 40.0),
    IngredientPreset("Vodka (40%)", 40.0),
    IngredientPreset("Whisky / Bourbon (40%)", 40.0),
    IngredientPreset("Gin (40%)", 40.0),
    IngredientPreset("Tequila (38%)", 38.0),
    IngredientPreset("Liqueur (Triplesec, Baileys...) (20%)", 20.0),
    IngredientPreset("Rhum Overproof (54%)", 54.0),
    // Option personnalisée
    IngredientPreset("Autre / Personnalisé...", -1.0)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PeseAlcoolApp()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeseAlcoolApp() {
    val ingredientsList = remember { mutableStateListOf(CocktailLine()) }
    var hasIce by remember { mutableStateOf(false) }
    var iceAmountCl by remember { mutableStateOf("3") } // Valeur par défaut de glace fondue (3cl)

    // Calculs en temps réel
    var totalVolumeCl = 0.0
    var totalPureAlcoholCl = 0.0

    ingredientsList.forEach { line ->
        val cl = line.amountCl.toDoubleOrNull() ?: 0.0
        val abv = if (line.selectedPreset?.abv == -1.0) {
            line.customAbv.toDoubleOrNull() ?: 0.0
        } else {
            line.selectedPreset?.abv ?: 0.0
        }

        totalVolumeCl += cl
        totalPureAlcoholCl += cl * (abv / 100.0)
    }

    if (hasIce) {
        val iceCl = iceAmountCl.toDoubleOrNull() ?: 0.0
        totalVolumeCl += iceCl
    }

    val finalAbv = if (totalVolumeCl > 0) (totalPureAlcoholCl / totalVolumeCl) * 100 else 0.0

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pèse Alcool 🍹", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { ingredientsList.add(CocktailLine()) }) {
                Icon(Icons.Default.Add, contentDescription = "Ajouter un ingrédient")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Carte Résultat
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "Taux d'alcool estimé", fontSize = 16.sp)
                    Text(
                        text = String.format(Locale.getDefault(), "%.1f %%", finalAbv),
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = String.format(
                            Locale.getDefault(),
                            "Volume total : %.1f cl (dont %.1f cl d'alcool pur)",
                            totalVolumeCl,
                            totalPureAlcoholCl
                        ),
                        fontSize = 12.sp
                    )
                }
            }

            // Section Glaçons
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = hasIce,
                            onCheckedChange = { hasIce = it }
                        )
                        Text(text = "Ajouter des glaçons (dilution)")
                    }

                    if (hasIce) {
                        OutlinedTextField(
                            value = iceAmountCl,
                            onValueChange = { iceAmountCl = it },
                            label = { Text("Eau (cl)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.width(100.dp)
                        )
                    }
                }
            }

            Text(
                text = "Ingrédients du cocktail :",
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Liste dynamique des ingrédients
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                itemsIndexed(ingredientsList) { index, line ->
                    IngredientRow(
                        line = line,
                        onDelete = { ingredientsList.removeAt(index) },
                        onUpdate = { updatedLine -> ingredientsList[index] = updatedLine }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IngredientRow(
    line: CocktailLine,
    onDelete: () -> Unit,
    onUpdate: (CocktailLine) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Liste déroulante des ingrédients
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = line.selectedPreset?.name ?: "Choisir un ingrédient",
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        PRESET_INGREDIENTS.forEach { preset ->
                            DropdownMenuItem(
                                text = { Text(preset.name) },
                                onClick = {
                                    onUpdate(line.copy(selectedPreset = preset))
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                // Saisie de la quantité en cl
                OutlinedTextField(
                    value = line.amountCl,
                    onValueChange = { onUpdate(line.copy(amountCl = it)) },
                    label = { Text("cl") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .width(80.dp)
                        .padding(start = 8.dp)
                )

                // Bouton de suppression
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Supprimer",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            // Champs supplémentaires si "Autre / Personnalisé" est sélectionné
            if (line.selectedPreset?.abv == -1.0) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = line.customName,
                        onValueChange = { onUpdate(line.copy(customName = it)) },
                        label = { Text("Nom de l'ingrédient") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = line.customAbv,
                        onValueChange = { onUpdate(line.copy(customAbv = it)) },
                        label = { Text("% d'alcool") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.width(100.dp)
                    )
                }
            }
        }
    }
}
