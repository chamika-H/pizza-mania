package com.example.pizzamania;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class EditPizzaActivity extends AppCompatActivity {

    private static final int PICK_IMAGE = 1;

    EditText etName, etPrice, etDesc;
    ImageView ivPizza;
    Button btnSelectImage, btnUpdate;
    Bitmap selectedBitmap;
    DatabaseHelper dbHelper;
    Pizza pizza;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_pizza); // reuse the same layout as AddPizzaActivity

        etName = findViewById(R.id.etName);
        etPrice = findViewById(R.id.etPrice);
        etDesc = findViewById(R.id.etDesc);
        ivPizza = findViewById(R.id.ivPizza);
        btnSelectImage = findViewById(R.id.btnSelectImage);
        btnUpdate = findViewById(R.id.btnAddPizza);
        btnUpdate.setText("Update Pizza"); // change button text

        dbHelper = new DatabaseHelper(this);

        // get pizza id from intent
        int pizzaId = getIntent().getIntExtra("pizza_id", -1);
        if (pizzaId == -1) {
            Toast.makeText(this, "Invalid pizza!", Toast.LENGTH_SHORT).show();
            finish();
        }

        // load pizza details
        pizza = dbHelper.getPizzaById(pizzaId);
        if (pizza != null) {
            etName.setText(pizza.getName());
            etPrice.setText(String.valueOf(pizza.getPrice()));
            etDesc.setText(pizza.getDescription());

            if (pizza.getDbImage() != null) {
                selectedBitmap = BitmapFactory.decodeByteArray(pizza.getDbImage(), 0, pizza.getDbImage().length);
                ivPizza.setImageBitmap(selectedBitmap);
            }
        }

        // select new image
        btnSelectImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, PICK_IMAGE);
        });

        // update pizza
        btnUpdate.setOnClickListener(v -> updatePizza());
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE && resultCode == RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            try {
                selectedBitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), imageUri);
                ivPizza.setImageBitmap(selectedBitmap);
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void updatePizza() {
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

        // convert image to byte[]
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        selectedBitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
        byte[] image = stream.toByteArray();

        boolean updated = dbHelper.updatePizza(pizza.getId(), name, price, desc, image);
        if (updated) {
            Toast.makeText(this, "Pizza updated successfully!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to update pizza.", Toast.LENGTH_SHORT).show();
        }
    }
}
