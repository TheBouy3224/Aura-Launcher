package com.tungsten.fcl.activity;

import android.os.Bundle;
import android.view.KeyEvent;
import android.view.ViewGroup;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.tungsten.fcl.control.GameMenu;

/** FCL's button editor outside the game: the button layer in edit mode on a plain background. */
public class ControllerActivity extends AppCompatActivity {

    /** Id of the layout to open; the first layout when missing. */
    public static final String EXTRA_CONTROLLER = "controller";

    private GameMenu menu;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowInsetsControllerCompat insets = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        insets.hide(WindowInsetsCompat.Type.systemBars());
        insets.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);

        menu = new GameMenu();
        String id = getIntent().getStringExtra(EXTRA_CONTROLLER);
        setContentView(menu.getLayout(this), new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        menu.setup(this, id, null, null, true);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (!menu.closeDrawers()) finish();
            }
        });
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        // as FCL: a volume key opens the drawers
        if (event.getAction() == KeyEvent.ACTION_DOWN && (event.getKeyCode() == KeyEvent.KEYCODE_VOLUME_DOWN
                || event.getKeyCode() == KeyEvent.KEYCODE_VOLUME_UP)) {
            menu.openDrawers();
            return true;
        }
        return super.dispatchKeyEvent(event);
    }
}
