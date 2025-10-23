package bluetooth.gamepad;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Service;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothHidDevice;
import android.bluetooth.BluetoothHidDeviceAppQosSettings;
import android.bluetooth.BluetoothHidDeviceAppSdpSettings;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothProfile;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.os.Vibrator;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GamepadActivity extends Activity {
    private static final String TAG = "GamepadActivity";
    private BluetoothAdapter bluetoothAdapter;
    private BluetoothHidDevice hidDevice;
    private BluetoothDevice hostDevice; // 目标主机设备
    private final ExecutorService executor = Executors.newCachedThreadPool();
    private String gamepadName;
    private boolean isWindowsDInputMode = false;

    // The gamePadCode array is 6 bytes long and represents the report data for a hid gamePad.
    // gamePadCode[0] and gamePadCode[1] represents the buttons' states of the gamePad. Assigned by using the formula: gamePadCode[0] |= 1; gamePadCode[0] &= ~1;
    // gamePadCode[2] represents the X axis value of the gamePad. Assigned normally.
    // gamePadCode[3] represents the Y axis value of the gamePad. Assigned normally.
    // gamePadCode[4] represents the Z axis value of the gamePad. Assigned normally.
    // gamePadCode[5] represents the Rx/Rz axis value of the gamePad. Assigned normally.
    public static byte[] gamePadCode = {0x00, 0x00, 0x00, 0x00, 0x00, 0x00};

    private static final byte[] hidGamePadDescriptorDInput = new byte[]{
            0x05, 0x01,  //Usage Page (Generic Desktop Ctrls)
            0x09, 0x05,  //Usage (Game Pad)
            (byte) 0xA1, 0x01,  //Collection (Application)
            0x05, 0x09,  //  Usage Page (Button)
            0x19, 0x01,  //  Usage Minimum (Button 1)
            0x29, 0x10,  //  Usage Maximum (Button 16)
            0x15, 0x00,  //  Logical Minimum (0)
            0x25, 0x01,  //  Logical Maximum (1)
            0x75, 0x01,  //  Report Size (1)
            (byte) 0x95, 0x10,  //  Report Count (16)
            (byte) 0x81, 0x02,  //  Input (Data,Var,Abs,No Wrap,Linear,Preferred State,No Null Position)
            0x05, 0x01,  //  Usage Page (Generic Desktop Ctrls)
//            0x16, 0x01, (byte) 0x80,  //   Logical Minimum (-32767)
//            0x26, (byte) 0xFF, 0x7F,  //   Logical Maximum (32767)
            0x15, (byte) 0x81, //   Logical Minimum (-127)
            0x25, 0x7F, //   Logical Maximum (127)
            0x09, 0x30,  //  Usage (X)
            0x09, 0x31,  //  Usage (Y)
            0x09, 0x32,  //  Usage (Z)
            0x09, 0x33,  //  Usage (Rx)
            0x75, 0x08,  //  Report Size (8)
            (byte) 0x95, 0x04,  //  Report Count (4)
            (byte) 0x81, 0x02,  //  Input (Data,Var,Abs,No Wrap,Linear,Preferred State,No Null Position)
            (byte) 0xC0,        //End Col
    };

    private static final byte[] hidGamePadDescriptorHid = new byte[]{
            0x05, 0x01,  //Usage Page (Generic Desktop Ctrls)
            0x09, 0x05,  //Usage (Game Pad)
            (byte) 0xA1, 0x01,  //Collection (Application)
            0x05, 0x09,  //  Usage Page (Button)
            0x09, 0x01,       // Usage (Button 1) A
            0x09, 0x02,       // Usage (Button 2) B
            0x09, 0x04,       // Usage (Button 4) X
            0x09, 0x05,       // Usage (Button 5) Y
            0x09, 0x09,       // Usage (Button 9) TL2/LB
            0x09, 0x0A,       // Usage (Button 10) TR2/RB
            0x09, 0x07,       // Usage (Button 7) TL/LT
            0x09, 0x08,       // Usage (Button 8) TR/RT
            0x09, 0x0B,       // Usage (Button 11) SELECT
            0x09, 0x0C,       // Usage (Button 12) START
            0x09, 0x0E,       // Usage (Button 14) SELECT
            0x09, 0x0F,       // Usage (Button 15) START
            0x15, 0x00,  //  Logical Minimum (0)
            0x25, 0x01,  //  Logical Maximum (1)
            0x75, 0x01,  //  Report Size (1)
            (byte) 0x95, 0x0C,  //  Report Count (12)
            (byte) 0x81, 0x02,  //  Input (Data,Var,Abs,No Wrap,Linear,Preferred State,No Null Position)

            0x05, 0x01,  //  Usage Page (Generic Desktop Ctrls)
            0x09, 0x39,       //   Usage (Hat switch)
            0x15, 0x00,       //   Logical Minimum (0)
            0x25, 0x08,       //   Logical Maximum (8)
            0x35, 0x00,       //   Physical Minimum (0)
            0x46, 0x3B, 0x01, //   Physical Maximum (315) (单位角度)
            0x65, 0x14,       //   Unit (Eng Rot: Degree)
            0x75, 0x04,       //   Report Size (4 bits)
            (byte) 0x95, 0x01,       //   Report Count (1)
            (byte) 0x81, 0x02,       //   Input (Data,Var,Abs)

            0x05, 0x01,  //  Usage Page (Generic Desktop Ctrls)
//            0x16, 0x01, (byte) 0x80,  //   Logical Minimum (-32767)
//            0x26, (byte) 0xFF, 0x7F,  //   Logical Maximum (32767)
            0x15, (byte) 0x81, //   Logical Minimum (-127)
            0x25, 0x7F, //   Logical Maximum (127)
            0x09, 0x30,  //  Usage (X)
            0x09, 0x31,  //  Usage (Y)
            0x09, 0x32,  //  Usage (Z)
            0x09, 0x35,  //  Usage (Rz)
            0x75, 0x08,  //  Report Size (8)
            (byte) 0x95, 0x04,  //  Report Count (4)
            (byte) 0x81, 0x02,  //  Input (Data,Var,Abs,No Wrap,Linear,Preferred State,No Null Position)
            (byte) 0xC0,        //End Col
    };
    private boolean vibrate = false;
    private Vibrator vibrator = null;

    private void vibrate(int time) {
        if (!vibrate) return;
        if (vibrator == null) {
            vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        }
        vibrator.vibrate(time);
    }

    private final SharedPreferences.OnSharedPreferenceChangeListener listener = (sharedPreferences, s) -> {
        switch (s) {
            case "vibrate":
                vibrate = sharedPreferences.getBoolean(s, true);
                break;
        }
    };

    private void initPermissions() {
        // Android 12+ 权限检查
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // Android 12+
            List<String> permissionsToRequest = new ArrayList<>();

            if (checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                permissionsToRequest.add(Manifest.permission.BLUETOOTH_CONNECT);
            }
            if (checkSelfPermission(Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED) {
                permissionsToRequest.add(Manifest.permission.BLUETOOTH_SCAN);
            }

            if (!permissionsToRequest.isEmpty()) {
                requestPermissions(permissionsToRequest.toArray(new String[0]), 1);
                return;
            }
        } else {
            if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1);
                return;
            }
        }

        if (!((PowerManager) getSystemService(Service.POWER_SERVICE)).isIgnoringBatteryOptimizations(getPackageName()))
            startActivity(new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:" + getPackageName())));

    }

    private void initHidDevice() {
        if (checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    Activity#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for Activity#requestPermissions for more details.
            return;
        }
        // 连接 HID profile
        bluetoothAdapter.getProfileProxy(this, new BluetoothProfile.ServiceListener() {
            @Override
            public void onServiceConnected(int profile, BluetoothProfile proxy) {
                if (profile == BluetoothProfile.HID_DEVICE) {
                    hidDevice = (BluetoothHidDevice) proxy;
//                    Log.d(TAG, "HID Device profile connected");
                    hidDeviceProfileConnected = true;
                    refreshStatusButton(true);
                    registerApp();  // 注册 HID App
                }
            }

            @Override
            public void onServiceDisconnected(int profile) {
//                Log.d(TAG, "HID Device profile disconnected");
                hidDeviceProfileConnected = false;
                refreshStatusButton(true);
            }
        }, BluetoothProfile.HID_DEVICE);
    }

    public static byte floatToByte127(float f) {
        // 1. 限幅到 [-1, 1]
        float clamped = Math.max(-1f, Math.min(1f, f));
        // 2. 乘以 127 并四舍五入
        int scaled = Math.round(clamped * 127f);
        // 3. 强转为 byte
        return (byte) scaled;
    }

    public static short floatToShort32767(float f) {
        // 1. 限幅到 [-1, 1]
        float clamped = Math.max(-1f, Math.min(1f, f));
        // 2. 乘以 32767 并四舍五入
        int scaled = Math.round(clamped * 32767f);
        // 3. 强转为 short
        return (short) scaled;
    }

    private Button statusButton;
    private boolean hidDeviceProfileConnected = false, hidAppRegistered = false;
    private int hidDeviceConnectionState = 0;
    public SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setUI();


        sharedPreferences = getSharedPreferences("data", 0);
        isWindowsDInputMode = sharedPreferences.getBoolean("isWindowsDInputMode", false);
        gamepadName = sharedPreferences.getString("gamepadName", "My Gamepad");
        vibrate = sharedPreferences.getBoolean("vibrate", true);
        if (sharedPreferences.getBoolean("first", true)) {
            showHelp(true);
            Constraints.writeSharedPref(sharedPreferences);
            sharedPreferences.edit().putBoolean("first", false).apply();
        }
        initPermissions();
        ensureBluetoothEnabled();
        initHidDevice();
        initButtons();


        registerReceiver(discoveryReceiver, new IntentFilter(BluetoothDevice.ACTION_FOUND), Context.RECEIVER_EXPORTED);
        registerReceiver(bondReceiver, new IntentFilter(BluetoothDevice.ACTION_BOND_STATE_CHANGED), Context.RECEIVER_EXPORTED);

        sharedPreferences.registerOnSharedPreferenceChangeListener(listener);
    }

    private void setUI() {
        Window window = getWindow();
        window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
            window.setNavigationBarContrastEnforced(false);
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(Color.TRANSPARENT);
        window.getAttributes().layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false);
            WindowInsetsController insetsController = getWindow().getInsetsController();
            if (insetsController != null) {
                insetsController.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.displayCutout());
                insetsController.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        }
    }

    private void ensureBluetoothEnabled() {



        BluetoothManager manager = (BluetoothManager) getSystemService(Context.BLUETOOTH_SERVICE);
        bluetoothAdapter = manager.getAdapter();

        if (bluetoothAdapter == null) {
            Toast.makeText(this, "设备不支持蓝牙", Toast.LENGTH_SHORT).show();
            return;
        }

        if (checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    Activity#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for Activity#requestPermissions for more details.
            return;
        }

        if (!bluetoothAdapter.isEnabled()) {
            try {
                Intent enableBtIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
                startActivity(enableBtIntent);
            } catch (Exception e) {
                // 如果被限制，则跳转到设置页
                Intent intent = new Intent(Settings.ACTION_BLUETOOTH_SETTINGS);
                startActivity(intent);
            }
        }
    }
    private void showHelp(boolean showWarning) {
        AlertDialog.Builder dialog = new AlertDialog.Builder(this)
                .setMessage(R.string.help_content)
                .setTitle(R.string.help_title);
        if (showWarning) {
            dialog.setPositiveButton(R.string.understand, (dialogInterface, i) -> new AlertDialog.Builder(GamepadActivity.this)
                    .setTitle(R.string.important_title)
                    .setMessage(R.string.important_content)
                    .setCancelable(false)
                    .setPositiveButton(R.string.understand, null)
                    .show());
        } else {
            dialog.setPositiveButton(R.string.understand, null);
        }
        dialog.setNeutralButton(R.string.close, null).show();
    }

    private void showSelectTargetSystem() {
        final String[] options = {"Android/Linux", "Windows"};  // 两个选项文本
        final int[] selectedIndex = {sharedPreferences.getBoolean("isWindowsDInputMode", false) ? 1 : 0};               // 默认选中

        new AlertDialog.Builder(this)
                .setTitle(R.string.switch_host)
                .setSingleChoiceItems(options, selectedIndex[0], (dialog, which) -> {
                    selectedIndex[0] = which;  // 记录用户选择
                })
                .setPositiveButton(R.string.confirm, (dialog, which) -> {
                    // 点击“理解了”后的处理
                    if (selectedIndex[0] == 0) {
                        sharedPreferences.edit().putBoolean("isWindowsDInputMode", false).apply();
                    } else {
                        sharedPreferences.edit().putBoolean("isWindowsDInputMode", true).apply();
                    }
                    Toast.makeText(this, R.string.switch_success_toast, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.close, null)
                .show();
    }

    private void showSettingDialog() {

        Button editGamepadNameButton = new Button(this);
        editGamepadNameButton.setText(String.format(getString(R.string.gamepad_name), gamepadName));
        editGamepadNameButton.setBackground(null);
        editGamepadNameButton.setAllCaps(false);
        editGamepadNameButton.setTextColor(getColor(R.color.bgWhite));
        editGamepadNameButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        editGamepadNameButton.setOnClickListener(v -> showEditGamepadName());

        // 在某个 Activity 或 Fragment 中
        RelativeLayout relativeLayout = new RelativeLayout(this);
        RelativeLayout.LayoutParams relativeParams = new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
        relativeParams.topMargin = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 10, getResources().getDisplayMetrics());
        relativeLayout.setLayoutParams(relativeParams);

// 创建 TextView
        TextView textView = new TextView(this);
        RelativeLayout.LayoutParams textParams = new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
        textParams.addRule(RelativeLayout.ALIGN_PARENT_END);
        textParams.addRule(RelativeLayout.CENTER_IN_PARENT);
        int textViewMarginHorizontal = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 20, getResources().getDisplayMetrics());
        textParams.setMargins(textViewMarginHorizontal, 0, textViewMarginHorizontal, 0);
        textView.setLayoutParams(textParams);
        textView.setGravity(Gravity.END);
        textView.setText("ⓘ");
        textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        textView.setTypeface(textView.getTypeface(), Typeface.BOLD);
        textView.setOnClickListener(view -> showVibrateHelp());

// 创建 Switch
        Switch vibrateSwitch = new Switch(this);
        vibrateSwitch.setChecked(sharedPreferences.getBoolean("vibrate", true));
        vibrateSwitch.setText(R.string.vibrate);
        vibrateSwitch.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        vibrateSwitch.setOnCheckedChangeListener((compoundButton, b) -> sharedPreferences.edit().putBoolean("vibrate", b).apply());


        RelativeLayout.LayoutParams switchParams = new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.WRAP_CONTENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
        switchParams.addRule(RelativeLayout.CENTER_IN_PARENT);
        vibrateSwitch.setLayoutParams(switchParams);
        vibrateSwitch.setGravity(Gravity.CENTER);


        Button configureActitivyButton = new Button(this);
        configureActitivyButton.setText(R.string.custom_button);
        configureActitivyButton.setBackground(null);
        configureActitivyButton.setAllCaps(false);
        configureActitivyButton.setTextColor(getColor(R.color.bgWhite));
        configureActitivyButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        configureActitivyButton.setOnClickListener(v -> {
            startActivity(new Intent(this, ConfigureActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK).putExtra("reopenGamepadActitivy", true));
            finish();
        });

// 添加子视图到 RelativeLayout
        relativeLayout.addView(textView);
        relativeLayout.addView(vibrateSwitch);


        int marginHorizontal = (int) (22 * getResources().getDisplayMetrics().density); // 16dp
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(marginHorizontal, 0, marginHorizontal, 0);

        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setGravity(Gravity.CENTER);
        container.addView(editGamepadNameButton, params);
        container.addView(relativeLayout, params);
        container.addView(configureActitivyButton, params);

        new AlertDialog.Builder(this)
                .setTitle(R.string.settings)
                .setView(container)
                .setPositiveButton(R.string.close, null)
                .create().show();
    }

    private void showVibrateHelp() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.vibrate)
                .setMessage(R.string.vibrate_help)
                .setPositiveButton(R.string.close, null)
                .create().show();
    }

    private void showEditGamepadName() {
        final EditText input = new EditText(this);
        input.setHint(R.string.input_gamepad_name);
        input.setSelectAllOnFocus(true);
        input.setSingleLine();

        // 预填当前名称
        String currentName = sharedPreferences.getString("gamepadName", "My Gamepad");
        input.setText(currentName);

        // 包裹 EditText 以设置 margin
        FrameLayout container = new FrameLayout(this);
        int marginHorizontal = (int) (22 * getResources().getDisplayMetrics().density); // 16dp
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(marginHorizontal, 0, marginHorizontal, 0);
        container.addView(input, params);

        new AlertDialog.Builder(this)
                .setTitle(R.string.change_name)
                .setView(container)
                .setPositiveButton(R.string.confirm, (d, which) -> {
                    String newName = input.getText().toString().trim();
                    if (!newName.isEmpty()) {
                        sharedPreferences.edit().putString("gamepadName", newName).apply();
                        Toast.makeText(this, R.string.change_name_success, Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this, R.string.name_not_null, Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.close, null)
                .create().show();
    }


    private void initButtons() {
        float density = getResources().getDisplayMetrics().density;

        FrameLayout container = new FrameLayout(this);

        Button switchTargetSystemButton = new Button(this);
        switchTargetSystemButton.setText(String.format(getString(R.string.target_host), isWindowsDInputMode ? "Windows" : "Android/Linux"));
        switchTargetSystemButton.setBackground(null);
        switchTargetSystemButton.setAllCaps(false);
        switchTargetSystemButton.setTextColor(getColor(R.color.bgWhite));
        switchTargetSystemButton.setOnClickListener(v -> showSelectTargetSystem());
        FrameLayout.LayoutParams switchTargetSystemButtonParams = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        switchTargetSystemButtonParams.gravity = Gravity.START | Gravity.TOP;
        switchTargetSystemButtonParams.topMargin = 20;
        container.addView(switchTargetSystemButton, switchTargetSystemButtonParams);

        statusButton = new Button(this);
        statusButton.setAllCaps(false);
        statusButton.setBackground(null);
        statusButton.setTextColor(getColor(R.color.bgWhite));
        statusButton.setText(R.string.hid1_connecting);
        statusButton.setOnClickListener(v -> {
            refreshStatusButton(false);
            if (!hidDeviceProfileConnected) {
                Toast.makeText(this, R.string.retry_reconnect_toast, Toast.LENGTH_SHORT).show();
                initHidDevice();
                return;
            }
            if (!hidAppRegistered) {
                Toast.makeText(this, R.string.retry_register_toast, Toast.LENGTH_SHORT).show();
                registerApp();
                return;
            }
            if (hidDeviceConnectionState != BluetoothProfile.STATE_CONNECTED) {
                showBluetoothDeviceDialog();
                return;
            }
            Toast.makeText(this, R.string.connection_ok_toast, Toast.LENGTH_SHORT).show();
            showBluetoothDeviceDialog();
        });
        statusButton.setOnLongClickListener(v -> {
            showHelp(false);
            return true;
        });
        FrameLayout.LayoutParams statusButtonParams = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        statusButtonParams.gravity = Gravity.CENTER | Gravity.TOP;
        statusButtonParams.topMargin = 20;
        container.addView(statusButton, statusButtonParams);


        Button settingButton = new Button(this);
        settingButton.setText(R.string.settings);
        settingButton.setBackground(null);
        settingButton.setAllCaps(false);
        settingButton.setCompoundDrawablesWithIntrinsicBounds(R.drawable.setting, 0, 0, 0);
        settingButton.setTextColor(getColor(R.color.bgWhite));
        settingButton.setOnClickListener(v -> showSettingDialog());
        FrameLayout.LayoutParams settingButtonParams = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        settingButtonParams.gravity = Gravity.END | Gravity.TOP;
        settingButtonParams.topMargin = 20;
        container.addView(settingButton, settingButtonParams);


        final int buttonASize = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, sharedPreferences.getInt("buttonASize", Constraints.CircleButton_SIZE), getResources().getDisplayMetrics());
        final int buttonAX = sharedPreferences.getInt("buttonAX", (int) (310 * density));
        final int buttonAY = sharedPreferences.getInt("buttonAY", (int) (125 * density));
        FrameLayout.LayoutParams buttonAParams = new FrameLayout.LayoutParams(buttonASize, buttonASize);
        buttonAParams.leftMargin = buttonAX;
        buttonAParams.topMargin = buttonAY;
        buttonAParams.gravity = Gravity.CENTER;
        CircleButtonView buttonA = new CircleButtonView(this, "A");
        buttonA.setAlpha(sharedPreferences.getInt("buttonATran", 90) / 100f);
        buttonA.setOnPressStateChangeListener((view, isPressed) -> {
            setButtonState(0, isPressed);
            sendReport();
        });
        container.addView(buttonA, buttonAParams);


        final int buttonBSize = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, sharedPreferences.getInt("buttonBSize", Constraints.CircleButton_SIZE), getResources().getDisplayMetrics());
        final int buttonBX = sharedPreferences.getInt("buttonBX", (int) (310 * density));
        final int buttonBY = sharedPreferences.getInt("buttonBY", (int) (125 * density));
        FrameLayout.LayoutParams buttonBParams = new FrameLayout.LayoutParams(buttonBSize, buttonBSize);
        buttonBParams.leftMargin = buttonBX;
        buttonBParams.topMargin = buttonBY;
        buttonBParams.gravity = Gravity.CENTER;
        CircleButtonView buttonB = new CircleButtonView(this, "B");
        buttonB.setAlpha(sharedPreferences.getInt("buttonBTran", 90) / 100f);
        buttonB.setOnPressStateChangeListener((view, isPressed) -> {
            setButtonState(1, isPressed);
            sendReport();
        });
        container.addView(buttonB, buttonBParams);

        final int buttonXSize = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, sharedPreferences.getInt("buttonXSize", Constraints.CircleButton_SIZE), getResources().getDisplayMetrics());
        final int buttonXX = sharedPreferences.getInt("buttonXX", (int) (310 * density));
        final int buttonXY = sharedPreferences.getInt("buttonXY", (int) (125 * density));
        FrameLayout.LayoutParams buttonXParams = new FrameLayout.LayoutParams(buttonXSize, buttonXSize);
        buttonXParams.leftMargin = buttonXX;
        buttonXParams.topMargin = buttonXY;
        buttonXParams.gravity = Gravity.CENTER;
        CircleButtonView buttonX = new CircleButtonView(this, "X");
        buttonX.setAlpha(sharedPreferences.getInt("buttonXTran", 90) / 100f);
        buttonX.setOnPressStateChangeListener((view, isPressed) -> {
            setButtonState(2, isPressed);
            sendReport();
        });
        container.addView(buttonX, buttonXParams);

        final int buttonYSize = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, sharedPreferences.getInt("buttonYSize", Constraints.CircleButton_SIZE), getResources().getDisplayMetrics());
        final int buttonYX = sharedPreferences.getInt("buttonYX", (int) (310 * density));
        final int buttonYY = sharedPreferences.getInt("buttonYY", (int) (125 * density));
        FrameLayout.LayoutParams buttonYParams = new FrameLayout.LayoutParams(buttonYSize, buttonYSize);
        buttonYParams.leftMargin = buttonYX;
        buttonYParams.topMargin = buttonYY;
        buttonYParams.gravity = Gravity.CENTER;
        CircleButtonView buttonY = new CircleButtonView(this, "Y");
        buttonY.setAlpha(sharedPreferences.getInt("buttonYTran", 90) / 100f);
        buttonY.setOnPressStateChangeListener((view, isPressed) -> {
            setButtonState(3, isPressed);
            sendReport();
        });
        container.addView(buttonY, buttonYParams);


        final int buttonLeftButtonSize = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, sharedPreferences.getInt("buttonLeftButtonSize", Constraints.RoundedRectButton_SIZE), getResources().getDisplayMetrics());
        final int buttonLeftButtonX = sharedPreferences.getInt("buttonLeftButtonX", (int) (310 * density));
        final int buttonLeftButtonY = sharedPreferences.getInt("buttonLeftButtonY", (int) (125 * density));
        FrameLayout.LayoutParams buttonLeftButtonParams = new FrameLayout.LayoutParams(buttonLeftButtonSize, buttonLeftButtonSize * 2 / 3);
        buttonLeftButtonParams.leftMargin = buttonLeftButtonX;
        buttonLeftButtonParams.topMargin = buttonLeftButtonY;
        buttonLeftButtonParams.gravity = Gravity.CENTER;
        RoundedRectButtonView buttonLeftButton = new RoundedRectButtonView(this, "LB");
        buttonLeftButton.setAlpha(sharedPreferences.getInt("buttonLeftButtonTran", 90) / 100f);
        buttonLeftButton.setOnPressStateChangeListener((view, isPressed) -> {
            setButtonState(4, isPressed);
            sendReport();
        });
        container.addView(buttonLeftButton, buttonLeftButtonParams);

        final int buttonRightButtonSize = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, sharedPreferences.getInt("buttonRightButtonSize", Constraints.RoundedRectButton_SIZE), getResources().getDisplayMetrics());
        final int buttonRightButtonX = sharedPreferences.getInt("buttonRightButtonX", (int) (310 * density));
        final int buttonRightButtonY = sharedPreferences.getInt("buttonRightButtonY", (int) (125 * density));
        FrameLayout.LayoutParams buttonRightButtonParams = new FrameLayout.LayoutParams(buttonRightButtonSize, buttonRightButtonSize * 2 / 3);
        buttonRightButtonParams.leftMargin = buttonRightButtonX;
        buttonRightButtonParams.topMargin = buttonRightButtonY;
        buttonRightButtonParams.gravity = Gravity.CENTER;
        RoundedRectButtonView buttonRightButton = new RoundedRectButtonView(this, "RB");
        buttonRightButton.setAlpha(sharedPreferences.getInt("buttonRightButtonTran", 90) / 100f);
        buttonRightButton.setOnPressStateChangeListener((view, isPressed) -> {
            setButtonState(5, isPressed);
            sendReport();
        });
        container.addView(buttonRightButton, buttonRightButtonParams);

        final int buttonLeftTriggerSize = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, sharedPreferences.getInt("buttonLeftTriggerSize", Constraints.RoundedRectButton_SIZE), getResources().getDisplayMetrics());
        final int buttonLeftTriggerX = sharedPreferences.getInt("buttonLeftTriggerX", (int) (310 * density));
        final int buttonLeftTriggerY = sharedPreferences.getInt("buttonLeftTriggerY", (int) (125 * density));
        FrameLayout.LayoutParams buttonLeftTriggerParams = new FrameLayout.LayoutParams(buttonLeftTriggerSize, buttonLeftTriggerSize * 2 / 3);
        buttonLeftTriggerParams.leftMargin = buttonLeftTriggerX;
        buttonLeftTriggerParams.topMargin = buttonLeftTriggerY;
        buttonLeftTriggerParams.gravity = Gravity.CENTER;
        RoundedRectButtonView buttonLeftTrigger = new RoundedRectButtonView(this, "LT");
        buttonLeftTrigger.setAlpha(sharedPreferences.getInt("buttonLeftTriggerTran", 90) / 100f);
        buttonLeftTrigger.setOnPressStateChangeListener((view, isPressed) -> {
            setButtonState(6, isPressed);
            sendReport();
        });
        container.addView(buttonLeftTrigger, buttonLeftTriggerParams);

        final int buttonRightTriggerSize = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, sharedPreferences.getInt("buttonRightTriggerSize", Constraints.RoundedRectButton_SIZE), getResources().getDisplayMetrics());
        final int buttonRightTriggerX = sharedPreferences.getInt("buttonRightTriggerX", (int) (310 * density));
        final int buttonRightTriggerY = sharedPreferences.getInt("buttonRightTriggerY", (int) (125 * density));
        FrameLayout.LayoutParams buttonRightTriggerParams = new FrameLayout.LayoutParams(buttonRightTriggerSize, buttonRightTriggerSize * 2 / 3);
        buttonRightTriggerParams.leftMargin = buttonRightTriggerX;
        buttonRightTriggerParams.topMargin = buttonRightTriggerY;
        buttonRightTriggerParams.gravity = Gravity.CENTER;
        RoundedRectButtonView buttonRightTrigger = new RoundedRectButtonView(this, "RT");
        buttonRightTrigger.setAlpha(sharedPreferences.getInt("buttonRightTriggerTran", 90) / 100f);
        buttonRightTrigger.setOnPressStateChangeListener((view, isPressed) -> {
            setButtonState(7, isPressed);
            sendReport();
        });
        container.addView(buttonRightTrigger, buttonRightTriggerParams);


        final int buttonSelectSize = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, sharedPreferences.getInt("buttonSelectSize", Constraints.FunctionButton_SIZE), getResources().getDisplayMetrics());
        final int buttonSelectX = sharedPreferences.getInt("buttonSelectX", (int) (310 * density));
        final int buttonSelectY = sharedPreferences.getInt("buttonSelectY", (int) (125 * density));
        FrameLayout.LayoutParams buttonSelectParams = new FrameLayout.LayoutParams(buttonSelectSize, buttonSelectSize);
        buttonSelectParams.leftMargin = buttonSelectX;
        buttonSelectParams.topMargin = buttonSelectY;
        buttonSelectParams.gravity = Gravity.CENTER;
        ArrowButtonView buttonSelect = new ArrowButtonView(this, ArrowButtonView.DIRECTION_LEFT);
        buttonSelect.setAlpha(sharedPreferences.getInt("buttonSelectTran", 90) / 100f);
        buttonSelect.setOnPressStateChangeListener((view, isPressed) -> {
            setButtonState(8, isPressed);
            sendReport();
        });
        container.addView(buttonSelect, buttonSelectParams);

        final int buttonStartSize = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, sharedPreferences.getInt("buttonStartSize", Constraints.FunctionButton_SIZE), getResources().getDisplayMetrics());
        final int buttonStartX = sharedPreferences.getInt("buttonStartX", (int) (310 * density));
        final int buttonStartY = sharedPreferences.getInt("buttonStartY", (int) (125 * density));
        FrameLayout.LayoutParams buttonStartParams = new FrameLayout.LayoutParams(buttonStartSize, buttonStartSize);
        buttonStartParams.leftMargin = buttonStartX;
        buttonStartParams.topMargin = buttonStartY;
        buttonStartParams.gravity = Gravity.CENTER;
        ArrowButtonView buttonStart = new ArrowButtonView(this, ArrowButtonView.DIRECTION_RIGHT);
        buttonStart.setAlpha(sharedPreferences.getInt("buttonStartTran", 90) / 100f);
        buttonStart.setOnPressStateChangeListener((view, isPressed) -> {
            setButtonState(9, isPressed);
            sendReport();
        });
        container.addView(buttonStart, buttonStartParams);


        final int joystickLeftSize = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, sharedPreferences.getInt("joystickLeftSize", Constraints.JoystickView_SIZE), getResources().getDisplayMetrics());
        final int joystickLeftX = sharedPreferences.getInt("joystickLeftX", (int) (-250 * density));
        final int joystickLeftY = sharedPreferences.getInt("joystickLeftY", (int) (85 * density));
        FrameLayout.LayoutParams joystickLeftParams = new FrameLayout.LayoutParams(joystickLeftSize, joystickLeftSize);
        joystickLeftParams.leftMargin = joystickLeftX;
        joystickLeftParams.topMargin = joystickLeftY;
        joystickLeftParams.gravity = Gravity.CENTER;
        JoystickView joystickLeft = new JoystickView(this, "L");
        joystickLeft.setAlpha(sharedPreferences.getInt("joystickLeftTran", 90) / 100f);
        joystickLeft.setJoystickListener(new JoystickView.JoystickListener() {
            @Override
            public void onJoystickMoved(float xPercent, float yPercent) {
                gamePadCode[2] = floatToByte127(xPercent);
                gamePadCode[3] = floatToByte127(yPercent);

//                short tmpX = floatToShort32767(xPercent);
//                short tmpY = floatToShort32767(yPercent);
//
//                gamePadCode[2] = (byte) (tmpX % 256);
//                gamePadCode[3] = (byte) (tmpX / 256);
//                gamePadCode[4] = (byte) (tmpY % 256);
//                gamePadCode[5] = (byte) (tmpY / 256);
                sendReport();
            }


            @Override
            public void onJoystickLongPress(boolean pressed) {
                setButtonState(10, pressed);
                sendReport();
            }
        });
        container.addView(joystickLeft, joystickLeftParams);

        final int joystickRightSize = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, sharedPreferences.getInt("joystickRightSize", Constraints.JoystickView_SIZE), getResources().getDisplayMetrics());
        final int joystickRightX = sharedPreferences.getInt("joystickRightX", (int) (-250 * density));
        final int joystickRightY = sharedPreferences.getInt("joystickRightY", (int) (85 * density));
        FrameLayout.LayoutParams joystickRightParams = new FrameLayout.LayoutParams(joystickRightSize, joystickRightSize);
        joystickRightParams.leftMargin = joystickRightX;
        joystickRightParams.topMargin = joystickRightY;
        joystickRightParams.gravity = Gravity.CENTER;

        JoystickView joystickRight = new JoystickView(this, "R");
        joystickRight.setAlpha(sharedPreferences.getInt("joystickRightTran", 90) / 100f);
        joystickRight.setJoystickListener(new JoystickView.JoystickListener() {
            @Override
            public void onJoystickMoved(float xPercent, float yPercent) {
                gamePadCode[4] = floatToByte127(xPercent);
                gamePadCode[5] = floatToByte127(yPercent);

//                short tmpX = floatToShort32767(xPercent);
//                short tmpY = floatToShort32767(yPercent);
//
//                gamePadCode[6] = (byte) (tmpX % 256);
//                gamePadCode[7] = (byte) (tmpX / 256);
//                gamePadCode[8] = (byte) (tmpY % 256);
//                gamePadCode[9] = (byte) (tmpY / 256);
                sendReport();
            }

            @Override
            public void onJoystickLongPress(boolean pressed) {
                setButtonState(11, pressed);
                sendReport();
            }
        });
        container.addView(joystickRight, joystickRightParams);

        final int hatKeyViewSize = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, sharedPreferences.getInt("hatKeyViewSize", Constraints.HatKeyView_SIZE), getResources().getDisplayMetrics());
        final int hatKeyViewX = sharedPreferences.getInt("hatKeyViewX", (int) (220 * density));
        final int hatKeyViewY = sharedPreferences.getInt("hatKeyViewY", (int) (-100 * density));
        FrameLayout.LayoutParams hatKeyViewParams = new FrameLayout.LayoutParams(hatKeyViewSize, hatKeyViewSize);
        hatKeyViewParams.leftMargin = hatKeyViewX;
        hatKeyViewParams.topMargin = hatKeyViewY;
        hatKeyViewParams.gravity = Gravity.CENTER;
        HatKeyView hatKeyView = new HatKeyView(this);
        hatKeyView.setAlpha(sharedPreferences.getInt("hatKeyViewTran", 90) / 100f);
        if (isWindowsDInputMode) {
            hatKeyView.setOnDirectionListener((direction, isPressed) -> {
                switch (direction) {
                    case HatKeyView.DIR_UP:
                        setButtonState(12, isPressed);
                        sendReport();
                        break;
                    case HatKeyView.DIR_DOWN:
                        setButtonState(13, isPressed);
                        sendReport();
                        break;
                    case HatKeyView.DIR_LEFT:
                        setButtonState(14, isPressed);
                        sendReport();
                        break;
                    case HatKeyView.DIR_RIGHT:
                        setButtonState(15, isPressed);
                        sendReport();
                        break;
                }
            });
        } else {
            hatKeyView.setOn8WayDirectionListener(direction8way -> {
                byte hatCode;
                switch (direction8way) {
                    case HatKeyView.DIR_UP:  // 2 (上)
                        hatCode = 1;
                        break;
                    case HatKeyView.DIR_DOWN:  // 6 (下)
                        hatCode = 5;
                        break;
                    case HatKeyView.DIR_LEFT:  // 4 (左)
                        hatCode = 7;
                        break;
                    case HatKeyView.DIR_RIGHT:  // 0 (右)
                        hatCode = 3;
                        break;
                    case HatKeyView.DIR_UP_RIGHT:  // 1 (右上)
                        hatCode = 2;
                        break;
                    case HatKeyView.DIR_UP_LEFT:  // 3 (左上)
                        hatCode = 8;
                        break;
                    case HatKeyView.DIR_DOWN_LEFT:  // 5 (左下)
                        hatCode = 6;
                        break;
                    case HatKeyView.DIR_DOWN_RIGHT:  // 7 (右下)
                        hatCode = 4;
                        break;
                    default:
                        hatCode = 9;
                        break;
                }
                gamePadCode[1] = (byte) ((gamePadCode[1] & 0x0F) | ((hatCode & 0x0F) << 4));
                sendReport();
                if (direction8way != HatKeyView.DIR_NULL) vibrate(50);
            });
        }
        container.addView(hatKeyView, hatKeyViewParams);


        setContentView(container);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

    }

    void refreshStatusButton(boolean switchToThread) {
        StringBuilder state = new StringBuilder();
        state.append(hidDeviceProfileConnected ? getString(R.string.hid1_ok) : getString(R.string.hid1_error));

        if (hidDeviceProfileConnected) {
            state.append("\n").append(hidAppRegistered ? getString(R.string.hid2_ok) : getString(R.string.hid2_error));

            if (hidAppRegistered) {
                state.append("\n");
                switch (hidDeviceConnectionState) {
                    case BluetoothProfile.STATE_CONNECTING:
                        state.append(getString(R.string.hid_device_connecting));
                        break;
                    case BluetoothProfile.STATE_CONNECTED:
                        state.append(getString(R.string.hid_device_connected)).append(hostDevice.getName());
                        break;
                    case BluetoothProfile.STATE_DISCONNECTING:
                        state.append(getString(R.string.hid_device_disconnecting));
                        break;
                    case BluetoothProfile.STATE_DISCONNECTED:
                        state.append(getString(R.string.hid_device_disconnected));
                        break;
                }
            }
        }

        String finalState = state.toString();


        if (switchToThread) {
            statusButton.post(() -> statusButton.setText(finalState));
        } else {
            statusButton.setText(finalState);
        }
    }


    private void registerApp() {
        BluetoothHidDeviceAppSdpSettings sdp = new BluetoothHidDeviceAppSdpSettings(
                gamepadName,
                "Bluetooth Gamepad",
                "WuDiZhanShen",
                BluetoothHidDevice.SUBCLASS2_GAMEPAD,
                isWindowsDInputMode ? hidGamePadDescriptorDInput : hidGamePadDescriptorHid
        );


        BluetoothHidDevice.Callback callback = new BluetoothHidDevice.Callback() {
            @Override
            public void onAppStatusChanged(BluetoothDevice pluggedDevice, boolean registered) {
//                Log.d(TAG, "onAppStatusChanged:" + (pluggedDevice != null ? pluggedDevice.getName() : "null") + " registered:" + registered);
                hidAppRegistered = registered;
                refreshStatusButton(true);
                if (registered) {
//                    Log.d(TAG, "HID App registered");
//                    hidDeviceConnectionState = hidDevice.getConnectionState(pluggedDevice);
//                    Log.d(TAG, "paired devices: " + hidDevice.getConnectionState(pluggedDevice));
                    if (pluggedDevice != null && hidDevice.getConnectionState(pluggedDevice) != BluetoothProfile.STATE_CONNECTED) {
                        boolean result = hidDevice.connect(pluggedDevice);
//                        hidDeviceConnectionState = hidDevice.getConnectionState(pluggedDevice);
//                        Log.d(TAG, "hidDevice connect:" + result);
                    }

                }
//                else {
//                    startActivityForResult(new Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE), 2);
//                    Log.d(TAG, "HID App unregistered");
//                }
            }

            @Override
            public void onConnectionStateChanged(BluetoothDevice device, int state) {
                hidDeviceConnectionState = state;
                if (state == BluetoothProfile.STATE_CONNECTED) {
                    hostDevice = device;
                    if (!isWindowsDInputMode) {
                        gamePadCode[1] = (byte) ((gamePadCode[1] & 0x0F) | ((9 & 0x0F) << 4));
                    }
                    sendReport();  // 连接后发送测试数据
                }

                refreshStatusButton(true);
            }

        };

        BluetoothHidDeviceAppQosSettings qos = new BluetoothHidDeviceAppQosSettings(BluetoothHidDeviceAppQosSettings.SERVICE_BEST_EFFORT, 800, 9, 0, 10, 50);


        hidDevice.registerApp(sdp, qos, qos, executor, callback);

    }

    /**
     * 设置 gamePadCode 前16个按钮中的第 i 位为 z (true=1, false=0)
     *
     * @param index     位索引 (0 ~ 15)
     * @param isPressed 目标值 (true=置1, false=清0)
     */
    public void setButtonState(int index, boolean isPressed) {
        if (index < 0 || index >= 16) {
            throw new IllegalArgumentException("Button index out of range (0-15): " + index);
        }
        if (isPressed) vibrate(50);
        int byteIndex = index / 8;   // 0 for [0-7], 1 for [8-15]
        int bitMask = 1 << (index % 8);

        if (isPressed) {
            gamePadCode[byteIndex] |= bitMask;  // 置1
        } else {
            gamePadCode[byteIndex] &= ~bitMask; // 清0
        }
    }

    private void sendReport() {
        if (hidDevice == null || hostDevice == null) {
            return;
        }


        // reportId = 0 (因为 descriptor 里没有定义多个 report ID)
        boolean success = hidDevice.sendReport(hostDevice, 0, gamePadCode);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (hidDevice != null) {
            hidDevice.unregisterApp();
            bluetoothAdapter.closeProfileProxy(BluetoothProfile.HID_DEVICE, hidDevice);
        }
        executor.shutdown();

        unregisterReceiver(discoveryReceiver);
        unregisterReceiver(bondReceiver);
        if (bluetoothAdapter != null && bluetoothAdapter.isDiscovering()) {
            bluetoothAdapter.cancelDiscovery();
        }
        sharedPreferences.unregisterOnSharedPreferenceChangeListener(listener);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
//                Log.d(TAG, "BLUETOOTH_CONNECT permission granted (initHidDevice)");
                initHidDevice();
            } else {
//                Log.e(TAG, "BLUETOOTH_CONNECT permission denied (initHidDevice)");
            }
        }
    }

    private final List<BluetoothDevice> deviceList = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    private final BroadcastReceiver discoveryReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (BluetoothDevice.ACTION_FOUND.equals(action)) {
                BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                if (device != null && device.getName() != null && !deviceList.contains(device)) {
                    deviceList.add(device);
                    adapter.add(device.getName());
                    adapter.notifyDataSetChanged();
                }
            }
        }
    };

    private final BroadcastReceiver bondReceiver = new BroadcastReceiver() {

        @Override
        public void onReceive(Context context, Intent intent) {
            if (BluetoothDevice.ACTION_BOND_STATE_CHANGED.equals(intent.getAction())) {
                BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                int bondState = intent.getIntExtra(BluetoothDevice.EXTRA_BOND_STATE, BluetoothDevice.ERROR);
                if (device != null && device.getName() != null) {
                    if (bondState == BluetoothDevice.BOND_BONDED) {
                        Toast.makeText(context, getString(R.string.pair_success_toast) + device.getName(), Toast.LENGTH_SHORT).show();
                    } else if (bondState == BluetoothDevice.BOND_NONE) {
                        Toast.makeText(context, getString(R.string.pair_cancel_toast) + device.getName(), Toast.LENGTH_SHORT).show();
                    }
                }
            }
        }
    };

    private void showBluetoothDeviceDialog() {
        if (bluetoothAdapter == null) {
            Toast.makeText(this, R.string.bt_not_support, Toast.LENGTH_SHORT).show();
            return;
        }

        deviceList.clear();
        if (adapter != null) adapter.clear();

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1);

        // 添加已配对设备
        Set<BluetoothDevice> pairedDevices = bluetoothAdapter.getBondedDevices();
        for (BluetoothDevice device : pairedDevices) {
            if (device.getName() != null) {
                deviceList.add(device);
                adapter.add(getString(R.string.paired) + device.getName());
            }
        }

        // 扫描新设备
        if (bluetoothAdapter.isDiscovering()) {
            bluetoothAdapter.cancelDiscovery();
        }
        boolean success = bluetoothAdapter.startDiscovery();
        if (!success) {
            Toast.makeText(this, R.string.cant_discovery, Toast.LENGTH_SHORT).show();
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.avaliable_device_list);

        // 设置点击事件
        builder.setAdapter(adapter, (dialogInterface, i) -> {
            BluetoothDevice device = deviceList.get(i);
            bluetoothAdapter.cancelDiscovery();

            if (device.getBondState() == BluetoothDevice.BOND_BONDED) {
                // === 已配对 → 执行取消配对 ===
                new AlertDialog.Builder(this)
                        .setTitle(R.string.confirm_unpair_title)
                        .setMessage(String.format(getString(R.string.confirm_unpair), device.getName()))
                        .setPositiveButton(R.string.confirm, (d, which) -> {
                            unpairDevice(device);
                            adapter.remove(adapter.getItem(i));
                            deviceList.remove(i);
                        })
                        .setNegativeButton(R.string.cancel, null)
                        .show();
            } else {
                // === 未配对 → 执行配对 ===
                pairDevice(device);
            }
        });

        builder.setOnDismissListener(dialogInterface -> bluetoothAdapter.cancelDiscovery());
        builder.create().show();
    }

    private void pairDevice(BluetoothDevice device) {
        boolean result = device.createBond();
        if (!result) {
            Toast.makeText(this, R.string.pair_failed, Toast.LENGTH_SHORT).show();
        }
    }
    private void unpairDevice(BluetoothDevice device) {
        try {
            Method removeBondMethod = device.getClass().getMethod("removeBond");
            removeBondMethod.setAccessible(true);
            boolean result = (boolean) removeBondMethod.invoke(device);
            if (result) {
                Toast.makeText(this, R.string.unpair_success, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, R.string.unpair_failed, Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, getString(R.string.unpair_exception) + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

}
