package com.example.parcial2;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

/**
 * MainActivity es la pantalla de Login, la primera que ve el usuario.
 * Aquí el usuario ingresa sus credenciales y el sistema verifica si son correctas
 * consultando la base de datos a través del DBHelper.
 */
public class MainActivity extends AppCompatActivity {

    // Declaramos las vistas que vamos a usar
    private EditText etUsername, etPassword;
    private Button btnLogin;
    private DBHelper dbHelper;

    /**
     * onCreate es el método que se ejecuta cuando se crea la Activity.
     * Es como el "constructor" de una Activity. Aquí inicializamos todo.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Esto conecta este código Java con el layout XML que creamos
        setContentView(R.layout.activity_main);

        // Inicializar el DBHelper para poder consultar la base de datos
        dbHelper = new DBHelper(this);

        // Conectar las variables Java con las vistas del XML usando sus IDs
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);

        // Configurar qué pasa cuando el usuario hace clic en el botón de login
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Llamar al método que maneja el login
                handleLogin();
            }
        });
    }

    /**
     * Este método se encarga de todo el proceso de login:
     * 1. Obtiene lo que el usuario escribió en los campos
     * 2. Valida que no estén vacíos
     * 3. Consulta la base de datos para verificar las credenciales
     * 4. Si son correctas, abre la pantalla principal
     * 5. Si son incorrectas, muestra un mensaje de error
     */
    private void handleLogin() {
        // Obtener el texto de los EditText y eliminar espacios al inicio/fin con trim()
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Validar que los campos no estén vacíos
        if (username.isEmpty()) {
            // Toast es un mensaje pequeño que aparece brevemente en pantalla
            Toast.makeText(this, "Por favor ingresa un usuario", Toast.LENGTH_SHORT).show();
            return; // Salir del método sin continuar
        }

        if (password.isEmpty()) {
            Toast.makeText(this, "Por favor ingresa una contraseña", Toast.LENGTH_SHORT).show();
            return;
        }

        // Usar el DBHelper para verificar si el usuario existe en la base de datos
        boolean isValidUser = dbHelper.checkUser(username, password);

        if (isValidUser) {
            // ¡Login exitoso! Mostrar mensaje de bienvenida
            Toast.makeText(this, "Bienvenido, " + username + "!", Toast.LENGTH_SHORT).show();

            // Crear un Intent para abrir la pantalla principal
            // Un Intent es como un "sobre" que contiene instrucciones para Android
            Intent intent = new Intent(MainActivity.this, HomeActivity.class);

            // Opcionalmente, podemos enviar el nombre de usuario a la siguiente pantalla
            intent.putExtra("USERNAME", username);

            // Iniciar la nueva Activity
            startActivity(intent);

            // Opcional: cerrar esta Activity para que el usuario no pueda volver
            // al login presionando el botón "atrás"
            // finish();

        } else {
            // Login fallido: las credenciales no coinciden con ningún usuario en la DB
            Toast.makeText(this, "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show();

            // Opcional: limpiar el campo de contraseña por seguridad
            etPassword.setText("");
        }
    }

    /**
     * onDestroy se ejecuta cuando la Activity se destruye.
     * Es importante cerrar la conexión a la base de datos para liberar recursos.
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}