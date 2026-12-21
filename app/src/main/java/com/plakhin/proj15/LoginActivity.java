package com.plakhin.proj15;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.plakhin.proj15.dao.AppDatabase;
import com.plakhin.proj15.Role;


import java.util.concurrent.Executors;

public class LoginActivity extends AppCompatActivity {

    private EditText emailInput;
    private EditText displayNameInput;
    private EditText passwordInput;
    private TextView title;
    private TextView switchMode;
    private Button submitButton;

    private boolean isRegisterMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        title = findViewById(R.id.title);
        emailInput = findViewById(R.id.email_input);
        displayNameInput = findViewById(R.id.display_name_input);
        passwordInput = findViewById(R.id.password_input);
        submitButton = findViewById(R.id.submit_button);
        switchMode = findViewById(R.id.switch_mode);

        submitButton.setOnClickListener(v -> submit());
        switchMode.setOnClickListener(v -> toggleMode());
    }

    private void toggleMode() {
        isRegisterMode = !isRegisterMode;
        if (isRegisterMode) {
            title.setText("Регистрация");
            displayNameInput.setVisibility(android.view.View.VISIBLE);
            submitButton.setText("Создать аккаунт");
            switchMode.setText("Уже есть аккаунт? Войти");
        } else {
            title.setText("Вход");
            displayNameInput.setVisibility(android.view.View.GONE);
            submitButton.setText("Войти");
            switchMode.setText("Нет аккаунта? Зарегистрироваться");
        }
    }

    private void submit() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString();
        String displayName = displayNameInput.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()
                || (isRegisterMode && displayName.isEmpty())) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }

        if (isRegisterMode) {
            register(email, displayName, password);
        } else {
            login(email, password);
        }
    }

    private void login(String email, String password) {
        String passwordHash = PasswordUtils.sha256(password);
        AppDatabase db = AppDatabase.getDatabase(this);

        Executors.newSingleThreadExecutor().execute(() -> {
            User user = db.userDao().getUserByCredentials(email, passwordHash);

            runOnUiThread(() -> {
                if (user == null) {
                    Toast.makeText(this, "Неверный email или пароль",
                            Toast.LENGTH_SHORT).show();
                } else if (!user.isActive) {
                    Toast.makeText(this, "Аккаунт заблокирован",
                            Toast.LENGTH_SHORT).show();
                } else {
                    Intent intent = new Intent(this, MainActivity.class);
                    intent.putExtra("user_id", user.id);
                    intent.putExtra("USER_LOGIN", user.displayName); // для greetingText
                    intent.putExtra("display_name", user.displayName);
                    intent.putExtra("role_id", user.roleId);

                    startActivity(intent);
                    finish();
                }
            });
        });
    }

    private void register(String email, String displayName, String password) {
        String passwordHash = PasswordUtils.sha256(password);
        AppDatabase db = AppDatabase.getDatabase(this);

        Executors.newSingleThreadExecutor().execute(() -> {
            User existing = db.userDao().getUserByEmail(email);

            if (existing == null) {
                // на всякий случай гарантируем наличие ролей
                if (db.roleDao().count() == 0) {
                    Role admin = new Role();
                    admin.id = 1;
                    admin.name = "admin";
                    admin.title = "Администратор";

                    Role userRole = new Role();
                    userRole.id = 2;
                    userRole.name = "user";
                    userRole.title = "Пользователь";

                    db.roleDao().insert(admin, userRole);
                }

                try {
                    db.userDao().insertUser(new User(email, passwordHash, displayName));
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Аккаунт создан, теперь войдите",
                                Toast.LENGTH_LONG).show();
                        toggleMode();
                    });
                } catch (Exception e) {
                    runOnUiThread(() -> Toast.makeText(this,
                            "Не удалось создать аккаунт", Toast.LENGTH_LONG).show());
                }
            } else {
                runOnUiThread(() -> Toast.makeText(this,
                        "Такой email уже зарегистрирован", Toast.LENGTH_SHORT).show());
            }
        });
    }

}
