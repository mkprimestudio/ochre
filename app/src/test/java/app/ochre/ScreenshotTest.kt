package app.ochre

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import app.ochre.ui.FamilyTheme
import app.ochre.ui.OchreScreen
import app.ochre.ui.OchreState
import app.ochre.ui.frameOf
import app.ochre.ui.renderPreview
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper
import java.io.FileOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], qualifiers = "w360dp-h640dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ScreenshotTest {

    private fun photo(): Bitmap {
        val bmp = Bitmap.createBitmap(900, 1200, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val sky = Paint().apply {
            shader = LinearGradient(0f, 0f, 0f, 1200f,
                intArrayOf(Color.parseColor("#F3C77A"), Color.parseColor("#7E9BB5")), null, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, 900f, 1200f, sky)
        canvas.drawCircle(650f, 300f, 120f, Paint().apply { color = Color.parseColor("#FFF4D6") })
        canvas.drawRect(0f, 820f, 900f, 1200f, Paint().apply { color = Color.parseColor("#4A5A46") })
        canvas.drawCircle(250f, 760f, 90f, Paint().apply { color = Color.parseColor("#2F3B2C") })
        return bmp
    }

    @Test
    fun editorRendersWithPhoto() {
        val base = frameOf(photo())
        val state = OchreState(fileName = "harbour.jpg", brightness = 6, contrast = 8, saturation = 12,
            filter = ImageOps.FILTER_WARM, crop = 1)
        val withPreview = state.copy(preview = renderPreview(base, state))
        render("/tmp/ochre.png", withPreview)
    }

    @Test
    fun emptyScreenRenders() {
        render("/tmp/ochre-empty.png", OchreState())
    }

    private fun render(path: String, state: OchreState) {
        val activity = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
        activity.setTheme(android.R.style.Theme_Material_Light_NoActionBar)
        activity.actionBar?.hide()
        activity.setContent {
            FamilyTheme(accent = OchreAccent) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    OchreScreen(state = state, accent = OchreAccent, onPick = {}, onAdjust = { _, _, _ -> },
                        onFilter = {}, onCrop = {}, onRotate = {}, onFlip = {}, onSave = {})
                }
            }
        }
        ShadowLooper.idleMainLooper()
        val root: View = activity.window.decorView
        root.measure(View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(3750, View.MeasureSpec.EXACTLY))
        root.layout(0, 0, 1080, 3750)
        val bitmap = Bitmap.createBitmap(1080, 3750, Bitmap.Config.ARGB_8888)
        root.draw(Canvas(bitmap))
        FileOutputStream(path).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        assertEquals(1080, bitmap.width)
    }
}
