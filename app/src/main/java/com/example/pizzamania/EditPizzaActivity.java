package com.example.pizzamania;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.database.Cursor;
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
    Button btnSelectImage, btnUpdatePizza;
    Bitmap selectedBitmap;
    DatabaseHelper dbHelper;
    int pizzaId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_pizza); // reuse AddPizza layout

        etName = findViewById(R.id.etName);
        etPrice = findViewById(R.id.etPrice);
        etDesc = findViewById(R.id.etDesc);
        ivPizza = findViewById(R.id.ivPizza);
        btnSelectImage = findViewById(R.id.btnSelectImage);
        btnUpdatePizza = findViewById(R.id.btnAddPizza);

        btnUpdatePizza.setText("Update Pizza"); // change button text

        dbHelper = new DatabaseHelper(this);

        // Get pizza ID from Intent
        pizzaId = getIntent().getIntExtra("pizzaId", -1);
        if (pizzaId != -1) {
            loadPizzaData(pizzaId);
        }

        btnSelectImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, PICK_IMAGE);
        });

        btnUpdatePizza.setOnClickListener(v -> updatePizza());
    }

    private void loadPizzaData(int id) {
        Cursor cursor = dbHelper.getAllPizzas();
        if (cursor.moveToFirst()) {
            do {
                int currId = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID));
                if (currId == id) {
                    etName.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NAME)));
                    etPrice.setText(String.valueOf(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PRICE))));
                    etDesc.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DESC)));

                    byte[] imageBytes = cursor.getBlob(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_IMAGE));
                    selectedBitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                    ivPizza.setImageBitmap(selectedBitmap);
                    break;
                }
            } while (cursor.moveToNext());
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data){
        super.onActivityResult(requestCode, resultCode, data);
        if(requestCode == PICK_IMAGE && resultCode == RESULT_OK && data != null){
            Uri imageUri = data.getData();
            try {
                selectedBitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), imageUri);
                ivPizza.setImageBitmap(selectedBitmap);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void updatePizza(){
        String name = etName.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        String desc = etDesc.getText().toString().trim();

        if(name.isEmpty() || priceStr.isEmpty() || desc.isEmpty() || selectedBitmap == null){
            Toast.makeText(this, "All fields are required!", Toast.LENGTH_SHORT).show();
            return;
        }

        double price = Double.parseDouble(priceStr);
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        selectedBitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
        byte[] image = stream.toByteArray();

        boolean updated = dbHelper.updatePizza(pizzaId, name, price, desc, image);
        if(updated){
            Toast.makeText(this, "Pizza updated successfully!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to update pizza.", Toast.LENGTH_SHORT).show();
        }
    }
}
