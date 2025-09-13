//package com.example.pizzamania;
//
//import android.content.Intent;
//import android.database.Cursor;
//import android.net.Uri;
//import android.os.Bundle;
//import android.provider.MediaStore;
//import android.widget.Button;
//import android.widget.EditText;
//import android.widget.ImageView;
//import android.widget.Toast;
//import androidx.activity.result.ActivityResultLauncher;
//import androidx.activity.result.contract.ActivityResultContracts;
//import androidx.appcompat.app.AppCompatActivity;
//
//public class ProfileActivity extends AppCompatActivity {
//
//    EditText etUsername, etEmail, etAddress, etPhone;
//    Button btnSave;
//    ImageView ivProfilePic;
//    DatabaseHelper dbHelper;
//    String userEmail;
//
//    // Activity Result Launcher for picking image
//    private ActivityResultLauncher<Intent> pickImageLauncher;
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_profile);
//
//        etUsername = findViewById(R.id.etUsername);
//        etEmail = findViewById(R.id.etEmail);
//        etAddress = findViewById(R.id.etAddress);
//        etPhone = findViewById(R.id.etPhone);
//        btnSave = findViewById(R.id.btnSaveChanges);
//        ivProfilePic = findViewById(R.id.ivProfilePic);
//
//        dbHelper = new DatabaseHelper(this);
//
//        // Get email from intent
//        userEmail = getIntent().getStringExtra("userEmail");
//        if (userEmail == null) {
//            Toast.makeText(this, "No user email passed!", Toast.LENGTH_SHORT).show();
//            finish();
//            return;
//        }
//
//        // Load user data
//        loadUserData();
//
//        // ✅ Register image picker launcher
//        pickImageLauncher = registerForActivityResult(
//                new ActivityResultContracts.StartActivityForResult(),
//                result -> {
//                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
//                        Uri selectedImage = result.getData().getData();
//                        ivProfilePic.setImageURI(selectedImage);
//
//                        // Save image URI in database
//                        if (dbHelper.updateUserPhoto(userEmail, selectedImage.toString())) {
//                            Toast.makeText(this, "Profile photo updated!", Toast.LENGTH_SHORT).show();
//                        }
//                    }
//                });
//
//        // ✅ Click to change profile photo
//        ivProfilePic.setOnClickListener(v -> {
//            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
//            pickImageLauncher.launch(intent);
//        });
//
//        // ✅ Save profile details
//        btnSave.setOnClickListener(v -> {
//            String newUsername = etUsername.getText().toString();
//            String newAddress = etAddress.getText().toString();
//            String newPhone = etPhone.getText().toString();
//
//            if (dbHelper.updateUserDetails(userEmail, newUsername, newAddress, newPhone)) {
//                Toast.makeText(this, "Profile updated!", Toast.LENGTH_SHORT).show();
//            } else {
//                Toast.makeText(this, "Update failed!", Toast.LENGTH_SHORT).show();
//            }
//        });
//    }
//
//    private void loadUserData() {
//        Cursor cursor = dbHelper.getUserByEmail(userEmail);
//        if (cursor.moveToFirst()) {
//            etUsername.setText(cursor.getString(cursor.getColumnIndexOrThrow("username")));
//            etEmail.setText(cursor.getString(cursor.getColumnIndexOrThrow("email")));
//            etAddress.setText(cursor.getString(cursor.getColumnIndexOrThrow("address")));
//            etPhone.setText(cursor.getString(cursor.getColumnIndexOrThrow("phone")));
//
//            // Load photo if exists
//            String photoPath = cursor.getString(cursor.getColumnIndexOrThrow("photo"));
//            if (photoPath != null) {
//                ivProfilePic.setImageURI(Uri.parse(photoPath));
//            }
//        }
//        cursor.close();
//    }
//}
