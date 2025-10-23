package bluetooth.gamepad;

import android.content.SharedPreferences;

import java.util.Locale;

public class Constraints {

    public static final int FunctionButton_SIZE = 50;
    public static final int CircleButton_SIZE = 75;
    public static final int RoundedRectButton_SIZE = 100;
    public static final int JoystickView_SIZE = 160;
    public static final int HatKeyView_SIZE = 160;


    public static final int BUTTON_A_NAME = 0x130;
    public static final int BUTTON_B_NAME = 0x131;
    public static final int BUTTON_X_NAME = 0x133;
    public static final int BUTTON_Y_NAME = 0x134;
    public static final int BUTTON_LB_NAME = 0x136;
    public static final int BUTTON_RB_NAME = 0x137;
    public static final int BUTTON_LT_NAME = 0x138;
    public static final int BUTTON_RT_NAME = 0x139;
    public static final int BUTTON_THUMBL_NAME = 0x13d;
    public static final int BUTTON_THUMBR_NAME = 0x13e;



    public static final int ABS_X_NAME = 0x00;
    public static final int ABS_Y_NAME = 0x01;
    public static final int ABS_Z_NAME = 0x02;
    public static final int ABS_RZ_NAME = 0x05;
    public static final int ABS_HAT0X_NAME = 0x10;
    public static final int ABS_HAT0Y_NAME = 0x11;
    public static final int ABS_LT_NAME = 0x0a;
    public static final int ABS_RT_NAME = 0x09;

    public static final String SHARED_PREFERENCES =
                    "buttonAX:507," +
                    "buttonAX:638," +
                    "buttonAY:41," +
                    "buttonBX:779," +
                    "buttonBY:-100," +
                    "buttonXX:497," +
                    "buttonXY:-100," +
                    "buttonYX:638," +
                    "buttonYY:-241," +
                    "buttonSelectX:-100," +
                    "buttonSelectY:-180," +
                    "buttonStartX:100," +
                    "buttonStartY:-180," +
                    "buttonLeftButtonX:-954," +
                    "buttonLeftButtonY:100," +
                    "buttonRightButtonX:954," +
                    "buttonRightButtonY:100," +
                    "buttonLeftTriggerX:-954," +
                    "buttonLeftTriggerY:357," +
                    "buttonRightTriggerX:954," +
                    "buttonRightTriggerY:357," +
                    "hatKeyViewX:-576," +
                    "hatKeyViewY:-114," +
                    "joystickLeftX:-355," +
                    "joystickLeftY:320," +
                    "joystickRightX:355," +
                    "joystickRightY:320," +
                    "visibilityX:852," +
                    "visibilityY:-435,";


    public static void writeSharedPref(SharedPreferences sharedPreferences) {
        SharedPreferences.Editor editor = sharedPreferences.edit();

        // 按逗号分割每一项
        String[] entries = SHARED_PREFERENCES.split(",");

        for (String entry : entries) {
            entry = entry.trim(); // 去掉空格
            if (entry.isEmpty()) continue; // 跳过空行

            String[] parts = entry.split(":");
            if (parts.length == 2) {
                String key = parts[0].trim();
                try {
                    int value = Integer.parseInt(parts[1].trim());
                    editor.putInt(key, value);
                } catch (NumberFormatException e) {
                    e.printStackTrace(); // 防止出现异常
                }
            }
        }

        editor.apply(); // 提交保存
    }


    public static int getAbsNameByString(String abs) {
        switch (abs.toUpperCase(Locale.ROOT)) {
            case "X":
                return ABS_X_NAME;
            case "Y":
                return ABS_Y_NAME;
            case "Z":
                return ABS_Z_NAME;
            case "RZ":
                return ABS_RZ_NAME;
            case "HAT0X":
                return ABS_HAT0X_NAME;
            case "HAT0Y":
                return ABS_HAT0Y_NAME;
            case "LT":
                return ABS_LT_NAME;
            case "RT":
                return ABS_RT_NAME;
            default:
                return -1;
        }
    }

    public static int getBtnNameByString(String btn) {
        switch (btn.toUpperCase(Locale.ROOT)) {
            case "A":
                return BUTTON_A_NAME;
            case "B":
                return BUTTON_B_NAME;
            case "X":
                return BUTTON_X_NAME;
            case "Y":
                return BUTTON_Y_NAME;
            case "LB":
                return BUTTON_LB_NAME;
            case "RB":
                return BUTTON_RB_NAME;
            case "LT":
                return BUTTON_LT_NAME;
            case "RT":
                return BUTTON_RT_NAME;
            case "THUMBL":
                return BUTTON_THUMBL_NAME;
            case "THUMBR":
                return BUTTON_THUMBR_NAME;
            default:
                return -1;
        }
    }
}
