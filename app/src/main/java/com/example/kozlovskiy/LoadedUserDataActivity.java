package com.example.kozlovskiy;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class LoadedUserDataActivity extends AppCompatActivity {
    private MediaPlayer mPlayer;
    private boolean soundEnabled = true;
    private Button SoundButton;
    private TextView WelcomeNameTextView, ProfileAgeTextView, ProfileStateTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loaded_user_data);
        Init();
        loadProfile();
    }

    private void Init() {
        WelcomeNameTextView = findViewById(R.id.WelcomeNameTextView);
        ProfileAgeTextView = findViewById(R.id.ProfileAgeTextView);
        ProfileStateTextView = findViewById(R.id.ProfileStateTextView);
        SoundButton = findViewById(R.id.SoundButton);
        mPlayer = MediaPlayer.create(this, R.raw.noise);
        if (mPlayer != null) {
            mPlayer.setVolume(0.16f, 0.16f);
            mPlayer.setLooping(true);
        }
        SoundButton.setOnClickListener(v -> toggleSound());
        updateSoundButton();
    }

    private void loadProfile() {
        String profileId = getIntent().getStringExtra("profileId");
        String login = getIntent().getStringExtra("login");
        if (profileId == null || profileId.isEmpty()) {
            WelcomeNameTextView.setText(login == null ? "Пользователь" : login);
            return;
        }
        FirebaseDatabase.getInstance().getReference(UserStaticInfo.USERS_PROFILE_INFO).child(profileId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        String name = snapshot.child(UserStaticInfo.NAME).getValue(String.class);
                        Long age = snapshot.child(UserStaticInfo.AGE).getValue(Long.class);
                        String state = snapshot.child(UserStaticInfo.STATE).getValue(String.class);
                        UserStaticInfo.currentName = name == null ? login : name;
                        UserStaticInfo.currentAge = age == null ? 0 : age.intValue();
                        UserStaticInfo.currentState = state == null ? "" : state;
                        WelcomeNameTextView.setText(UserStaticInfo.currentName);
                        ProfileAgeTextView.setText(getString(R.string.age_label) + ": " + UserStaticInfo.currentAge);
                        ProfileStateTextView.setText(getString(R.string.state_label) + ": " + UserStaticInfo.currentState);
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(LoadedUserDataActivity.this, error.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void toggleSound() {
        soundEnabled = !soundEnabled;
        if (mPlayer != null) {
            if (soundEnabled && !mPlayer.isPlaying()) mPlayer.start();
            else if (!soundEnabled && mPlayer.isPlaying()) mPlayer.pause();
        }
        updateSoundButton();
    }

    private void updateSoundButton() {
        SoundButton.setText(soundEnabled ? R.string.sound_on : R.string.sound_off);
    }

    public void OpenDirectory(android.view.View view) {
        startActivity(new Intent(this, MainActivity.class));
    }

    public void Logout(android.view.View view) {
        if (mPlayer != null && mPlayer.isPlaying()) mPlayer.pause();
        startActivity(new Intent(this, SignActivity.class));
        finish();
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (soundEnabled && mPlayer != null && !mPlayer.isPlaying()) mPlayer.start();
    }

    @Override
    protected void onPause() {
        if (mPlayer != null && mPlayer.isPlaying()) mPlayer.pause();
        super.onPause();
    }

    @Override
    protected void onStop() {
        if (mPlayer != null && mPlayer.isPlaying()) mPlayer.pause();
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        if (mPlayer != null) {
            if (mPlayer.isPlaying()) mPlayer.stop();
            mPlayer.release();
            mPlayer = null;
        }
        super.onDestroy();
    }
}
