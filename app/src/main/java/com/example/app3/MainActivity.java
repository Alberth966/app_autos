package com.example.app3;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    EditText etplaca, etmarca, etmodelo, etprecio;
    Gestor_bd Nueva_db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Quité EdgeToEdge.enable(this); porque da error si no tienes la clase

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            getWindow().setDecorFitsSystemWindows(false); // Para edge to edge básico
        }

        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etplaca = findViewById(R.id.placaa);
        etmarca = findViewById(R.id.marcaa);
        etmodelo = findViewById(R.id.modeloo);
        etprecio = findViewById(R.id.precioo);

        Nueva_db = new Gestor_bd(this,"ventas", null,1);
    }

    public void Registrar(View v){
        SQLiteDatabase bd = Nueva_db.getWritableDatabase();
        ContentValues Registrar = new ContentValues();
        Registrar.put("placa", etplaca.getText().toString());
        Registrar.put("marca", etmarca.getText().toString());
        Registrar.put("modelo", etmodelo.getText().toString());
        Registrar.put("precio", etprecio.getText().toString());
        bd.insert("vehiculos", null, Registrar);
        bd.close();
        Toast.makeText(this, "Vehiculo registrado con éxito", Toast.LENGTH_SHORT).show();
    }

    public void Actualizar(View v) {
        SQLiteDatabase bd = Nueva_db.getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("marca", etmarca.getText().toString());
        valores.put("modelo", etmodelo.getText().toString());
        valores.put("precio", etprecio.getText().toString());

        String placa = etplaca.getText().toString();

        int cantidad = bd.update("vehiculos", valores, "placa=?", new String[]{placa});
        bd.close();

        if (cantidad == 1) {
            Toast.makeText(this, "Vehículo actualizado con éxito", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "No se encontró el vehículo", Toast.LENGTH_SHORT).show();
        }
    }

    public void Eliminar(View v) {
        SQLiteDatabase bd = Nueva_db.getWritableDatabase();

        String placa = etplaca.getText().toString();

        int cantidad = bd.delete("vehiculos", "placa=?", new String[]{placa});
        bd.close();

        if (cantidad == 1) {
            Toast.makeText(this, "Vehículo eliminado con éxito", Toast.LENGTH_SHORT).show();
            // Limpiar campos al eliminar
            etplaca.setText("");
            etmarca.setText("");
            etmodelo.setText("");
            etprecio.setText("");
        } else {
            Toast.makeText(this, "No se encontró el vehículo", Toast.LENGTH_SHORT).show();
        }
    }

    // Método nuevo para Buscar vehículo por placa
    public void Buscar(View v) {
        SQLiteDatabase bd = Nueva_db.getReadableDatabase();

        String placa = etplaca.getText().toString();

        Cursor cursor = bd.rawQuery("SELECT marca, modelo, precio FROM vehiculos WHERE placa = ?", new String[]{placa});

        if (cursor.moveToFirst()) {
            etmarca.setText(cursor.getString(0));
            etmodelo.setText(cursor.getString(1));
            etprecio.setText(cursor.getString(2));
            Toast.makeText(this, "Vehículo encontrado", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Vehículo no encontrado", Toast.LENGTH_SHORT).show();
            etmarca.setText("");
            etmodelo.setText("");
            etprecio.setText("");
        }
        cursor.close();
        bd.close();
    }
}
