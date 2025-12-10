package currency.converter.all.currency.exchange.rate.Activity;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import currency.converter.all.currency.exchange.rate.Crop.CropImageView;
import currency.converter.all.currency.exchange.rate.OtherClass.BaseActivity;
import currency.converter.all.currency.exchange.rate.R;

public class CameraCropActivity extends BaseActivity {
    private Toolbar toolbar;
    private CropImageView ImgCrop;
    private RelativeLayout relOk;
    private ImageView imgBack;
    private Uri imageUri = null;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_camera_crop);

        initViews();
        handleIncomingImage();
        setupClickListeners();

    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setHomeButtonEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        ImgCrop = findViewById(R.id.ImgCrop);
        imgBack = findViewById(R.id.imgBack);
        relOk = findViewById(R.id.relOk);
    }
    private void handleIncomingImage() {
        String imagePathOrUri = getIntent().getStringExtra("imagePath");
        if (imagePathOrUri != null) {
            loadImage(imagePathOrUri);
        } else {
            Toast.makeText(this, "No image found", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void setupClickListeners() {
        imgBack.setOnClickListener(v ->
                applyPressAnimation(v, this::onBackPressed)
        );

        relOk.setOnClickListener(v ->
                applyPressAnimation(v, () -> {
                    Bitmap croppedBitmap = ImgCrop.getCroppedImage();
                    if (croppedBitmap == null) {
                        Toast.makeText(this, "No cropped image found", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    File file = new File(getCacheDir(), "cropped_image.jpg");
                    try (FileOutputStream out = new FileOutputStream(file)) {
                        croppedBitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);

                        Uri croppedImageUri = Uri.fromFile(file);
                        Intent intent = new Intent(CameraCropActivity.this, CurrencyDetailsActivity.class);
                        intent.putExtra("image_uri", croppedImageUri.toString());
                        startActivity(intent);
                        finish();

                    } catch (IOException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Failed to save cropped image", Toast.LENGTH_SHORT).show();
                    }
                })
        );
    }
    private void applyPressAnimation(View view, Runnable action) {
        view.animate().scaleX(0.90f).scaleY(0.90f).setDuration(80).withEndAction(() -> {
            view.animate().scaleX(1f).scaleY(1f).setDuration(80).withEndAction(action);
        });
    }

    private void loadImage(String pathOrUri) {
        try {
            Bitmap bitmap;
            if (pathOrUri.startsWith("file://")) {
                String filePath = Uri.parse(pathOrUri).getPath();
                imageUri = Uri.fromFile(new File(filePath));
                bitmap = BitmapFactory.decodeFile(filePath);
                bitmap = fixImageRotation(bitmap, filePath);
            } else if (new File(pathOrUri).exists()) {

                imageUri = Uri.fromFile(new File(pathOrUri));
                bitmap = BitmapFactory.decodeFile(pathOrUri);
                bitmap = fixImageRotation(bitmap, pathOrUri);
            } else {

                imageUri = Uri.parse(pathOrUri);
                bitmap = BitmapFactory.decodeStream(getContentResolver().openInputStream(imageUri));
            }

            if (bitmap != null) {
                ImgCrop.setImageBitmap(bitmap);
            } else {
                Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
                finish();
            }

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error loading image", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private Bitmap fixImageRotation(Bitmap bitmap, String imagePath) {
        try {
            ExifInterface exif = new ExifInterface(imagePath);
            int orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            Matrix matrix = new Matrix();

            switch (orientation) {
                case ExifInterface.ORIENTATION_ROTATE_90:
                    matrix.postRotate(90);
                    break;
                case ExifInterface.ORIENTATION_ROTATE_180:
                    matrix.postRotate(180);
                    break;
                case ExifInterface.ORIENTATION_ROTATE_270:
                    matrix.postRotate(270);
                    break;
                default:
                    return bitmap;
            }

            return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);

        } catch (IOException e) {
            e.printStackTrace();
        }
        return bitmap;
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();


    }
}