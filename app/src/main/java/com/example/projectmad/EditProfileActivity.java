package com.example.projectmad;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Edit name and phone number: saved to Firebase Auth (display name) and Firestore "users/{uid}". */
public class EditProfileActivity extends AppCompatActivity {

    public static final String EXTRA_PHONE = "phone";

    private FirebaseUser user;
    private TextInputLayout tilName, tilPhone;
    private TextInputEditText etName, etPhone;
    private TextView tvAvatar;
    private MaterialButton btnSave;
    private ProgressBar progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            finish();
            return;
        }
        setContentView(R.layout.activity_edit_profile);

        tilName = findViewById(R.id.tilName);
        tilPhone = findViewById(R.id.tilPhone);
        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        tvAvatar = findViewById(R.id.tvAvatar);
        btnSave = findViewById(R.id.btnSave);
        progress = findViewById(R.id.progress);

        etName.setText(user.getDisplayName());
        etPhone.setText(getIntent().getStringExtra(EXTRA_PHONE));
        ((TextInputEditText) findViewById(R.id.etEmail)).setText(user.getEmail());
        updateAvatar();
        etName.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) {
                tilName.setError(null);
                updateAvatar();
            }
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> save());
    }

    private void updateAvatar() {
        String name = Ui.text(etName);
        tvAvatar.setText(name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase(Locale.ROOT));
    }

    private void save() {
        String name = Ui.text(etName);
        String phone = Ui.text(etPhone);
        tilName.setError(null);
        tilPhone.setError(null);

        if (!Validation.isValidName(name)) {
            tilName.setError("Name must be at least 3 characters");
            return;
        }
        if (!phone.isEmpty() && !Validation.isValidPhone(phone)) {
            tilPhone.setError("Enter a valid number, e.g. 081234567890");
            return;
        }

        Ui.setLoading(btnSave, progress, true);
        UserProfileChangeRequest request = new UserProfileChangeRequest.Builder()
                .setDisplayName(name).build();
        user.updateProfile(request).addOnCompleteListener(this, authTask -> {
            if (!authTask.isSuccessful()) {
                Ui.setLoading(btnSave, progress, false);
                Toast.makeText(this, "Could not update profile, check your connection", Toast.LENGTH_LONG).show();
                return;
            }
            Map<String, Object> data = new HashMap<>();
            data.put("name", name);
            data.put("phone", phone);
            data.put("email", user.getEmail());
            data.put("updatedAt", System.currentTimeMillis());
            FirebaseFirestore.getInstance().collection("users").document(user.getUid())
                    .set(data, SetOptions.merge())
                    .addOnCompleteListener(this, dbTask -> {
                        Ui.setLoading(btnSave, progress, false);
                        if (dbTask.isSuccessful()) {
                            Toast.makeText(this, "Profile updated", Toast.LENGTH_SHORT).show();
                            setResult(RESULT_OK);
                            finish();
                        } else {
                            Toast.makeText(this, "Name saved, but the phone number could not be saved",
                                    Toast.LENGTH_LONG).show();
                        }
                    });
        });
    }
}
