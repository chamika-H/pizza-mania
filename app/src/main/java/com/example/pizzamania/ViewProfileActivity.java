package com.example.pizzamania;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class ViewProfileActivity extends AppCompatActivity {

    private ImageView ivProfilePic;
    private EditText etProfileUsername, etProfileEmail, etProfileAddress, etProfilePhone;
    private Button btnChangePic, btnUpdateProfile;
    private DatabaseHelper db;
    private long userId;
    private Uri imageUri; // store selected image
    private User user; // current user

    // Launcher for selecting image from gallery
    private final ActivityResultLauncher<Intent> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    imageUri = result.getData().getData();

                    // Persist URI permission
                    final int takeFlags = result.getData().getFlags()
                            & (Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                        getContentResolver().takePersistableUriPermission(imageUri, takeFlags);
                    }

                    ivProfilePic.setImageURI(imageUri);
                }
            });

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

        loadUser();

        // Change picture button
        btnChangePic.setOnClickListener(v -> openGallery());

        // Update profile button
        btnUpdateProfile.setOnClickListener(v -> {
            String username = etProfileUsername.getText().toString().trim();
            String email = etProfileEmail.getText().toString().trim();
            String address = etProfileAddress.getText().toString().trim();
            String phone = etProfilePhone.getText().toString().trim();
            String picPath = (imageUri != null) ? imageUri.toString() : (user != null ? user.getProfilePic() : null);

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
                try {
                    Uri uri = Uri.parse(user.getProfilePic());

                    // Persist URI permission if possible
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                        getContentResolver().takePersistableUriPermission(
                                uri,
                                Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                        );
                    }

                    ivProfilePic.setImageURI(uri);
                } catch (Exception e) {
                    e.printStackTrace();
                    ivProfilePic.setImageDrawable(null); // fallback
                }
            } else {
                ivProfilePic.setImageDrawable(null); // no image yet
            }
        }
    }

    // ---------------------- Open Gallery ----------------------
    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        pickImageLauncher.launch(intent);
    }
}
