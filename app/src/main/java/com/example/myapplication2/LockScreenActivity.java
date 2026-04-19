package com.example.myapplication2;

import android.app.Activity;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class LockScreenActivity extends Activity {
    private EditText etPassword;
    private TextView tvError;
    private PasswordManager passwordManager;
    private boolean isUnlocked = false;
    private static boolean isActive = false;
    
    private int resetClickCount = 0;
    private Handler resetClickHandler = new Handler();
    private static final int RESET_CLICKS_REQUIRED = 5;
    private static final long RESET_CLICK_TIMEOUT = 1000;
    
    private Runnable resetClickTimeoutRunnable = new Runnable() {
        @Override
        public void run() {
            resetClickCount = 0;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        getWindow().addFlags(
            WindowManager.LayoutParams.FLAG_SECURE |
            WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED |
            WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON |
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON |
            WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD |
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
        );
        
        setContentView(R.layout.activity_lock_screen);

        passwordManager = new PasswordManager(this);
        etPassword = findViewById(R.id.et_unlock_password);
        tvError = findViewById(R.id.tv_error);
        Button btnUnlock = findViewById(R.id.btn_unlock);
        View hiddenResetArea = findViewById(R.id.hidden_reset_area);

        btnUnlock.setOnClickListener(v -> attemptUnlock());
        
        hiddenResetArea.setOnClickListener(v -> handleResetClick());

        isUnlocked = false;
        isActive = true;
    }

    private void handleResetClick() {
        resetClickHandler.removeCallbacks(resetClickTimeoutRunnable);
        resetClickCount++;
        
        if (resetClickCount >= RESET_CLICKS_REQUIRED) {
            resetClickCount = 0;
            if (passwordManager.setPassword("1234")) {
                Toast.makeText(this, "密码已重置为1234", Toast.LENGTH_SHORT).show();
            }
        } else {
            resetClickHandler.postDelayed(resetClickTimeoutRunnable, RESET_CLICK_TIMEOUT);
        }
    }

    private void attemptUnlock() {
        String password = etPassword.getText().toString();
        
        if (password.isEmpty()) {
            tvError.setText("请输入密码");
            return;
        }

        if (passwordManager.verifyPassword(password)) {
            Toast.makeText(this, "解锁成功", Toast.LENGTH_SHORT).show();
            isUnlocked = true;
            isActive = false;
            
            Intent broadcastIntent = new Intent("com.example.myapplication2.UNLOCK_SUCCESS");
            sendBroadcast(broadcastIntent);
            
            finish();
        } else {
            tvError.setText("密码错误，请重试");
            etPassword.setText("");
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (!isUnlocked && isActive) {
            Intent intent = new Intent(this, LockScreenActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | 
                           Intent.FLAG_ACTIVITY_CLEAR_TOP |
                           Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        isActive = false;
        resetClickHandler.removeCallbacks(resetClickTimeoutRunnable);
    }

    @Override
    public void onBackPressed() {
    }
}
