package com.example.pizzamania;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.IOException;

public class ViewProfileActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;
    private static final int STORAGE_PERMISSION_REQUEST = 100;

    private ImageView ivProfilePic;
    private EditText etProfileUsername, etProfileEmail, etProfileAddress, etProfilePhone;
    private Button btnChangePic, btnUpdateProfile;
    private DatabaseHelper db;
    private long userId;
    private Uri imageUri; // store selected image
    private User user; // store current user

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_profile);

        db = new DatabaseHelper(this);

        ivProfilePic = findViewById(R.id.ivProfilePic);
        etProfileUsername = findViewById(R.id.etProfileUsername);
        etProfileEmail = findViewById(R.id.etProfileEmail);
        etProfileAddress = findViewById(R.id.etProfileAddress);
        etProfilePhone = findViewById(R.id.etProfilePhone);
        btnChangePic = findViewById(R.id.btnChangePic);
        btnUpdateProfile = findViewById(R.id.btnUpdateProfile);

        // Get logged in userId
        SharedPreferences prefs = getSharedPreferences("PizzaManiaPrefs", MODE_PRIVATE);
        userId = prefs.getLong("user_id", -1);

        if (userId == -1) {
            Toast.makeText(this, "Error: User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Load user details
        loadUser();

        // Change picture
        btnChangePic.setOnClickListener(v -> {
            if (checkStoragePermission()) {
                openGallery();
            }
        });

        // Update profile (username, email, address, phone, profile pic)
        btnUpdateProfile.setOnClickListener(v -> {
            String username = etProfileUsername.getText().toString().trim();
            String email = etProfileEmail.getText().toString().trim();
            String address = etProfileAddress.getText().toString().trim();
            String phone = etProfilePhone.getText().toString().trim();
            String picPath = (imageUri != null) ? imageUri.toString() : user.getProfilePic();

            if (username.isEmpty() || email.isEmpty()) {
                Toast.makeText(this, "Username and Email cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean success = db.updateUserDetails(userId, username, email, address, phone, picPath);
            if (success) {
                Toast.makeText(this, "Profile Updated", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Update Failed", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ---------------------- Load User ----------------------
    private void loadUser() {
        user = db.getUserById(userId);
        if (user != null) {
            etProfileUsername.setText(user.getUsername());
            etProfileEmail.setText(user.getEmail());
            etProfileAddress.setText(user.getAddress());
            etProfilePhone.setText(user.getPhone());

            if (user.getProfilePic() != null && !user.getProfilePic().isEmpty()) {
                if (checkStoragePermission()) {
                    ivProfilePic.setImageURI(Uri.parse(user.getProfilePic()));
                }
            }
        }
    }

    // ---------------------- Open Gallery ----------------------
    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    // ---------------------- Check Permissions ----------------------
    private boolean checkStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_MEDIA_IMAGES}, STORAGE_PERMISSION_REQUEST);
                return false;
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, STORAGE_PERMISSION_REQUEST);
                return false;
            }
        }
        return true;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == STORAGE_PERMISSION_REQUEST && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            if (user != null && user.getProfilePic() != null) {
                ivProfilePic.setImageURI(Uri.parse(user.getProfilePic()));
            }
        }
    }

    // ---------------------- Handle Image Selection ----------------------
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            imageUri = data.getData();
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                ivProfilePic.setImageBitmap(bitmap);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
