package com.robertwchen.plushbrain.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.robertwchen.plushbrain.core.PlushConfig
import com.robertwchen.plushbrain.ui.theme.PlushBlue
import com.robertwchen.plushbrain.ui.theme.PlushCream
import com.robertwchen.plushbrain.ui.theme.PlushDeep
import com.robertwchen.plushbrain.ui.theme.PlushNight
import com.robertwchen.plushbrain.ui.theme.PlushSky

/**
 * Hidden admin/config screen, reached by long-pressing the face. Edits the live
 * [PlushConfig] (personality, model params, voice, ESP32) and saves it.
 */
@Composable
fun AdminScreen(
    config: PlushConfig,
    configPath: String,
    onSave: (PlushConfig) -> Unit,
    onClose: () -> Unit,
) {
    var name by remember { mutableStateOf(config.seal.name) }
    var species by remember { mutableStateOf(config.seal.species) }
    var personality by remember { mutableStateOf(config.seal.personality) }
    var systemPrompt by remember { mutableStateOf(config.seal.systemPrompt) }

    var engine by remember { mutableStateOf(config.llm.engine) }
    var modelPath by remember { mutableStateOf(config.llm.modelPath) }
    var maxTokens by remember { mutableStateOf(config.llm.maxTokens.toString()) }
    var temperature by remember { mutableStateOf(config.llm.temperature) }

    var ttsSpeed by remember { mutableStateOf(config.voice.ttsSpeed) }
    var ttsPitch by remember { mutableStateOf(config.voice.ttsPitch) }
    var micMode by remember { mutableStateOf(config.voice.micMode) }

    var esp32Enabled by remember { mutableStateOf(config.esp32.enabled) }
    var esp32Device by remember { mutableStateOf(config.esp32.deviceName) }

    val doSave = {
        val updated = config.copy(
            seal = config.seal.copy(
                name = name.trim().ifBlank { "Mochi" },
                species = species.trim(),
                personality = personality.trim(),
                systemPrompt = systemPrompt.trim(),
            ),
            llm = config.llm.copy(
                engine = engine,
                modelPath = modelPath.trim(),
                maxTokens = (maxTokens.toIntOrNull() ?: 128).coerceIn(16, 2048),
                temperature = temperature,
            ),
            voice = config.voice.copy(
                ttsSpeed = ttsSpeed,
                ttsPitch = ttsPitch,
                micMode = micMode,
            ),
            esp32 = config.esp32.copy(
                enabled = esp32Enabled,
                deviceName = esp32Device.trim().ifBlank { "PlushBrain-Seal" },
            ),
        )
        onSave(updated)
        onClose()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PlushNight)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onClose) { Text("← Back") }
            Text("Admin", color = PlushCream, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Button(onClick = doSave) { Text("Save") }
        }

        SectionTitle("Personality")
        Field("Seal name", name) { name = it }
        Field("Species", species) { species = it }
        Field("Personality (adjectives)", personality) { personality = it }
        Field(
            label = "System prompt",
            value = systemPrompt,
            onValueChange = { systemPrompt = it },
            singleLine = false,
            minLines = 4,
        )

        Divider(color = PlushDeep)
        SectionTitle("Brain (LLM)")
        ChoiceRow(
            label = "Engine",
            options = listOf("stub" to "Stub (no model)", "llamacpp" to "llama.cpp (GGUF)"),
            selected = engine,
        ) { engine = it }
        Field("Model path", modelPath) { modelPath = it }
        Field("Max tokens", maxTokens, keyboardType = KeyboardType.Number) { maxTokens = it }
        SliderRow("Temperature", temperature, 0f, 1.5f) { temperature = it }

        Divider(color = PlushDeep)
        SectionTitle("Voice")
        SliderRow("TTS speed", ttsSpeed, 0.5f, 2.0f) { ttsSpeed = it }
        SliderRow("TTS pitch", ttsPitch, 0.5f, 2.0f) { ttsPitch = it }
        ChoiceRow(
            label = "Mic mode",
            options = listOf(
                "text_debug" to "Text (debug)",
                "android_stt" to "Android STT",
                "off" to "Off",
            ),
            selected = micMode,
        ) { micMode = it }

        Divider(color = PlushDeep)
        SectionTitle("Plush body (ESP32)")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Enable BLE controller", color = PlushCream)
            Switch(checked = esp32Enabled, onCheckedChange = { esp32Enabled = it })
        }
        Field("BLE device name", esp32Device) { esp32Device = it }
        OutlinedButton(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) {
            Text("Pair ESP32 (coming soon)")
        }

        Divider(color = PlushDeep)
        Text(
            text = "Config saved to:\n$configPath",
            color = PlushCream.copy(alpha = 0.5f),
            fontSize = 12.sp,
        )
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, color = PlushSky, fontSize = 15.sp, fontWeight = FontWeight.Bold)
}

@Composable
private fun Field(
    label: String,
    value: String,
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text,
    onValueChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        singleLine = singleLine,
        minLines = minLines,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
    )
}

@Composable
private fun SliderRow(
    label: String,
    value: Float,
    min: Float,
    max: Float,
    onChange: (Float) -> Unit,
) {
    Column {
        Text("$label: ${"%.2f".format(value)}", color = PlushCream, fontSize = 14.sp)
        Slider(value = value, onValueChange = onChange, valueRange = min..max)
    }
}

@Composable
private fun ChoiceRow(
    label: String,
    options: List<Pair<String, String>>,
    selected: String,
    onSelect: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, color = PlushCream, fontSize = 14.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { (value, text) ->
                val selectedNow = value == selected
                Text(
                    text = text,
                    color = if (selectedNow) PlushNight else PlushCream,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selectedNow) PlushSky else PlushDeep)
                        .clickable { onSelect(value) }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                )
            }
        }
    }
}
