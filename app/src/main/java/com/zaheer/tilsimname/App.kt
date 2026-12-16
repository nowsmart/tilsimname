package com.zaheer.tilsimname

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.core.content.edit
import com.zaheer.tilsimname.ui.theme.TılsımnameTheme

@Composable
fun App(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val sharedPref = remember {
        context.getSharedPreferences(
            "tilsimnamePrefs",
            Context.MODE_PRIVATE
        )
    }
    val clipboardManager = LocalClipboardManager.current
    var inputEbarat by remember {
        mutableStateOf(
            sharedPref.getString("ebaraatPref", "عزت")
        )
    }
    var frequencyStr by remember {
        mutableStateOf(
            sharedPref.getString("frequencyPref", defaultFrequency.joinToString(","))
                ?: defaultFrequency.joinToString(",")
        )
    }
    var showResult by remember {
        mutableStateOf(false)
    }
    var result by remember { mutableStateOf("") }
    val space = 16.dp
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(8.dp)
            .background(brush = warmEditorialGradient)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White.copy(alpha = 0.95f)
            )
        ) {
            Text(
                text = stringResource(R.string.app_name),
                modifier = Modifier
                    .fillMaxWidth(),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
        CustomOutlinedTextField(
            value = inputEbarat!!,
            onValueChange = {
                inputEbarat = it
                showResult = false
                sharedPref.edit { putString("ebaraatPref", it) }
            },
            label = "Buraya metin girin.",//عبارت یہاں درج کریں
            modifier = Modifier.fillMaxWidth()
        )
        CustomOutlinedTextField(
            value = frequencyStr,
            onValueChange = { newValue ->

                // Allow only digits, commas and spaces
                if (newValue.all { it.isDigit() || it == ',' || it == ' ' }) {
                    frequencyStr = newValue
                    showResult = false
                    sharedPref.edit {
                        putString("frequencyPref", newValue)
                    }

                }
            },
            label = "Buraya tam sayıları virgülle ayırarak girin",
            modifier = Modifier.fillMaxWidth(),

        )
        Spacer(modifier = Modifier.height(space))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Button(
                onClick = {
                    showResult = !showResult
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF3949AB)
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 6.dp,
                    pressedElevation = 2.dp
                )
            ) {
                Text(
                    text = "Pentagram'ı göster",
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (showResult) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.95f)
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(space)
                ) {
                    // Copy button - top end
                    IconButton(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(result))
                        },
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Sonucu kopyala",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 40.dp)
                    ) {
                        // Light divider line
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                            thickness = 1.dp
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        result = calculateResult(inputEbarat, frequencyStr)
                        Text(
                            text = result,
                            modifier = Modifier.fillMaxWidth(),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                textDecoration = TextDecoration.Underline
                            ),
                            textAlign = TextAlign.End,
                            lineHeight = 1.5.em
                        )
                    }
                }
            }
        }
    }
}

fun calculateResult(
    inputEbarat: String?,
    frequencyStr: String
): String {
    if (inputEbarat.isNullOrEmpty() || frequencyStr.isBlank()) return ""
    val normalizedEbarat  = inputEbarat.filterNot { it.isWhitespace() }
    val frequency = frequencyStr
        .split(",")
        .mapNotNull { it.trim().toIntOrNull() }
    //val frequencyRec = frequency.reversed()
    return buildString {
        normalizedEbarat.forEachIndexed { index, haraf ->
            val count = frequency.getOrNull(index) ?: 0

            if (count > 0) {
                repeat(count) {
                    append(haraf)
                    append(' ')
                }
                if (index < normalizedEbarat.lastIndex)
                    appendLine()
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AppPreview() {
    TılsımnameTheme {
        App()
    }
}