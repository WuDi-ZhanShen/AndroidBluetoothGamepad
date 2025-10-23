package bluetooth.gamepad;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

public class ConfigureActivity extends Activity {
    boolean isAddonWindowLoaded = false;
    private WindowManager mWindowManager;
    public int SCREEN_WIDTH, SCREEN_HEIGHT;
    private WindowManager.LayoutParams buttonAParams, buttonBParams, buttonXParams, buttonYParams,buttonSelectParams,buttonStartParams, buttonLeftButtonParams, buttonRightButtonParams, buttonLeftTriggerParams, buttonRightTriggerParams, joystickLeftParams, joystickRightParams, hatKeyViewParams;
    private CircleButtonView buttonA, buttonB, buttonX, buttonY;
    private ArrowButtonView buttonSelect, buttonStart;
    private RoundedRectButtonView buttonLeftButton, buttonRightButton, buttonLeftTrigger, buttonRightTrigger;
    private JoystickView joystickLeft, joystickRight;
    private HatKeyView hatKeyView;
    private SeekBar seekBarSize, seekBarTran;
    private EditText editSize, editTran;
    private ViewsToSet viewToSet = ViewsToSet.NULL_BUTTON;

    enum ViewsToSet {
        joystickLeft,
        joystickRight,
        buttonA,
        buttonB,
        buttonX,
        buttonY,
        buttonSelect,
        buttonStart,
        buttonLeftButton,
        buttonRightButton,
        buttonLeftTrigger,
        buttonRightTrigger,
        hatKeyView,
        NULL_BUTTON
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTheme(android.R.style.Theme_DeviceDefault_NoActionBar_Fullscreen);

        //设置导航栏透明，UI会好看些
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

        SharedPreferences sharedPreferences = getSharedPreferences("data", 0);

        if (sharedPreferences.getBoolean("first", true)) {
            Constraints.writeSharedPref(sharedPreferences);
            sharedPreferences.edit().putBoolean("first", false).apply();
        }

        ScrollView scrollView = new ScrollView(this);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(LinearLayout.VERTICAL);


        TextView helpText = new TextView(this);
        helpText.setGravity(Gravity.CENTER);
        helpText.setText("");
        helpText.setTextSize(20f);

        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        layoutParams.gravity = Gravity.CENTER;

        Button resetButton = new Button(this);
        resetButton.setBackgroundResource(R.drawable.accent_color_with_radius);
        resetButton.setText(R.string.long_click_reset);
        resetButton.setTextSize(17f);
        resetButton.setOnClickListener(view -> Toast.makeText(ConfigureActivity.this, R.string.please_long_click, Toast.LENGTH_SHORT).show());
        resetButton.setOnLongClickListener(view -> {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            String[] values = {"Size", "Tran", "X", "Y"};
            for (ViewsToSet v : ViewsToSet.values()) {
                String name = v.name();  // e.g. "joystickLeft"
                for (String i : values) {
                    editor.remove(name + i);
                }
            }
            editor.apply();

            Constraints.writeSharedPref(sharedPreferences);

            Toast.makeText(ConfigureActivity.this, R.string.reset_success, Toast.LENGTH_SHORT).show();
            new Handler().postDelayed(ConfigureActivity.this::finish, 1000);
            return true;
        });

        TableLayout tableLayout = new TableLayout(this);
        tableLayout.setLayoutParams(new TableLayout.LayoutParams(TableLayout.LayoutParams.MATCH_PARENT, TableLayout.LayoutParams.WRAP_CONTENT));
        tableLayout.setStretchAllColumns(false);


        TableRow tableRow1 = new TableRow(this);
        tableRow1.setLayoutParams(new TableRow.LayoutParams(TableRow.LayoutParams.MATCH_PARENT, TableRow.LayoutParams.WRAP_CONTENT));
//        tableRow1.setVisibility(View.INVISIBLE);
        TextView textView1 = new TextView(this);
        textView1.setTextAppearance(this, android.R.style.TextAppearance_Medium);
        textView1.setTextColor(getResources().getColor(android.R.color.white));
        textView1.setGravity(Gravity.CENTER);
        textView1.setText(R.string.size);
        TableRow.LayoutParams params1 = new TableRow.LayoutParams(TableRow.LayoutParams.WRAP_CONTENT, TableRow.LayoutParams.WRAP_CONTENT);
        textView1.setLayoutParams(params1);
        seekBarSize = new SeekBar(this);
        seekBarSize.setMax(250);
        seekBarSize.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int i, boolean b) {
                int size = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, i, getResources().getDisplayMetrics());
                switch (viewToSet) {
                    case joystickLeft:
                        joystickLeftParams.width = size;
                        joystickLeftParams.height = size;
                        mWindowManager.updateViewLayout(joystickLeft, joystickLeftParams);
                        sharedPreferences.edit().putInt("joystickLeftSize", i).apply();
                        break;
                    case joystickRight:
                        joystickRightParams.width = size;
                        joystickRightParams.height = size;
                        mWindowManager.updateViewLayout(joystickRight, joystickRightParams);
                        sharedPreferences.edit().putInt("joystickRightSize", i).apply();
                        break;
                    case buttonA:
                        buttonAParams.width = size;
                        buttonAParams.height = size;
                        mWindowManager.updateViewLayout(buttonA, buttonAParams);
                        sharedPreferences.edit().putInt("buttonASize", i).apply();
                        break;
                    case buttonB:
                        buttonBParams.width = size;
                        buttonBParams.height = size;
                        mWindowManager.updateViewLayout(buttonB, buttonBParams);
                        sharedPreferences.edit().putInt("buttonBSize", i).apply();
                        break;
                    case buttonX:
                        buttonXParams.width = size;
                        buttonXParams.height = size;
                        mWindowManager.updateViewLayout(buttonX, buttonXParams);
                        sharedPreferences.edit().putInt("buttonXSize", i).apply();
                        break;
                    case buttonY:
                        buttonYParams.width = size;
                        buttonYParams.height = size;
                        mWindowManager.updateViewLayout(buttonY, buttonYParams);
                        sharedPreferences.edit().putInt("buttonYSize", i).apply();
                        break;
                    case buttonSelect:
                        buttonSelectParams.width = size;
                        buttonSelectParams.height = size;
                        mWindowManager.updateViewLayout(buttonSelect, buttonSelectParams);
                        sharedPreferences.edit().putInt("buttonSelectSize", i).apply();
                        break;
                    case buttonStart:
                        buttonStartParams.width = size;
                        buttonStartParams.height = size;
                        mWindowManager.updateViewLayout(buttonStart, buttonStartParams);
                        sharedPreferences.edit().putInt("buttonStartSize", i).apply();
                        break;
                    case buttonLeftButton:
                        buttonLeftButtonParams.width = size;
                        buttonLeftButtonParams.height = size * 2 / 3;
                        mWindowManager.updateViewLayout(buttonLeftButton, buttonLeftButtonParams);
                        sharedPreferences.edit().putInt("buttonLeftButtonSize", i).apply();
                        break;
                    case buttonRightButton:
                        buttonRightButtonParams.width = size;
                        buttonRightButtonParams.height = size * 2 / 3;
                        mWindowManager.updateViewLayout(buttonRightButton, buttonRightButtonParams);
                        sharedPreferences.edit().putInt("buttonRightButtonSize", i).apply();
                        break;
                    case buttonLeftTrigger:
                        buttonLeftTriggerParams.width = size;
                        buttonLeftTriggerParams.height = size * 2 / 3;
                        mWindowManager.updateViewLayout(buttonLeftTrigger, buttonLeftTriggerParams);
                        sharedPreferences.edit().putInt("buttonLeftTriggerSize", i).apply();
                        break;
                    case buttonRightTrigger:
                        buttonRightTriggerParams.width = size;
                        buttonRightTriggerParams.height = size * 2 / 3;
                        mWindowManager.updateViewLayout(buttonRightTrigger, buttonRightTriggerParams);
                        sharedPreferences.edit().putInt("buttonRightTriggerSize", i).apply();
                        break;
                    case hatKeyView:
                        hatKeyViewParams.width = size;
                        hatKeyViewParams.height = size;
                        mWindowManager.updateViewLayout(hatKeyView, hatKeyViewParams);
                        sharedPreferences.edit().putInt("hatKeyViewSize", i).apply();
                        break;
                    case NULL_BUTTON:
                        break;
                }
                editSize.setText(String.valueOf(i));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
        params1 = new TableRow.LayoutParams(0, (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 30, getResources().getDisplayMetrics()), 1f);
        seekBarSize.setLayoutParams(params1);
        InputFilter[] filters = new InputFilter[1];
        filters[0] = new InputFilter.LengthFilter(3);
        editSize = new EditText(this);
        editSize.setHint(R.string.size_0_to_250);
        editSize.setGravity(Gravity.CENTER);
        editSize.setInputType(InputType.TYPE_CLASS_NUMBER);
        editSize.setFilters(filters);
        editSize.setSelectAllOnFocus(true);
        editSize.setBackground(null);
        editSize.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                if (charSequence == null || charSequence.length() == 0) return;
                int num = Integer.parseInt(String.valueOf(charSequence));
                seekBarSize.setProgress(Math.min(num, 250));
            }

            @Override
            public void afterTextChanged(Editable editable) {
            }
        });
        tableRow1.addView(textView1);
        tableRow1.addView(seekBarSize);
        tableRow1.addView(editSize);
        tableLayout.addView(tableRow1);


        TableRow tableRow2 = new TableRow(this);
        tableRow2.setLayoutParams(new TableRow.LayoutParams(TableRow.LayoutParams.MATCH_PARENT, TableRow.LayoutParams.WRAP_CONTENT));
//        tableRow2.setVisibility(View.INVISIBLE);
        TextView textView2 = new TextView(this);
        textView2.setTextAppearance(this, android.R.style.TextAppearance_Medium);
        textView2.setTextColor(getResources().getColor(android.R.color.white));
        textView2.setGravity(Gravity.CENTER);
        textView2.setText(R.string.trans);
        TableRow.LayoutParams params2 = new TableRow.LayoutParams(TableRow.LayoutParams.WRAP_CONTENT, TableRow.LayoutParams.WRAP_CONTENT);
        textView2.setLayoutParams(params2);
        seekBarTran = new SeekBar(this);
        seekBarTran.setMax(100);
        seekBarTran.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int i, boolean b) {
                switch (viewToSet) {
                    case joystickLeft:
                        joystickLeftParams.alpha = i / 100f;
                        mWindowManager.updateViewLayout(joystickLeft, joystickLeftParams);
                        sharedPreferences.edit().putInt("joystickLeftTran", i).apply();
                        break;
                    case joystickRight:
                        joystickRightParams.alpha = i / 100f;
                        mWindowManager.updateViewLayout(joystickRight, joystickRightParams);
                        sharedPreferences.edit().putInt("joystickRightTran", i).apply();
                        break;
                    case buttonA:
                        buttonAParams.alpha = i / 100f;
                        mWindowManager.updateViewLayout(buttonA, buttonAParams);
                        sharedPreferences.edit().putInt("buttonATran", i).apply();
                        break;
                    case buttonB:
                        buttonBParams.alpha = i / 100f;
                        mWindowManager.updateViewLayout(buttonB, buttonBParams);
                        sharedPreferences.edit().putInt("buttonBTran", i).apply();
                        break;
                    case buttonX:
                        buttonXParams.alpha = i / 100f;
                        mWindowManager.updateViewLayout(buttonX, buttonXParams);
                        sharedPreferences.edit().putInt("buttonXTran", i).apply();
                        break;
                    case buttonY:
                        buttonYParams.alpha = i / 100f;
                        mWindowManager.updateViewLayout(buttonY, buttonYParams);
                        sharedPreferences.edit().putInt("buttonYTran", i).apply();
                        break;
                    case buttonSelect:
                        buttonSelectParams.alpha = i / 100f;
                        mWindowManager.updateViewLayout(buttonSelect, buttonSelectParams);
                        sharedPreferences.edit().putInt("buttonSelectTran", i).apply();
                        break;
                    case buttonStart:
                        buttonStartParams.alpha = i / 100f;
                        mWindowManager.updateViewLayout(buttonStart, buttonStartParams);
                        sharedPreferences.edit().putInt("buttonStartTran", i).apply();
                        break;
                    case buttonLeftButton:
                        buttonLeftButtonParams.alpha = i / 100f;
                        mWindowManager.updateViewLayout(buttonLeftButton, buttonLeftButtonParams);
                        sharedPreferences.edit().putInt("buttonLeftButtonTran", i).apply();
                        break;
                    case buttonRightButton:
                        buttonRightButtonParams.alpha = i / 100f;
                        mWindowManager.updateViewLayout(buttonRightButton, buttonRightButtonParams);
                        sharedPreferences.edit().putInt("buttonRightButtonTran", i).apply();
                        break;
                    case buttonLeftTrigger:
                        buttonLeftTriggerParams.alpha = i / 100f;
                        mWindowManager.updateViewLayout(buttonLeftTrigger, buttonLeftTriggerParams);
                        sharedPreferences.edit().putInt("buttonLeftTriggerTran", i).apply();
                        break;
                    case buttonRightTrigger:
                        buttonRightTriggerParams.alpha = i / 100f;
                        mWindowManager.updateViewLayout(buttonRightTrigger, buttonRightTriggerParams);
                        sharedPreferences.edit().putInt("buttonRightTriggerTran", i).apply();
                        break;
                    case hatKeyView:
                        hatKeyViewParams.alpha = i / 100f;
                        mWindowManager.updateViewLayout(hatKeyView, hatKeyViewParams);
                        sharedPreferences.edit().putInt("hatKeyViewTran", i).apply();
                        break;
                    case NULL_BUTTON:
                        break;
                }
                editTran.setText(String.valueOf(i));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
        params2 = new TableRow.LayoutParams(0, (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 30, getResources().getDisplayMetrics()), 1f);
        seekBarTran.setLayoutParams(params2);
        editTran = new EditText(this);
        editTran.setHint(R.string.trans_0_to_100);
        editTran.setGravity(Gravity.CENTER);
        editTran.setInputType(InputType.TYPE_CLASS_NUMBER);
        editTran.setFilters(filters);
        editTran.setSelectAllOnFocus(true);
        editTran.setBackground(null);
        editTran.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                if (charSequence == null || charSequence.length() == 0) return;
                int num = Integer.parseInt(String.valueOf(charSequence));
                seekBarTran.setProgress(Math.min(num, 100));
            }

            @Override
            public void afterTextChanged(Editable editable) {
            }
        });
        tableRow2.addView(textView2);
        tableRow2.addView(seekBarTran);
        tableRow2.addView(editTran);
        tableLayout.addView(tableRow2);

//        Button addCustomButtonButton = new Button(this);
//        addCustomButtonButton.setBackgroundResource(R.drawable.accent_color_with_radius);
//        addCustomButtonButton.setText(R.string.long_click_reset);
//        addCustomButtonButton.setTextSize(17f);
//        addCustomButtonButton.setOnClickListener(view -> {
//            View v = View.inflate(this, R.layout.dialog, null);
//
//            final EditText editText = v.findViewById(R.id.e);
//            editText.setText(null);
//
//            editText.setOnKeyListener((view2, i, keyEvent) -> {
//
//                if (keyEvent.getKeyCode() == KeyEvent.KEYCODE_ENTER && keyEvent.getAction() == KeyEvent.ACTION_DOWN) {
//                    sharedPreferences.edit().putString("content", editText.getText().toString()).apply();
//                }
//
//
//                return false;
//            });
//            final EditText editText1 = v.findViewById(R.id.a);
//            editText1.setText(sharedPreferences.getString("name", null));
//
//            editText1.setOnKeyListener((view1, i, keyEvent) -> {
//
//                if (keyEvent.getKeyCode() == KeyEvent.KEYCODE_ENTER && keyEvent.getAction() == KeyEvent.ACTION_DOWN) {
//                    sharedPreferences.edit().putString("name", editText1.getText().toString()).apply();
//                }
//                return false;
//            });
//
//            editText.requestFocus();
//            editText.postDelayed(() -> ((InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE)).showSoftInput(editText, 0), 200);
//            new AlertDialog.Builder(this).setTitle("编辑自定义按钮").setView(v).setPositiveButton("完成", new DialogInterface.OnClickListener() {
//                @Override
//                public void onClick(DialogInterface dialog, int which) {
//                    sharedPreferences.edit().putString("content", editText.getText().toString()).putString("name", editText1.getText().toString()).apply();
//                }
//            }).show();
//
//        });


        linearLayout.addView(helpText);
        linearLayout.addView(resetButton);
        linearLayout.addView(tableLayout);
//        linearLayout.addView(addCustomButtonButton);

        scrollView.addView(linearLayout);
        setContentView(scrollView);
    }


    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        if (!isAddonWindowLoaded) {
            isAddonWindowLoaded = true;
            SharedPreferences sharedPreferences = getSharedPreferences("data", 0);
            mWindowManager = getWindowManager();
            DisplayMetrics metrics = getResources().getDisplayMetrics();
            mWindowManager.getDefaultDisplay().getRealMetrics(metrics);
            SCREEN_WIDTH = metrics.widthPixels;
            SCREEN_HEIGHT = metrics.heightPixels;
            float density = getResources().getDisplayMetrics().density;


            final int buttonASize = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, sharedPreferences.getInt("buttonASize", Constraints.CircleButton_SIZE), getResources().getDisplayMetrics());
            final int buttonAX = sharedPreferences.getInt("buttonAX", (int) (310 * density));
            final int buttonAY = sharedPreferences.getInt("buttonAY", (int) (125 * density));
            buttonAParams = new WindowManager.LayoutParams(buttonASize, buttonASize, buttonAX, buttonAY, WindowManager.LayoutParams.TYPE_APPLICATION_PANEL, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL, PixelFormat.TRANSPARENT);
            buttonAParams.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            buttonAParams.gravity = Gravity.CENTER;
            buttonAParams.alpha = sharedPreferences.getInt("buttonATran", 90) / 100f;
            buttonA = new CircleButtonView(this, "A");
            buttonA.setOnTouchListener(new View.OnTouchListener() {
                float lastX = 0, lastY = 0;

                @Override
                public boolean onTouch(View view, MotionEvent motionEvent) {

                    switch (motionEvent.getAction()) {
                        case MotionEvent.ACTION_DOWN:
                            viewToSet = ViewsToSet.buttonA;
//                            tableRow1.setVisibility(View.VISIBLE);
                            seekBarSize.setProgress(sharedPreferences.getInt("buttonASize", Constraints.CircleButton_SIZE));
//                            tableRow2.setVisibility(View.VISIBLE);
                            seekBarTran.setProgress(sharedPreferences.getInt("buttonATran", 90));

//                            checkKeep.setChecked(sharedPreferences.getBoolean("enterKeep", false));
                            lastX = motionEvent.getRawX();
                            lastY = motionEvent.getRawY();
                            break;
                        case MotionEvent.ACTION_MOVE:
                            float rawX = motionEvent.getRawX();
                            float rawY = motionEvent.getRawY();
                            int dx = Math.round(rawX - lastX);
                            int dy = Math.round(rawY - lastY);
                            lastX += dx;
                            lastY += dy;
                            buttonAParams.x += dx;
                            buttonAParams.y += dy;
                            mWindowManager.updateViewLayout(view, buttonAParams);
                            break;
                        case MotionEvent.ACTION_UP:

                            //自动贴边
                            buttonAParams.x = Math.min(Math.max(buttonAParams.x, -(SCREEN_WIDTH - buttonAParams.width) / 2), (SCREEN_WIDTH - buttonAParams.width) / 2);
                            buttonAParams.y = Math.min(Math.max(buttonAParams.y, -(SCREEN_HEIGHT - buttonAParams.height) / 2), (SCREEN_HEIGHT - buttonAParams.height) / 2);
                            mWindowManager.updateViewLayout(view, buttonAParams);

                            //存储悬浮球位置
                            sharedPreferences.edit().putInt("buttonAX", buttonAParams.x).putInt("buttonAY", buttonAParams.y).apply();
                    }
                    return true;
                }
            });
            mWindowManager.addView(buttonA, buttonAParams);


            final int buttonBSize = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, sharedPreferences.getInt("buttonBSize", Constraints.CircleButton_SIZE), getResources().getDisplayMetrics());
            final int buttonBX = sharedPreferences.getInt("buttonBX", (int) (310 * density));
            final int buttonBY = sharedPreferences.getInt("buttonBY", (int) (125 * density));
            buttonBParams = new WindowManager.LayoutParams(buttonBSize, buttonBSize, buttonBX, buttonBY, WindowManager.LayoutParams.TYPE_APPLICATION_PANEL, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL, PixelFormat.TRANSPARENT);
            buttonBParams.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            buttonBParams.gravity = Gravity.CENTER;
            buttonBParams.alpha = sharedPreferences.getInt("buttonBTran", 90) / 100f;
            buttonB = new CircleButtonView(this, "B");
            buttonB.setOnTouchListener(new View.OnTouchListener() {
                float lastX = 0, lastY = 0;

                @Override
                public boolean onTouch(View view, MotionEvent motionEvent) {

                    switch (motionEvent.getAction()) {
                        case MotionEvent.ACTION_DOWN:
                            viewToSet = ViewsToSet.buttonB;
//                            tableRow1.setVisibility(View.VISIBLE);
                            seekBarSize.setProgress(sharedPreferences.getInt("buttonBSize", Constraints.CircleButton_SIZE));
//                            tableRow2.setVisibility(View.VISIBLE);
                            seekBarTran.setProgress(sharedPreferences.getInt("buttonBTran", 90));

//                            checkKeep.setChecked(sharedPreferences.getBoolean("enterKeep", false));
                            lastX = motionEvent.getRawX();
                            lastY = motionEvent.getRawY();
                            break;
                        case MotionEvent.ACTION_MOVE:
                            float rawX = motionEvent.getRawX();
                            float rawY = motionEvent.getRawY();
                            int dx = Math.round(rawX - lastX);
                            int dy = Math.round(rawY - lastY);
                            lastX += dx;
                            lastY += dy;
                            buttonBParams.x += dx;
                            buttonBParams.y += dy;
                            mWindowManager.updateViewLayout(view, buttonBParams);
                            break;
                        case MotionEvent.ACTION_UP:

                            //自动贴边
                            buttonBParams.x = Math.min(Math.max(buttonBParams.x, -(SCREEN_WIDTH - buttonBParams.width) / 2), (SCREEN_WIDTH - buttonBParams.width) / 2);
                            buttonBParams.y = Math.min(Math.max(buttonBParams.y, -(SCREEN_HEIGHT - buttonBParams.height) / 2), (SCREEN_HEIGHT - buttonBParams.height) / 2);
                            mWindowManager.updateViewLayout(view, buttonBParams);

                            //存储悬浮球位置
                            sharedPreferences.edit().putInt("buttonBX", buttonBParams.x).putInt("buttonBY", buttonBParams.y).apply();
                    }
                    return true;
                }
            });
            mWindowManager.addView(buttonB, buttonBParams);

            final int buttonXSize = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, sharedPreferences.getInt("buttonXSize", Constraints.CircleButton_SIZE), getResources().getDisplayMetrics());
            final int buttonXX = sharedPreferences.getInt("buttonXX", (int) (310 * density));
            final int buttonXY = sharedPreferences.getInt("buttonXY", (int) (125 * density));
            buttonXParams = new WindowManager.LayoutParams(buttonXSize, buttonXSize, buttonXX, buttonXY, WindowManager.LayoutParams.TYPE_APPLICATION_PANEL, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL, PixelFormat.TRANSPARENT);
            buttonXParams.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            buttonXParams.gravity = Gravity.CENTER;
            buttonXParams.alpha = sharedPreferences.getInt("buttonXTran", 90) / 100f;
            buttonX = new CircleButtonView(this, "X");
            buttonX.setOnTouchListener(new View.OnTouchListener() {
                float lastX = 0, lastY = 0;

                @Override
                public boolean onTouch(View view, MotionEvent motionEvent) {

                    switch (motionEvent.getAction()) {
                        case MotionEvent.ACTION_DOWN:
                            viewToSet = ViewsToSet.buttonX;
//                            tableRow1.setVisibility(View.VISIBLE);
                            seekBarSize.setProgress(sharedPreferences.getInt("buttonXSize", Constraints.CircleButton_SIZE));
//                            tableRow2.setVisibility(View.VISIBLE);
                            seekBarTran.setProgress(sharedPreferences.getInt("buttonXTran", 90));

//                            checkKeep.setChecked(sharedPreferences.getBoolean("enterKeep", false));
                            lastX = motionEvent.getRawX();
                            lastY = motionEvent.getRawY();
                            break;
                        case MotionEvent.ACTION_MOVE:
                            float rawX = motionEvent.getRawX();
                            float rawY = motionEvent.getRawY();
                            int dx = Math.round(rawX - lastX);
                            int dy = Math.round(rawY - lastY);
                            lastX += dx;
                            lastY += dy;
                            buttonXParams.x += dx;
                            buttonXParams.y += dy;
                            mWindowManager.updateViewLayout(view, buttonXParams);
                            break;
                        case MotionEvent.ACTION_UP:

                            //自动贴边
                            buttonXParams.x = Math.min(Math.max(buttonXParams.x, -(SCREEN_WIDTH - buttonXParams.width) / 2), (SCREEN_WIDTH - buttonXParams.width) / 2);
                            buttonXParams.y = Math.min(Math.max(buttonXParams.y, -(SCREEN_HEIGHT - buttonXParams.height) / 2), (SCREEN_HEIGHT - buttonXParams.height) / 2);
                            mWindowManager.updateViewLayout(view, buttonXParams);

                            //存储悬浮球位置
                            sharedPreferences.edit().putInt("buttonXX", buttonXParams.x).putInt("buttonXY", buttonXParams.y).apply();
                    }
                    return true;
                }
            });
            mWindowManager.addView(buttonX, buttonXParams);

            final int buttonYSize = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, sharedPreferences.getInt("buttonYSize", Constraints.CircleButton_SIZE), getResources().getDisplayMetrics());
            final int buttonYX = sharedPreferences.getInt("buttonYX", (int) (310 * density));
            final int buttonYY = sharedPreferences.getInt("buttonYY", (int) (125 * density));
            buttonYParams = new WindowManager.LayoutParams(buttonYSize, buttonYSize, buttonYX, buttonYY, WindowManager.LayoutParams.TYPE_APPLICATION_PANEL, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL, PixelFormat.TRANSPARENT);
            buttonYParams.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            buttonYParams.gravity = Gravity.CENTER;
            buttonYParams.alpha = sharedPreferences.getInt("buttonYTran", 90) / 100f;
            buttonY = new CircleButtonView(this, "Y");
            buttonY.setOnTouchListener(new View.OnTouchListener() {
                float lastX = 0, lastY = 0;

                @Override
                public boolean onTouch(View view, MotionEvent motionEvent) {

                    switch (motionEvent.getAction()) {
                        case MotionEvent.ACTION_DOWN:
                            viewToSet = ViewsToSet.buttonY;
//                            tableRow1.setVisibility(View.VISIBLE);
                            seekBarSize.setProgress(sharedPreferences.getInt("buttonYSize", Constraints.CircleButton_SIZE));
//                            tableRow2.setVisibility(View.VISIBLE);
                            seekBarTran.setProgress(sharedPreferences.getInt("buttonYTran", 90));

//                            checkKeep.setChecked(sharedPreferences.getBoolean("enterKeep", false));
                            lastX = motionEvent.getRawX();
                            lastY = motionEvent.getRawY();
                            break;
                        case MotionEvent.ACTION_MOVE:
                            float rawX = motionEvent.getRawX();
                            float rawY = motionEvent.getRawY();
                            int dx = Math.round(rawX - lastX);
                            int dy = Math.round(rawY - lastY);
                            lastX += dx;
                            lastY += dy;
                            buttonYParams.x += dx;
                            buttonYParams.y += dy;
                            mWindowManager.updateViewLayout(view, buttonYParams);
                            break;
                        case MotionEvent.ACTION_UP:

                            //自动贴边
                            buttonYParams.x = Math.min(Math.max(buttonYParams.x, -(SCREEN_WIDTH - buttonYParams.width) / 2), (SCREEN_WIDTH - buttonYParams.width) / 2);
                            buttonYParams.y = Math.min(Math.max(buttonYParams.y, -(SCREEN_HEIGHT - buttonYParams.height) / 2), (SCREEN_HEIGHT - buttonYParams.height) / 2);
                            mWindowManager.updateViewLayout(view, buttonYParams);

                            //存储悬浮球位置
                            sharedPreferences.edit().putInt("buttonYX", buttonYParams.x).putInt("buttonYY", buttonYParams.y).apply();
                    }
                    return true;
                }
            });
            mWindowManager.addView(buttonY, buttonYParams);

            final int buttonSelectSize = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, sharedPreferences.getInt("buttonSelectSize", Constraints.FunctionButton_SIZE), getResources().getDisplayMetrics());
            final int buttonSelectX = sharedPreferences.getInt("buttonSelectX", (int) (310 * density));
            final int buttonSelectY = sharedPreferences.getInt("buttonSelectY", (int) (125 * density));
            buttonSelectParams = new WindowManager.LayoutParams(buttonSelectSize, buttonSelectSize, buttonSelectX, buttonSelectY, WindowManager.LayoutParams.TYPE_APPLICATION_PANEL, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL, PixelFormat.TRANSPARENT);
            buttonSelectParams.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            buttonSelectParams.gravity = Gravity.CENTER;
            buttonSelectParams.alpha = sharedPreferences.getInt("buttonSelectTran", 90) / 100f;
            buttonSelect = new ArrowButtonView(this, ArrowButtonView.DIRECTION_LEFT);
            buttonSelect.setOnTouchListener(new View.OnTouchListener() {
                float lastX = 0, lastY = 0;

                @Override
                public boolean onTouch(View view, MotionEvent motionEvent) {

                    switch (motionEvent.getAction()) {
                        case MotionEvent.ACTION_DOWN:
                            viewToSet = ViewsToSet.buttonSelect;
//                            tableRow1.setVisibility(View.VISIBLE);
                            seekBarSize.setProgress(sharedPreferences.getInt("buttonSelectSize", Constraints.FunctionButton_SIZE));
//                            tableRow2.setVisibility(View.VISIBLE);
                            seekBarTran.setProgress(sharedPreferences.getInt("buttonSelectTran", 90));

//                            checkKeep.setChecked(sharedPreferences.getBoolean("enterKeep", false));
                            lastX = motionEvent.getRawX();
                            lastY = motionEvent.getRawY();
                            break;
                        case MotionEvent.ACTION_MOVE:
                            float rawX = motionEvent.getRawX();
                            float rawY = motionEvent.getRawY();
                            int dx = Math.round(rawX - lastX);
                            int dy = Math.round(rawY - lastY);
                            lastX += dx;
                            lastY += dy;
                            buttonSelectParams.x += dx;
                            buttonSelectParams.y += dy;
                            mWindowManager.updateViewLayout(view, buttonSelectParams);
                            break;
                        case MotionEvent.ACTION_UP:
                            //自动贴边
                            buttonSelectParams.x = Math.min(Math.max(buttonSelectParams.x, -(SCREEN_WIDTH - buttonSelectParams.width) / 2), (SCREEN_WIDTH - buttonSelectParams.width) / 2);
                            buttonSelectParams.y = Math.min(Math.max(buttonSelectParams.y, -(SCREEN_HEIGHT - buttonSelectParams.height) / 2), (SCREEN_HEIGHT - buttonSelectParams.height) / 2);
                            mWindowManager.updateViewLayout(view, buttonSelectParams);

                            //存储悬浮球位置
                            sharedPreferences.edit().putInt("buttonSelectX", buttonSelectParams.x).putInt("buttonSelectY", buttonSelectParams.y).apply();
                    }
                    return true;
                }
            });
            mWindowManager.addView(buttonSelect, buttonSelectParams);

            final int buttonStartSize = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, sharedPreferences.getInt("buttonStartSize", Constraints.FunctionButton_SIZE), getResources().getDisplayMetrics());
            final int buttonStartX = sharedPreferences.getInt("buttonStartX", (int) (310 * density));
            final int buttonStartY = sharedPreferences.getInt("buttonStartY", (int) (125 * density));
            buttonStartParams = new WindowManager.LayoutParams(buttonStartSize, buttonStartSize, buttonStartX, buttonStartY, WindowManager.LayoutParams.TYPE_APPLICATION_PANEL, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL, PixelFormat.TRANSPARENT);
            buttonStartParams.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            buttonStartParams.gravity = Gravity.CENTER;
            buttonStartParams.alpha = sharedPreferences.getInt("buttonStartTran", 90) / 100f;
            buttonStart = new ArrowButtonView(this, ArrowButtonView.DIRECTION_RIGHT);
            buttonStart.setOnTouchListener(new View.OnTouchListener() {
                float lastX = 0, lastY = 0;

                @Override
                public boolean onTouch(View view, MotionEvent motionEvent) {

                    switch (motionEvent.getAction()) {
                        case MotionEvent.ACTION_DOWN:
                            viewToSet = ViewsToSet.buttonStart;
//                            tableRow1.setVisibility(View.VISIBLE);
                            seekBarSize.setProgress(sharedPreferences.getInt("buttonStartSize", Constraints.FunctionButton_SIZE));
//                            tableRow2.setVisibility(View.VISIBLE);
                            seekBarTran.setProgress(sharedPreferences.getInt("buttonStartTran", 90));

//                            checkKeep.setChecked(sharedPreferences.getBoolean("enterKeep", false));
                            lastX = motionEvent.getRawX();
                            lastY = motionEvent.getRawY();
                            break;
                        case MotionEvent.ACTION_MOVE:
                            float rawX = motionEvent.getRawX();
                            float rawY = motionEvent.getRawY();
                            int dx = Math.round(rawX - lastX);
                            int dy = Math.round(rawY - lastY);
                            lastX += dx;
                            lastY += dy;
                            buttonStartParams.x += dx;
                            buttonStartParams.y += dy;
                            mWindowManager.updateViewLayout(view, buttonStartParams);
                            break;
                        case MotionEvent.ACTION_UP:

                            //自动贴边
                            buttonStartParams.x = Math.min(Math.max(buttonStartParams.x, -(SCREEN_WIDTH - buttonStartParams.width) / 2), (SCREEN_WIDTH - buttonStartParams.width) / 2);
                            buttonStartParams.y = Math.min(Math.max(buttonStartParams.y, -(SCREEN_HEIGHT - buttonStartParams.height) / 2), (SCREEN_HEIGHT - buttonStartParams.height) / 2);
                            mWindowManager.updateViewLayout(view, buttonStartParams);

                            //存储悬浮球位置
                            sharedPreferences.edit().putInt("buttonStartX", buttonStartParams.x).putInt("buttonStartY", buttonStartParams.y).apply();
                    }
                    return true;
                }
            });
            mWindowManager.addView(buttonStart, buttonStartParams);

            final int buttonLeftButtonSize = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, sharedPreferences.getInt("buttonLeftButtonSize", Constraints.RoundedRectButton_SIZE), getResources().getDisplayMetrics());
            final int buttonLeftButtonX = sharedPreferences.getInt("buttonLeftButtonX", (int) (310 * density));
            final int buttonLeftButtonY = sharedPreferences.getInt("buttonLeftButtonY", (int) (125 * density));
            buttonLeftButtonParams = new WindowManager.LayoutParams(buttonLeftButtonSize, buttonLeftButtonSize * 2 / 3, buttonLeftButtonX, buttonLeftButtonY, WindowManager.LayoutParams.TYPE_APPLICATION_PANEL, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL, PixelFormat.TRANSPARENT);
            buttonLeftButtonParams.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            buttonLeftButtonParams.gravity = Gravity.CENTER;
            buttonLeftButtonParams.alpha = sharedPreferences.getInt("buttonLeftButtonTran", 90) / 100f;
            buttonLeftButton = new RoundedRectButtonView(this, "LB");
            buttonLeftButton.setOnTouchListener(new View.OnTouchListener() {
                float lastX = 0, lastY = 0;

                @Override
                public boolean onTouch(View view, MotionEvent motionEvent) {

                    switch (motionEvent.getAction()) {
                        case MotionEvent.ACTION_DOWN:
                            viewToSet = ViewsToSet.buttonLeftButton;
//                            tableRow1.setVisibility(View.VISIBLE);
                            seekBarSize.setProgress(sharedPreferences.getInt("buttonLeftButtonSize", Constraints.RoundedRectButton_SIZE));
//                            tableRow2.setVisibility(View.VISIBLE);
                            seekBarTran.setProgress(sharedPreferences.getInt("buttonLeftButtonTran", 90));

//                            checkKeep.setChecked(sharedPreferences.getBoolean("enterKeep", false));
                            lastX = motionEvent.getRawX();
                            lastY = motionEvent.getRawY();
                            break;
                        case MotionEvent.ACTION_MOVE:
                            float rawX = motionEvent.getRawX();
                            float rawY = motionEvent.getRawY();
                            int dx = Math.round(rawX - lastX);
                            int dy = Math.round(rawY - lastY);
                            lastX += dx;
                            lastY += dy;
                            buttonLeftButtonParams.x += dx;
                            buttonLeftButtonParams.y += dy;
                            mWindowManager.updateViewLayout(view, buttonLeftButtonParams);
                            break;
                        case MotionEvent.ACTION_UP:

                            //自动贴边
                            buttonLeftButtonParams.x = Math.min(Math.max(buttonLeftButtonParams.x, -(SCREEN_WIDTH - buttonLeftButtonParams.width) / 2), (SCREEN_WIDTH - buttonLeftButtonParams.width) / 2);
                            buttonLeftButtonParams.y = Math.min(Math.max(buttonLeftButtonParams.y, -(SCREEN_HEIGHT - buttonLeftButtonParams.height) / 2), (SCREEN_HEIGHT - buttonLeftButtonParams.height) / 2);
                            mWindowManager.updateViewLayout(view, buttonLeftButtonParams);

                            //存储悬浮球位置
                            sharedPreferences.edit().putInt("buttonLeftButtonX", buttonLeftButtonParams.x).putInt("buttonLeftButtonY", buttonLeftButtonParams.y).apply();
                    }
                    return true;
                }
            });
            mWindowManager.addView(buttonLeftButton, buttonLeftButtonParams);

            final int buttonRightButtonSize = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, sharedPreferences.getInt("buttonRightButtonSize", Constraints.RoundedRectButton_SIZE), getResources().getDisplayMetrics());
            final int buttonRightButtonX = sharedPreferences.getInt("buttonRightButtonX", (int) (310 * density));
            final int buttonRightButtonY = sharedPreferences.getInt("buttonRightButtonY", (int) (125 * density));
            buttonRightButtonParams = new WindowManager.LayoutParams(buttonRightButtonSize, buttonRightButtonSize * 2 / 3, buttonRightButtonX, buttonRightButtonY, WindowManager.LayoutParams.TYPE_APPLICATION_PANEL, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL, PixelFormat.TRANSPARENT);
            buttonRightButtonParams.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            buttonRightButtonParams.gravity = Gravity.CENTER;
            buttonRightButtonParams.alpha = sharedPreferences.getInt("buttonRightButtonTran", 90) / 100f;
            buttonRightButton = new RoundedRectButtonView(this, "RB");
            buttonRightButton.setOnTouchListener(new View.OnTouchListener() {
                float lastX = 0, lastY = 0;

                @Override
                public boolean onTouch(View view, MotionEvent motionEvent) {

                    switch (motionEvent.getAction()) {
                        case MotionEvent.ACTION_DOWN:
                            viewToSet = ViewsToSet.buttonRightButton;
//                            tableRow1.setVisibility(View.VISIBLE);
                            seekBarSize.setProgress(sharedPreferences.getInt("buttonRightButtonSize", Constraints.RoundedRectButton_SIZE));
//                            tableRow2.setVisibility(View.VISIBLE);
                            seekBarTran.setProgress(sharedPreferences.getInt("buttonRightButtonTran", 90));

//                            checkKeep.setChecked(sharedPreferences.getBoolean("enterKeep", false));
                            lastX = motionEvent.getRawX();
                            lastY = motionEvent.getRawY();
                            break;
                        case MotionEvent.ACTION_MOVE:
                            float rawX = motionEvent.getRawX();
                            float rawY = motionEvent.getRawY();
                            int dx = Math.round(rawX - lastX);
                            int dy = Math.round(rawY - lastY);
                            lastX += dx;
                            lastY += dy;
                            buttonRightButtonParams.x += dx;
                            buttonRightButtonParams.y += dy;
                            mWindowManager.updateViewLayout(view, buttonRightButtonParams);
                            break;
                        case MotionEvent.ACTION_UP:

                            //自动贴边
                            buttonRightButtonParams.x = Math.min(Math.max(buttonRightButtonParams.x, -(SCREEN_WIDTH - buttonRightButtonParams.width) / 2), (SCREEN_WIDTH - buttonRightButtonParams.width) / 2);
                            buttonRightButtonParams.y = Math.min(Math.max(buttonRightButtonParams.y, -(SCREEN_HEIGHT - buttonRightButtonParams.height) / 2), (SCREEN_HEIGHT - buttonRightButtonParams.height) / 2);
                            mWindowManager.updateViewLayout(view, buttonRightButtonParams);

                            //存储悬浮球位置
                            sharedPreferences.edit().putInt("buttonRightButtonX", buttonRightButtonParams.x).putInt("buttonRightButtonY", buttonRightButtonParams.y).apply();
                    }
                    return true;
                }
            });
            mWindowManager.addView(buttonRightButton, buttonRightButtonParams);

            final int buttonLeftTriggerSize = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, sharedPreferences.getInt("buttonLeftTriggerSize", Constraints.RoundedRectButton_SIZE), getResources().getDisplayMetrics());
            final int buttonLeftTriggerX = sharedPreferences.getInt("buttonLeftTriggerX", (int) (310 * density));
            final int buttonLeftTriggerY = sharedPreferences.getInt("buttonLeftTriggerY", (int) (125 * density));
            buttonLeftTriggerParams = new WindowManager.LayoutParams(buttonLeftTriggerSize, buttonLeftTriggerSize * 2 / 3, buttonLeftTriggerX, buttonLeftTriggerY, WindowManager.LayoutParams.TYPE_APPLICATION_PANEL, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL, PixelFormat.TRANSPARENT);
            buttonLeftTriggerParams.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            buttonLeftTriggerParams.gravity = Gravity.CENTER;
            buttonLeftTriggerParams.alpha = sharedPreferences.getInt("buttonLeftTriggerTran", 90) / 100f;
            buttonLeftTrigger = new RoundedRectButtonView(this, "LT");
            buttonLeftTrigger.setOnTouchListener(new View.OnTouchListener() {
                float lastX = 0, lastY = 0;

                @Override
                public boolean onTouch(View view, MotionEvent motionEvent) {

                    switch (motionEvent.getAction()) {
                        case MotionEvent.ACTION_DOWN:
                            viewToSet = ViewsToSet.buttonLeftTrigger;
//                            tableRow1.setVisibility(View.VISIBLE);
                            seekBarSize.setProgress(sharedPreferences.getInt("buttonLeftTriggerSize", Constraints.RoundedRectButton_SIZE));
//                            tableRow2.setVisibility(View.VISIBLE);
                            seekBarTran.setProgress(sharedPreferences.getInt("buttonLeftTriggerTran", 90));

//                            checkKeep.setChecked(sharedPreferences.getBoolean("enterKeep", false));
                            lastX = motionEvent.getRawX();
                            lastY = motionEvent.getRawY();
                            break;
                        case MotionEvent.ACTION_MOVE:
                            float rawX = motionEvent.getRawX();
                            float rawY = motionEvent.getRawY();
                            int dx = Math.round(rawX - lastX);
                            int dy = Math.round(rawY - lastY);
                            lastX += dx;
                            lastY += dy;
                            buttonLeftTriggerParams.x += dx;
                            buttonLeftTriggerParams.y += dy;
                            mWindowManager.updateViewLayout(view, buttonLeftTriggerParams);
                            break;
                        case MotionEvent.ACTION_UP:

                            //自动贴边
                            buttonLeftTriggerParams.x = Math.min(Math.max(buttonLeftTriggerParams.x, -(SCREEN_WIDTH - buttonLeftTriggerParams.width) / 2), (SCREEN_WIDTH - buttonLeftTriggerParams.width) / 2);
                            buttonLeftTriggerParams.y = Math.min(Math.max(buttonLeftTriggerParams.y, -(SCREEN_HEIGHT - buttonLeftTriggerParams.height) / 2), (SCREEN_HEIGHT - buttonLeftTriggerParams.height) / 2);
                            mWindowManager.updateViewLayout(view, buttonLeftTriggerParams);

                            //存储悬浮球位置
                            sharedPreferences.edit().putInt("buttonLeftTriggerX", buttonLeftTriggerParams.x).putInt("buttonLeftTriggerY", buttonLeftTriggerParams.y).apply();
                    }
                    return true;
                }
            });
            mWindowManager.addView(buttonLeftTrigger, buttonLeftTriggerParams);

            final int buttonRightTriggerSize = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, sharedPreferences.getInt("buttonRightTriggerSize", Constraints.RoundedRectButton_SIZE), getResources().getDisplayMetrics());
            final int buttonRightTriggerX = sharedPreferences.getInt("buttonRightTriggerX", (int) (310 * density));
            final int buttonRightTriggerY = sharedPreferences.getInt("buttonRightTriggerY", (int) (125 * density));
            buttonRightTriggerParams = new WindowManager.LayoutParams(buttonRightTriggerSize, buttonRightTriggerSize * 2 / 3, buttonRightTriggerX, buttonRightTriggerY, WindowManager.LayoutParams.TYPE_APPLICATION_PANEL, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL, PixelFormat.TRANSPARENT);
            buttonRightTriggerParams.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            buttonRightTriggerParams.gravity = Gravity.CENTER;
            buttonRightTriggerParams.alpha = sharedPreferences.getInt("buttonRightTriggerTran", 90) / 100f;
            buttonRightTrigger = new RoundedRectButtonView(this, "RT");
            buttonRightTrigger.setOnTouchListener(new View.OnTouchListener() {
                float lastX = 0, lastY = 0;

                @Override
                public boolean onTouch(View view, MotionEvent motionEvent) {

                    switch (motionEvent.getAction()) {
                        case MotionEvent.ACTION_DOWN:
                            viewToSet = ViewsToSet.buttonRightTrigger;
//                            tableRow1.setVisibility(View.VISIBLE);
                            seekBarSize.setProgress(sharedPreferences.getInt("buttonRightTriggerSize", Constraints.RoundedRectButton_SIZE));
//                            tableRow2.setVisibility(View.VISIBLE);
                            seekBarTran.setProgress(sharedPreferences.getInt("buttonRightTriggerTran", 90));

//                            checkKeep.setChecked(sharedPreferences.getBoolean("enterKeep", false));
                            lastX = motionEvent.getRawX();
                            lastY = motionEvent.getRawY();
                            break;
                        case MotionEvent.ACTION_MOVE:
                            float rawX = motionEvent.getRawX();
                            float rawY = motionEvent.getRawY();
                            int dx = Math.round(rawX - lastX);
                            int dy = Math.round(rawY - lastY);
                            lastX += dx;
                            lastY += dy;
                            buttonRightTriggerParams.x += dx;
                            buttonRightTriggerParams.y += dy;
                            mWindowManager.updateViewLayout(view, buttonRightTriggerParams);
                            break;
                        case MotionEvent.ACTION_UP:

                            //自动贴边
                            buttonRightTriggerParams.x = Math.min(Math.max(buttonRightTriggerParams.x, -(SCREEN_WIDTH - buttonRightTriggerParams.width) / 2), (SCREEN_WIDTH - buttonRightTriggerParams.width) / 2);
                            buttonRightTriggerParams.y = Math.min(Math.max(buttonRightTriggerParams.y, -(SCREEN_HEIGHT - buttonRightTriggerParams.height) / 2), (SCREEN_HEIGHT - buttonRightTriggerParams.height) / 2);
                            mWindowManager.updateViewLayout(view, buttonRightTriggerParams);

                            //存储悬浮球位置
                            sharedPreferences.edit().putInt("buttonRightTriggerX", buttonRightTriggerParams.x).putInt("buttonRightTriggerY", buttonRightTriggerParams.y).apply();
                    }
                    return true;
                }
            });
            mWindowManager.addView(buttonRightTrigger, buttonRightTriggerParams);

            final int joystickLeftSize = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, sharedPreferences.getInt("joystickLeftSize", Constraints.JoystickView_SIZE), getResources().getDisplayMetrics());
            final int joystickLeftX = sharedPreferences.getInt("joystickLeftX", (int) (-250 * density));
            final int joystickLeftY = sharedPreferences.getInt("joystickLeftY", (int) (85 * density));
            joystickLeftParams = new WindowManager.LayoutParams(joystickLeftSize, joystickLeftSize, joystickLeftX, joystickLeftY, WindowManager.LayoutParams.TYPE_APPLICATION_PANEL, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL, PixelFormat.TRANSPARENT);
            joystickLeftParams.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            joystickLeftParams.gravity = Gravity.CENTER;
            joystickLeftParams.alpha = sharedPreferences.getInt("joystickLeftTran", 90) / 100f;
            joystickLeft = new JoystickView(this,"L");
            joystickLeft.setOnTouchListener(new View.OnTouchListener() {
                float lastX = 0, lastY = 0;

                @Override
                public boolean onTouch(View view, MotionEvent motionEvent) {

                    switch (motionEvent.getAction()) {
                        case MotionEvent.ACTION_DOWN:
                            viewToSet = ViewsToSet.joystickLeft;
//                            tableRow1.setVisibility(View.VISIBLE);
                            seekBarSize.setProgress(sharedPreferences.getInt("joystickLeftSize", Constraints.JoystickView_SIZE));
//                            tableRow2.setVisibility(View.VISIBLE);
                            seekBarTran.setProgress(sharedPreferences.getInt("joystickLeftTran", 90));

//                            checkKeep.setChecked(sharedPreferences.getBoolean("dpad1Keep", false));
                            lastX = motionEvent.getRawX();
                            lastY = motionEvent.getRawY();
                            break;
                        case MotionEvent.ACTION_MOVE:
                            float rawX = motionEvent.getRawX();
                            float rawY = motionEvent.getRawY();
                            int dx = Math.round(rawX - lastX);
                            int dy = Math.round(rawY - lastY);
                            lastX += dx;
                            lastY += dy;
                            joystickLeftParams.x += dx;
                            joystickLeftParams.y += dy;
                            mWindowManager.updateViewLayout(view, joystickLeftParams);
                            break;
                        case MotionEvent.ACTION_UP:

                            //自动贴边
                            joystickLeftParams.x = Math.min(Math.max(joystickLeftParams.x, -(SCREEN_WIDTH - joystickLeftParams.width) / 2), (SCREEN_WIDTH - joystickLeftParams.width) / 2);
                            joystickLeftParams.y = Math.min(Math.max(joystickLeftParams.y, -(SCREEN_HEIGHT - joystickLeftParams.height) / 2), (SCREEN_HEIGHT - joystickLeftParams.height) / 2);
                            mWindowManager.updateViewLayout(view, joystickLeftParams);

                            //存储悬浮球位置
                            sharedPreferences.edit().putInt("joystickLeftX", joystickLeftParams.x).putInt("joystickLeftY", joystickLeftParams.y).apply();
                    }
                    return true;
                }
            });
            mWindowManager.addView(joystickLeft, joystickLeftParams);

            final int joystickRightSize = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, sharedPreferences.getInt("joystickRightSize", Constraints.JoystickView_SIZE), getResources().getDisplayMetrics());
            final int joystickRightX = sharedPreferences.getInt("joystickRightX", (int) (-250 * density));
            final int joystickRightY = sharedPreferences.getInt("joystickRightY", (int) (85 * density));
            joystickRightParams = new WindowManager.LayoutParams(joystickRightSize, joystickRightSize, joystickRightX, joystickRightY, WindowManager.LayoutParams.TYPE_APPLICATION_PANEL, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL, PixelFormat.TRANSPARENT);
            joystickRightParams.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            joystickRightParams.gravity = Gravity.CENTER;
            joystickRightParams.alpha = sharedPreferences.getInt("joystickRightTran", 90) / 100f;
            joystickRight = new JoystickView(this,"R");
            joystickRight.setOnTouchListener(new View.OnTouchListener() {
                float lastX = 0, lastY = 0;

                @Override
                public boolean onTouch(View view, MotionEvent motionEvent) {

                    switch (motionEvent.getAction()) {
                        case MotionEvent.ACTION_DOWN:
                            viewToSet = ViewsToSet.joystickRight;
//                            tableRow1.setVisibility(View.VISIBLE);
                            seekBarSize.setProgress(sharedPreferences.getInt("joystickRightSize", Constraints.JoystickView_SIZE));
//                            tableRow2.setVisibility(View.VISIBLE);
                            seekBarTran.setProgress(sharedPreferences.getInt("joystickRightTran", 90));

//                            checkKeep.setChecked(sharedPreferences.getBoolean("dpad2Keep", false));
                            lastX = motionEvent.getRawX();
                            lastY = motionEvent.getRawY();
                            break;
                        case MotionEvent.ACTION_MOVE:
                            float rawX = motionEvent.getRawX();
                            float rawY = motionEvent.getRawY();
                            int dx = Math.round(rawX - lastX);
                            int dy = Math.round(rawY - lastY);
                            lastX += dx;
                            lastY += dy;
                            joystickRightParams.x += dx;
                            joystickRightParams.y += dy;
                            mWindowManager.updateViewLayout(view, joystickRightParams);
                            break;
                        case MotionEvent.ACTION_UP:

                            //自动贴边
                            joystickRightParams.x = Math.min(Math.max(joystickRightParams.x, -(SCREEN_WIDTH - joystickRightParams.width) / 2), (SCREEN_WIDTH - joystickRightParams.width) / 2);
                            joystickRightParams.y = Math.min(Math.max(joystickRightParams.y, -(SCREEN_HEIGHT - joystickRightParams.height) / 2), (SCREEN_HEIGHT - joystickRightParams.height) / 2);
                            mWindowManager.updateViewLayout(view, joystickRightParams);

                            //存储悬浮球位置
                            sharedPreferences.edit().putInt("joystickRightX", joystickRightParams.x).putInt("joystickRightY", joystickRightParams.y).apply();
                    }
                    return true;
                }
            });
            mWindowManager.addView(joystickRight, joystickRightParams);

            final int hatKeyViewSize = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, sharedPreferences.getInt("hatKeyViewSize", Constraints.HatKeyView_SIZE), getResources().getDisplayMetrics());
            final int hatKeyViewX = sharedPreferences.getInt("hatKeyViewX", (int) (220 * density));
            final int hatKeyViewY = sharedPreferences.getInt("hatKeyViewY", (int) (-100 * density));
            hatKeyViewParams = new WindowManager.LayoutParams(hatKeyViewSize, hatKeyViewSize, hatKeyViewX, hatKeyViewY, WindowManager.LayoutParams.TYPE_APPLICATION_PANEL, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL, PixelFormat.TRANSPARENT);
            hatKeyViewParams.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            hatKeyViewParams.gravity = Gravity.CENTER;
            hatKeyViewParams.alpha = sharedPreferences.getInt("hatKeyViewTran", 90) / 100f;
            hatKeyView = new HatKeyView(this);
            hatKeyView.setOnTouchListener(new View.OnTouchListener() {
                float lastX = 0, lastY = 0;

                @Override
                public boolean onTouch(View view, MotionEvent motionEvent) {

                    switch (motionEvent.getAction()) {
                        case MotionEvent.ACTION_DOWN:
                            viewToSet = ViewsToSet.hatKeyView;
//                            tableRow1.setVisibility(View.VISIBLE);
                            seekBarSize.setProgress(sharedPreferences.getInt("hatKeyViewSize", Constraints.HatKeyView_SIZE));
//                            tableRow2.setVisibility(View.VISIBLE);
                            seekBarTran.setProgress(sharedPreferences.getInt("hatKeyViewTran", 90));

//                            checkKeep.setChecked(sharedPreferences.getBoolean("stopKeep", false));
                            lastX = motionEvent.getRawX();
                            lastY = motionEvent.getRawY();
                            break;
                        case MotionEvent.ACTION_MOVE:
                            float rawX = motionEvent.getRawX();
                            float rawY = motionEvent.getRawY();
                            int dx = Math.round(rawX - lastX);
                            int dy = Math.round(rawY - lastY);
                            lastX += dx;
                            lastY += dy;
                            hatKeyViewParams.x += dx;
                            hatKeyViewParams.y += dy;
                            mWindowManager.updateViewLayout(view, hatKeyViewParams);
                            break;
                        case MotionEvent.ACTION_UP:

                            hatKeyViewParams.x = Math.min(Math.max(hatKeyViewParams.x, -(SCREEN_WIDTH - hatKeyViewParams.width) / 2), (SCREEN_WIDTH - hatKeyViewParams.width) / 2);
                            hatKeyViewParams.y = Math.min(Math.max(hatKeyViewParams.y, -(SCREEN_HEIGHT - hatKeyViewParams.height) / 2), (SCREEN_HEIGHT - hatKeyViewParams.height) / 2);
                            mWindowManager.updateViewLayout(view, hatKeyViewParams);

                            //存储悬浮球位置
                            sharedPreferences.edit().putInt("hatKeyViewX", hatKeyViewParams.x).putInt("hatKeyViewY", hatKeyViewParams.y).apply();
                    }
                    return true;
                }
            });
            mWindowManager.addView(hatKeyView, hatKeyViewParams);


//            final int buttonCustom1Size = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, sharedPreferences.getInt("buttonCustom1Size", Constraints.CircleButton_SIZE), getResources().getDisplayMetrics());
//            final int buttonCustom1X = sharedPreferences.getInt("buttonCustom1X", (int) (310 * density));
//            final int buttonCustom1Y = sharedPreferences.getInt("buttonCustom1Y", (int) (125 * density));
//            buttonCustom1Params = new WindowManager.LayoutParams(buttonCustom1Size, buttonCustom1Size, buttonCustom1X, buttonCustom1Y, WindowManager.LayoutParams.TYPE_APPLICATION_PANEL, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
//                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL, PixelFormat.TRANSPARENT);
//
//                buttonCustom1Params.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
//            buttonCustom1Params.gravity = Gravity.CENTER;
//            buttonCustom1Params.alpha = sharedPreferences.getInt("buttonCustom1Tran", 90) / 100f;
//            buttonCustom1 = new CircleButtonView(this, sharedPreferences.getString("buttonCustom1Text","CustomButton1"));
//            buttonCustom1.setOnTouchListener(new View.OnTouchListener() {
//                float lastX = 0, lastY = 0;
//
//                @Override
//                public boolean onTouch(View view, MotionEvent motionEvent) {
//
//                    switch (motionEvent.getAction()) {
//                        case MotionEvent.ACTION_DOWN:
//                            viewToSet = ViewsToSet.buttonCustom1;
////                            tableRow1.setVisibility(View.VISIBLE);
//                            seekBarSize.setProgress(sharedPreferences.getInt("buttonCustom1Size", Constraints.CircleButton_SIZE));
////                            tableRow2.setVisibility(View.VISIBLE);
//                            seekBarTran.setProgress(sharedPreferences.getInt("buttonCustom1Tran", 90));
//
////                            checkKeep.setChecked(sharedPreferences.getBoolean("enterKeep", false));
//                            lastX = motionEvent.getRawX();
//                            lastY = motionEvent.getRawY();
//                            break;
//                        case MotionEvent.ACTION_MOVE:
//                            float rawX = motionEvent.getRawX();
//                            float rawY = motionEvent.getRawY();
//                            int dx = Math.round(rawX - lastX);
//                            int dy = Math.round(rawY - lastY);
//                            lastX += dx;
//                            lastY += dy;
//                            buttonCustom1Params.x += dx;
//                            buttonCustom1Params.y += dy;
//                            mWindowManager.updateViewLayout(view, buttonCustom1Params);
//                            break;
//                        case MotionEvent.ACTION_UP:
//
//                            //自动贴边
//                            buttonCustom1Params.x = Math.min(Math.max(buttonCustom1Params.x, -(SCREEN_WIDTH - buttonCustom1Params.width) / 2), (SCREEN_WIDTH - buttonCustom1Params.width) / 2);
//                            buttonCustom1Params.y = Math.min(Math.max(buttonCustom1Params.y, -(SCREEN_HEIGHT - buttonCustom1Params.height) / 2), (SCREEN_HEIGHT - buttonCustom1Params.height) / 2);
//                            mWindowManager.updateViewLayout(view, buttonCustom1Params);
//
//                            //存储悬浮球位置
//                            sharedPreferences.edit().putInt("buttonCustom1X", buttonCustom1Params.x).putInt("buttonCustom1Y", buttonCustom1Params.y).apply();
//                    }
//                    return true;
//                }
//            });
//            mWindowManager.addView(buttonCustom1, buttonCustom1Params);
//
//
//            final int buttonCustom2Size = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, sharedPreferences.getInt("buttonCustom2Size", Constraints.CircleButton_SIZE), getResources().getDisplayMetrics());
//            final int buttonCustom2X = sharedPreferences.getInt("buttonCustom2X", (int) (310 * density));
//            final int buttonCustom2Y = sharedPreferences.getInt("buttonCustom2Y", (int) (125 * density));
//            buttonCustom2Params = new WindowManager.LayoutParams(buttonCustom2Size, buttonCustom2Size, buttonCustom2X, buttonCustom2Y, WindowManager.LayoutParams.TYPE_APPLICATION_PANEL, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
//                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL, PixelFormat.TRANSPARENT);
//
//                buttonCustom2Params.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
//            buttonCustom2Params.gravity = Gravity.CENTER;
//            buttonCustom2Params.alpha = sharedPreferences.getInt("buttonCustom2Tran", 90) / 100f;
//            buttonCustom2 = new CircleButtonView(this, sharedPreferences.getString("buttonCustom2Text","CustomButton2"));
//            buttonCustom2.setOnTouchListener(new View.OnTouchListener() {
//                float lastX = 0, lastY = 0;
//
//                @Override
//                public boolean onTouch(View view, MotionEvent motionEvent) {
//
//                    switch (motionEvent.getAction()) {
//                        case MotionEvent.ACTION_DOWN:
//                            viewToSet = ViewsToSet.buttonCustom2;
////                            tableRow1.setVisibility(View.VISIBLE);
//                            seekBarSize.setProgress(sharedPreferences.getInt("buttonCustom2Size", Constraints.CircleButton_SIZE));
////                            tableRow2.setVisibility(View.VISIBLE);
//                            seekBarTran.setProgress(sharedPreferences.getInt("buttonCustom2Tran", 90));
//
////                            checkKeep.setChecked(sharedPreferences.getBoolean("enterKeep", false));
//                            lastX = motionEvent.getRawX();
//                            lastY = motionEvent.getRawY();
//                            break;
//                        case MotionEvent.ACTION_MOVE:
//                            float rawX = motionEvent.getRawX();
//                            float rawY = motionEvent.getRawY();
//                            int dx = Math.round(rawX - lastX);
//                            int dy = Math.round(rawY - lastY);
//                            lastX += dx;
//                            lastY += dy;
//                            buttonCustom2Params.x += dx;
//                            buttonCustom2Params.y += dy;
//                            mWindowManager.updateViewLayout(view, buttonCustom2Params);
//                            break;
//                        case MotionEvent.ACTION_UP:
//
//                            //自动贴边
//                            buttonCustom2Params.x = Math.min(Math.max(buttonCustom2Params.x, -(SCREEN_WIDTH - buttonCustom2Params.width) / 2), (SCREEN_WIDTH - buttonCustom2Params.width) / 2);
//                            buttonCustom2Params.y = Math.min(Math.max(buttonCustom2Params.y, -(SCREEN_HEIGHT - buttonCustom2Params.height) / 2), (SCREEN_HEIGHT - buttonCustom2Params.height) / 2);
//                            mWindowManager.updateViewLayout(view, buttonCustom2Params);
//
//                            //存储悬浮球位置
//                            sharedPreferences.edit().putInt("buttonCustom2X", buttonCustom2Params.x).putInt("buttonCustom2Y", buttonCustom2Params.y).apply();
//                    }
//                    return true;
//                }
//            });
//            mWindowManager.addView(buttonCustom2, buttonCustom2Params);
//
//
//            final int buttonCustom3Size = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, sharedPreferences.getInt("buttonCustom3Size", Constraints.CircleButton_SIZE), getResources().getDisplayMetrics());
//            final int buttonCustom3X = sharedPreferences.getInt("buttonCustom3X", (int) (310 * density));
//            final int buttonCustom3Y = sharedPreferences.getInt("buttonCustom3Y", (int) (125 * density));
//            buttonCustom3Params = new WindowManager.LayoutParams(buttonCustom3Size, buttonCustom3Size, buttonCustom3X, buttonCustom3Y, WindowManager.LayoutParams.TYPE_APPLICATION_PANEL, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
//                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL, PixelFormat.TRANSPARENT);
//
//                buttonCustom3Params.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
//            buttonCustom3Params.gravity = Gravity.CENTER;
//            buttonCustom3Params.alpha = sharedPreferences.getInt("buttonCustom3Tran", 90) / 100f;
//            buttonCustom3 = new CircleButtonView(this, sharedPreferences.getString("buttonCustom3Text","CustomButton3"));
//            buttonCustom3.setOnTouchListener(new View.OnTouchListener() {
//                float lastX = 0, lastY = 0;
//
//                @Override
//                public boolean onTouch(View view, MotionEvent motionEvent) {
//
//                    switch (motionEvent.getAction()) {
//                        case MotionEvent.ACTION_DOWN:
//                            viewToSet = ViewsToSet.buttonCustom3;
////                            tableRow1.setVisibility(View.VISIBLE);
//                            seekBarSize.setProgress(sharedPreferences.getInt("buttonCustom3Size", Constraints.CircleButton_SIZE));
////                            tableRow2.setVisibility(View.VISIBLE);
//                            seekBarTran.setProgress(sharedPreferences.getInt("buttonCustom3Tran", 90));
//
////                            checkKeep.setChecked(sharedPreferences.getBoolean("enterKeep", false));
//                            lastX = motionEvent.getRawX();
//                            lastY = motionEvent.getRawY();
//                            break;
//                        case MotionEvent.ACTION_MOVE:
//                            float rawX = motionEvent.getRawX();
//                            float rawY = motionEvent.getRawY();
//                            int dx = Math.round(rawX - lastX);
//                            int dy = Math.round(rawY - lastY);
//                            lastX += dx;
//                            lastY += dy;
//                            buttonCustom3Params.x += dx;
//                            buttonCustom3Params.y += dy;
//                            mWindowManager.updateViewLayout(view, buttonCustom3Params);
//                            break;
//                        case MotionEvent.ACTION_UP:
//
//                            //自动贴边
//                            buttonCustom3Params.x = Math.min(Math.max(buttonCustom3Params.x, -(SCREEN_WIDTH - buttonCustom3Params.width) / 2), (SCREEN_WIDTH - buttonCustom3Params.width) / 2);
//                            buttonCustom3Params.y = Math.min(Math.max(buttonCustom3Params.y, -(SCREEN_HEIGHT - buttonCustom3Params.height) / 2), (SCREEN_HEIGHT - buttonCustom3Params.height) / 2);
//                            mWindowManager.updateViewLayout(view, buttonCustom3Params);
//
//                            //存储悬浮球位置
//                            sharedPreferences.edit().putInt("buttonCustom3X", buttonCustom3Params.x).putInt("buttonCustom3Y", buttonCustom3Params.y).apply();
//                    }
//                    return true;
//                }
//            });
//            mWindowManager.addView(buttonCustom3, buttonCustom3Params);
//
//
//            final int buttonCustom4Size = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, sharedPreferences.getInt("buttonCustom4Size", Constraints.CircleButton_SIZE), getResources().getDisplayMetrics());
//            final int buttonCustom4X = sharedPreferences.getInt("buttonCustom4X", (int) (310 * density));
//            final int buttonCustom4Y = sharedPreferences.getInt("buttonCustom4Y", (int) (125 * density));
//            buttonCustom4Params = new WindowManager.LayoutParams(buttonCustom4Size, buttonCustom4Size, buttonCustom4X, buttonCustom4Y, WindowManager.LayoutParams.TYPE_APPLICATION_PANEL, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
//                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL, PixelFormat.TRANSPARENT);
//
//                buttonCustom4Params.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
//            buttonCustom4Params.gravity = Gravity.CENTER;
//            buttonCustom4Params.alpha = sharedPreferences.getInt("buttonCustom4Tran", 90) / 100f;
//            buttonCustom4 = new CircleButtonView(this, sharedPreferences.getString("buttonCustom4Text","CustomButton4"));;
//            buttonCustom4.setOnTouchListener(new View.OnTouchListener() {
//                float lastX = 0, lastY = 0;
//
//                @Override
//                public boolean onTouch(View view, MotionEvent motionEvent) {
//
//                    switch (motionEvent.getAction()) {
//                        case MotionEvent.ACTION_DOWN:
//                            viewToSet = ViewsToSet.buttonCustom4;
////                            tableRow1.setVisibility(View.VISIBLE);
//                            seekBarSize.setProgress(sharedPreferences.getInt("buttonCustom4Size", Constraints.CircleButton_SIZE));
////                            tableRow2.setVisibility(View.VISIBLE);
//                            seekBarTran.setProgress(sharedPreferences.getInt("buttonCustom4Tran", 90));
//
////                            checkKeep.setChecked(sharedPreferences.getBoolean("enterKeep", false));
//                            lastX = motionEvent.getRawX();
//                            lastY = motionEvent.getRawY();
//                            break;
//                        case MotionEvent.ACTION_MOVE:
//                            float rawX = motionEvent.getRawX();
//                            float rawY = motionEvent.getRawY();
//                            int dx = Math.round(rawX - lastX);
//                            int dy = Math.round(rawY - lastY);
//                            lastX += dx;
//                            lastY += dy;
//                            buttonCustom4Params.x += dx;
//                            buttonCustom4Params.y += dy;
//                            mWindowManager.updateViewLayout(view, buttonCustom4Params);
//                            break;
//                        case MotionEvent.ACTION_UP:
//
//                            //自动贴边
//                            buttonCustom4Params.x = Math.min(Math.max(buttonCustom4Params.x, -(SCREEN_WIDTH - buttonCustom4Params.width) / 2), (SCREEN_WIDTH - buttonCustom4Params.width) / 2);
//                            buttonCustom4Params.y = Math.min(Math.max(buttonCustom4Params.y, -(SCREEN_HEIGHT - buttonCustom4Params.height) / 2), (SCREEN_HEIGHT - buttonCustom4Params.height) / 2);
//                            mWindowManager.updateViewLayout(view, buttonCustom4Params);
//
//                            //存储悬浮球位置
//                            sharedPreferences.edit().putInt("buttonCustom4X", buttonCustom4Params.x).putInt("buttonCustom4Y", buttonCustom4Params.y).apply();
//                    }
//                    return true;
//                }
//            });
//            mWindowManager.addView(buttonCustom4, buttonCustom4Params);

        }
        super.onWindowFocusChanged(hasFocus);
    }

    @Override
    protected void onDestroy() {
        mWindowManager.removeViewImmediate(buttonA);
        mWindowManager.removeViewImmediate(buttonB);
        mWindowManager.removeViewImmediate(buttonX);
        mWindowManager.removeViewImmediate(buttonY);
        mWindowManager.removeViewImmediate(buttonSelect);
        mWindowManager.removeViewImmediate(buttonStart);
        mWindowManager.removeViewImmediate(joystickLeft);
        mWindowManager.removeViewImmediate(joystickRight);
        mWindowManager.removeViewImmediate(hatKeyView);
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        boolean reopenActivity = getIntent().getBooleanExtra("reopenGamepadActitivy",false);

        if (reopenActivity) {
            startActivity(new Intent(this, GamepadActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        }
        super.onBackPressed();
        finish();
    }

}
