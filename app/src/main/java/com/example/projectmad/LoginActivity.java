package com.example.projectmad;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.CheckBox;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout tilEmail, tilPassword;
    private TextInputEditText etEmail, etPassword;
    private CheckBox cbRemember;
    private MaterialButton btnLogin;
    private ProgressBar progress;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        cbRemember = findViewById(R.id.cbRemember);
        btnLogin = findViewById(R.id.btnLogin);
        progress = findViewById(R.id.progress);
        auth = FirebaseAuth.getInstance();

        btnLogin.setOnClickListener(v -> attemptLogin());
        findViewById(R.id.tvForgot).setOnClickListener(v -> sendPasswordReset());
        findViewById(R.id.btnToRegister).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    /** Returns the email if valid, otherwise shows the error and returns null. */
    private String validEmail() {
        String email = Ui.text(etEmail);
        if (email.isEmpty()) {
            tilEmail.setError("Email is required");
            return null;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Invalid email format");
            return null;
        }
        return email;
    }

    private void attemptLogin() {
        tilEmail.setError(null);
        tilPassword.setError(null);
        String email = validEmail();
        String password = etPassword.getText() == null ? "" : etPassword.getText().toString();
        boolean valid = email != null;
        if (password.isEmpty()) {
            tilPassword.setError("Password is required");
            valid = false;
        } else if (password.length() < 6) {
            tilPassword.setError("Password must be at least 6 characters");
            valid = false;
        }
        if (!valid) return;

        Ui.setLoading(btnLogin, progress, true);
        auth.signInWithEmailAndPassword(email, password).addOnCompleteListener(this, task -> {
            Ui.setLoading(btnLogin, progress, false);
            if (task.isSuccessful()) {
                Ui.setRememberMe(this, cbRemember.isChecked());
                Intent intent = new Intent(this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            } else {
                Snackbar.make(btnLogin, "Login failed: wrong email or password", Snackbar.LENGTH_LONG).show();
            }
        });
    }

    /** Firebase sends a password reset link to the typed email. */
    private void sendPasswordReset() {
        tilEmail.setError(null);
        String email = validEmail();
        if (email == null) return;
        Ui.setLoading(btnLogin, progress, true);
        auth.sendPasswordResetEmail(email).addOnCompleteListener(this, task -> {
            Ui.setLoading(btnLogin, progress, false);
            Snackbar.make(btnLogin, task.isSuccessful()
                    ? "Password reset link sent to " + email
                    : "Could not send reset email, check your connection", Snackbar.LENGTH_LONG).show();
        });
    }
}
