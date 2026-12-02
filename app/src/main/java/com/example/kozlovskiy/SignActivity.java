package com.example.kozlovskiy;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TabHost;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class SignActivity extends AppCompatActivity {
    private EditText LoginTextView, PasswordTextView;
    private EditText NewLoginTextView, NewPasswordTextView, NewAgeTextView, NewNameTextView, NewStateTextView;
    private CheckBox RememberCheckBox;
    private TabHost tabHost;
    private SharedPreferences preferences;
    private boolean requestInProgress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign);
        preferences = getSharedPreferences(Transform.APP_PREFERENCES, Context.MODE_PRIVATE);
        Init();
        CheckSignInInfo();
        FirebaseConfig.initialize(this);
    }

    private void Init() {
        tabHost = findViewById(R.id.tabHost);
        tabHost.setup();
        TabHost.TabSpec signIn = tabHost.newTabSpec("login");
        signIn.setIndicator(getString(R.string.tab_login));
        signIn.setContent(R.id.tabSignIn);
        tabHost.addTab(signIn);
        TabHost.TabSpec signUp = tabHost.newTabSpec("register");
        signUp.setIndicator(getString(R.string.tab_register));
        signUp.setContent(R.id.tabSignUp);
        tabHost.addTab(signUp);
        tabHost.setCurrentTab(0);

        LoginTextView = findViewById(R.id.LoginTextView);
        PasswordTextView = findViewById(R.id.PasswordTextView);
        NewLoginTextView = findViewById(R.id.NewLoginTextView);
        NewPasswordTextView = findViewById(R.id.NewPasswordTextView);
        NewAgeTextView = findViewById(R.id.NewAgeTextView);
        NewNameTextView = findViewById(R.id.NewNameTextView);
        NewStateTextView = findViewById(R.id.NewStateTextView);
        RememberCheckBox = findViewById(R.id.RememberCheckBox);
        styleTabs();
    }

    private void styleTabs() {
        for (int i = 0; i < tabHost.getTabWidget().getChildCount(); i++) {
            View tab = tabHost.getTabWidget().getChildAt(i);
            tab.setBackgroundResource(R.drawable.bg_tab_selected);
            tab.setPadding(8, 4, 8, 4);
        }
    }

    private void CheckSignInInfo() {
        String login = preferences.getString(Transform.LOGIN, "");
        String password = preferences.getString(Transform.PASSWORD, "");
        LoginTextView.setText(login);
        PasswordTextView.setText(password);
        RememberCheckBox.setChecked(!login.isEmpty() && !password.isEmpty());
    }

    private String getLogin() { return LoginTextView.getText().toString().trim(); }
    private String getPassword() { return PasswordTextView.getText().toString(); }
    private String getNewLogin() { return NewLoginTextView.getText().toString().trim(); }
    private String getNewPassword() { return NewPasswordTextView.getText().toString(); }
    private String getNewName() { return NewNameTextView.getText().toString().trim(); }
    private String getNewState() { return NewStateTextView.getText().toString().trim(); }
    private int getNewAge() { return Transform.parseIntOrDefault(NewAgeTextView.getText().toString(), 0); }

    public void SignIn(View view) {
        SignIn();
    }

    private void SignIn() {
        if (requestInProgress) return;
        if (Transform.isEmpty(getLogin()) || Transform.isEmpty(getPassword())) {
            animateEmptyFields(LoginTextView, PasswordTextView);
            vibrate();
            Toast.makeText(this, R.string.null_parameters, Toast.LENGTH_SHORT).show();
            return;
        }
        if (!FirebaseConfig.isConfigured()) {
            Toast.makeText(this, R.string.firebase_not_configured, Toast.LENGTH_LONG).show();
            return;
        }
        requestInProgress = true;
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference(UserStaticInfo.USERS_SIGN_IN_INFO).child(getLogin());
        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                requestInProgress = false;
                Object savedPassword = snapshot.child(UserStaticInfo.PASSWORD).getValue();
                Object profileId = snapshot.child(UserStaticInfo.PROFILE_ID).getValue();
                if (savedPassword != null && savedPassword.toString().equals(getPassword()) && profileId != null) {
                    if (RememberCheckBox.isChecked()) Transform.SaveUser(preferences, getLogin(), getPassword());
                    else preferences.edit().clear().apply();
                    goNext(profileId.toString(), getLogin(), getPassword());
                } else {
                    animateEmptyFields(LoginTextView, PasswordTextView);
                    vibrate();
                    Toast.makeText(SignActivity.this, R.string.cant_sign_in, Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                requestInProgress = false;
                Toast.makeText(SignActivity.this, error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    public void SignUp(View view) {
        if (requestInProgress) return;
        if (Transform.isEmpty(getNewLogin()) || Transform.isEmpty(getNewPassword()) ||
                Transform.isEmpty(getNewName()) || getNewAge() <= 0 || Transform.isEmpty(getNewState())) {
            animateEmptyFields(NewLoginTextView, NewPasswordTextView, NewNameTextView, NewAgeTextView, NewStateTextView);
            vibrate();
            Toast.makeText(this, R.string.null_parameters, Toast.LENGTH_SHORT).show();
            return;
        }
        if (!FirebaseConfig.isConfigured()) {
            Toast.makeText(this, R.string.firebase_not_configured, Toast.LENGTH_LONG).show();
            return;
        }
        requestInProgress = true;
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        DatabaseReference loginRef = database.getReference(UserStaticInfo.USERS_SIGN_IN_INFO).child(getNewLogin());
        loginRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.child(UserStaticInfo.PASSWORD).exists()) {
                    requestInProgress = false;
                    Toast.makeText(SignActivity.this, R.string.user_exists, Toast.LENGTH_SHORT).show();
                    animateEmptyFields(NewLoginTextView);
                    return;
                }
                String id = database.getReference(UserStaticInfo.USERS_PROFILE_INFO).push().getKey();
                if (id == null) {
                    requestInProgress = false;
                    Toast.makeText(SignActivity.this, "Не удалось создать профиль", Toast.LENGTH_SHORT).show();
                    return;
                }
                Map<String, Object> credentials = new HashMap<>();
                credentials.put(UserStaticInfo.PASSWORD, getNewPassword());
                credentials.put(UserStaticInfo.PROFILE_ID, id);
                Map<String, Object> profile = new HashMap<>();
                profile.put(UserStaticInfo.AGE, getNewAge());
                profile.put(UserStaticInfo.NAME, getNewName());
                profile.put(UserStaticInfo.STATE, getNewState());
                Map<String, Object> updates = new HashMap<>();
                updates.put(UserStaticInfo.USERS_SIGN_IN_INFO + "/" + getNewLogin(), credentials);
                updates.put(UserStaticInfo.USERS_PROFILE_INFO + "/" + id, profile);
                database.getReference().updateChildren(updates).addOnCompleteListener(task -> {
                    requestInProgress = false;
                    if (task.isSuccessful()) {
                        Transform.SaveUser(preferences, getNewLogin(), getNewPassword());
                        goNext(id, getNewLogin(), getNewPassword());
                    } else {
                        Toast.makeText(SignActivity.this, "Ошибка регистрации: " + (task.getException() == null ? "" : task.getException().getMessage()), Toast.LENGTH_LONG).show();
                    }
                });
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                requestInProgress = false;
                Toast.makeText(SignActivity.this, error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void goNext(String profileId, String login, String password) {
        UserStaticInfo.profileId = profileId;
        UserStaticInfo.currentLogin = login;
        if (RememberCheckBox.isChecked()) Transform.SaveUser(preferences, login, password);
        Intent intent = new Intent(this, LoadedUserDataActivity.class);
        intent.putExtra("profileId", profileId);
        intent.putExtra("login", login);
        startActivity(intent);
        finish();
    }

    private void animateEmptyFields(EditText... fields) {
        Animation animation = AnimationUtils.loadAnimation(this, R.anim.error_edit);
        for (EditText field : fields) {
            if (field.getText().toString().trim().isEmpty()) field.startAnimation(animation);
        }
    }

    private void vibrate() {
        try {
            if (Build.VERSION.SDK_INT >= 31) {
                VibratorManager manager = (VibratorManager) getSystemService(VIBRATOR_MANAGER_SERVICE);
                if (manager != null) manager.getDefaultVibrator().vibrate(VibrationEffect.createOneShot(120, VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                Vibrator vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
                if (vibrator != null) {
                    if (Build.VERSION.SDK_INT >= 26) vibrator.vibrate(VibrationEffect.createOneShot(120, VibrationEffect.DEFAULT_AMPLITUDE));
                    else vibrator.vibrate(120);
                }
            }
        } catch (Exception ignored) { }
    }
}
