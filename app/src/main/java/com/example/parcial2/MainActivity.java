package com.example.parcial2;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import com.google.android.material.textfield.TextInputEditText;

/**
 * MainActivity - Pantalla de Login MEJORADA para el FINAL
 *
 * Esta es la pantalla de inicio de la aplicación AnotAR.
 * Permite al usuario iniciar sesión con credenciales existentes
 * o navegar a la pantalla de registro para crear una cuenta nueva.
 *
 * Cambios para el final:
 * - Diseño mejorado con Material Design
 * - Logo de AnotAR visible
 * - Link para ir a la pantalla de registro
 * - Colores personalizados de la marca
 */
public class MainActivity extends AppCompatActivity {

    // Declaración de vistas
    private TextInputEditText etUsername, etPassword;
    private Button btnLogin;
    private TextView tvRegisterLink;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicializar el DBHelper para poder consultar la base de datos
        dbHelper = new DBHelper(this);

        // Conectar las variables Java con las vistas del XML usando sus IDs
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegisterLink = findViewById(R.id.tvRegisterLink);

        // Configurar qué pasa cuando el usuario hace clic en el botón de login
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleLogin();
            }
        });

        // Configurar el link para ir al registro
        tvRegisterLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goToRegister();
            }
        });
    }

    /**
     * Maneja todo el proceso de login:
     * 1. Obtiene lo que el usuario escribió en los campos
     * 2. Valida que no estén vacíos
     * 3. Consulta la base de datos para verificar las credenciales
     * 4. Si son correctas, abre la pantalla principal
     * 5. Si son incorrectas, muestra un mensaje de error
     */
    private void handleLogin() {
        // Obtener el texto de los campos y eliminar espacios al inicio/fin
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Validar que los campos no estén vacíos
        if (username.isEmpty()) {
            Toast.makeText(this, R.string.error_empty_username, Toast.LENGTH_SHORT).show();
            etUsername.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            Toast.makeText(this, R.string.error_empty_password, Toast.LENGTH_SHORT).show();
            etPassword.requestFocus();
            return;
        }

        // Usar el DBHelper para verificar si el usuario existe en la base de datos
        boolean isValidUser = dbHelper.checkUser(username, password);

        if (isValidUser) {
            // ¡Login exitoso! Mostrar mensaje de bienvenida
            String welcomeMessage = getString(R.string.success_login, username);
            Toast.makeText(this, welcomeMessage, Toast.LENGTH_SHORT).show();

            // Crear un Intent para abrir la pantalla principal
            Intent intent = new Intent(MainActivity.this, HomeActivity.class);

            // Enviar el nombre de usuario a la siguiente pantalla
            intent.putExtra("USERNAME", username);

            // Iniciar la nueva Activity
            startActivity(intent);

            // Opcional: cerrar esta Activity para que el usuario no pueda volver
            // al login presionando el botón "atrás"
            // finish();

        } else {
            // Login fallido: las credenciales no coinciden con ningún usuario en la DB
            Toast.makeText(this, R.string.error_invalid_credentials, Toast.LENGTH_SHORT).show();

            // Limpiar el campo de contraseña por seguridad
            etPassword.setText("");
            etPassword.requestFocus();
        }
    }

    /**
     * Navega a la pantalla de Registro (RegisterActivity).
     * Se llama cuando el usuario hace clic en "Regístrate".
     */
    private void goToRegister() {
        Intent intent = new Intent(MainActivity.this, RegisterActivity.class);
        startActivity(intent);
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