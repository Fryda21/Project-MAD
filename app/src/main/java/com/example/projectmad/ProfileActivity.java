package com.example.projectmad;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Locale;

/** Account page: profile header, ticket count, edit profile, change password, log out. */
public class ProfileActivity extends AppCompatActivity {

    private FirebaseUser user;
    private FirebaseFirestore db;
    private String phone = "";
    private TextView ticketsSubtitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            finish();
            return;
        }
        setContentView(R.layout.activity_profile);
        db = FirebaseFirestore.getInstance();

        findViewById(R.id.btnBack).setVisibility(View.GONE);   // Profile is a tab now
        NavBar.setup(this, R.id.nav_profile);
        findViewById(R.id.btnEdit).setOnClickListener(v -> openEdit());

        View tickets = addRow(findViewById(R.id.rowTickets), R.drawable.ic_orders, "My Orders",
                "Loading…", v -> startActivity(new Intent(this, MyTicketsActivity.class)));
        ticketsSubtitle = tickets.findViewById(R.id.tvRowSubtitle);

        LinearLayout settings = findViewById(R.id.groupSettings);
        addRow(settings, R.drawable.ic_person, "Edit profile", "Name and phone number", v -> openEdit());
        addRow(settings, R.drawable.ic_lock, "Change password", "Keep your account safe", v -> changePassword());

        LinearLayout others = findViewById(R.id.groupOthers);
        addRow(others, R.drawable.ic_info, "About Cinema Ticket", "App info and team", v -> showAbout());
        View logout = addRow(others, R.drawable.ic_logout, "Log out", null, v -> confirmLogout());
        int red = ContextCompat.getColor(this, R.color.crimson);
        ((TextView) logout.findViewById(R.id.tvRowTitle)).setTextColor(red);
        ((ImageView) logout.findViewById(R.id.ivIcon)).setColorFilter(red);
        logout.findViewById(R.id.ivChevron).setVisibility(View.GONE);
    }

    @Override
    protected void onResume() {
        super.onResume();
        showUser();            // also refreshes after returning from Edit Profile
        loadProfile();
    }

    private View addRow(LinearLayout parent, int icon, String title, String subtitle, View.OnClickListener click) {
        View row = LayoutInflater.from(this).inflate(R.layout.item_menu_row, parent, false);
        ((ImageView) row.findViewById(R.id.ivIcon)).setImageResource(icon);
        ((TextView) row.findViewById(R.id.tvRowTitle)).setText(title);
        TextView sub = row.findViewById(R.id.tvRowSubtitle);
        if (subtitle == null) sub.setVisibility(View.GONE);
        else sub.setText(subtitle);
        row.setOnClickListener(click);
        parent.addView(row);
        return row;
    }

    private void showUser() {
        String name = user.getDisplayName();
        if (name == null || name.isEmpty()) name = user.getEmail();
        ((TextView) findViewById(R.id.tvAvatar)).setText(name.substring(0, 1).toUpperCase(Locale.ROOT));
        ((TextView) findViewById(R.id.tvName)).setText(name);
        ((TextView) findViewById(R.id.tvEmail)).setText(user.getEmail());
        TextView tvPhone = findViewById(R.id.tvPhone);
        tvPhone.setText(phone);
        tvPhone.setVisibility(phone.isEmpty() ? View.GONE : View.VISIBLE);
    }

    /** Phone number from Firestore "users/{uid}" and the number of tickets from "bookings". */
    private void loadProfile() {
        db.collection("users").document(user.getUid()).get().addOnSuccessListener(this, doc -> {
            String p = doc.getString("phone");
            phone = p == null ? "" : p;
            showUser();
        });
        db.collection("bookings").whereEqualTo("userId", user.getUid()).get()
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        int count = task.getResult().size();
                        ticketsSubtitle.setText(count == 0 ? "No bookings yet"
                                : count + (count == 1 ? " booking" : " bookings"));
                    } else {
                        ticketsSubtitle.setText("See your bookings");
                    }
                });
    }

    private void openEdit() {
        Intent intent = new Intent(this, EditProfileActivity.class);
        intent.putExtra(EditProfileActivity.EXTRA_PHONE, phone);
        startActivity(intent);
    }

    private void changePassword() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_change_password, null);
        TextInputLayout tilCurrent = view.findViewById(R.id.tilCurrent);
        TextInputLayout tilNew = view.findViewById(R.id.tilNew);
        TextInputLayout tilConfirm = view.findViewById(R.id.tilConfirm);
        TextInputEditText etCurrent = view.findViewById(R.id.etCurrent);
        TextInputEditText etNew = view.findViewById(R.id.etNew);
        TextInputEditText etConfirm = view.findViewById(R.id.etConfirm);

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle("Change password")
                .setView(view)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", null)   // set below so a wrong input keeps the dialog open
                .show();
        Button save = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        save.setOnClickListener(v -> {
            String current = etCurrent.getText() == null ? "" : etCurrent.getText().toString();
            String next = etNew.getText() == null ? "" : etNew.getText().toString();
            String confirm = etConfirm.getText() == null ? "" : etConfirm.getText().toString();
            tilCurrent.setError(current.isEmpty() ? "Enter your current password" : null);
            tilNew.setError(next.length() < 6 ? "At least 6 characters" : null);
            tilConfirm.setError(!next.equals(confirm) ? "Passwords do not match" : null);
            if (current.isEmpty() || next.length() < 6 || !next.equals(confirm)) return;

            save.setEnabled(false);
            // Firebase needs a recent login before changing the password
            AuthCredential credential = EmailAuthProvider.getCredential(user.getEmail(), current);
            user.reauthenticate(credential).addOnCompleteListener(this, auth -> {
                if (!auth.isSuccessful()) {
                    save.setEnabled(true);
                    tilCurrent.setError("Current password is wrong");
                    return;
                }
                user.updatePassword(next).addOnCompleteListener(this, update -> {
                    save.setEnabled(true);
                    if (update.isSuccessful()) {
                        dialog.dismiss();
                        Toast.makeText(this, "Password changed", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Could not change password, try again", Toast.LENGTH_LONG).show();
                    }
                });
            });
        });
    }

    private void showAbout() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Cinema Ticket")
                .setMessage("Version 1.0\n\nA cinema ticket booking app made for the Mobile Application "
                        + "Development course.\n\nMovie data and images: The Movie Database (TMDB).")
                .setPositiveButton("OK", null)
                .show();
    }

    private void confirmLogout() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Log out")
                .setMessage("Are you sure you want to log out?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Log out", (d, w) -> {
                    FirebaseAuth.getInstance().signOut();
                    Intent intent = new Intent(this, LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                })
                .show();
    }
}
