package app.ochre;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.io.OutputStream;

/**
 * Ochre — adjust a photo on the phone and save it. Open, rotate, flip, crop,
 * brightness/contrast/saturation, a few filters, export as JPEG.
 *
 * The image never leaves the device: no INTERNET permission, no analytics,
 * nothing written except the file the user asks to save.
 */
public class MainActivity extends Activity {

    private static final int REQUEST_OPEN = 2001;
    private static final int REQUEST_SAVE = 2002;
    private static final int PREVIEW_MAX = 1000;
    private static final int FULL_MAX = 2400;

    private ImageView preview;
    private TextView statusView;
    private TextView nameView;
    private Spinner filterSpinner;
    private Spinner cropSpinner;
    private SeekBar brightnessBar;
    private SeekBar contrastBar;
    private SeekBar saturationBar;
    private TextView brightnessValue;
    private TextView contrastValue;
    private TextView saturationValue;

    private ImageOps.Frame fullFrame;
    private ImageOps.Frame previewFrame;
    private boolean rotate;
    private boolean flip;
    private String fileName = "photo";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(buildUi());
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private View buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFFBFAF7);
        root.setPadding(dp(16), dp(18), dp(16), dp(12));

        TextView title = new TextView(this);
        title.setText("Ochre");
        title.setTextSize(26);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(0xFF16202A);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Adjust a photo here. Nothing is uploaded, nothing is kept.");
        subtitle.setTextSize(13);
        subtitle.setTextColor(0xFF6B6F76);
        root.addView(subtitle);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setPadding(0, dp(10), 0, 0);
        buttons.addView(button("Open", new View.OnClickListener() {
            @Override public void onClick(View v) { openPhoto(); }
        }), weight());
        buttons.addView(button("Rotate", new View.OnClickListener() {
            @Override public void onClick(View v) { rotate = !rotate; refresh(); }
        }), weight());
        buttons.addView(button("Flip", new View.OnClickListener() {
            @Override public void onClick(View v) { flip = !flip; refresh(); }
        }), weight());
        buttons.addView(button("Save", new View.OnClickListener() {
            @Override public void onClick(View v) { savePhoto(); }
        }), weight());
        root.addView(buttons);

        nameView = new TextView(this);
        nameView.setText("No photo open");
        nameView.setTextSize(12);
        nameView.setTextColor(0xFF16202A);
        nameView.setPadding(0, dp(8), 0, 0);
        root.addView(nameView);

        statusView = new TextView(this);
        statusView.setText("Open a JPEG or PNG to start.");
        statusView.setTextSize(11);
        statusView.setTextColor(0xFF8A8F96);
        root.addView(statusView);

        preview = new ImageView(this);
        preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        preview.setBackgroundColor(0xFFF1EEE6);
        int previewHeight = Math.round(getResources().getDisplayMetrics().heightPixels * 0.42f);
        LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, previewHeight);
        previewParams.topMargin = dp(8);
        previewParams.bottomMargin = dp(8);
        root.addView(preview, previewParams);

        LinearLayout pickers = new LinearLayout(this);
        pickers.setOrientation(LinearLayout.HORIZONTAL);
        filterSpinner = new Spinner(this);
        cropSpinner = new Spinner(this);
        pickers.addView(labeled("Filter", filterSpinner), weight());
        pickers.addView(labeled("Crop", cropSpinner), weight());
        root.addView(pickers);

        ArrayAdapter<String> filterAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, ImageOps.FILTER_NAMES);
        filterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        filterSpinner.setAdapter(filterAdapter);

        ArrayAdapter<String> cropAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, ImageOps.CROP_NAMES);
        cropAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        cropSpinner.setAdapter(cropAdapter);

        brightnessBar = new SeekBar(this);
        contrastBar = new SeekBar(this);
        saturationBar = new SeekBar(this);
        brightnessValue = new TextView(this);
        contrastValue = new TextView(this);
        saturationValue = new TextView(this);
        for (SeekBar bar : new SeekBar[]{brightnessBar, contrastBar, saturationBar}) {
            bar.setMax(200);
            bar.setProgress(100);
        }
        root.addView(slider("Brightness", brightnessBar, brightnessValue));
        root.addView(slider("Contrast", contrastBar, contrastValue));
        root.addView(slider("Saturation", saturationBar, saturationValue));

        AdapterView.OnItemSelectedListener listener = new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) { refresh(); }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        };
        filterSpinner.setOnItemSelectedListener(listener);
        cropSpinner.setOnItemSelectedListener(listener);

        SeekBar.OnSeekBarChangeListener seekListener = new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                updateSliderLabels();
                if (fromUser) refresh();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override public void onStopTrackingTouch(SeekBar seekBar) { }
        };
        brightnessBar.setOnSeekBarChangeListener(seekListener);
        contrastBar.setOnSeekBarChangeListener(seekListener);
        saturationBar.setOnSeekBarChangeListener(seekListener);

        updateSliderLabels();

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(0xFFFBFAF7);
        scroll.addView(root, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return scroll;
    }

    private Button button(String caption, View.OnClickListener listener) {
        Button button = new Button(this);
        button.setText(caption);
        button.setAllCaps(false);
        button.setTextSize(12);
        button.setOnClickListener(listener);
        return button;
    }

    private LinearLayout.LayoutParams weight() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        params.rightMargin = dp(6);
        return params;
    }

    private View labeled(String caption, View control) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        TextView label = new TextView(this);
        label.setText(caption);
        label.setTextSize(11);
        label.setTextColor(0xFF8A8F96);
        box.addView(label);
        box.addView(control, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return box;
    }

    private View slider(String caption, SeekBar bar, TextView valueView) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(0, dp(4), 0, 0);
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        TextView label = new TextView(this);
        label.setText(caption);
        label.setTextSize(12);
        label.setTextColor(0xFF16202A);
        valueView.setTextSize(12);
        valueView.setTextColor(0xFF6B6F76);
        valueView.setGravity(Gravity.END);
        header.addView(label, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(valueView, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        box.addView(header);
        box.addView(bar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return box;
    }

    private void updateSliderLabels() {
        brightnessValue.setText(show(brightnessBar.getProgress()));
        contrastValue.setText(show(contrastBar.getProgress()));
        saturationValue.setText(show(saturationBar.getProgress()));
    }

    private String show(int progress) {
        int value = progress - 100;
        return value > 0 ? "+" + value : String.valueOf(value);
    }

    private void openPhoto() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        try {
            startActivityForResult(intent, REQUEST_OPEN);
        } catch (Exception e) {
            toast("No file picker available");
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        if (requestCode == REQUEST_OPEN) {
            try {
                Bitmap decoded = decode(uri, FULL_MAX);
                if (decoded == null) {
                    statusView.setText("That file is not an image Ochre can open.");
                    return;
                }
                fileName = nameOf(uri);
                showImage(fileName, decoded);
            } catch (Exception e) {
                statusView.setText("Could not read that image.");
            }
        } else if (requestCode == REQUEST_SAVE) {
            try {
                writeResult(uri);
                statusView.setText("Saved to the location you picked.");
            } catch (Exception e) {
                statusView.setText("Saving failed: " + e.getClass().getSimpleName());
            }
        }
    }

    private String nameOf(Uri uri) {
        String name = uri.getLastPathSegment();
        if (name != null && name.contains("/")) name = name.substring(name.lastIndexOf('/') + 1);
        if (name != null && name.contains(":")) name = name.substring(name.lastIndexOf(':') + 1);
        return name == null ? "photo" : name;
    }

    private Bitmap decode(Uri uri, int maxSide) throws Exception {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        java.io.InputStream first = getContentResolver().openInputStream(uri);
        BitmapFactory.decodeStream(first, null, bounds);
        if (first != null) first.close();
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;

        int sample = 1;
        while (Math.max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= maxSide) sample *= 2;

        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sample;
        options.inPreferredConfig = Bitmap.Config.ARGB_8888;
        java.io.InputStream second = getContentResolver().openInputStream(uri);
        Bitmap bitmap = BitmapFactory.decodeStream(second, null, options);
        if (second != null) second.close();
        return bitmap;
    }

    /** Package-private so the Robolectric test can drive the screen without a file picker. */
    void showImage(String displayName, Bitmap bitmap) {
        fullFrame = toFrame(bitmap);
        previewFrame = toFrame(scale(bitmap, PREVIEW_MAX));
        nameView.setText(displayName + "  \u00b7  " + fullFrame.width + " \u00d7 " + fullFrame.height);
        statusView.setText("Adjust, then press Save.");
        refresh();
    }

    private Bitmap scale(Bitmap source, int maxSide) {
        int longest = Math.max(source.getWidth(), source.getHeight());
        if (longest <= maxSide) return source;
        double factor = (double) maxSide / longest;
        int w = Math.max(1, (int) Math.round(source.getWidth() * factor));
        int h = Math.max(1, (int) Math.round(source.getHeight() * factor));
        return Bitmap.createScaledBitmap(source, w, h, true);
    }

    private ImageOps.Frame toFrame(Bitmap bitmap) {
        int w = bitmap.getWidth(), h = bitmap.getHeight();
        int[] pixels = new int[w * h];
        bitmap.getPixels(pixels, 0, w, 0, 0, w, h);
        return new ImageOps.Frame(pixels, w, h);
    }

    private Bitmap toBitmap(ImageOps.Frame frame) {
        return Bitmap.createBitmap(frame.pixels, frame.width, frame.height, Bitmap.Config.ARGB_8888);
    }

    private int brightness() { return brightnessBar.getProgress() - 100; }
    private int contrast() { return contrastBar.getProgress() - 100; }
    private int saturation() { return saturationBar.getProgress() - 100; }

    private ImageOps.Frame render(ImageOps.Frame source) {
        return ImageOps.process(source, brightness(), contrast(), saturation(),
                filterSpinner.getSelectedItemPosition(), cropSpinner.getSelectedItemPosition(), rotate, flip);
    }

    private void refresh() {
        if (previewFrame == null) return;
        preview.setImageBitmap(toBitmap(render(previewFrame)));
    }

    private void savePhoto() {
        if (fullFrame == null) {
            toast("Open a photo first");
            return;
        }
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/jpeg");
        String base = fileName.contains(".") ? fileName.substring(0, fileName.lastIndexOf('.')) : fileName;
        intent.putExtra(Intent.EXTRA_TITLE, base + "-ochre.jpg");
        try {
            startActivityForResult(intent, REQUEST_SAVE);
        } catch (Exception e) {
            toast("No save dialog available");
        }
    }

    private void writeResult(Uri target) throws Exception {
        ImageOps.Frame output = render(fullFrame);
        Bitmap bitmap = toBitmap(output);
        OutputStream stream = getContentResolver().openOutputStream(target);
        if (stream == null) throw new IllegalStateException("no output stream");
        try {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 92, stream);
        } finally {
            stream.close();
        }
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
