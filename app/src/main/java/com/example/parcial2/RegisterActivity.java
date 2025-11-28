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
 * RegisterActivity - Pantalla de Registro de Usuarios
 *
 * Esta Activity permite a los usuarios crear una nueva cuenta en la aplicación.
 * Valida que todos los campos estén completos, que las contraseñas coincidan,
 * y que el usuario no exista previamente en la base de datos.
 *
 * Requisito específico del FINAL de Programación Móvil.
 */
public class RegisterActivity extends AppCompatActivity {

    // Declaración de vistas
    private TextInputEditText etUsername, etEmail, etPassword, etConfirmPassword;
    private Button btnRegister;
    private TextView tvLoginLink;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Inicializar el DBHelper para acceder a la base de datos
        dbHelper = new DBHelper(this);

        // Conectar las variables con las vistas del layout
        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);
        tvLoginLink = findViewById(R.id.tvLoginLink);

        // Configurar el botón de registro
        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleRegister();
            }
        });

        // Configurar el link para ir al login
        tvLoginLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goToLogin();
            }
        });
    }

    /**
     * Maneja todo el proceso de registro:
     * 1. Obtiene los datos de los campos
     * 2. Valida que no estén vacíos
     * 3. Valida que las contraseñas coincidan
     * 4. Verifica que el usuario no exista
     * 5. Registra el nuevo usuario en la base de datos
     * 6. Redirige al login
     */
    private void handleRegister() {
        // Obtener los valores de los campos y eliminar espacios
        String username = etUsername.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        // === VALIDACIONES ===

        // Validar que el usuario no esté vacío
        if (username.isEmpty()) {
            Toast.makeText(this, R.string.error_empty_username, Toast.LENGTH_SHORT).show();
            etUsername.requestFocus(); // Poner el cursor en este campo
            return;
        }

        // Validar que el email no esté vacío
        if (email.isEmpty()) {
            Toast.makeText(this, R.string.error_empty_email, Toast.LENGTH_SHORT).show();
            etEmail.requestFocus();
            return;
        }

        // Validar que la contraseña no esté vacía
        if (password.isEmpty()) {
            Toast.makeText(this, R.string.error_empty_password, Toast.LENGTH_SHORT).show();
            etPassword.requestFocus();
            return;
        }

        // Validar que la confirmación de contraseña no esté vacía
        if (confirmPassword.isEmpty()) {
            Toast.makeText(this, R.string.error_empty_confirm_password, Toast.LENGTH_SHORT).show();
            etConfirmPassword.requestFocus();
            return;
        }

        // Validar que las contraseñas coincidan
        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, R.string.error_passwords_dont_match, Toast.LENGTH_SHORT).show();
            etConfirmPassword.setText(""); // Limpiar el campo de confirmación
            etConfirmPassword.requestFocus();
            return;
        }

        // Validar que la contraseña tenga al menos 6 caracteres (buena práctica)
        if (password.length() < 6) {
            Toast.makeText(this, "La contraseña debe tener al menos 6 caracteres", Toast.LENGTH_SHORT).show();
            etPassword.requestFocus();
            return;
        }

        // === REGISTRO EN LA BASE DE DATOS ===

        // Intentar registrar el usuario usando el DBHelper
        boolean success = dbHelper.registerUser(username, email, password);

        if (success) {
            // ¡Registro exitoso!
            Toast.makeText(this, R.string.success_register, Toast.LENGTH_LONG).show();

            // Opcional: Limpiar los campos
            clearFields();

            // Redirigir al login después de un registro exitoso
            // El usuario deberá iniciar sesión con sus nuevas credenciales
            goToLogin();

        } else {
            // El registro falló, probablemente porque el usuario ya existe
            Toast.makeText(this, R.string.error_user_exists, Toast.LENGTH_LONG).show();
            etUsername.requestFocus();
        }
    }

    /**
     * Limpia todos los campos del formulario.
     * Útil después de un registro exitoso o para resetear el formulario.
     */
    private void clearFields() {
        etUsername.setText("");
        etEmail.setText("");
        etPassword.setText("");
        etConfirmPassword.setText("");
    }

    /**
     * Navega a la pantalla de Login (MainActivity).
     * Se puede llamar cuando el usuario hace clic en "Ya tienes cuenta? Inicia Sesión"
     * o después de un registro exitoso.
     */
    private void goToLogin() {
        Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
        startActivity(intent);
        finish(); // Cerrar esta Activity para que no quede en el back stack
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

    /**
     * Maneja el botón "atrás" del dispositivo.
     * Si el usuario presiona atrás desde el registro, lo llevamos al login.
     */
    @Override
    public void onBackPressed() {
        super.onBackPressed();
        goToLogin();
    }
}