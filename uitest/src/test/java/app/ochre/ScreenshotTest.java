package app.ochre;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.view.View;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.android.controller.ActivityController;

import java.io.FileOutputStream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE, qualifiers = "w360dp-h640dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class ScreenshotTest {

    private MainActivity start() {
        ActivityController<MainActivity> controller = Robolectric.buildActivity(MainActivity.class);
        MainActivity activity = controller.get();
        activity.setTheme(android.R.style.Theme_Material_Light_NoActionBar);
        controller.setup();
        return activity;
    }

    /** A small synthetic "photo" so the render has something to show. */
    private Bitmap samplePhoto() {
        Bitmap bitmap = Bitmap.createBitmap(1200, 900, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setShader(new LinearGradient(0, 0, 1200, 900,
                new int[]{0xFF2E5F7A, 0xFFC98A3E, 0xFFE4C07A}, null, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, 1200, 900, paint);
        paint.setShader(null);
        paint.setColor(0xFF1B2A33);
        canvas.drawCircle(880, 260, 120, paint);
        paint.setColor(0xFFF6EFE2);
        canvas.drawRect(0, 640, 1200, 900, paint);
        paint.setColor(0xFF8C4A2F);
        canvas.drawRect(120, 470, 420, 760, paint);
        return bitmap;
    }

    private Bitmap render(MainActivity activity, int width, int height, String path) throws Exception {
        View root = activity.getWindow().getDecorView();
        root.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, width, height);
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        root.draw(canvas);
        FileOutputStream out = new FileOutputStream(path);
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
        out.close();
        return bitmap;
    }

    @Test
    public void emptyStateRenders() throws Exception {
        MainActivity activity = start();
        assertNotNull(activity);
        Bitmap bitmap = render(activity, 1080, 1920, "/tmp/ochre-empty.png");
        assertEquals(1080, bitmap.getWidth());
        System.out.println("EMPTY_SCREENSHOT_WRITTEN");
    }

    @Test
    public void editedPhotoRenders() throws Exception {
        MainActivity activity = start();
        activity.showImage("harbour.jpg", samplePhoto());
        Bitmap bitmap = render(activity, 1080, 1920, "/tmp/ochre-photo.png");
        assertEquals(1080, bitmap.getWidth());
        System.out.println("PHOTO_SCREENSHOT_WRITTEN");
    }
}
