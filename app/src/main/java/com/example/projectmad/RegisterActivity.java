package com.example.projectmad;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

/**
 * Register form: Text input (name, email), Password input, CheckBox (terms) and Button.
 */
public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout tilName, tilEmail, tilPassword, tilConfirm;
    private TextInputEditText etName, etEmail, etPassword, etConfirm;
    private MaterialButton btnRegister;
    private ProgressBar progress;
    private TextView tvTermsError;
    private CheckBox cbTerms;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        tilName = findViewById(R.id.tilName);
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        tilConfirm = findViewById(R.id.tilConfirm);
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirm);
        btnRegister = findViewById(R.id.btnRegister);
        progress = findViewById(R.id.progress);
        auth = FirebaseAuth.getInstance();
        setupTerms();

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.tvToLogin).setOnClickListener(v -> finish());
        btnRegister.setOnClickListener(v -> attemptRegister());
    }

    private void setupTerms() {
        cbTerms = findViewById(R.id.cbTerms);
        tvTermsError = findViewById(R.id.tvTermsError);
        cbTerms.setOnCheckedChangeListener((b, checked) -> { if (checked) tvTermsError.setVisibility(View.GONE); });
    }

    private void attemptRegister() {
        String name = Ui.text(etName);
        String email = Ui.text(etEmail);
        String password = etPassword.getText() == null ? "" : etPassword.getText().toString();
        String confirm = etConfirm.getText() == null ? "" : etConfirm.getText().toString();

        tilName.setError(null);
        tilEmail.setError(null);
        tilPassword.setError(null);
        tilConfirm.setError(null);
        boolean valid = true;
        if (name.length() < 3) {
            tilName.setError("Name must be at least 3 characters");
            valid = false;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError(email.isEmpty() ? "Email is required" : "Invalid email format");
            valid = false;
        }
        if (password.length() < 6) {
            tilPassword.setError("Password must be at least 6 characters");
            valid = false;
        }
        if (!confirm.equals(password)) {
            tilConfirm.setError("Passwords do not match");
            valid = false;
        }
        if (!cbTerms.isChecked()) {
            tvTermsError.setVisibility(View.VISIBLE);
            valid = false;
        }
        if (!valid) return;

        Ui.setLoading(btnRegister, progress, true);
        auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(this, task -> {
            if (!task.isSuccessful()) {
                Ui.setLoading(btnRegister, progress, false);
                String message = task.getException() instanceof FirebaseAuthUserCollisionException
                        ? "Email is already registered, please log in"
                        : "Registration failed, check your internet connection";
                Snackbar.make(btnRegister, message, Snackbar.LENGTH_LONG).show();
                return;
            }
            FirebaseUser user = auth.getCurrentUser();
            if (user == null) return;
            user.updateProfile(new UserProfileChangeRequest.Builder().setDisplayName(name).build());
            saveUserProfile(user.getUid(), name, email);
        });
    }

    /** Save the user profile to Firestore collection "users", document id = uid. */
    private void saveUserProfile(String uid, String name, String email) {
        Map<String, Object> data = new HashMap<>();
        data.put("name", name);
        data.put("email", email);
        data.put("createdAt", System.currentTimeMillis());

        FirebaseFirestore.getInstance().collection("users").document(uid).set(data)
                .addOnCompleteListener(this, task -> {
                    Ui.setLoading(btnRegister, progress, false);
                    Toast.makeText(this, "Account created. Welcome, " + name + "!", Toast.LENGTH_SHORT).show();
                    Ui.setRememberMe(this, true);
                    Intent intent = new Intent(this, MainActivity.class);
                    intent.putExtra(MainActivity.EXTRA_USER_NAME, name);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                });
    }
}
