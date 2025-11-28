package com.example.parcial2;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;

/**
 * HomeActivity es la pantalla principal de la aplicación.
 * Solo se puede acceder aquí después de un login exitoso.
 * Permite al usuario guardar registros de texto en la base de datos
 * y ver todos los registros guardados en una lista.
 */
public class HomeActivity extends AppCompatActivity {

    // Declaramos las vistas que vamos a usar
    private TextView tvUsername, tvRecordCount;
    private EditText etRecord;
    private Button btnSave, btnManage;
    private ListView lvRecords;
    private DBHelper dbHelper;

    // ArrayList para almacenar los registros que mostraremos en el ListView
    private ArrayList<String> recordsList;
    // Adapter que conecta el ArrayList con el ListView
    private ArrayAdapter<String> adapter;

    /**
     * onCreate se ejecuta cuando se crea la Activity.
     * Aquí inicializamos todas las vistas y configuramos los listeners.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Inicializar el DBHelper
        dbHelper = new DBHelper(this);

        // Conectar las variables con las vistas del XML
        tvUsername = findViewById(R.id.tvUsername);
        tvRecordCount = findViewById(R.id.tvRecordCount);
        etRecord = findViewById(R.id.etRecord);
        btnSave = findViewById(R.id.btnSave);
        btnManage = findViewById(R.id.btnManage);
        lvRecords = findViewById(R.id.lvRecords);

        // Obtener el nombre de usuario que se envió desde MainActivity
        String username = getIntent().getStringExtra("USERNAME");
        if (username != null) {
            tvUsername.setText("Usuario: " + username);
        }

        // Inicializar el ArrayList y el Adapter para el ListView
        recordsList = new ArrayList<>();
        // simple_list_item_1 es un layout predefinido de Android para listas simples
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, recordsList);
        lvRecords.setAdapter(adapter);

        // Configurar el botón de guardar
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveRecord();
            }
        });

        // Configurar el botón de gestionar notas
        btnManage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goToManage();
            }
        });

        // Cargar y mostrar los registros existentes cuando se abre la pantalla
        loadRecords();
    }

    /**
     * Este método se encarga de guardar un nuevo registro en la base de datos.
     * Toma el texto del EditText, lo valida, y lo guarda usando el DBHelper.
     */
    private void saveRecord() {
        // Obtener el texto del EditText
        String recordText = etRecord.getText().toString().trim();

        // Validar que no esté vacío
        if (recordText.isEmpty()) {
            Toast.makeText(this, "Por favor escribe algo para guardar", Toast.LENGTH_SHORT).show();
            return;
        }

        // Intentar guardar el registro usando el DBHelper
        boolean success = dbHelper.addRecord(recordText);

        if (success) {
            // Si se guardó correctamente, mostrar mensaje de éxito
            Toast.makeText(this, "Registro guardado exitosamente", Toast.LENGTH_SHORT).show();

            // Limpiar el campo de texto para que el usuario pueda escribir otro
            etRecord.setText("");

            // Recargar la lista de registros para mostrar el nuevo
            loadRecords();
        } else {
            // Si hubo un error al guardar
            Toast.makeText(this, "Error al guardar el registro", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Este método carga todos los registros de la base de datos y los muestra en el ListView.
     * También actualiza el contador de registros.
     *
     * Esta funcionalidad es OPCIONAL pero te da puntos extra según el parcial.
     */
    private void loadRecords() {
        // Limpiar la lista actual
        recordsList.clear();

        // Obtener todos los registros de la base de datos
        Cursor cursor = dbHelper.getAllRecords();

        // Verificar si hay registros
        if (cursor != null && cursor.moveToFirst()) {
            // moveToFirst() mueve el cursor al primer registro
            // Si devuelve true, significa que hay al menos un registro

            // Recorrer todos los registros
            do {
                // Obtener los índices de las columnas que nos interesan
                int textIndex = cursor.getColumnIndex("texto");
                int dateIndex = cursor.getColumnIndex("fecha");

                // Verificar que los índices sean válidos (mayores a -1)
                if (textIndex != -1 && dateIndex != -1) {
                    // Obtener el texto y la fecha del registro actual
                    String text = cursor.getString(textIndex);
                    String date = cursor.getString(dateIndex);

                    // Formatear el texto para mostrarlo bonito en la lista
                    // Mostramos la fecha y el texto
                    String displayText = date + "\n" + text;

                    // Agregar a la lista
                    recordsList.add(displayText);
                }
            } while (cursor.moveToNext()); // Continuar mientras haya más registros

            // Cerrar el cursor para liberar recursos
            cursor.close();
        }

        // Notificar al adapter que los datos cambiaron para que actualice la vista
        adapter.notifyDataSetChanged();

        // Actualizar el contador de registros
        int count = dbHelper.getRecordCount();
        tvRecordCount.setText("Registros guardados: " + count);

        // Mostrar un mensaje si no hay registros
        if (count == 0) {
            Toast.makeText(this, "No hay registros guardados aún", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Navega a la pantalla de gestión de notas (ManageActivity).
     * Esta es la pantalla OBLIGATORIA del FINAL que permite editar/eliminar/marcar favoritos.
     */
    private void goToManage() {
        Intent intent = new Intent(HomeActivity.this, ManageActivity.class);
        startActivity(intent);
    }

    /**
     * onResume se ejecuta cada vez que la Activity vuelve a estar visible.
     * Recargamos los registros aquí por si acaso cambiaron.
     */
    @Override
    protected void onResume() {
        super.onResume();
        loadRecords();
    }

    /**
     * onDestroy se ejecuta cuando la Activity se destruye.
     * Cerramos la conexión a la base de datos para liberar recursos.
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}