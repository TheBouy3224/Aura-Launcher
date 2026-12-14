package net.kdt.pojavlaunch.customcontrols;

import static android.content.Context.INPUT_METHOD_SERVICE;
import static net.kdt.pojavlaunch.Tools.currentDisplayMetrics;

import static org.lwjgl.glfw.CallbackBridge.isGrabbing;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Build;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.google.gson.JsonSyntaxException;
import com.kdt.pickafile.FileListView;
import com.kdt.pickafile.FileSelectedListener;

import com.movtery.zalithlauncher.R;
import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.customcontrols.buttons.ControlButton;
import net.kdt.pojavlaunch.customcontrols.buttons.ControlDrawer;
import net.kdt.pojavlaunch.customcontrols.buttons.ControlInterface;
import net.kdt.pojavlaunch.customcontrols.buttons.ControlJoystick;
import net.kdt.pojavlaunch.customcontrols.buttons.ControlSubButton;
import net.kdt.pojavlaunch.customcontrols.handleview.ActionRow;
import net.kdt.pojavlaunch.customcontrols.handleview.ControlHandleView;
import net.kdt.pojavlaunch.customcontrols.handleview.EditControlSideDialog;
import net.kdt.pojavlaunch.prefs.LauncherPreferences;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ControlLayout extends FrameLayout {
	protected CustomControls mLayout;
	/* Accessible when inside the game by ControlInterface implementations, cached for perf. */
	/** Aura: the view under the buttons that turns touches into mouse/camera input. */
	public static View sGameSurface = null;
	private boolean mPassThroughDown = false;

	/* Cache to buttons for performance purposes */
	private List<ControlInterface> mButtons;
	private boolean mModifiable = false;
	private boolean mIsModified;
	private boolean mControlVisible = false;

	private EditControlSideDialog mControlDialog = null;
	private ControlHandleView mHandleView;
	private ControlButtonMenuListener mMenuListener;
	public ActionRow mActionRow = null;
	public String mLayoutFileName;

	public ControlLayout(Context ctx) {
		super(ctx);
	}

	public ControlLayout(Context ctx, AttributeSet attrs) {
		super(ctx, attrs);
	}


	/**
	 * Aura: Pojav measures ${screen_width}/${screen_height} from CallbackBridge.physicalWidth/Height.
	 * Make them this view's real size and lay the buttons out again when it changes.
	 */
	@Override
	protected void onSizeChanged(int w, int h, int oldw, int oldh) {
		super.onSizeChanged(w, h, oldw, oldh);
		if (w <= 0 || h <= 0) return;
		if (w == org.lwjgl.glfw.CallbackBridge.physicalWidth && h == org.lwjgl.glfw.CallbackBridge.physicalHeight) return;
		// the on-screen keyboard only shrinks the height: keep the buttons (reloading drops the edit state
		// and crashed the joystick, which re-adds itself on a posted runnable)
		if (mLayout != null && w == org.lwjgl.glfw.CallbackBridge.physicalWidth && h < org.lwjgl.glfw.CallbackBridge.physicalHeight) return;
		org.lwjgl.glfw.CallbackBridge.physicalWidth = w;
		org.lwjgl.glfw.CallbackBridge.physicalHeight = h;
		if (mLayout == null) return;
		// re-place the buttons for the new size; rebuilding them could crash the joystick (see above)
		post(() -> {
			for (ControlInterface button : getButtonChildren()) button.updateProperties();
		});
	}

	public void loadLayout(String jsonPath) throws IOException, JsonSyntaxException {
		// Aura: old layouts are converted with the screen size, so wait until this view has its real size
		if (getWidth() == 0 || getHeight() == 0) {
			updateLoadedFileName(jsonPath);
			addOnLayoutChangeListener(new OnLayoutChangeListener() {
				@Override
				public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
					if (r - l <= 0 || b - t <= 0) return;
					removeOnLayoutChangeListener(this);
					org.lwjgl.glfw.CallbackBridge.physicalWidth = r - l;
					org.lwjgl.glfw.CallbackBridge.physicalHeight = b - t;
					post(() -> {
						try {
							loadLayout(jsonPath);
						} catch (Exception e) {
							Tools.showError(getContext(), e);
						}
					});
				}
			});
			return;
		}
		CustomControls layout = LayoutConverter.loadAndConvertIfNecessary(jsonPath);
		if(layout != null) {
			loadLayout(layout);
			updateLoadedFileName(jsonPath);
			return;
		}

		throw new IOException("Unsupported control layout version");
	}

	public void loadLayout(CustomControls controlLayout) {
		boolean sanitizedModified = false;
		if(controlLayout != null) {
			sanitizedModified = LayoutSanitizer.sanitizeLayout(controlLayout);
		}
		if(mActionRow == null){
			mActionRow = new ActionRow(getContext());
			addView(mActionRow);
		}

		removeAllButtons();
		if(mLayout != null) {
			mLayout.mControlDataList = null;
			mLayout = null;
		}

		System.gc();
		mapTable.clear();

		// Cleanup buttons only when input layout is null
		if (controlLayout == null) return;

		mLayout = controlLayout;
		

		// Joystick(s) first, to workaround the touch dispatch
		for(ControlJoystickData joystick : mLayout.mJoystickDataList){
			addJoystickView(joystick);
		}

		//CONTROL BUTTON
		for (ControlData button : controlLayout.mControlDataList) {
			addControlView(button);
		}

		//CONTROL DRAWER
		for(ControlDrawerData drawerData : controlLayout.mDrawerDataList){
			ControlDrawer drawer = addDrawerView(drawerData);
			if(mModifiable) drawer.areButtonsVisible = true;
		}

		mLayout.scaledAt = LauncherPreferences.PREF_BUTTONSIZE;

		setModified(sanitizedModified);
		mButtons = null;
		getButtonChildren(); // Force refresh
	} // loadLayout

	//CONTROL BUTTON
	public void addControlButton(ControlData controlButton) {
		mLayout.mControlDataList.add(controlButton);
		addControlView(controlButton);
	}

	private void addControlView(ControlData controlButton) {
		final ControlButton view = new ControlButton(this, controlButton);

		if (!mModifiable) {
			view.setAlpha(view.getProperties().opacity);
			view.setFocusable(false);
			view.setFocusableInTouchMode(false);
		}
		addView(view);

		setModified(true);
	}

	// CONTROL DRAWER
	public void addDrawer(ControlDrawerData drawerData){
		mLayout.mDrawerDataList.add(drawerData);
		addDrawerView();
	}

	private void addDrawerView(){
		addDrawerView(null);
	}

	private ControlDrawer addDrawerView(ControlDrawerData drawerData){

		final ControlDrawer view = new ControlDrawer(this,drawerData == null ? mLayout.mDrawerDataList.get(mLayout.mDrawerDataList.size()-1) : drawerData);

		if (!mModifiable) {
			view.setAlpha(view.getProperties().opacity);
			view.setFocusable(false);
			view.setFocusableInTouchMode(false);
		}
		addView(view);
		//CONTROL SUB BUTTON
		for (ControlData subButton : view.getDrawerData().buttonProperties) {
			addSubView(view, subButton);
		}

		setModified(true);
		return view;
	}

	//CONTROL SUB-BUTTON
	public void addSubButton(ControlDrawer drawer, ControlData controlButton){
		//Yep there isn't much here
		drawer.getDrawerData().buttonProperties.add(controlButton);
		addSubView(drawer, drawer.getDrawerData().buttonProperties.get(drawer.getDrawerData().buttonProperties.size()-1 ));
	}

	private void addSubView(ControlDrawer drawer, ControlData controlButton){
		final ControlSubButton view = new ControlSubButton(this, controlButton, drawer);

		if (!mModifiable) {
			view.setAlpha(view.getProperties().opacity);
			view.setFocusable(false);
			view.setFocusableInTouchMode(false);
		}else{
			view.setVisible(true);
		}

		addView(view);
		drawer.addButton(view);


		setModified(true);
	}

	// JOYSTICK BUTTON
	public void addJoystickButton(ControlJoystickData data){
		mLayout.mJoystickDataList.add(data);
		addJoystickView(data);
	}

	private void addJoystickView(ControlJoystickData data){
		ControlJoystick view = new ControlJoystick(this, data);

		if (!mModifiable) {
			view.setAlpha(view.getProperties().opacity);
			view.setFocusable(false);
			view.setFocusableInTouchMode(false);
		}
		addView(view);

	}


	private void removeAllButtons() {
		for(ControlInterface button : getButtonChildren()){
			removeView(button.getControlView());
		}

		System.gc();
		//i wanna be sure that all the removed Views will be removed after a reload
		//because if frames will slowly go down after many control changes it will be warm and bad
	}

	public void saveLayout(String path) throws Exception {
		mLayout.save(path);
		setModified(false);
	}

	public void toggleControlVisible(){
		mControlVisible = !mControlVisible;
		setControlVisible(mControlVisible);
	}

	public float getLayoutScale(){
		return mLayout.scaledAt;
	}

	public CustomControls getLayout(){
		return mLayout;
	}

	public void setControlVisible(boolean isVisible) {
		if (mModifiable) return; // Not using on custom controls activity

		mControlVisible = isVisible;
		for(ControlInterface button : getButtonChildren()){
			button.setVisible(((button.getProperties().displayInGame && isGrabbing()) || (button.getProperties().displayInMenu && !isGrabbing())) && isVisible);
		}
	}

	public void setModifiable(boolean isModifiable) {
		if(!isModifiable && mModifiable){
			removeEditWindow();
		}
		mModifiable = isModifiable;
		if(isModifiable){
			// In edit mode, all controls have to be shown
			for(ControlInterface button : getButtonChildren()){
				button.setVisible(true);
			}
		}
	}

	public boolean getModifiable(){
		return mModifiable;
	}

	public void setModified(boolean isModified) {
		mIsModified = isModified;
	}

	public List<ControlInterface> getButtonChildren(){
		if(mModifiable || mButtons == null){
			mButtons = new ArrayList<>();
			for(int i=0; i<getChildCount(); ++i){
				View v = getChildAt(i);
				if(v instanceof ControlInterface)
					mButtons.add(((ControlInterface) v));
			}
		}

		return mButtons;
	}

	public void refreshControlButtonPositions(){
		for(ControlInterface button : getButtonChildren()){
			button.setDynamicX(button.getProperties().dynamicX);
			button.setDynamicY(button.getProperties().dynamicY);
		}
	}

    @Override
    public void onViewRemoved(View child) {
        super.onViewRemoved(child);
        if(child instanceof ControlInterface && mControlDialog != null){
			mControlDialog.disappearColor();
            mControlDialog.disappear(false);
        }
    }

    /**
	 * Load the layout if needed, and pass down the burden of filling values
	 * to the button at hand.
	 */
	public void editControlButton(ControlInterface button){
		if(mControlDialog == null){
			// When the panel is null, it needs to inflate first.
			// So inflate it, then process it on the next frame
			mControlDialog = new EditControlSideDialog(getContext(), this);
			post(() -> editControlButton(button));
			return;
		}

		mControlDialog.internalChanges = true;
		mControlDialog.setCurrentlyEditedButton(button);

		mControlDialog.appear(button.getControlView().getX() + button.getControlView().getWidth()/2f < currentDisplayMetrics.widthPixels/2f);
		button.loadEditValues(mControlDialog);

		mControlDialog.internalChanges = false;

		mControlDialog.disappearColor();

		if(mHandleView == null){
			mHandleView = new ControlHandleView(getContext());
			addView(mHandleView);
		}
		mHandleView.setControlButton(button);

		//mHandleView.show();
	}

	/** Swap the panel if the button position requires it */
	public void adaptPanelPosition(){
		if(mControlDialog != null) mControlDialog.adaptPanelPosition();
	}


	final HashMap<View, ControlInterface> mapTable = new HashMap<>();

	//While this is called onTouch, this should only be called from a ControlButton.
	public void onTouch(View v, MotionEvent ev) {
		ControlInterface lastControlButton = mapTable.get(v);

		// Map location to screen coordinates
		ev.offsetLocation(v.getX(), v.getY());


		//Check if the action is cancelling, reset the lastControl button associated to the view
		if (ev.getActionMasked() == MotionEvent.ACTION_UP
				|| ev.getActionMasked() == MotionEvent.ACTION_CANCEL
				|| ev.getActionMasked() == MotionEvent.ACTION_POINTER_UP) {
			if (lastControlButton != null) lastControlButton.sendKeyPresses(false);
			mapTable.put(v, null);
			return;
		}

		if (ev.getActionMasked() != MotionEvent.ACTION_MOVE) return;


		//Optimization pass to avoid looking at all children again
		if (lastControlButton != null) {
			System.out.println("last control button check" + ev.getX() + "-" + ev.getY() + "-" + lastControlButton.getControlView().getX() + "-" + lastControlButton.getControlView().getY());
			if (ev.getX() > lastControlButton.getControlView().getX()
					&& ev.getX() < lastControlButton.getControlView().getX() + lastControlButton.getControlView().getWidth()
					&& ev.getY() > lastControlButton.getControlView().getY()
					&& ev.getY() < lastControlButton.getControlView().getY() + lastControlButton.getControlView().getHeight()) {
				return;
			}
		}

		//Release last keys
		if (lastControlButton != null) lastControlButton.sendKeyPresses(false);
		mapTable.remove(v);

		// Update the state of all swipeable buttons
		for (ControlInterface button : getButtonChildren()) {
			if (!button.getProperties().isSwipeable) continue;

			if (ev.getX() > button.getControlView().getX()
					&& ev.getX() < button.getControlView().getX() + button.getControlView().getWidth()
					&& ev.getY() > button.getControlView().getY()
					&& ev.getY() < button.getControlView().getY() + button.getControlView().getHeight()) {

				//Press the new key
				if (!button.equals(lastControlButton)) {
					button.sendKeyPresses(true);
					mapTable.put(v, button);
					return;
				}

			}
		}
	}

	/*
	 * Aura: this layer covers the whole screen, so once a finger holds a button Android sends every
	 * later finger here too (turning the camera while holding walk never reached the game). A later
	 * finger that lands on no button is passed on, as its own touch stream, to the game view.
	 * Same fix as FCL's PassThroughDrawerLayout.
	 */
	private final java.util.LinkedHashSet<Integer> mForwarded = new java.util.LinkedHashSet<>();
	private long mForwardDownTime = 0L;
	private long mOwnDownTime = 0L;

	@Override
	public boolean dispatchTouchEvent(MotionEvent ev) {
		if (!mModifiable && sGameSurface != null) {
			switch (ev.getActionMasked()) {
				case MotionEvent.ACTION_POINTER_DOWN: {
					int i = ev.getActionIndex();
					if (!hasButtonAt(ev.getX(i), ev.getY(i))) {
						int id = ev.getPointerId(i);
						if (mForwarded.isEmpty()) mForwardDownTime = ev.getEventTime();
						mForwarded.add(id);
						forwardToGame(ev, mForwarded.size() == 1 ? MotionEvent.ACTION_DOWN : MotionEvent.ACTION_POINTER_DOWN, id);
						return true;
					}
					break;
				}
				case MotionEvent.ACTION_POINTER_UP:
				case MotionEvent.ACTION_UP: {
					int id = ev.getPointerId(ev.getActionIndex());
					if (mForwarded.contains(id)) {
						forwardToGame(ev, mForwarded.size() == 1 ? MotionEvent.ACTION_UP : MotionEvent.ACTION_POINTER_UP, id);
						mForwarded.remove(id);
						return true;
					}
					break;
				}
				case MotionEvent.ACTION_MOVE:
					if (!mForwarded.isEmpty()) {
						forwardToGame(ev, MotionEvent.ACTION_MOVE, -1);
					}
					break;
				case MotionEvent.ACTION_CANCEL:
					if (!mForwarded.isEmpty()) {
						forwardToGame(ev, MotionEvent.ACTION_CANCEL, -1);
						mForwarded.clear();
					}
					break;
			}
		}
		if (ev.getActionMasked() == MotionEvent.ACTION_DOWN) mOwnDownTime = ev.getDownTime();
		return mForwarded.isEmpty() ? super.dispatchTouchEvent(ev) : dispatchOwn(ev);
	}

	/*
	 * Aura: the buttons must only see their own fingers. Once every button is released while a
	 * forwarded finger is still down, Android has no touch target left here and drops the next
	 * press. So the other fingers are replayed as their own gesture, starting with a real DOWN.
	 * Same as FCL's PassThroughDrawerLayout.
	 */
	private boolean dispatchOwn(MotionEvent ev) {
		java.util.ArrayList<Integer> ids = new java.util.ArrayList<>();
		for (int i = 0; i < ev.getPointerCount(); i++)
			if (!mForwarded.contains(ev.getPointerId(i))) ids.add(ev.getPointerId(i));
		if (ids.isEmpty()) return true;
		int action = ev.getActionMasked();
		if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN)
			action = ids.size() == 1 ? MotionEvent.ACTION_DOWN : MotionEvent.ACTION_POINTER_DOWN;
		else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_POINTER_UP)
			action = ids.size() == 1 ? MotionEvent.ACTION_UP : MotionEvent.ACTION_POINTER_UP;
		if (action == MotionEvent.ACTION_DOWN) mOwnDownTime = ev.getEventTime();
		MotionEvent out = subset(ev, ids, action, ev.getPointerId(ev.getActionIndex()), mOwnDownTime, 0, 0);
		super.dispatchTouchEvent(out);
		out.recycle();
		return true;
	}

	/** Send only the forwarded fingers to the game view. [changed] is the finger going down/up, -1 for none. */
	private void forwardToGame(MotionEvent ev, int action, int changed) {
		View target = sGameSurface;
		if (target == null) return;
		java.util.ArrayList<Integer> ids = new java.util.ArrayList<>();
		for (int id : mForwarded) if (ev.findPointerIndex(id) >= 0) ids.add(id);
		if (ids.isEmpty()) return;
		int[] a = new int[2], b = new int[2];
		getLocationOnScreen(a);
		target.getLocationOnScreen(b);
		MotionEvent out = subset(ev, ids, action, changed, mForwardDownTime, a[0] - b[0], a[1] - b[1]);
		target.dispatchTouchEvent(out);
		out.recycle();
	}

	/** Copy of ev holding only ids. */
	private static MotionEvent subset(MotionEvent ev, java.util.List<Integer> ids, int action, int changed,
			long downTime, int dx, int dy) {
		MotionEvent.PointerProperties[] props = new MotionEvent.PointerProperties[ids.size()];
		MotionEvent.PointerCoords[] coords = new MotionEvent.PointerCoords[ids.size()];
		for (int n = 0; n < ids.size(); n++) {
			int i = ev.findPointerIndex(ids.get(n));
			props[n] = new MotionEvent.PointerProperties();
			coords[n] = new MotionEvent.PointerCoords();
			ev.getPointerProperties(i, props[n]);
			ev.getPointerCoords(i, coords[n]);
			coords[n].x += dx;
			coords[n].y += dy;
		}
		int idx = Math.max(0, ids.indexOf(changed));
		int full = (action == MotionEvent.ACTION_POINTER_DOWN || action == MotionEvent.ACTION_POINTER_UP)
				? action | (idx << MotionEvent.ACTION_POINTER_INDEX_SHIFT) : action;
		return MotionEvent.obtain(downTime, ev.getEventTime(), full, ids.size(), props, coords,
				ev.getMetaState(), ev.getButtonState(), 1f, 1f, ev.getDeviceId(), 0, ev.getSource(), ev.getFlags());
	}

	/** True when a visible button (or drawer, joystick) of this layout is under x, y. */
	private boolean hasButtonAt(float x, float y) {
		for (int n = getChildCount() - 1; n >= 0; n--) {
			View c = getChildAt(n);
			if (c.getVisibility() != View.VISIBLE) continue;
			float cx = x - c.getLeft() - c.getTranslationX();
			float cy = y - c.getTop() - c.getTranslationY();
			if (cx >= 0 && cy >= 0 && cx < c.getWidth() && cy < c.getHeight()) return true;
		}
		return false;
	}

	@SuppressLint("ClickableViewAccessibility")
	@Override
	public boolean onTouchEvent(MotionEvent event) {
		// Aura: the game is a sibling below this view (in Pojav it is a child), so let missed touches reach it
		if (!mModifiable) return false;
		if (mModifiable && event.getActionMasked() != MotionEvent.ACTION_UP || mControlDialog == null)
			return true;

		InputMethodManager imm = (InputMethodManager) getContext().getSystemService(INPUT_METHOD_SERVICE);

		// Aura: hideSoftInputFromWindow returns true on new Android even with no keyboard shown,
		// which ate every tap, so ask the window whether the keyboard is really up
		androidx.core.view.WindowInsetsCompat insets = androidx.core.view.ViewCompat.getRootWindowInsets(this);
		if (insets != null && insets.isVisible(androidx.core.view.WindowInsetsCompat.Type.ime())) {
			imm.hideSoftInputFromWindow(getWindowToken(), 0);
		} else if(mControlDialog.disappearLayer()){
			mActionRow.setFollowedButton(null);
			mHandleView.hide();
		}
		return true;
	}

	/** Aura: Back closes the open edit panel (colour picker first) before asking to exit. */
	public boolean closeEditLayer() {
		if (mControlDialog == null || !mControlDialog.isDisplaying()) return false;
		if (mControlDialog.disappearLayer()) {
			mActionRow.setFollowedButton(null);
			mHandleView.hide();
		}
		return true;
	}

	public void removeEditWindow() {
		InputMethodManager imm = (InputMethodManager) getContext().getSystemService(INPUT_METHOD_SERVICE);

		// When the input window cannot be hidden, it returns false
		imm.hideSoftInputFromWindow(getWindowToken(), 0);
		if(mControlDialog != null) {
			mControlDialog.disappearColor();
			mControlDialog.disappear(true);
		}

		if(mActionRow != null) mActionRow.setFollowedButton(null);
		if(mHandleView != null) mHandleView.hide();
	}

	public void save(String path){
		try {
			mLayout.save(path);
		} catch (IOException e) {Log.e("ControlLayout", "Failed to save the layout at:" + path);}
	}


	public boolean hasMenuButton() {
		for(ControlInterface controlInterface : getButtonChildren()){
			for (int keycode : controlInterface.getProperties().keycodes) {
				if (keycode == ControlData.SPECIALBTN_MENU) return true;
			}
		}
		return false;
	}

	public void setMenuListener(ControlButtonMenuListener menuListener) {
		this.mMenuListener = menuListener;
	}

	public void notifyAppMenu() {
		if(mMenuListener != null) mMenuListener.onClickedMenu();
	}

	/** Aura: the game touch view (set by the game screen), or null in the standalone editor. */
	public View getGameSurface(){
		return sGameSurface;
	}

	/**
	 * Aura: forward a "mouse passthrough" button drag to the game touch view, in its coordinates.
	 * shortcut: one finger per layout, extra pointers in the event are not split; upgrade if multi-finger passthrough is needed.
	 */
	public void passThroughToGame(View from, MotionEvent event) {
		View target = getGameSurface();
		if (target == null) return;
		int action = event.getActionMasked();
		boolean isMove = action == MotionEvent.ACTION_MOVE;
		if (!isMove && !mPassThroughDown) return;
		MotionEvent e = MotionEvent.obtain(event);
		int[] a = new int[2], b = new int[2];
		from.getLocationOnScreen(a);
		target.getLocationOnScreen(b);
		e.offsetLocation(a[0] - b[0], a[1] - b[1]);
		if (isMove && !mPassThroughDown) {
			e.setAction(MotionEvent.ACTION_DOWN);
			mPassThroughDown = true;
		} else if (!isMove) {
			e.setAction(action == MotionEvent.ACTION_CANCEL ? MotionEvent.ACTION_CANCEL : MotionEvent.ACTION_UP);
			mPassThroughDown = false;
		}
		target.dispatchTouchEvent(e);
		e.recycle();
	}

	public void askToExit(EditorExitable editorExitable) {
		if(mIsModified) {
			openSaveDialog(editorExitable);
		}else{
			openExitDialog(editorExitable);
		}
	}

	public void updateLoadedFileName(String path) {
		path = path.replace(Tools.CTRLMAP_PATH, ".");
		path = path.substring(0, path.length() - 5);
		mLayoutFileName = path;
	}

	public String saveToDirectory(String name) throws Exception{
		String jsonPath = Tools.CTRLMAP_PATH + "/" + name + ".json";
		saveLayout(jsonPath);
		return jsonPath;
	}

	class OnClickExitListener implements View.OnClickListener {
		private final AlertDialog mDialog;
		private final EditText mEditText;
		private final EditorExitable mListener;

		public OnClickExitListener(AlertDialog mDialog, EditText mEditText, EditorExitable mListener) {
			this.mDialog = mDialog;
			this.mEditText = mEditText;
			this.mListener = mListener;
		}

		@Override
		public void onClick(View v) {
			Context context = v.getContext();
			if (mEditText.getText().toString().isEmpty()) {
				mEditText.setError(context.getString(R.string.global_error_field_empty));
				return;
			}
			try {
				String jsonPath = saveToDirectory(mEditText.getText().toString());
				Toast.makeText(context, context.getString(R.string.global_save) + ": " + jsonPath, Toast.LENGTH_SHORT).show();
				mDialog.dismiss();
				if(mListener != null) mListener.exitEditor();
			} catch (Throwable th) {
				Tools.showError(context, th, mListener != null);
			}
		}
	}

	public void openSaveDialog(EditorExitable editorExitable) {
		final Context context = getContext();
		final EditText edit = new EditText(context);
		edit.setSingleLine();
		edit.setText(mLayoutFileName.startsWith("./") ? mLayoutFileName.substring(2) : mLayoutFileName);

		AlertDialog.Builder builder = new AlertDialog.Builder(context);
		builder.setTitle(R.string.global_save);
		builder.setView(edit);
		builder.setPositiveButton(android.R.string.ok, null);
		builder.setNegativeButton(android.R.string.cancel, null);
		if(editorExitable != null) builder.setNeutralButton(R.string.global_save_and_exit, null);
		final AlertDialog dialog = builder.create();
		dialog.setOnShowListener(dialogInterface -> {
			dialog.getButton(AlertDialog.BUTTON_POSITIVE)
					.setOnClickListener(new OnClickExitListener(dialog, edit, null));
			if(editorExitable != null) dialog.getButton(AlertDialog.BUTTON_NEUTRAL)
					.setOnClickListener(new OnClickExitListener(dialog, edit, editorExitable));
		});
		dialog.show();
	}

	public void openLoadDialog() {
		AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
		builder.setTitle(R.string.global_load);
		builder.setPositiveButton(android.R.string.cancel, null);

		final AlertDialog dialog = builder.create();
		FileListView flv = new FileListView(dialog, "json");
		flv.setDialogTitleListener(null); // keep the short title, not the folder path
		if(Build.VERSION.SDK_INT < 29)flv.listFileAt(new File(Tools.CTRLMAP_PATH));
		else flv.lockPathAt(new File(Tools.CTRLMAP_PATH));
		flv.setFileSelectedListener(new FileSelectedListener(){

			@Override
			public void onFileSelected(File file, String path) {
				try {
					loadLayout(path);
				}catch (IOException e) {
					Tools.showError(getContext(), e);
				}
				dialog.dismiss();
			}
		});
		dialog.setView(flv);
		dialog.show();
	}

	public void openSetDefaultDialog() {
		AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
		builder.setTitle(R.string.customctrl_selectdefault);
		builder.setPositiveButton(android.R.string.cancel, null);

		final AlertDialog dialog = builder.create();
		FileListView flv = new FileListView(dialog, "json");
		flv.setDialogTitleListener(null); // keep the short title, not the folder path
		flv.lockPathAt(new File(Tools.CTRLMAP_PATH));
		flv.setFileSelectedListener(new FileSelectedListener(){

			@Override
			public void onFileSelected(File file, String path) {
				try {
					LauncherPreferences.DEFAULT_PREF.edit().putString("defaultCtrl", path).apply();
					LauncherPreferences.PREF_DEFAULTCTRL_PATH = path;loadLayout(path);
				}catch (IOException|JsonSyntaxException e) {
					Tools.showError(getContext(), e);
				}
				dialog.dismiss();
			}
		});
		dialog.setView(flv);
		dialog.show();
	}

	public void openExitDialog(EditorExitable exitListener) {
		AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
		builder.setTitle(R.string.customctrl_editor_exit_title);
		builder.setMessage(R.string.customctrl_editor_exit_msg);
		builder.setPositiveButton(R.string.global_yes, (d,w)->exitListener.exitEditor());
		builder.setNegativeButton(R.string.global_no, (d,w)->{});
		builder.show();
	}

	public boolean areControlVisible(){
		return mControlVisible;
	}
}
