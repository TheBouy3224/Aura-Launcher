package net.kdt.pojavlaunch;

import com.movtery.zalithlauncher.R;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.drawerlayout.widget.DrawerLayout;

import com.movtery.zalithlauncher.R;
import net.kdt.pojavlaunch.customcontrols.ControlData;
import net.kdt.pojavlaunch.customcontrols.ControlDrawerData;
import net.kdt.pojavlaunch.customcontrols.ControlJoystickData;
import net.kdt.pojavlaunch.customcontrols.ControlLayout;
import net.kdt.pojavlaunch.customcontrols.EditorExitable;
import net.kdt.pojavlaunch.prefs.LauncherPreferences;

import java.io.IOException;


/** Pojav's button editor (from PojavLauncher), opened from Aura's "ชุดปุ่ม" page. */
public class CustomControlsActivity extends AppCompatActivity implements EditorExitable {
	/** Optional: open this file instead of the default layout. */
	public static final String EXTRA_LAYOUT_PATH = "layout_path";
	private ControlLayout mControlLayout;
	private ActivityResultLauncher<String> mExportLauncher;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		setTheme(R.style.Theme_AuraPojavControls);
		super.onCreate(savedInstanceState);
		Tools.init(this);
		WindowInsetsControllerCompat insets = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
		insets.hide(WindowInsetsCompat.Type.systemBars());
		insets.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
		mExportLauncher = registerForActivityResult(new ActivityResultContracts.CreateDocument("application/json"), this::exportTo);
		getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
			@Override
			public void handleOnBackPressed() {
				if (!mControlLayout.closeEditLayer()) mControlLayout.askToExit(CustomControlsActivity.this);
			}
		});

		setContentView(R.layout.activity_custom_controls);

		mControlLayout = setupEditor(findViewById(R.id.customctrl_drawerlayout), this,
				() -> mExportLauncher.launch(mControlLayout.mLayoutFileName.replace("./", "") + ".json"));
		mControlLayout.setModifiable(true);
		try {
			String path = getIntent().getStringExtra(EXTRA_LAYOUT_PATH);
			mControlLayout.loadLayout(path != null ? path : LauncherPreferences.PREF_DEFAULTCTRL_PATH);
		}catch (IOException e) {
			Tools.showError(this, e);
		}
	}

	/**
	 * Wire Pojav's editor drawer (add button / drawer / joystick, load, save, set default, export)
	 * on an inflated activity_custom_controls. Used here and by the in-game editor.
	 */
	public static ControlLayout setupEditor(View root, EditorExitable exitable, Runnable onExport) {
		ControlLayout controlLayout = root.findViewById(R.id.customctrl_controllayout);
		DrawerLayout drawerLayout = root.findViewById(R.id.customctrl_drawerlayout);
		ListView navigation = root.findViewById(R.id.customctrl_navigation_view);
		root.findViewById(R.id.drawer_button).setOnClickListener(v -> drawerLayout.openDrawer(navigation));
		drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
		//Aura: the hint sits behind the buttons, so fade it out once it has been read
		View hint = root.findViewById(R.id.customctrl_hint);
		hint.postDelayed(() -> hint.animate().alpha(0f).setDuration(400), 8000);
		navigation.setAdapter(new ArrayAdapter<>(root.getContext(), android.R.layout.simple_list_item_1,
				root.getResources().getStringArray(R.array.menu_customcontrol_customactivity)));
		navigation.setOnItemClickListener((parent, view, position, id) -> {
			switch (position) {
				case 0: controlLayout.addControlButton(new ControlData("New")); break;
				case 1: controlLayout.addDrawer(new ControlDrawerData()); break;
				case 2: controlLayout.addJoystickButton(new ControlJoystickData()); break;
				case 3: controlLayout.openLoadDialog(); break;
				case 4: controlLayout.openSaveDialog(exitable); break;
				case 5: controlLayout.openSetDefaultDialog(); break;
				case 6: onExport.run(); break;
			}
			drawerLayout.closeDrawers();
		});
		controlLayout.setModifiable(true);
		return controlLayout;
	}

	private void exportTo(Uri uri) {
		if (uri == null) return;
		try (java.io.OutputStream out = getContentResolver().openOutputStream(uri)) {
			if (out == null) throw new java.io.IOException("Cannot open " + uri);
			out.write(Tools.GLOBAL_GSON.toJson(mControlLayout.getLayout()).getBytes(java.nio.charset.StandardCharsets.UTF_8));
			Toast.makeText(this, R.string.pojav_ctrl_exported, Toast.LENGTH_SHORT).show();
		} catch (Exception e) {
			Tools.showError(this, e);
		}
	}

	@Override
	public void exitEditor() {
		finish();
	}
}
