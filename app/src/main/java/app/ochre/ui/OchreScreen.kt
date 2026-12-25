package app.ochre.ui

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.ochre.ImageOps
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

data class OchreState(
    val fileName: String? = null,
    val preview: Bitmap? = null,
    val brightness: Int = 0,
    val contrast: Int = 0,
    val saturation: Int = 0,
    val filter: Int = 0,
    val crop: Int = 0,
    val rotate: Boolean = false,
    val flip: Boolean = false,
    val message: String? = null,
    val error: String? = null
)

fun frameOf(bitmap: Bitmap): ImageOps.Frame {
    val pixels = IntArray(bitmap.width * bitmap.height)
    bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
    return ImageOps.Frame(pixels, bitmap.width, bitmap.height)
}

fun bitmapOf(frame: ImageOps.Frame): Bitmap =
    Bitmap.createBitmap(frame.pixels, frame.width, frame.height, Bitmap.Config.ARGB_8888)

fun renderPreview(frame: ImageOps.Frame, state: OchreState): Bitmap =
    bitmapOf(ImageOps.process(frame, state.brightness, state.contrast, state.saturation,
        state.filter, state.crop, state.rotate, state.flip))

@Composable
fun OchreApp(accent: Color) {
    var state by remember { mutableStateOf(OchreState()) }
    var source by remember { mutableStateOf<ImageOps.Frame?>(null) }
    var uri by remember { mutableStateOf<Uri?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    fun refresh(next: OchreState) {
        val base = source ?: return
        scope.launch {
            val bmp = withContext(Dispatchers.Default) { renderPreview(base, next) }
            state = next.copy(preview = bmp)
        }
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { picked ->
        if (picked == null) return@rememberLauncherForActivityResult
        scope.launch {
            val loaded = withContext(Dispatchers.IO) {
                runCatching {
                    val name = picked.lastPathSegment?.substringAfterLast('/') ?: "photo.jpg"
                    val bytes = context.contentResolver.openInputStream(picked)?.use { it.readBytes() } ?: ByteArray(0)
                    val opts = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
                    var scale = 1
                    while (opts.outWidth / (scale * 2) >= 1200 && opts.outHeight / (scale * 2) >= 1200) scale *= 2
                    val decodeOpts = android.graphics.BitmapFactory.Options().apply { inSampleSize = scale }
                    val bmp = android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts)
                        ?: throw IllegalStateException("decode failed")
                    Triple(name, frameOf(bmp), bmp)
                }
            }
            loaded.fold(
                onSuccess = { (name, frame, bmp) ->
                    source = frame
                    uri = picked
                    state = OchreState(fileName = name, preview = bmp)
                },
                onFailure = { state = OchreState(error = "That image could not be opened.") }
            )
        }
    }

    val saver = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/jpeg")) { target ->
        val picked = uri
        if (target == null || picked == null) return@rememberLauncherForActivityResult
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val bytes = context.contentResolver.openInputStream(picked)?.use { it.readBytes() } ?: ByteArray(0)
                    val full = android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                        ?: throw IllegalStateException("decode failed")
                    val out = ImageOps.process(frameOf(full), state.brightness, state.contrast, state.saturation,
                        state.filter, state.crop, state.rotate, state.flip)
                    val bmp = bitmapOf(out)
                    context.contentResolver.openOutputStream(target)?.use { stream ->
                        bmp.compress(Bitmap.CompressFormat.JPEG, 92, stream)
                    }
                    "${bmp.width}×${bmp.height}"
                }
            }
            state = result.fold(
                onSuccess = { size -> state.copy(message = "Saved $size JPEG.") },
                onFailure = { state.copy(error = "Could not save the image.") }
            )
        }
    }

    OchreScreen(
        state = state,
        accent = accent,
        onPick = { picker.launch("image/*") },
        onAdjust = { b, c, s -> refresh(state.copy(brightness = b, contrast = c, saturation = s, message = null)) },
        onFilter = { id -> refresh(state.copy(filter = id, message = null)) },
        onCrop = { id -> refresh(state.copy(crop = id, message = null)) },
        onRotate = { refresh(state.copy(rotate = !state.rotate, message = null)) },
        onFlip = { refresh(state.copy(flip = !state.flip, message = null)) },
        onSave = { saver.launch("ochre-edit.jpg") }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OchreScreen(
    state: OchreState,
    accent: Color,
    onPick: () -> Unit,
    onAdjust: (Int, Int, Int) -> Unit,
    onFilter: (Int) -> Unit,
    onCrop: (Int) -> Unit,
    onRotate: () -> Unit,
    onFlip: () -> Unit,
    onSave: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(12.dp).clip(CircleShape).background(accent))
            Spacer(Modifier.width(12.dp))
            Text("Ochre", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground)
        }
        Spacer(Modifier.height(6.dp))
        Text("Edit a photo on the phone. Nothing uploaded.",
            style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(20.dp))

        FamilyCard(accentBar = accent) {
            SectionLabel("The photo")
            Spacer(Modifier.height(8.dp))
            if (state.preview == null) {
                Text("Choose a photo. It stays on the device — the app has no internet permission.",
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(16.dp))
                FamilyButton("Choose a photo", onPick)
            } else {
                Text(state.fileName ?: "photo.jpg", style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(10.dp))
                Image(
                    bitmap = state.preview.asImageBitmap(),
                    contentDescription = "Preview",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth().height(225.dp).clip(RoundedCornerShape(14.dp))
                )
                Spacer(Modifier.height(12.dp))
                FamilyButtonQuiet("Change photo", onPick)
            }
            if (state.error != null) {
                Spacer(Modifier.height(12.dp))
                Text(state.error, style = MaterialTheme.typography.bodyMedium, color = accent)
            }
        }

        if (state.preview != null) {
            Spacer(Modifier.height(14.dp))
            FamilyCard {
                SectionLabel("Look")
                Spacer(Modifier.height(10.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ImageOps.FILTER_NAMES.forEachIndexed { id, name ->
                        FamilyChip(text = name, selected = state.filter == id, onClick = { onFilter(id) })
                    }
                }
                Spacer(Modifier.height(14.dp))
                SectionLabel("Frame")
                Spacer(Modifier.height(10.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ImageOps.CROP_NAMES.forEachIndexed { id, name ->
                        FamilyChip(text = name, selected = state.crop == id, onClick = { onCrop(id) })
                    }
                    FamilyChip(text = "Rotate", selected = state.rotate, onClick = onRotate)
                    FamilyChip(text = "Flip", selected = state.flip, onClick = onFlip)
                }
            }

            Spacer(Modifier.height(14.dp))
            FamilyCard(accentBar = accent) {
                SectionLabel("Fine tune")
                Spacer(Modifier.height(6.dp))
                AdjustSlider("Brightness", state.brightness, accent) { v -> onAdjust(v, state.contrast, state.saturation) }
                AdjustSlider("Contrast", state.contrast, accent) { v -> onAdjust(state.brightness, v, state.saturation) }
                AdjustSlider("Saturation", state.saturation, accent) { v -> onAdjust(state.brightness, state.contrast, v) }
            }

            Spacer(Modifier.height(14.dp))
            FamilyButton("Save the JPEG", onSave, Modifier.fillMaxWidth())
            if (state.message != null) {
                Spacer(Modifier.height(10.dp))
                Text(state.message, style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("No internet permission. No account. Your photo never leaves the phone.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun AdjustSlider(label: String, value: Int, accent: Color, onChange: (Int) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(if (value > 0) "+$value" else "$value",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onChange(it.roundToInt()) },
            valueRange = -100f..100f,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = MaterialTheme.colorScheme.outline
            )
        )
    }
}
