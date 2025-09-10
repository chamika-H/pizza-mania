package com.example.pizzamania;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class AddPizzaActivity extends AppCompatActivity {

    private static final int PICK_IMAGE = 1;

    EditText etName, etPrice, etDesc;
    ImageView ivPizza;
    Button btnSelectImage, btnAddPizza;
    Bitmap selectedBitmap;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_pizza);

        etName = findViewById(R.id.etName);
        etPrice = findViewById(R.id.etPrice);
        etDesc = findViewById(R.id.etDesc);
        ivPizza = findViewById(R.id.ivPizza);
        btnSelectImage = findViewById(R.id.btnSelectImage);
        btnAddPizza = findViewById(R.id.btnAddPizza);

        dbHelper = new DatabaseHelper(this);

        // 📌 Select image from gallery
        btnSelectImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, PICK_IMAGE);
        });

        // 📌 Add pizza to DB
        btnAddPizza.setOnClickListener(v -> addPizza());
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE && resultCode == RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            try {
                selectedBitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), imageUri);
                ivPizza.setImageBitmap(selectedBitmap); // preview image
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void addPizza() {
        String name = etName.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        String desc = etDesc.getText().toString().trim();

        if (name.isEmpty() || priceStr.isEmpty() || desc.isEmpty() || selectedBitmap == null) {
            Toast.makeText(this, "All fields are required!", Toast.LENGTH_SHORT).show();
            return;
        }

        double price;
        try {
            price = Double.parseDouble(priceStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid price!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Convert image to byte[]
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        selectedBitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
        byte[] image = stream.toByteArray();

        // Insert into DB
        boolean inserted = dbHelper.addPizza(name, price, desc, image);

        if (inserted) {
            Toast.makeText(this, "Pizza added successfully!", Toast.LENGTH_SHORT).show();
            clearFields();
            finish(); // go back to previous screen
        } else {
            Toast.makeText(this, "Failed to add pizza.", Toast.LENGTH_SHORT).show();
        }
    }

    // reset fields after adding
    private void clearFields() {
        etName.setText("");
        etPrice.setText("");
        etDesc.setText("");
        ivPizza.setImageResource(0);
        selectedBitmap = null;
    }
}
