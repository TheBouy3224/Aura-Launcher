package com.tungsten.fcl.control;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.GsonBuilder;
import com.mio.util.FclScreen;
import com.tungsten.fcl.FCLApp;
import com.tungsten.fcl.R;
import com.tungsten.fcl.control.data.ButtonStyles;
import com.tungsten.fcl.control.data.ControlButtonData;
import com.tungsten.fcl.control.data.ControlButtonStyle;
import com.tungsten.fcl.control.data.ControlDirectionData;
import com.tungsten.fcl.control.data.ControlDirectionStyle;
import com.tungsten.fcl.control.data.ControlViewGroup;
import com.tungsten.fcl.control.data.CustomControl;
import com.tungsten.fcl.control.data.DirectionStyles;
import com.tungsten.fcl.control.view.EditHistory;
import com.tungsten.fcl.control.view.TouchPad;
import com.tungsten.fcl.control.view.ViewManager;
import com.tungsten.fcl.setting.Controller;
import com.tungsten.fcl.setting.Controllers;
import com.tungsten.fcl.setting.MenuSetting;
import com.tungsten.fclauncher.bridge.FCLBridge;
import com.tungsten.fclauncher.utils.FCLPath;
import com.tungsten.fclcore.fakefx.beans.property.BooleanProperty;
import com.tungsten.fclcore.fakefx.beans.property.IntegerProperty;
import com.tungsten.fclcore.fakefx.beans.property.ObjectProperty;
import com.tungsten.fclcore.fakefx.beans.property.SimpleBooleanProperty;
import com.tungsten.fclcore.fakefx.beans.property.SimpleIntegerProperty;
import com.tungsten.fclcore.fakefx.beans.property.SimpleObjectProperty;
import com.tungsten.fclcore.util.Logging;
import com.tungsten.fclcore.util.io.FileUtils;
import com.tungsten.fcllibrary.component.dialog.FCLAlertDialog;
import com.tungsten.fcllibrary.component.theme.ThemeEngine;
import com.tungsten.fcllibrary.component.view.FCLButton;
import com.tungsten.fcllibrary.component.view.FCLTabLayout;
import com.tungsten.fcllibrary.component.view.FCLTextView;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;

/**
 * Aura: FCL's game menu reduced to its button system — the button layer, the editor drawers
 * (left: layout, edit mode, add button/direction, styles; right: button groups) and edit history.
 * FCL's game settings, log window, item bar, gyroscope and gamepad parts are left out:
 * Aura has its own for those.
 */
public class GameMenu {

    /** What the screen hosting the buttons does for actions that belong to Aura. */
    public interface Host {
        void openMenu();

        void switchKeyboard();

        /** the layout picked in the editor, so the game opens with it next time */
        default void onControllerChanged(String id) { }
    }

    private AppCompatActivity activity;
    @Nullable
    private FCLBridge fclBridge;
    @Nullable
    private Host host;
    private FCLInput fclInput;
    private MenuSetting menuSetting;
    private float cursorX;
    private float cursorY;
    private float pointerX;
    private float pointerY;

    private View layout;
    private RelativeLayout baseLayout;
    private TouchPad touchPad;
    private ViewManager viewManager;

    private LeftMenuAdapter leftMenuAdapter;
    private RightMenuAdapter rightMenuAdapter;
    private FCLTextView rightMenuTitle;
    private FCLTabLayout menuTabs;
    private FCLButton addGroupButton;
    private LinearLayout editHistoryBar;
    private FCLButton editHistoryUndoButton;
    private FCLButton editHistoryRedoButton;
    private RecyclerView rightMenuList;

    private final BooleanProperty editModeProperty = new SimpleBooleanProperty(this, "editMode", false);
    private final IntegerProperty cursorModeProperty = new SimpleIntegerProperty(this, "cursorMode", FCLBridge.CursorEnabled);
    private final BooleanProperty showViewBoundariesProperty = new SimpleBooleanProperty(this, "showViewBoundaries", false);
    private final BooleanProperty hideAllViewsProperty = new SimpleBooleanProperty(this, "hideAllViews", false);
    private final ObjectProperty<Controller> controllerProperty = new SimpleObjectProperty<>(this, "controller", null);
    private final ObjectProperty<ControlViewGroup> viewGroupProperty = new SimpleObjectProperty<>(this, "viewGroup", null);
    private final Set<String> editorVisibleGroups = new HashSet<>();
    private boolean crossGroupEditEnabled = false;

    public AppCompatActivity getActivity() {
        return activity;
    }

    public boolean isSimulated() {
        return fclBridge == null;
    }

    public MenuSetting getMenuSetting() {
        return menuSetting;
    }

    public int getCursorMode() {
        return cursorModeProperty.get();
    }

    /** Aura tells FCL whether a menu/GUI is open (cursor shown) or the player is in the world. */
    public void setCursorMode(int mode) {
        if (cursorModeProperty.get() != mode) cursorModeProperty.set(mode);
    }

    public float getCursorX() {
        return cursorX;
    }

    public float getCursorY() {
        return cursorY;
    }

    public float getPointerX() {
        return pointerX;
    }

    public float getPointerY() {
        return pointerY;
    }

    public void setCursorX(float cursorX) {
        this.cursorX = cursorX;
    }

    public void setCursorY(float cursorY) {
        this.cursorY = cursorY;
    }

    public void setPointerX(float pointerX) {
        this.pointerX = pointerX;
    }

    public void setPointerY(float pointerY) {
        this.pointerY = pointerY;
    }

    private com.tungsten.fcl.control.view.MenuView menuView;

    public void setMenuView(com.tungsten.fcl.control.view.MenuView menuView) {
        this.menuView = menuView;
    }

    public com.tungsten.fcl.control.view.MenuView getMenuView() {
        return menuView;
    }

    public ViewManager getViewManager() {
        return viewManager;
    }

    public RelativeLayout getBaseLayout() {
        return baseLayout;
    }

    public TouchPad getTouchPad() {
        return touchPad;
    }

    @Nullable
    public Object getTouchController() {
        return null;
    }

    public BooleanProperty editModeProperty() {
        return editModeProperty;
    }

    public void setEditMode(boolean editMode) {
        editModeProperty.set(editMode);
    }

    public boolean isEditMode() {
        return editModeProperty.get();
    }

    public IntegerProperty cursorModeProperty() {
        return cursorModeProperty;
    }

    public BooleanProperty showViewBoundariesProperty() {
        return showViewBoundariesProperty;
    }

    public void setShowViewBoundaries(boolean showViewBoundaries) {
        showViewBoundariesProperty.set(showViewBoundaries);
    }

    public boolean isShowViewBoundaries() {
        return showViewBoundariesProperty.get();
    }

    public BooleanProperty hideAllViewsProperty() {
        return hideAllViewsProperty;
    }

    public void setHideAllViews(boolean viewVisible) {
        hideAllViewsProperty.set(viewVisible);
    }

    public boolean isHideAllViews() {
        return hideAllViewsProperty.get();
    }

    public boolean isEditorGroupHidden(@NonNull ControlViewGroup group) {
        return group != getViewGroup() && !editorVisibleGroups.contains(group.getId());
    }

    public void setEditorGroupHidden(@NonNull ControlViewGroup group, boolean hidden) {
        if (hidden) {
            editorVisibleGroups.remove(group.getId());
        } else {
            editorVisibleGroups.add(group.getId());
        }
    }

    public boolean isCrossGroupEditEnabled() {
        return crossGroupEditEnabled;
    }

    public void setCrossGroupEditEnabled(boolean enabled) {
        crossGroupEditEnabled = enabled;
        if (!enabled) viewManager.clearGhostSelection();
    }

    public ObjectProperty<Controller> controllerProperty() {
        return controllerProperty;
    }

    public void setController(Controller controller) {
        controllerProperty.set(controller);
    }

    public Controller getController() {
        return controllerProperty.get();
    }

    public ObjectProperty<ControlViewGroup> viewGroupProperty() {
        return viewGroupProperty;
    }

    public void setViewGroup(ControlViewGroup viewGroup) {
        viewGroupProperty.set(viewGroup);
    }

    @Nullable
    public ControlViewGroup getViewGroup() {
        return viewGroupProperty.get();
    }

    private void selectDefaultViewGroup() {
        if (editModeProperty.get() && getViewGroup() == null && !getController().viewGroups().isEmpty()) {
            setViewGroup(getController().viewGroups().get(0));
        }
    }

    @Nullable
    public FCLBridge getBridge() {
        return fclBridge;
    }

    public FCLInput getInput() {
        return fclInput;
    }

    /** FCL's "open menu" button: Aura's game menu in game, the editor drawers in the editor. */
    public void openMenu() {
        if (host != null && !isEditMode()) {
            host.openMenu();
        } else {
            openDrawers();
        }
    }

    public void openDrawers() {
        DrawerLayout drawer = (DrawerLayout) getLayout();
        drawer.openDrawer(GravityCompat.START, true);
        if (isEditMode()) drawer.openDrawer(GravityCompat.END, true);
    }

    /** Closes an open drawer; false when none was open. */
    public boolean closeDrawers() {
        DrawerLayout drawer = (DrawerLayout) getLayout();
        if (drawer.isDrawerOpen(GravityCompat.START) || drawer.isDrawerOpen(GravityCompat.END)) {
            drawer.closeDrawers();
            return true;
        }
        return false;
    }

    public void switchKeyboard() {
        if (host != null) host.switchKeyboard();
    }

    public void openQuickInput() {
        switchKeyboard();
    }

    /**
     * @param controllerId layout to show; null or unknown = the first one
     * @param bridge       game input, null in the editor outside the game
     * @param editing      start in edit mode
     */
    public void setup(AppCompatActivity activity, @Nullable String controllerId, @Nullable FCLBridge bridge,
                      @Nullable Host host, boolean editing) {
        this.activity = activity;
        this.fclBridge = bridge;
        this.host = host;
        FCLApp.setActivity(activity);
        FCLPath.loadPaths(activity);
        ThemeEngine.INSTANCE.setupThemeEngine(activity);
        this.fclInput = new FCLInput(this);
        if (!Controllers.isInitialized()) Controllers.init();
        if (!ButtonStyles.isInitialized()) ButtonStyles.init();
        if (!DirectionStyles.isInitialized()) DirectionStyles.init();
        loadMenuSetting();

        editModeProperty.set(editing);
        Controller controller = controllerId == null ? null : Controllers.findControllerById(controllerId);
        if (controller == null) controller = Controllers.getControllers().get(0);
        controllerProperty.set(controller);
        selectDefaultViewGroup();

        baseLayout = findViewById(R.id.base_layout);
        touchPad = findViewById(R.id.touch_pad);
        viewManager = new ViewManager(this);

        initLeftMenu();
        initRightMenu();

        viewManager.setup();
    }

    private void loadMenuSetting() {
        File file = new File(FCLPath.FILES_DIR + "/fcl_menu_setting.json");
        menuSetting = null;
        if (file.exists()) {
            try {
                menuSetting = new GsonBuilder().create().fromJson(FileUtils.readText(file), MenuSetting.class);
            } catch (Exception e) {
                Logging.LOG.log(Level.WARNING, "Failed to load menu setting, use default", e);
            }
        }
        if (menuSetting == null) menuSetting = new MenuSetting();
        menuSetting.addOnChangeListener(() -> {
            try {
                FileUtils.writeText(file, new GsonBuilder().setPrettyPrinting().create().toJson(menuSetting));
            } catch (IOException e) {
                Logging.LOG.log(Level.SEVERE, "Failed to save menu setting", e);
            }
        });
    }

    /** Inflates the layout with the given activity (call before {@link #setup}). */
    public View getLayout(AppCompatActivity activity) {
        if (this.activity == null) this.activity = activity;
        return getLayout();
    }

    @SuppressLint("ClickableViewAccessibility")
    public View getLayout() {
        if (layout == null) {
            // FCL's views read the theme while inflating
            FCLApp.setActivity(activity);
            FCLPath.loadPaths(activity);
            ThemeEngine.INSTANCE.setupThemeEngine(activity);
            // FCL's panels need a MaterialComponents theme; the game screen has its own
            layout = LayoutInflater.from(new android.view.ContextThemeWrapper(activity, R.style.Theme_AuraFcl)).inflate(R.layout.view_game_menu, null);
            DrawerLayout drawerLayout = (DrawerLayout) layout;
            drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
            // the base layer sizes the buttons: FCL lays them out in screen pixels
            View base = layout.findViewById(R.id.base_layout);
            base.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
                int w = r - l, h = b - t;
                if (w == FclScreen.width && h == FclScreen.height) return;
                FclScreen.width = w;
                FclScreen.height = h;
                // buttons were placed for the old size (e.g. before the game went full screen): place them again
                if (viewManager != null) base.post(viewManager::initializeController);
            });
        }
        return layout;
    }

    @NonNull
    public final <T extends View> T findViewById(int id) {
        return getLayout().findViewById(id);
    }

    /** Releases held keys/buttons, as FCL does when the game pauses. */
    public void onPause() {
        if (fclInput != null) fclInput.resetExternalMouseState();
    }

    // ---- left drawer: layout, edit mode, add views, styles ----

    private void initLeftMenu() {
        RecyclerView leftMenuList = findViewById(R.id.left_menu_list);
        leftMenuList.setLayoutManager(new LinearLayoutManager(activity));
        leftMenuAdapter = new LeftMenuAdapter(activity, this, new LeftMenuAdapter.Listener() {
            @Override
            public void onButtonClick(@NonNull LeftMenuTag tag) {
                handleLeftButtonClick(tag);
            }

            @Override
            public void onSwitchToggle(@NonNull LeftMenuTag tag, boolean checked) {
                handleLeftSwitchToggle(tag, checked);
            }

            @Override
            public void onSpinnerSelect(@NonNull LeftMenuTag tag, int position) {
                if (tag == LeftMenuTag.CURRENT_CONTROLLER) {
                    setController(Controllers.getControllers().get(position));
                }
            }

            @Override
            public void onSeekBarChange(@NonNull LeftMenuTag tag, int progress) {
                if (tag == LeftMenuTag.AUTO_FIT_DIST) {
                    menuSetting.setAutoFitDist(progress);
                } else if (tag == LeftMenuTag.CONTROLS_OPACITY) {
                    menuSetting.setControlsOpacity(progress);
                    viewManager.applyControlsOpacity();
                }
            }
        });
        leftMenuList.setAdapter(leftMenuAdapter);
        leftMenuAdapter.rebuild();
        leftMenuList.addItemDecoration(new SpacingDecoration(
                Math.round(6 * activity.getResources().getDisplayMetrics().density)));

        editHistoryBar = findViewById(R.id.edit_history_bar);
        editHistoryUndoButton = findViewById(R.id.edit_history_undo);
        editHistoryRedoButton = findViewById(R.id.edit_history_redo);
        editHistoryUndoButton.setOnClickListener(v -> getViewManager().getEditHistory().undo());
        editHistoryRedoButton.setOnClickListener(v -> getViewManager().getEditHistory().redo());
        getViewManager().getEditHistory().setOnChanged(this::updateEditHistoryState);
        editHistoryBar.setVisibility(isEditMode() ? View.VISIBLE : View.GONE);
        updateEditHistoryState();

        getController().addListener(i -> leftMenuAdapter.rebuild());
        controllerProperty.addListener(invalidate -> {
            if (host != null && getController() != null) host.onControllerChanged(getController().getId());
            setViewGroup(null);
            if (isEditMode()) selectDefaultViewGroup();
            leftMenuAdapter.rebuild();
            if (rightMenuAdapter != null) rightMenuAdapter.rebuild();
            getController().addListener(i -> leftMenuAdapter.rebuild());
        });
        editModeProperty.addListener(i -> {
            // Aura: editing in game starts with no group picked, which hid every button; pick the first like the editor screen does
            selectDefaultViewGroup();
            leftMenuAdapter.rebuild();
            if (rightMenuAdapter != null) rightMenuAdapter.rebuild();
            int shown = isEditMode() ? View.VISIBLE : View.GONE;
            if (addGroupButton != null) addGroupButton.setVisibility(shown);
            if (editHistoryBar != null) editHistoryBar.setVisibility(shown);
            if (rightMenuTitle != null) rightMenuTitle.setVisibility(shown);
        });
    }

    private void handleLeftButtonClick(LeftMenuTag tag) {
        switch (tag) {
            case ADD_BUTTON:
            case ADD_DIRECTION: {
                if (getViewGroup() == null) {
                    Toast.makeText(getActivity(), getActivity().getString(R.string.edit_view_no_group), Toast.LENGTH_SHORT).show();
                    break;
                }
                // new views start mid-screen: (0,0) sits under the open left drawer
                CustomControl data;
                if (tag == LeftMenuTag.ADD_BUTTON) {
                    ControlButtonData button = new ControlButtonData(UUID.randomUUID().toString());
                    button.getBaseInfo().setXPosition(500);
                    button.getBaseInfo().setYPosition(500);
                    data = button;
                } else {
                    ControlDirectionData direction = new ControlDirectionData(UUID.randomUUID().toString());
                    direction.getBaseInfo().setXPosition(500);
                    direction.getBaseInfo().setYPosition(500);
                    data = direction;
                }
                new EditViewDialog(getActivity(), data, this, new EditViewDialog.Callback() {
                    @Override
                    public void onPositive(CustomControl view) {
                        viewManager.addView(view);
                    }

                    @Override
                    public void onClone(CustomControl view) {
                    }
                }, false).show();
                break;
            }
            case MANAGE_BUTTON_STYLE:
                new ButtonStyleDialog(getActivity(), false, null, null).show();
                break;
            case MANAGE_DIRECTION_STYLE:
                new DirectionStyleDialog(getActivity(), false, null, null).show();
                break;
        }
    }

    private void handleLeftSwitchToggle(LeftMenuTag tag, boolean checked) {
        switch (tag) {
            case EDIT_MODE:
                setEditMode(checked);
                if (checked) {
                    editorVisibleGroups.clear();
                    selectDefaultViewGroup();
                    Toast.makeText(getActivity(), R.string.menu_controls_edit_hint, Toast.LENGTH_LONG).show();
                }
                break;
            case SHOW_BOUNDARY:
                setShowViewBoundaries(checked);
                break;
            case HIDE_ALL:
                setHideAllViews(checked);
                break;
            case AUTO_FIT:
                menuSetting.setAutoFit(checked);
                break;
            case SNAP_ADJACENT_ONLY:
                menuSetting.setSnapAdjacentOnly(checked);
                break;
            case CROSS_GROUP_EDIT:
                setCrossGroupEditEnabled(checked);
                break;
        }
    }

    private void updateEditHistoryState() {
        if (editHistoryUndoButton == null || editHistoryRedoButton == null) return;
        EditHistory history = getViewManager().getEditHistory();
        boolean canUndo = history.canUndo();
        boolean canRedo = history.canRedo();
        editHistoryUndoButton.setEnabled(canUndo);
        editHistoryUndoButton.setAlpha(canUndo ? 1f : 0.4f);
        editHistoryRedoButton.setEnabled(canRedo);
        editHistoryRedoButton.setAlpha(canRedo ? 1f : 0.4f);
    }

    // ---- right drawer: button groups (edit mode) ----

    private void initRightMenu() {
        rightMenuList = findViewById(R.id.right_menu_list);
        rightMenuList.setLayoutManager(new LinearLayoutManager(activity));
        rightMenuAdapter = new RightMenuAdapter(activity, this, new RightMenuAdapter.Listener() {
            @Override
            public void onButtonClick(@NonNull RightMenuTag tag) {
            }

            @Override
            public void onSwitchToggle(@NonNull RightMenuTag tag, boolean checked) {
            }

            @Override
            public void onSwitchLongClick(@NonNull RightMenuTag tag) {
            }

            @Override
            public void onSpinnerSelect(@NonNull RightMenuTag tag, int position) {
            }

            @Override
            public void onSeekBarChange(@NonNull RightMenuTag tag, int progress) {
            }

            @Override
            public void onKeyBindClick(@NonNull RightMenuTag tag) {
            }

            @Override
            public void onEditGroupSelect(@NonNull ControlViewGroup group) {
                selectViewGroup(group);
            }

            @Override
            public void onEditGroupToggle(@NonNull ControlViewGroup group, boolean visible) {
                setEditorGroupHidden(group, !visible);
                viewManager.initializeController();
            }

            @Override
            public void onEditGroupCopy(@NonNull ControlViewGroup group) {
                Controllers.loadViewGroup(getController(), group, new Controllers.ViewGroupLoadCallback() {
                    @Override
                    public void onLoaded(ControlViewGroup loaded) {
                        copyViewGroup(loaded);
                    }

                    @Override
                    public void onFailed(Throwable e) {
                        Logging.LOG.log(Level.SEVERE, "Failed to copy view group", e);
                        Toast.makeText(getActivity(), getActivity().getString(R.string.menu_control_view_group_copy_failed), Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onEditGroupAdd() {
                addEditGroup();
            }

            @Override
            public void onEditGroupEdit(@NonNull ControlViewGroup group) {
                EditViewGroupDialog.Callback callback = new EditViewGroupDialog.Callback() {
                    @Override
                    public void onPositive(String name, ControlViewGroup.Visibility visibility) {
                        group.setName(name);
                        group.setVisibility(visibility);
                        getController().updateViewGroup(group);
                        viewManager.saveController();
                        rightMenuAdapter.rebuild();
                    }

                    @Override
                    public boolean supportsMerge() {
                        return true;
                    }

                    @Override
                    public void onMergeToGroup(ControlViewGroup source) {
                        ArrayList<ControlViewGroup> candidates = new ArrayList<>(getController().viewGroups());
                        candidates.remove(source);
                        if (candidates.isEmpty()) {
                            Toast.makeText(getActivity(), getActivity().getString(R.string.edit_view_no_group), Toast.LENGTH_SHORT).show();
                            return;
                        }
                        ArrayList<String> names = new ArrayList<>();
                        for (ControlViewGroup g : candidates) names.add(g.getName());
                        com.mio.dialog.ItemSelectionDialog.show(getActivity(),
                                getActivity().getString(R.string.select_target_group_title), names, true, -1,
                                (position, item) -> mergeViewGroup(source, candidates.get(position)));
                    }
                };
                new EditViewGroupDialog(getActivity(), GameMenu.this, group, callback).show();
            }

            @Override
            public void onEditGroupRemove(@NonNull ControlViewGroup group) {
                FCLAlertDialog.Builder builder = new FCLAlertDialog.Builder(activity);
                builder.setCancelable(false);
                builder.setAlertLevel(FCLAlertDialog.AlertLevel.INFO);
                builder.setMessage(activity.getString(R.string.menu_control_view_group_delete));
                builder.setPositiveButton(() -> {
                    getController().removeViewGroup(group);
                    if (group == getViewGroup()) setViewGroup(null);
                    rightMenuAdapter.rebuild();
                    viewManager.saveController();
                    viewManager.initializeController();
                });
                builder.setNegativeButton(null);
                builder.create().show();
            }
        });
        rightMenuList.setAdapter(rightMenuAdapter);
        rightMenuAdapter.rebuild();
        rightMenuList.addItemDecoration(new SpacingDecoration(
                Math.round(6 * activity.getResources().getDisplayMetrics().density)));
        // long-press drag reorders groups; saved and rebuilt in the new z order on release
        ItemTouchHelper.SimpleCallback dragCallback = new ItemTouchHelper.SimpleCallback(
                ItemTouchHelper.UP | ItemTouchHelper.DOWN, 0) {
            @Override
            public boolean isLongPressDragEnabled() {
                return isEditMode();
            }

            @Override
            public int getMovementFlags(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder) {
                return rightMenuAdapter.isControlGroupPosition(viewHolder.getBindingAdapterPosition())
                        ? makeMovementFlags(ItemTouchHelper.UP | ItemTouchHelper.DOWN, 0)
                        : makeMovementFlags(0, 0);
            }

            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder,
                                  @NonNull RecyclerView.ViewHolder target) {
                int from = rightMenuAdapter.groupIndexOf(viewHolder.getBindingAdapterPosition());
                int to = rightMenuAdapter.groupIndexOf(target.getBindingAdapterPosition());
                List<ControlViewGroup> groups = getController().viewGroups();
                if (from < 0 || to < 0 || from >= groups.size() || to >= groups.size()) return false;
                Collections.swap(groups, from, to);
                rightMenuAdapter.notifyItemMoved(viewHolder.getBindingAdapterPosition(), target.getBindingAdapterPosition());
                return true;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
            }

            @Override
            public void clearView(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder) {
                super.clearView(recyclerView, viewHolder);
                getViewManager().saveController();
                viewManager.initializeController();
            }
        };
        new ItemTouchHelper(dragCallback).attachToRecyclerView(rightMenuList);

        menuTabs = findViewById(R.id.menu_tabs);
        menuTabs.setVisibility(View.GONE);
        rightMenuTitle = findViewById(R.id.menu_title);
        addGroupButton = findViewById(R.id.add_group_button);
        addGroupButton.setOnClickListener(v -> addEditGroup());
        addGroupButton.setVisibility(isEditMode() ? View.VISIBLE : View.GONE);
        rightMenuTitle.setVisibility(isEditMode() ? View.VISIBLE : View.GONE);
    }

    private void copyViewGroup(@NonNull ControlViewGroup group) {
        ControlViewGroup copy = new ControlViewGroup(UUID.randomUUID().toString());
        copy.setName(group.getName() + getActivity().getString(R.string.menu_control_view_group_copy_suffix));
        copy.setVisibility(group.getVisibility());
        ControlViewGroup.ViewData viewData = new ControlViewGroup.ViewData();
        for (ControlButtonData button : group.getViewData().buttonList()) {
            viewData.buttonList().add(button.clone());
        }
        for (ControlDirectionData direction : group.getViewData().directionList()) {
            viewData.directionList().add(direction.clone());
        }
        copy.setViewData(viewData);
        copy.setDataLoaded(true);
        List<ControlViewGroup> groups = getController().viewGroups();
        groups.add(groups.indexOf(group) + 1, copy);
        setEditorGroupHidden(copy, false);
        rightMenuAdapter.rebuild();
        viewManager.saveController();
        viewManager.initializeController();
    }

    private void addEditGroup() {
        new EditViewGroupDialog(getActivity(), this, new ControlViewGroup(UUID.randomUUID().toString()), (name, visibility) -> {
            ControlViewGroup viewGroup = new ControlViewGroup(UUID.randomUUID().toString());
            viewGroup.setName(name);
            viewGroup.setVisibility(visibility);
            viewGroup.setDataLoaded(true);
            getController().addViewGroup(viewGroup);
            // a first group gets picked at once, so "add button" works without an extra tap
            selectDefaultViewGroup();
            rightMenuAdapter.rebuild();
            viewManager.saveController();
            viewManager.initializeController();
        }).show();
    }

    private void mergeViewGroup(ControlViewGroup source, ControlViewGroup target) {
        if (source == null || target == null || source == target) return;
        loadGroupThen(source, () -> loadGroupThen(target, () -> {
            for (ControlButtonData button : new ArrayList<>(source.getViewData().buttonList())) {
                target.getViewData().addButton(button);
            }
            for (ControlDirectionData direction : new ArrayList<>(source.getViewData().directionList())) {
                target.getViewData().addDirection(direction);
            }
            source.getViewData().buttonList().clear();
            source.getViewData().directionList().clear();
            viewManager.saveController();
            rightMenuAdapter.rebuild();
            viewManager.initializeController();
        }));
    }

    private void loadGroupThen(ControlViewGroup group, Runnable action) {
        if (group.isDataLoaded()) {
            action.run();
            return;
        }
        Controllers.loadViewGroup(getController(), group, new Controllers.ViewGroupLoadCallback() {
            @Override
            public void onLoaded(ControlViewGroup viewGroup) {
                action.run();
            }

            @Override
            public void onFailed(Throwable e) {
                Logging.LOG.log(Level.WARNING, "Failed to load view group " + group.getId(), e);
                Toast.makeText(getActivity(), getActivity().getString(R.string.edit_view_group_load_failed), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void selectViewGroup(@Nullable ControlViewGroup viewGroup) {
        setViewGroup(viewGroup);
        if (viewGroup != null) {
            viewGroup.getViewData().buttonList().forEach(it -> {
                String name = it.getStyle().getName();
                ControlButtonStyle style = ButtonStyles.findStyleByName(name);
                if (name.equals(style.getName())) it.setStyle(style);
            });
            viewGroup.getViewData().directionList().forEach(it -> {
                String name = it.getStyle().getName();
                ControlDirectionStyle style = DirectionStyles.findStyleByName(name);
                if (name.equals(style.getName())) it.setStyle(style);
            });
        }
        if (rightMenuAdapter != null) rightMenuAdapter.rebuild();
    }
}
