package com.example.myapplication2;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.View;
import android.media.MediaPlayer;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private EditText etSeconds;
    private EditText etPassword;
    private EditText etConfirmPassword;
    private Button btnSetPassword;
    private Button btnLock;
    private ClockCountdownView clockCountdown;
    private LinearLayout layoutPasswordMode;
    private LinearLayout layoutTimerMode;
    private Handler handler;
    private MediaPlayer mediaPlayer;
    private Runnable lockRunnable;
    private Runnable countdownRunnable;
    private long remainingTime;
    private PasswordManager passwordManager;
    private boolean isPasswordSettingMode = false;
    
    private AlertDialog permissionDialog = null;
    
    private static final double DEFAULT_MINUTES = 15.0;
    
    private BroadcastReceiver unlockReceiver;
    private boolean isReceiverRegistered = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        handler = new Handler(Looper.getMainLooper());
        passwordManager = new PasswordManager(this);

        etSeconds = findViewById(R.id.et_seconds);
        etPassword = findViewById(R.id.et_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);
        btnSetPassword = findViewById(R.id.btn_set_password);
        btnLock = findViewById(R.id.btn_lock);
        clockCountdown = findViewById(R.id.clock_countdown);
        layoutPasswordMode = findViewById(R.id.layout_password_mode);
        layoutTimerMode = findViewById(R.id.layout_timer_mode);

        if (!passwordManager.isPasswordSet()) {
            showPasswordSettingMode();
        } else {
            showTimerMode();
        }

        btnSetPassword.setOnClickListener(v -> handleSetPassword());
        btnLock.setOnClickListener(v -> startDelayedLock());
        
        registerUnlockReceiver();
        checkPermissions();
    }
    
    private void registerUnlockReceiver() {
        unlockReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if ("com.example.myapplication2.UNLOCK_SUCCESS".equals(intent.getAction())) {
                    etSeconds.setText(String.valueOf((int) DEFAULT_MINUTES));
                    startDelayedLock();
                }
            }
        };
        
        IntentFilter filter = new IntentFilter("com.example.myapplication2.UNLOCK_SUCCESS");
        registerReceiver(unlockReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        isReceiverRegistered = true;
    }

    private boolean canDrawOverlays() {
        return Settings.canDrawOverlays(this);
    }

    private void checkPermissions() {
        if (!canDrawOverlays()) {
            showPermissionDialog(1);
        } else {
            dismissPermissionDialog();
        }
    }

    private void dismissPermissionDialog() {
        if (permissionDialog != null && permissionDialog.isShowing()) {
            permissionDialog.dismiss();
            permissionDialog = null;
        }
    }

    private void showPermissionDialog(int step) {
        if (permissionDialog != null && permissionDialog.isShowing()) {
            return;
        }
        
        String title, message;
        
        if (step == 1) {
            title = "⚠️ 步骤1/2：设置显示浮窗权限";
            message = "为了实现屏幕锁定功能，必须授权以下权限：\n\n" +
                "━━━━━━━━━━━━━━━━━━━━\n" +
                "【显示浮窗权限】\n" +
                "━━━━━━━━━━━━━━━━━━━━\n" +
                "1. 点击「去授权」按钮\n" +
                "2. 找到本应用\n" +
                "3. 开启「显示在其他应用的上层」开关\n\n" +
                "━━━━━━━━━━━━━━━━━━━━\n" +
                "⚠️ 请先完成第一步，再进行下一步！\n" +
                "━━━━━━━━━━━━━━━━━━━━";
        } else {
            title = "⚠️ 步骤2/2：设置后台弹出界面权限";
            message = "━━━━━━━━━━━━━━━━━━━━\n" +
                "【后台弹出界面权限】\n" +
                "━━━━━━━━━━━━━━━━━━━━\n" +
                "⚠️ 必须开启此权限，否则锁定功能无法正常工作！\n\n" +
                "设置路径：\n" +
                "设置 → 应用 → 特殊权限 → 后台弹出界面 → 允许本应用\n\n" +
                "部分手机路径：\n" +
                "• 设置 → 应用 → 本应用 → 权限 → 允许后台弹出界面\n" +
                "• 设置 → 应用 → 本应用 → 后台弹出界面 → 允许\n\n" +
                "━━━━━━━━━━━━━━━━━━━━\n" +
                "⚠️ 两个权限都必须开启才能正常使用！\n" +
                "━━━━━━━━━━━━━━━━━━━━";
        }
        
        permissionDialog = new AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("去授权", (dialog, which) -> {
                if (step == 1) {
                    requestOverlayPermission();
                } else {
                    requestBackgroundPermission();
                }
            })
            .setNegativeButton("查看详细教程", (dialog, which) -> {
                showPermissionTutorial();
            })
            .setCancelable(false)
            .create();
        
        permissionDialog.setCanceledOnTouchOutside(false);
        permissionDialog.show();
        
        Button positiveButton = permissionDialog.getButton(AlertDialog.BUTTON_POSITIVE);
        if (positiveButton != null) {
            positiveButton.setTextSize(16);
        }
    }

    private void requestOverlayPermission() {
        Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName()));
        startActivity(intent);
    }

    private void requestBackgroundPermission() {
        try {
            Intent intent = new Intent(Settings.ACTION_APPLICATION_SETTINGS);
            startActivity(intent);
        } catch (Exception e) {
            Intent intent = new Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS);
            startActivity(intent);
        }
    }

    private void showPermissionTutorial() {
        new AlertDialog.Builder(this)
            .setTitle("📖 权限设置详细教程")
            .setMessage("请按以下步骤操作：\n\n" +
                "【步骤1：显示浮窗权限】\n" +
                "1. 打开手机「设置」\n" +
                "2. 点击「应用」\n" +
                "3. 点击「特殊权限」\n" +
                "4. 找到「弹出窗口在其他应用的上层」\n" +
                "5. 找到本应用，点击开启\n\n" +
                "【步骤2：后台弹出界面权限】\n" +
                "1. 打开手机「设置」\n" +
                "2. 点击「应用」\n" +
                "3. 点击「特殊权限」\n" +
                "4. 找到「后台弹出界面」\n" +
                "5. 找到本应用，点击允许\n\n" +
                "💡 提示：\n" +
                "• 不同手机品牌路径可能略有不同\n" +
                "• 可使用设置搜索功能搜索「后台弹出界面」\n" +
                "• 部分手机在「特殊权限」页面直接有「后台弹出界面」选项")
            .setPositiveButton("我知道了", null)
            .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        checkPermissions();
    }

    private void showPasswordSettingMode() {
        isPasswordSettingMode = true;
        layoutPasswordMode.setVisibility(LinearLayout.VISIBLE);
        layoutTimerMode.setVisibility(LinearLayout.GONE);
        Toast.makeText(this, "请先设置解锁密码", Toast.LENGTH_LONG).show();
    }

    private void showTimerMode() {
        isPasswordSettingMode = false;
        layoutPasswordMode.setVisibility(LinearLayout.GONE);
        layoutTimerMode.setVisibility(LinearLayout.VISIBLE);
        setupSecretClickListener();
        etSeconds.setText(String.valueOf((int) DEFAULT_MINUTES));
        startDelayedLock();
    }

    private int secretClickCount = 0;
    private static final int SECRET_CLICKS_REQUIRED = 5;
    
    private void setupSecretClickListener() {
        clockCountdown.setOnClickListener(v -> {
            secretClickCount++;
            if (secretClickCount >= SECRET_CLICKS_REQUIRED) {
                secretClickCount = 0;
                showChangePasswordDialog();
            }
        });
    }

    private void showChangePasswordDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_change_password, null);
        EditText etOldPassword = dialogView.findViewById(R.id.et_old_password);
        EditText etNewPassword = dialogView.findViewById(R.id.et_new_password);
        EditText etConfirmNewPassword = dialogView.findViewById(R.id.et_confirm_new_password);

        new AlertDialog.Builder(this)
            .setTitle("修改密码")
            .setView(dialogView)
            .setPositiveButton("确认", (dialog, which) -> {
                String oldPwd = etOldPassword.getText().toString();
                String newPwd = etNewPassword.getText().toString();
                String confirmPwd = etConfirmNewPassword.getText().toString();

                if (oldPwd.isEmpty() || newPwd.isEmpty() || confirmPwd.isEmpty()) {
                    Toast.makeText(this, "请填写所有字段", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!passwordManager.verifyPassword(oldPwd)) {
                    Toast.makeText(this, "原密码错误", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (newPwd.length() < 4) {
                    Toast.makeText(this, "新密码长度至少4位", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!newPwd.equals(confirmPwd)) {
                    Toast.makeText(this, "两次输入的新密码不一致", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (passwordManager.setPassword(newPwd)) {
                    Toast.makeText(this, "密码修改成功", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "密码修改失败", Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("取消", null)
            .show();
    }

    private void handleSetPassword() {
        String password = etPassword.getText().toString();
        String confirmPassword = etConfirmPassword.getText().toString();

        if (password.isEmpty()) {
            Toast.makeText(this, "请输入密码", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 4) {
            Toast.makeText(this, "密码长度至少4位", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "两次输入的密码不一致", Toast.LENGTH_SHORT).show();
            return;
        }

        if (passwordManager.setPassword(password)) {
            Toast.makeText(this, "密码设置成功", Toast.LENGTH_SHORT).show();
            showTimerMode();
        } else {
            Toast.makeText(this, "密码设置失败", Toast.LENGTH_SHORT).show();
        }
    }

    private void startDelayedLock() {
        String minutesStr = etSeconds.getText().toString().trim();
        double minutes;

        if (minutesStr.isEmpty()) {
            minutes = DEFAULT_MINUTES;
        } else {
            try {
                minutes = Double.parseDouble(minutesStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "请输入有效数字", Toast.LENGTH_SHORT).show();
                return;
            }
            if (minutes <= 0) {
                Toast.makeText(this, "时间必须大于0", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        if (lockRunnable != null) {
            handler.removeCallbacks(lockRunnable);
        }
        if (countdownRunnable != null) {
            handler.removeCallbacks(countdownRunnable);
        }

        long delayMillis = (long) (minutes * 60 * 1000L);
        remainingTime = delayMillis;
        clockCountdown.setTotalTime(delayMillis);
        updateCountdownDisplay();

        mediaPlayer = MediaPlayer.create(MainActivity.this, R.raw.lock_sound);
        mediaPlayer.setOnCompletionListener(mp -> {
            mp.release();
            mediaPlayer = null;
        });

        lockRunnable = new Runnable() {
            @Override
            public void run() {
                if (mediaPlayer != null) {
                    mediaPlayer.start();
                }
                Intent intent = new Intent(MainActivity.this, LockScreenActivity.class);
                // 锁定后显示30分钟倒计时
                long unlockDelayMillis = 30 * 60 * 1000L; // 30分钟
                intent.putExtra("remaining_time", unlockDelayMillis);
                intent.putExtra("total_time", unlockDelayMillis);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                           Intent.FLAG_ACTIVITY_CLEAR_TOP |
                           Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                Toast.makeText(MainActivity.this, "屏幕已锁定", Toast.LENGTH_SHORT).show();
            }
        };

        countdownRunnable = new Runnable() {
            @Override
            public void run() {
                remainingTime -= 1000;
                if (remainingTime > 0) {
                    updateCountdownDisplay();
                    handler.postDelayed(this, 1000);
                }
            }
        };

        handler.postDelayed(lockRunnable, delayMillis);
        handler.postDelayed(countdownRunnable, 1000);
        
        String timeText = minutes % 1 == 0 ? String.format("%.0f", minutes) : String.format("%.1f", minutes);
        Toast.makeText(this, timeText + "分钟后屏幕将锁定", Toast.LENGTH_SHORT).show();
    }

    private void updateCountdownDisplay() {
        clockCountdown.setRemainingTime(remainingTime);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        if (handler != null) {
            if (lockRunnable != null) {
                handler.removeCallbacks(lockRunnable);
            }
            if (countdownRunnable != null) {
                handler.removeCallbacks(countdownRunnable);
            }
        }
        if (isReceiverRegistered && unlockReceiver != null) {
            unregisterReceiver(unlockReceiver);
            isReceiverRegistered = false;
        }
    }
}
