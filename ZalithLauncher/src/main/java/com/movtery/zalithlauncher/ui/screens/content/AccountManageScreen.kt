/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.ui.screens.content

import com.movtery.zalithlauncher.utils.auraTr
import com.movtery.zalithlauncher.ui.theme.auraTint

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.imePadding
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.movtery.zalithlauncher.game.account.isSkinChangeAllowed
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.nonInteractiveScrollbar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.context.COPY_LABEL_ACCOUNT_UUID
import com.movtery.zalithlauncher.game.account.Account
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.game.account.auth_server.data.AuthServer
import com.movtery.zalithlauncher.game.account.isAuthServerAccount
import com.movtery.zalithlauncher.game.account.isMicrosoftAccount
import com.movtery.zalithlauncher.game.account.isMicrosoftLogging
import com.movtery.zalithlauncher.game.account.wardrobe.toArmModel
import com.movtery.zalithlauncher.game.account.yggdrasil.PlayerProfile
import com.movtery.zalithlauncher.ui.AndroidStringText
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.components.AnimatedDirection
import com.movtery.zalithlauncher.ui.components.BackgroundCard
import com.movtery.zalithlauncher.ui.components.MarqueeText
import com.movtery.zalithlauncher.ui.components.PetModelView
import com.movtery.zalithlauncher.ui.components.ScalingActionButton
import com.movtery.zalithlauncher.ui.components.ScalingLabel
import com.movtery.zalithlauncher.ui.components.SimpleAlertDialog
import com.movtery.zalithlauncher.ui.components.SimpleEditDialog
import com.movtery.zalithlauncher.ui.components.SimpleListDialog
import com.movtery.zalithlauncher.ui.components.SimpleListItem
import com.movtery.zalithlauncher.ui.components.animated
import com.movtery.zalithlauncher.ui.components.rememberAnimatedContext
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.content.elements.AccountItem
import com.movtery.zalithlauncher.ui.screens.content.elements.AccountOperation
import com.movtery.zalithlauncher.ui.screens.content.elements.AccountSkinOperation
import com.movtery.zalithlauncher.ui.screens.content.elements.ChangeSkinDialog
import com.movtery.zalithlauncher.ui.screens.content.elements.LocalLoginDialog
import com.movtery.zalithlauncher.ui.screens.content.elements.LocalLoginOperation
import com.movtery.zalithlauncher.ui.screens.content.elements.LoginMenuDialog
import com.movtery.zalithlauncher.ui.screens.content.elements.LoginMenuOperation
import com.movtery.zalithlauncher.ui.screens.content.elements.MicrosoftLoginMethodDialog
import com.movtery.zalithlauncher.ui.screens.content.elements.MicrosoftLoginOperation
import com.movtery.zalithlauncher.ui.screens.content.elements.MicrosoftLoginTipDialog
import com.movtery.zalithlauncher.ui.screens.content.elements.MicrosoftReloginDialog
import com.movtery.zalithlauncher.ui.screens.content.elements.OtherAccountReloginDialog
import com.movtery.zalithlauncher.ui.screens.content.elements.OtherLoginOperation
import com.movtery.zalithlauncher.ui.screens.content.elements.OtherServerLoginDialog
import com.movtery.zalithlauncher.ui.screens.content.elements.ServerOperation
import com.movtery.zalithlauncher.utils.copyText
import com.movtery.zalithlauncher.viewmodel.AccountManageIntent
import com.movtery.zalithlauncher.viewmodel.AccountManageViewModel
import com.movtery.zalithlauncher.viewmodel.ErrorViewModel
import com.movtery.zalithlauncher.viewmodel.EventViewModel
import com.movtery.zalithlauncher.viewmodel.LocalBackgroundViewModel
import com.movtery.zalithlauncher.viewmodel.ScreenBackStackViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 封装账号界面 UI 交互的回调函数
 * 
 * @property onIntent 发送 MVI Intent 到 ViewModel
 * @property openLink 打开外部链接
 * @property backToMainScreen 返回主界面
 * @property navigateToWeb 导航到应用内浏览器界面
 * @property checkIfInWebScreen 检查当前是否在浏览器界面中（用于微软登录逻辑判断）
 * @property formatError 格式化异常为本地化字符串
 * @property submitError 提交错误到全局错误展示系统
 */
private data class AccountActions(
    val onIntent: (AccountManageIntent) -> Unit,
    val openLink: (url: String) -> Unit,
    val backToMainScreen: () -> Unit,
    val navigateToWeb: (url: String) -> Unit,
    val checkIfInWebScreen: () -> Boolean,
    val formatError: (Throwable) -> AndroidStringText,
    val submitError: (ErrorViewModel.ThrowableMessage) -> Unit,
    // Aura: the account page has no sidebar, so it needs its own back
    val goBack: () -> Unit = {},
)

/**
 * 进入账号管理器时，可附加的打开登录菜单选项
 */
enum class FirstLoginMenu {
    /** 不打开菜单 */
    NONE,
    /** 打开微软登录菜单 */
    MICROSOFT,
    /** 打开总登录菜单 */
    NORMAL
}

/**
 * 账号管理主界面
 *
 * @param backStackViewModel 屏幕堆栈管理器
 * @param backToMainScreen 返回主屏幕的回调
 * @param openLink 外部链接跳转回调
 * @param submitError 全局错误提交回调
 */
@Composable
fun AccountManageScreen(
    key: NormalNavKey.AccountManager,
    backStackViewModel: ScreenBackStackViewModel,
    backToMainScreen: () -> Unit,
    openLink: (url: String) -> Unit,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit,
    eventViewModel: EventViewModel
) {
    val viewModel: AccountManageViewModel = hiltViewModel { factory: AccountManageViewModel.Factory ->
        factory.create(eventViewModel, submitError)
    }

    val loginUiState by viewModel.loginUiState.collectAsStateWithLifecycle()
    val profileUiState by viewModel.profileUiState.collectAsStateWithLifecycle()
    val operationUiState by viewModel.operationUiState.collectAsStateWithLifecycle()

    val actions = remember(
        viewModel,
        backToMainScreen,
        openLink,
        backStackViewModel,
        submitError
    ) {
        AccountActions(
            onIntent = viewModel::onIntent,
            openLink = openLink,
            backToMainScreen = backToMainScreen,
            navigateToWeb = { url -> backStackViewModel.mainScreen.backStack.navigateToWeb(url) },
            checkIfInWebScreen = { backStackViewModel.mainScreen.currentKey is NormalNavKey.WebScreen },
            formatError = { th -> viewModel.formatAccountError(th) },
            submitError = submitError,
            goBack = { backStackViewModel.mainScreen.backStack.removeLastOrNull() },
        )
    }

    LaunchedEffect(Unit) {
        when (key.loginMenu) {
            FirstLoginMenu.NONE -> {}
            FirstLoginMenu.MICROSOFT -> {
                actions.onIntent(AccountManageIntent.UpdateMicrosoftLoginOp(MicrosoftLoginOperation.Tip))
            }
            FirstLoginMenu.NORMAL -> {
                actions.onIntent(AccountManageIntent.UpdateLoginMenuOp(LoginMenuOperation.Login))
            }
        }
    }

    // Aura: first-run account step (prototype aura-mockup/1-ใช้จริงแล้ว/setup-account.html)
    val setupMode = !isAuraAccountSetupDone()
    LaunchedEffect(setupMode, profileUiState.accounts.size) {
        if (setupMode && profileUiState.accounts.isNotEmpty()) {
            markAuraAccountSetupDone()
            backToMainScreen()
        }
    }

    BaseScreen(
        screenKey = key,
        currentKey = backStackViewModel.mainScreen.currentKey
    ) { isVisible ->
        AccountManageContent(
            setupMode = setupMode,
            isVisible = isVisible,
            loginUiState = loginUiState,
            profileUiState = profileUiState,
            operationUiState = operationUiState,
            actions = actions
        )
    }
}

/**
 * 账号管理界面的实际内容布局
 */
@Composable
private fun AccountManageContent(
    setupMode: Boolean = false,
    isVisible: Boolean,
    loginUiState: AccountManageViewModel.LoginUiState,
    profileUiState: AccountManageViewModel.ProfileUiState,
    operationUiState: AccountManageViewModel.OperationUiState,
    actions: AccountActions,
) {
    if (setupMode) AuraAccountSetup(profileUiState.authServers, actions) else {
        AccountOperation(operationUiState.accountOp, actions)
        AccountSkinOperation(
            accountSkinOperation = operationUiState.accountSkinOp,
            skinDialogState = operationUiState.accountSkinDialogState,
            accountCapes = profileUiState.accountCapeOpMap,
            actions = actions
        )
        AuraAccountPage(
            accounts = profileUiState.accounts,
            currentAccount = profileUiState.currentAccount,
            actions = actions
        )
    }

    LoginMenuOperation(loginUiState.menuOp, actions, profileUiState.authServers)
    MicrosoftLoginOperation(loginUiState.microsoftOp, actions)
    LocalLoginOperation(loginUiState.localOp, actions)
    OtherLoginOperation(loginUiState.otherOp, actions)
    ServerTypeOperation(operationUiState.serverOp, actions)
}

@Composable
private fun LoginMenuOperation(
    operation: LoginMenuOperation,
    actions: AccountActions,
    authServers: List<AuthServer>
) {
    when (operation) {
        LoginMenuOperation.None -> {}
        LoginMenuOperation.Login -> {
            LoginMenuDialog(
                onDismissRequest = {
                    actions.onIntent(
                        AccountManageIntent.UpdateLoginMenuOp(LoginMenuOperation.None)
                    )
                },
                authServers = authServers,
                onMicrosoftLogin = {
                    if (!isMicrosoftLogging()) {
                        actions.onIntent(
                            AccountManageIntent.UpdateMicrosoftLoginOp(
                                MicrosoftLoginOperation.Tip
                            )
                        )
                    }
                },
                onLocalLogin = {
                    actions.onIntent(AccountManageIntent.UpdateLocalLoginOp(LocalLoginOperation.Edit))
                },
                onAuthServerLogin = { server ->
                    actions.onIntent(
                        AccountManageIntent.UpdateOtherLoginOp(
                            OtherLoginOperation.OnLogin(server)
                        )
                    )
                },
                onAddAuthServer = {
                    actions.onIntent(AccountManageIntent.UpdateServerOp(ServerOperation.AddNew))
                },
                onDeleteAuthServer = { server ->
                    actions.onIntent(
                        AccountManageIntent.UpdateServerOp(
                            ServerOperation.Delete(server)
                        )
                    )
                }
            )
        }
    }
}

/**
 * 微软登录相关逻辑处理
 */
@Composable
private fun MicrosoftLoginOperation(
    operation: MicrosoftLoginOperation,
    actions: AccountActions
) {
    when (operation) {
        is MicrosoftLoginOperation.None -> {}
        is MicrosoftLoginOperation.Tip -> {
            MicrosoftLoginTipDialog(
                onDismissRequest = {
                    actions.onIntent(
                        AccountManageIntent.UpdateMicrosoftLoginOp(
                            MicrosoftLoginOperation.None
                        )
                    )
                },
                onConfirm = {
                    actions.onIntent(
                        AccountManageIntent.UpdateMicrosoftLoginOp(
                            MicrosoftLoginOperation.SelectBrowser
                        )
                    )
                },
                openLink = actions.openLink
            )
        }
        is MicrosoftLoginOperation.SelectBrowser -> {
            MicrosoftLoginMethodDialog(
                onDismissRequest = {
                    actions.onIntent(
                        AccountManageIntent.UpdateMicrosoftLoginOp(
                            MicrosoftLoginOperation.None
                        )
                    )
                },
                onSystemBrowser = {
                    actions.onIntent(
                        AccountManageIntent.PerformMicrosoftLogin(
                            useSystemBrowser = true,
                            toWeb = actions.navigateToWeb,
                            toSystemBrowser = actions.openLink,
                            backToMain = actions.backToMainScreen,
                            checkIfInWebScreen = actions.checkIfInWebScreen
                        )
                    )
                },
                onInternalBrowser = {
                    actions.onIntent(
                        AccountManageIntent.PerformMicrosoftLogin(
                            useSystemBrowser = false,
                            toWeb = actions.navigateToWeb,
                            toSystemBrowser = actions.openLink,
                            backToMain = actions.backToMainScreen,
                            checkIfInWebScreen = actions.checkIfInWebScreen
                        )
                    )
                }
            )
        }
    }
}

/**
 * 离线账号登录相关逻辑处理
 */
@Composable
private fun LocalLoginOperation(
    operation: LocalLoginOperation,
    actions: AccountActions
) {
    when (operation) {
        is LocalLoginOperation.None -> {}
        is LocalLoginOperation.Edit -> {
            LocalLoginDialog(
                onDismissRequest = {
                    actions.onIntent(
                        AccountManageIntent.UpdateLocalLoginOp(
                            LocalLoginOperation.None
                        )
                    )
                },
                onConfirm = { isInvalid, name, uuid ->
                    val nextOp = if (isInvalid) LocalLoginOperation.Alert(
                        name,
                        uuid
                    ) else LocalLoginOperation.Create(name, uuid)
                    actions.onIntent(AccountManageIntent.UpdateLocalLoginOp(nextOp))
                },
                openLink = actions.openLink
            )
        }

        is LocalLoginOperation.Create -> {
            LaunchedEffect(operation) {
                actions.onIntent(
                    AccountManageIntent.CreateLocalAccount(
                        operation.userName,
                        operation.userUUID
                    )
                )
            }
        }

        is LocalLoginOperation.Alert -> {
            SimpleAlertDialog(
                title = stringResource(R.string.account_supporting_username_invalid_title),
                text = {
                    Text(text = stringResource(R.string.account_supporting_username_invalid_local_message_hint1))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.account_supporting_username_invalid_local_message_hint2),
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = stringResource(R.string.account_supporting_username_invalid_local_message_hint3))
                    Text(text = stringResource(R.string.account_supporting_username_invalid_local_message_hint4))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.account_supporting_username_invalid_local_message_hint5),
                        fontWeight = FontWeight.Bold
                    )
                },
                confirmText = stringResource(R.string.account_supporting_username_invalid_still_use),
                onConfirm = {
                    actions.onIntent(
                        AccountManageIntent.UpdateLocalLoginOp(
                            LocalLoginOperation.Create(operation.userName, operation.userUUID)
                        )
                    )
                },
                onCancel = {
                    actions.onIntent(
                        AccountManageIntent.UpdateLocalLoginOp(
                            LocalLoginOperation.None
                        )
                    )
                }
            )
        }
    }
}

/**
 * 第三方验证服务器登录逻辑处理
 */
@Composable
private fun OtherLoginOperation(
    operation: OtherLoginOperation,
    actions: AccountActions
) {
    when (operation) {
        is OtherLoginOperation.None -> {}
        is OtherLoginOperation.OnLogin -> {
            OtherServerLoginDialog(
                server = operation.server,
                onRegisterClick = { url ->
                    actions.openLink(url)
                    actions.onIntent(AccountManageIntent.UpdateOtherLoginOp(OtherLoginOperation.None))
                },
                onDismissRequest = {
                    actions.onIntent(
                        AccountManageIntent.UpdateOtherLoginOp(
                            OtherLoginOperation.None
                        )
                    )
                },
                onConfirm = { email, password ->
                    actions.onIntent(AccountManageIntent.UpdateOtherLoginOp(OtherLoginOperation.None))
                    actions.onIntent(
                        AccountManageIntent.LoginWithOtherServer(
                            operation.server,
                            email,
                            password
                        )
                    )
                }
            )
        }

        is OtherLoginOperation.OnFailed -> {
            LaunchedEffect(operation) {
                actions.submitError(
                    ErrorViewModel.ThrowableMessage(
                        title = androidText(R.string.account_logging_in_failed),
                        message = actions.formatError(operation.th)
                    )
                )
                actions.onIntent(AccountManageIntent.UpdateOtherLoginOp(OtherLoginOperation.None))
            }
        }

        is OtherLoginOperation.SelectRole -> {
            SimpleListDialog(
                title = stringResource(R.string.account_other_login_select_role),
                items = operation.profiles,
                onItemSelected = { operation.selected(it) },
                onDismissRequest = {
                    actions.onIntent(
                        AccountManageIntent.UpdateOtherLoginOp(
                            OtherLoginOperation.None
                        )
                    )
                },
                itemLayout = { item, isCurrent, onClick ->
                    SimpleListItem(
                        selected = isCurrent,
                        itemName = item.name,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onClick
                    )
                }
            )
        }
    }
}

/**
 * 验证服务器管理操作逻辑处理
 */
@Composable
private fun ServerTypeOperation(
    operation: ServerOperation,
    actions: AccountActions
) {
    when (operation) {
        is ServerOperation.AddNew -> {
            var serverUrl by rememberSaveable { mutableStateOf("") }
            SimpleEditDialog(
                title = stringResource(R.string.account_add_new_server),
                value = serverUrl,
                onValueChange = { serverUrl = it.trim() },
                label = { Text(text = stringResource(R.string.account_label_server_url)) },
                singleLine = true,
                onDismissRequest = {
                    actions.onIntent(
                        AccountManageIntent.UpdateServerOp(
                            ServerOperation.None
                        )
                    )
                },
                onConfirm = {
                    if (serverUrl.isNotEmpty()) {
                        actions.onIntent(AccountManageIntent.AddServer(serverUrl))
                    }
                }
            )
        }

        is ServerOperation.Delete -> {
            SimpleAlertDialog(
                title = stringResource(R.string.account_other_login_delete_server_title),
                text = stringResource(
                    R.string.account_other_login_delete_server_message,
                    operation.server.serverName
                ),
                onDismiss = { actions.onIntent(AccountManageIntent.UpdateServerOp(ServerOperation.None)) },
                onConfirm = { actions.onIntent(AccountManageIntent.DeleteServer(operation.server)) }
            )
        }

        is ServerOperation.OnThrowable -> {
            LaunchedEffect(operation) {
                actions.submitError(
                    ErrorViewModel.ThrowableMessage(
                        title = androidText(R.string.account_other_login_adding_failure),
                        message = actions.formatError(operation.throwable)
                    )
                )
                actions.onIntent(AccountManageIntent.UpdateServerOp(ServerOperation.None))
            }
        }

        is ServerOperation.None -> {}
    }
}

/**
 * 账号皮肤操作逻辑处理
 */
@Composable
private fun AccountSkinOperation(
    accountSkinOperation: AccountSkinOperation,
    skinDialogState: AccountManageViewModel.AccountSkinDialogState,
    accountCapes: Map<String, List<PlayerProfile.Cape>>,
    actions: AccountActions
) {
    when (accountSkinOperation) {
        is AccountSkinOperation.None -> {}
        is AccountSkinOperation.ChangeSkin -> {
            val account = accountSkinOperation.account
            ChangeSkinDialog(
                account = account,
                availableCapes = accountCapes[account.uniqueUUID],
                skinState = skinDialogState.pendingSkinData,
                onSkinStateChange = { skinState ->
                    actions.onIntent(
                        AccountManageIntent.UpdatePendingSkinData(
                            skinState
                        )
                    )
                },
                capeState = skinDialogState.pendingCapeData,
                onCapeStateChange = { capeState ->
                    actions.onIntent(
                        AccountManageIntent.UpdatePendingCapeData(
                            capeState
                        )
                    )
                },
                isImportingSkin = skinDialogState.importingSkin,
                onSkinPicked = { uri ->
                    actions.onIntent(
                        AccountManageIntent.OnSkinPicked(uri)
                    )
                },
                onDismissRequest = {
                    actions.onIntent(AccountManageIntent.ResetAccountSkinDialogState)
                    actions.onIntent(AccountManageIntent.UpdateAccountSkinOp(AccountSkinOperation.None))
                },
                onResetSkin = {
                    actions.onIntent(AccountManageIntent.ResetSkin(account))
                },
                onFetchCapes = {
                    actions.onIntent(AccountManageIntent.FetchMicrosoftCapes(account))
                },
                onApplySkin = { file, model ->
                    actions.onIntent(AccountManageIntent.ApplySkin(account, file, model))
                },
                onApplyCape = { cape ->
                    actions.onIntent(AccountManageIntent.ApplyMicrosoftCape(account, cape))
                }
            )
        }
    }
}

/**
 * 通用账号管理操作逻辑处理（如删除确认）
 */
@Composable
private fun AccountOperation(
    operation: AccountOperation,
    actions: AccountActions
) {
    when (operation) {
        is AccountOperation.Delete -> {
            // Aura: name the account and say what stays (prototype aura-mockup/1-ใช้จริงแล้ว/account-page.html)
            val ctx = LocalContext.current
            SimpleAlertDialog(
                title = auraTr("ลบบัญชี ${operation.account.username}?", "Delete account ${operation.account.username}?"),
                text = auraTr("บัญชีจะหายจากแอปนี้ โลกและม็อดในเกมไม่หาย ใส่บัญชีกลับเข้ามาใหม่ได้ทีหลัง", "The account will be removed from this app. Worlds and mods stay. You can add the account back later"),
                confirmText = auraTr("ลบบัญชี", "Delete account"),
                dismissText = auraTr("เก็บไว้", "Keep"),
                onConfirm = {
                    actions.onIntent(AccountManageIntent.DeleteAccount(operation.account))
                    android.widget.Toast.makeText(ctx, auraTr("ลบบัญชี ${operation.account.username} แล้ว", "Account ${operation.account.username} deleted"), android.widget.Toast.LENGTH_SHORT).show()
                },
                onDismiss = { actions.onIntent(AccountManageIntent.UpdateAccountOp(AccountOperation.None)) }
            )
        }

        is AccountOperation.OnFailed -> {
            LaunchedEffect(operation) {
                actions.submitError(
                    ErrorViewModel.ThrowableMessage(
                        title = androidText(R.string.account_logging_in_failed),
                        message = actions.formatError(operation.th)
                    )
                )
                actions.onIntent(AccountManageIntent.UpdateAccountOp(AccountOperation.None))
            }
        }

        is AccountOperation.OnRelogin -> {
            if (operation.account.isMicrosoftAccount()) {
                MicrosoftReloginDialog(
                    onDismissRequest = {
                        actions.onIntent(AccountManageIntent.UpdateAccountOp(AccountOperation.None))
                    },
                    onConfirm = {
                        actions.onIntent(AccountManageIntent.UpdateAccountOp(AccountOperation.None))
                        actions.onIntent(
                            AccountManageIntent.UpdateMicrosoftLoginOp(
                                MicrosoftLoginOperation.SelectBrowser
                            )
                        )
                    }
                )
            } else {
                OtherAccountReloginDialog(
                    account = operation.account,
                    logging = operation.logging,
                    error = operation.error,
                    onDismissRequest = {
                        actions.onIntent(AccountManageIntent.UpdateAccountOp(AccountOperation.None))
                    },
                    onConfirm = { password ->
                        actions.onIntent(
                            AccountManageIntent.UpdateAccountOp(
                                AccountOperation.OnRelogin(operation.account, logging = true)
                            )
                        )
                        actions.onIntent(
                            AccountManageIntent.ReloginOtherAccount(
                                account = operation.account,
                                password = password
                            )
                        )
                    }
                )
            }
        }

        is AccountOperation.None -> {}
    }
}

@Preview(showBackground = true, widthDp = 800, heightDp = 480)
@Composable
private fun AccountManageContentPreview() {
    CompositionLocalProvider(LocalBackgroundViewModel provides null) {
        MaterialExpressiveTheme {
            Surface {
                AccountManageContent(
                    isVisible = true,
                    loginUiState = AccountManageViewModel.LoginUiState(),
                    profileUiState = AccountManageViewModel.ProfileUiState(),
                    operationUiState = AccountManageViewModel.OperationUiState(),
                    actions = AccountActions(
                        onIntent = {},
                        openLink = {},
                        backToMainScreen = {},
                        navigateToWeb = {},
                        checkIfInWebScreen = { false },
                        formatError = { AndroidStringText.Text("") },
                        submitError = {},
                        goBack = {},
                    )
                )
            }
        }
    }
}

// ---------------- Aura: first-run account step ----------------

private const val AURA_ACCOUNT_SETUP_KEY = "auraAccountSetupDone"

fun isAuraAccountSetupDone(): Boolean =
    com.movtery.zalithlauncher.setting.launcherMMKV().getBoolean(AURA_ACCOUNT_SETUP_KEY, false)

fun markAuraAccountSetupDone() {
    com.movtery.zalithlauncher.setting.launcherMMKV().putBoolean(AURA_ACCOUNT_SETUP_KEY, true).apply()
}

private enum class AuraSetupPage { STORAGE, CHOOSE, OFFLINE, SERVER }

private val nameRegex = Regex("^[A-Za-z0-9_]{3,16}$")

@Composable
private fun AuraAccountSetup(authServers: List<AuthServer>, actions: AccountActions) {
    val red = auraTint(0xFFE0203F)
    val askStorage = remember {
        com.movtery.zalithlauncher.utils.canHandlePermission && !com.movtery.zalithlauncher.utils.hasStoragePermission
    }
    var page by remember { mutableStateOf(if (askStorage) AuraSetupPage.STORAGE else AuraSetupPage.CHOOSE) }
    var nameTried by remember { mutableStateOf(false) }
    val focus = androidx.compose.ui.platform.LocalFocusManager.current
    var choice by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf("") }
    // skin pick: 0 Steve, 1 Alex, 2 own file (bytes kept until the account is created)
    var skinPick by remember { mutableStateOf(0) }
    var skinBytes by remember { mutableStateOf<ByteArray?>(null) }
    var skinSlim by remember { mutableStateOf(false) }
    val skinCtx = LocalContext.current
    val skinPicker = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.OpenDocument()
    ) { uri ->
        val bytes = uri?.let { runCatching { skinCtx.contentResolver.openInputStream(it)?.use { s -> s.readBytes() } }.getOrNull() }
        if (bytes != null) {
            val o = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
            android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size, o)
            if (o.outWidth == 64 && (o.outHeight == 64 || o.outHeight == 32)) {
                // slim (Alex-arm) skins leave pixel (54,20) transparent; 64x32 legacy skins are always classic
                skinSlim = o.outHeight == 64 && android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    ?.let { android.graphics.Color.alpha(it.getPixel(54, 20)) == 0 } == true
                skinBytes = bytes; skinPick = 2
            }
            else android.widget.Toast.makeText(skinCtx, auraTr("ไฟล์นี้ไม่ใช่สกิน (ต้องเป็นภาพ 64x64)", "This file is not a skin (it must be a 64x64 image)"), android.widget.Toast.LENGTH_SHORT).show()
        }
    }
    fun submitOffline() {
        if (nameRegex.matches(name)) actions.onIntent(AccountManageIntent.CreateLocalAccount(
            name, null, skinBytes,
            if (skinPick == 1 || (skinPick == 2 && skinSlim)) com.movtery.zalithlauncher.game.account.wardrobe.SkinModelType.ALEX
            else com.movtery.zalithlauncher.game.account.wardrobe.SkinModelType.STEVE
        ))
    }
    var serverUrl by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var waitingServer by remember { mutableStateOf(false) }

    fun findServer(): AuthServer? {
        val q = serverUrl.trim().removePrefix("https://").removePrefix("http://").trimEnd('/')
        if (q.isEmpty()) return null
        return authServers.firstOrNull { it.baseUrl.contains(q, ignoreCase = true) }
    }

    // after "add server" finishes, log in with the typed email/password
    LaunchedEffect(authServers, waitingServer) {
        if (waitingServer) findServer()?.let {
            waitingServer = false
            actions.onIntent(AccountManageIntent.LoginWithOtherServer(it, email.trim(), pass))
        }
    }

    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                androidx.compose.ui.graphics.Brush.radialGradient(
                    listOf(auraTint(0xFF2A0A12), androidx.compose.ui.graphics.Color(0xFF0A0A0C)),
                    radius = 1000f
                )
            )
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
                .imePadding()
                .verticalScroll(androidx.compose.foundation.rememberScrollState())
                .padding(top = 18.dp, bottom = 80.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AuraSetupSteps(
                current = if (page == AuraSetupPage.STORAGE) 2 else 3,
                skipped = if (askStorage && !com.movtery.zalithlauncher.utils.hasStoragePermission) setOf(2) else emptySet()
            )
            androidx.compose.foundation.layout.Spacer(Modifier.height(18.dp))
            when (page) {
                AuraSetupPage.STORAGE -> {
                    androidx.compose.foundation.layout.Spacer(Modifier.height(30.dp))
                    androidx.compose.foundation.layout.Box(
                        Modifier.size(64.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(18.dp)).background(auraTint(0xFF2A1016)),
                        contentAlignment = Alignment.Center
                    ) { androidx.compose.material3.Icon(androidx.compose.ui.res.painterResource(R.drawable.ic_folder_outlined), null, tint = auraTint(0xFFFF2D4A), modifier = Modifier.size(32.dp)) }
                    androidx.compose.foundation.layout.Spacer(Modifier.height(14.dp))
                    AuraTitle(auraTr("ให้ Aura เก็บไฟล์เกม", "Let Aura keep game files"), auraTr("เกม ม็อด และโลก อยู่ในโฟลเดอร์ \"Aura\" ของเครื่อง เปิดดูจากแอปไฟล์ได้ และไม่หายเมื่อลบแอป", "Games, mods and worlds are kept in the \"Aura\" folder on your device. You can open it from a file app, and it stays when you delete the app"))
                    Text(auraTr("กด \"อนุญาต\" แล้วเปิดสวิตช์ \"เข้าถึงไฟล์ทั้งหมด\" ให้ Aura", "Tap \"Allow\", then turn on \"Allow access to all files\" for Aura"), color = androidx.compose.ui.graphics.Color(0xFFA8A8B2), fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                }
                AuraSetupPage.CHOOSE -> {
                    AuraTitle(auraTr("เลือกวิธีเข้าเล่น", "Choose how to play"), auraTr("บัญชีใช้เป็นชื่อและสกินของคุณในเกม เพิ่มทีหลังได้อีก", "The account is used as your name and skin in the game. You can add more later"))
                    androidx.compose.foundation.layout.Spacer(Modifier.height(18.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        AuraChoiceCard(choice == 0, R.drawable.ic_login, 0xFF12331F, 0xFF3BE07F, auraTr("บัญชี Microsoft", "Microsoft account"),
                            auraTr("ใช้บัญชีที่ซื้อ Minecraft แล้ว เข้าได้ทุกเซิร์ฟ ใช้สกินของคุณเอง", "Use an account that owns Minecraft. Join any server and use your own skin"), auraTr("แนะนำ", "Recommended")) { choice = 0 }
                        AuraChoiceCard(choice == 1, R.drawable.ic_person_outlined, 0xFF222228, 0xFFA8A8B2, auraTr("บัญชีออฟไลน์", "Offline account"),
                            auraTr("ตั้งชื่อเอง เล่นคนเดียว เล่นกับเพื่อน หรือเล่นเซิร์ฟออนไลน์ที่เปิดรับบัญชีออฟไลน์", "Pick any name. Play alone, with friends, or on servers that allow it"), auraTr("เซิร์ฟที่ต้องใช้บัญชีแท้เข้าไม่ได้", "No real-account servers")) { choice = 1 }
                        AuraChoiceCard(choice == 2, R.drawable.ic_dns_outlined, 0xFF1A2340, 0xFF7AA2FF, auraTr("เซิร์ฟเวอร์อื่น", "Other server"),
                            auraTr("ล็อกอินกับเซิร์ฟเวอร์สกิน เช่น LittleSkin หรือเซิร์ฟของกลุ่มเพื่อน", "Log in to a skin server like LittleSkin"), auraTr("ต้องมีบัญชีของเซิร์ฟนั้น", "Needs a server account")) { choice = 2 }
                    }
                }
                AuraSetupPage.OFFLINE -> {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(48.dp)) {
                        Column(Modifier.width(400.dp)) {
                            AuraTitle(auraTr("ตั้งชื่อและสกิน", "Name and skin"), auraTr("ชื่อนี้จะขึ้นเหนือหัวตัวละคร ใช้ตัวอังกฤษ ตัวเลข และ _ ได้ 3-16 ตัว", "This name shows above your character. Use English letters, numbers and _ , 3-16 characters"), 0.dp)
                            androidx.compose.foundation.layout.Spacer(Modifier.height(18.dp))
                            val ok = nameRegex.matches(name)
                            AuraField(auraTr("ชื่อในเกม", "Name"), name, onDone = { nameTried = true; focus.clearFocus(); submitOffline() },
                                trailing = when { name.isEmpty() -> null; ok -> auraTr("✓ ใช้ได้", "✓ OK"); name.length < 3 -> auraTr("สั้นไป", "Too short"); name.length > 16 -> auraTr("ยาวไป", "Too long"); else -> auraTr("มีตัวที่ใช้ไม่ได้", "Has invalid characters") },
                                trailingOk = ok) { name = it }
                            AuraHint(
                                if (name.isEmpty()) (if (nameTried) auraTr("ใส่ชื่อก่อน ต้อง 3-16 ตัว (A-Z a-z 0-9 _)", "Enter a name first. 3-16 characters (A-Z a-z 0-9 _)") else " ") else if (ok) auraTr("ใช้ชื่อนี้ได้", "You can use this name") else auraTr("ใช้ได้เฉพาะ A-Z a-z 0-9 _ ยาว 3-16 ตัว", "Only A-Z a-z 0-9 _ , 3-16 characters"),
                                if (ok) androidx.compose.ui.graphics.Color(0xFF3BE07F) else auraTint(0xFFFF6B81),
                                check = ok && name.isNotEmpty()
                            )
                        }
                        Column(Modifier.width(240.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            PetModelView(
                                modifier = Modifier.width(150.dp).height(170.dp),
                                skin = skinBytes,
                                arm = if (skinPick == 1 || (skinPick == 2 && skinSlim)) com.movtery.petlib.ArmModel.Slim else com.movtery.petlib.ArmModel.Classic,
                                yaw = Math.toRadians(25.0).toFloat()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                                AuraSkinChip("Steve", skinPick == 0) { skinPick = 0; skinBytes = null }
                                AuraSkinChip("Alex", skinPick == 1) { skinPick = 1; skinBytes = null }
                                AuraSkinChip(auraTr("+ ไฟล์สกิน", "+ Skin file"), skinPick == 2) { skinPicker.launch(arrayOf("image/png")) }
                            }
                            Text(auraTr("ไม่เลือกก็ได้ เปลี่ยนทีหลังได้ในหน้าบัญชี", "Optional. You can change it later on the Account page"), color = androidx.compose.ui.graphics.Color(0xFF77777F), fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
                        }
                    }
                }
                AuraSetupPage.SERVER -> {
                    AuraTitle(auraTr("เข้าสู่ระบบเซิร์ฟเวอร์อื่น", "Log in to another server"), auraTr("ใส่ที่อยู่เซิร์ฟเวอร์ แล้วล็อกอินด้วยบัญชีของเซิร์ฟนั้น", "Enter the server address, then log in with your account on that server"))
                    androidx.compose.foundation.layout.Spacer(Modifier.height(14.dp))
                    AuraField(auraTr("เซิร์ฟเวอร์", "Server"), serverUrl) { serverUrl = it }
                    androidx.compose.foundation.layout.Spacer(Modifier.height(8.dp))
                    AuraField(auraTr("อีเมล/ชื่อ", "Email"), email) { email = it }
                    androidx.compose.foundation.layout.Spacer(Modifier.height(8.dp))
                    AuraField(auraTr("รหัสผ่าน", "Password"), pass, password = true) { pass = it }
                    val found = findServer()
                    AuraHint(
                        if (waitingServer) auraTr("กำลังเชื่อมต่อเซิร์ฟเวอร์…", "Connecting to server…") else found?.let { auraTr("พบเซิร์ฟเวอร์ ${it.serverName}", "Found server ${it.serverName}") } ?: " ",
                        androidx.compose.ui.graphics.Color(0xFF8E8E98),
                        check = !waitingServer && found != null
                    )
                }
            }
        }

        // bottom buttons
        Row(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 28.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            when {
                page == AuraSetupPage.STORAGE -> AuraPill(auraTr("ไว้ทีหลัง", "Later"), false) { page = AuraSetupPage.CHOOSE }
                page != AuraSetupPage.CHOOSE -> AuraPill(auraTr("‹ กลับ", "‹ Back"), false) { page = AuraSetupPage.CHOOSE }
                askStorage -> AuraPill(auraTr("‹ กลับ", "‹ Back"), false) { page = AuraSetupPage.STORAGE }
                else -> androidx.compose.foundation.layout.Spacer(Modifier.width(1.dp))
            }
            when (page) {
                AuraSetupPage.STORAGE -> AuraPill(auraTr("อนุญาต ›", "Allow ›"), true) {
                    (skinCtx as? android.app.Activity)?.let { com.movtery.zalithlauncher.utils.requestStorageAccess(it) }
                    page = AuraSetupPage.CHOOSE
                }
                AuraSetupPage.CHOOSE -> AuraPill(
                    when (choice) { 0 -> auraTr("เข้าสู่ระบบ Microsoft ›", "Log in with Microsoft ›"); else -> auraTr("ต่อไป ›", "Next ›") }, true
                ) {
                    when (choice) {
                        0 -> actions.onIntent(AccountManageIntent.UpdateMicrosoftLoginOp(MicrosoftLoginOperation.Tip))
                        1 -> page = AuraSetupPage.OFFLINE
                        else -> page = AuraSetupPage.SERVER
                    }
                }
                AuraSetupPage.OFFLINE -> AuraPill(auraTr("ต่อไป ›", "Next ›"), true) { nameTried = true; submitOffline() }
                AuraSetupPage.SERVER -> {
                    val ready = serverUrl.isNotBlank() && email.isNotBlank() && pass.isNotEmpty() && !waitingServer
                    AuraPill(auraTr("เข้าสู่ระบบ ›", "Log in ›"), ready) {
                        if (!ready) return@AuraPill
                        val s = findServer()
                        if (s != null) {
                            actions.onIntent(AccountManageIntent.LoginWithOtherServer(s, email.trim(), pass))
                        } else {
                            waitingServer = true
                            actions.onIntent(AccountManageIntent.AddServer(serverUrl.trim()))
                        }
                    }
                }
            }
        }
    }
    // stop waiting if adding the server failed (error dialog is shown by ServerTypeOperation)
    LaunchedEffect(waitingServer) {
        if (waitingServer) { kotlinx.coroutines.delay(20_000); waitingServer = false }
    }
}

@Composable
fun AuraHint(text: String, color: androidx.compose.ui.graphics.Color, check: Boolean) {
    Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        if (check) { AuraCheckMark(color, 11.dp); androidx.compose.foundation.layout.Spacer(Modifier.width(5.dp)) }
        Text(text, color = color, fontSize = 11.sp)
    }
}

// Drawn check mark: the "✓" glyph sits low in Thai fonts, so draw it to stay centred.
@Composable
fun AuraCheckMark(color: androidx.compose.ui.graphics.Color, size: androidx.compose.ui.unit.Dp) {
    androidx.compose.foundation.Canvas(Modifier.size(size)) {
        val w = this.size.width
        val p = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.15f, w * 0.52f); lineTo(w * 0.40f, w * 0.76f); lineTo(w * 0.86f, w * 0.26f)
        }
        drawPath(p, color, style = androidx.compose.ui.graphics.drawscope.Stroke(
            width = w * 0.16f,
            cap = androidx.compose.ui.graphics.StrokeCap.Round,
            join = androidx.compose.ui.graphics.StrokeJoin.Round
        ))
    }
}

@Composable
fun AuraSetupSteps(current: Int, skipped: Set<Int> = emptySet()) {
    val names = listOf(auraTr("ยินดีต้อนรับ", "Welcome"), auraTr("เตรียมเครื่อง", "Prepare"), auraTr("ที่เก็บไฟล์", "Storage"), auraTr("บัญชี", "Account"))
    Row(verticalAlignment = Alignment.CenterVertically) {
        names.forEachIndexed { i, n ->
            if (i > 0) androidx.compose.foundation.layout.Box(
                Modifier.padding(horizontal = 6.dp).width(22.dp).height(1.dp).background(androidx.compose.ui.graphics.Color(0x22FFFFFF))
            )
            val done = i < current && i !in skipped
            val on = i == current
            androidx.compose.foundation.layout.Box(
                Modifier.size(18.dp).clip(androidx.compose.foundation.shape.CircleShape)
                    .background(
                        androidx.compose.ui.graphics.Color(
                            when { done -> 0xFF12331F; on -> 0xFFE0203F; else -> 0xFF1A1A1F }
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (done) AuraCheckMark(androidx.compose.ui.graphics.Color(0xFF3BE07F), 10.dp)
                else Text("${i + 1}", fontSize = 10.sp,
                    color = androidx.compose.ui.graphics.Color(if (on) 0xFFFFFFFF else 0xFF6A6A74),
                    style = androidx.compose.ui.text.TextStyle(
                        platformStyle = androidx.compose.ui.text.PlatformTextStyle(includeFontPadding = false),
                        lineHeightStyle = androidx.compose.ui.text.style.LineHeightStyle(
                            androidx.compose.ui.text.style.LineHeightStyle.Alignment.Center,
                            androidx.compose.ui.text.style.LineHeightStyle.Trim.Both
                        )
                    ))
            }
            Text(n, fontSize = 11.sp, modifier = Modifier.padding(start = 5.dp),
                color = androidx.compose.ui.graphics.Color(if (on) 0xFFFFFFFF else 0xFF6A6A74))
        }
    }
}

@Composable
private fun AuraSkinChip(text: String, on: Boolean, onClick: () -> Unit) {
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(50)
    Text(
        text, fontSize = 12.5.sp, maxLines = 1,
        color = androidx.compose.ui.graphics.Color(if (on) 0xFFFFFFFF else 0xFFCCCCD2),
        modifier = Modifier.clip(shape)
            .background(androidx.compose.ui.graphics.Color(if (on) 0xFF2A0F16 else 0xFF16161A))
            .border(1.dp, androidx.compose.ui.graphics.Color(if (on) 0xFFE0243F else 0xFF333338), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp)
    )
}

@Composable
private fun AuraTitle(title: String, sub: String, pad: androidx.compose.ui.unit.Dp = 48.dp) {
    Row {
        Text(title, color = androidx.compose.ui.graphics.Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
        Text(".", color = auraTint(0xFFFF2D4A), fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
    }
    Text(sub, color = androidx.compose.ui.graphics.Color(0xFFA8A8B2), fontSize = 12.5.sp, modifier = Modifier.padding(top = 4.dp, start = pad, end = pad), textAlign = if (pad == 0.dp) androidx.compose.ui.text.style.TextAlign.Start else androidx.compose.ui.text.style.TextAlign.Center)
}

@Composable
private fun AuraChoiceCard(
    selected: Boolean, icon: Int, iconBg: Long, iconFg: Long,
    title: String, desc: String, tag: String, onClick: () -> Unit
) {
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .width(230.dp)
            .clip(shape)
            .background(androidx.compose.ui.graphics.Color(if (selected) 0xFF1A0D11 else 0xFF121215))
            .border(1.dp, androidx.compose.ui.graphics.Color(if (selected) 0xFFE0203F else 0x12FFFFFF), shape)
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        androidx.compose.foundation.layout.Box(
            Modifier.size(38.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(11.dp)).background(androidx.compose.ui.graphics.Color(iconBg)),
            contentAlignment = Alignment.Center
        ) { androidx.compose.material3.Icon(androidx.compose.ui.res.painterResource(icon), null, tint = androidx.compose.ui.graphics.Color(iconFg), modifier = Modifier.size(20.dp)) }
        Text(title, color = androidx.compose.ui.graphics.Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))
        Text(desc, color = androidx.compose.ui.graphics.Color(0xFF8E8E98), fontSize = 11.sp, lineHeight = 17.sp, modifier = Modifier.padding(top = 4.dp))
        Text(
            tag, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = androidx.compose.ui.graphics.Color(iconFg),
            modifier = Modifier.padding(top = 8.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                .background(androidx.compose.ui.graphics.Color(iconBg)).padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun AuraField(
    label: String, value: String, password: Boolean = false, onDone: (() -> Unit)? = null,
    trailing: String? = null, trailingOk: Boolean = false, onChange: (String) -> Unit
) {
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)
    // the whole box is the text field, so a tap anywhere focuses it and "next" goes field to field
    androidx.compose.foundation.text.BasicTextField(
        value = value,
        onValueChange = onChange,
        singleLine = true,
        textStyle = androidx.compose.ui.text.TextStyle(color = androidx.compose.ui.graphics.Color.White, fontSize = 14.sp),
        cursorBrush = androidx.compose.ui.graphics.SolidColor(auraTint(0xFFFF2D4A)),
        visualTransformation = if (password) androidx.compose.ui.text.input.PasswordVisualTransformation()
            else androidx.compose.ui.text.input.VisualTransformation.None,
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
            imeAction = if (password || onDone != null) androidx.compose.ui.text.input.ImeAction.Done else androidx.compose.ui.text.input.ImeAction.Next,
            keyboardType = if (password) androidx.compose.ui.text.input.KeyboardType.Password else androidx.compose.ui.text.input.KeyboardType.Uri
        ),
        keyboardActions = androidx.compose.foundation.text.KeyboardActions(onDone = onDone?.let { { it() } }),
        modifier = Modifier
            .width(380.dp).height(44.dp).clip(shape)
            .background(androidx.compose.ui.graphics.Color(0x0DFFFFFF))
            .border(1.dp, androidx.compose.ui.graphics.Color(0x18FFFFFF), shape),
        decorationBox = { inner ->
            Row(Modifier.fillMaxSize().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(label, color = androidx.compose.ui.graphics.Color(0xFF8E8E98), fontSize = 12.sp, modifier = Modifier.width(78.dp))
                androidx.compose.foundation.layout.Box(Modifier.weight(1f)) { inner() }
                // short status inside the field: stays visible above the keyboard while typing
                if (trailing != null) Text(trailing, fontSize = 11.sp,
                    color = if (trailingOk) androidx.compose.ui.graphics.Color(0xFF3BE07F) else auraTint(0xFFFF6B81))
            }
        }
    )
}

@Composable
private fun AuraPill(text: String, primary: Boolean, onClick: () -> Unit) {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .height(40.dp)
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(20.dp))
            .background(androidx.compose.ui.graphics.Color(if (primary) 0xFFE0203F else 0x10FFFFFF))
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = androidx.compose.ui.graphics.Color(if (primary) 0xFFFFFFFF else 0xFFD8D8DE), fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

// ---------------- Aura: account page (prototype aura-mockup/1-ใช้จริงแล้ว/account-page.html) ----------------

private val AccBg = androidx.compose.ui.graphics.Color(0xFF0B0B0E)
private val AccPanel = androidx.compose.ui.graphics.Color(0xFF121216)
private val AccChip = androidx.compose.ui.graphics.Color(0xFF1D1D22)
private val AccRow = androidx.compose.ui.graphics.Color(0xFF1A1A1F)
private val AccRed: androidx.compose.ui.graphics.Color get() = auraTint(0xFFE0243F)
private val AccRedSoft: androidx.compose.ui.graphics.Color get() = auraTint(0xFF2A0F16)
private val AccPink: androidx.compose.ui.graphics.Color get() = auraTint(0xFFFF8A9B)
private val AccMuted = androidx.compose.ui.graphics.Color(0xFFA8A8B0)
private val AccWhite = androidx.compose.ui.graphics.Color.White

@Composable
private fun AuraAccountPage(
    accounts: List<Account>,
    currentAccount: Account?,
    actions: AccountActions
) {
    Column(Modifier.fillMaxSize().background(AccBg)) {
        // top bar: back + page title (replaces the sidebar on this page)
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 12.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .height(48.dp)
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(50))
                    .background(AccChip)
                    .clickable(role = androidx.compose.ui.semantics.Role.Button, onClick = actions.goBack)
                    .padding(start = 12.dp, end = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                androidx.compose.material3.Icon(
                    painter = androidx.compose.ui.res.painterResource(R.drawable.ic_arrow_back),
                    contentDescription = null,
                    tint = AccWhite,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(auraTr("กลับ", "Back"), color = AccWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
            Text(
                auraTr("บัญชี", "Account"), color = AccWhite, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.androidx_semantics_heading()
            )
        }
        Row(
            modifier = Modifier.fillMaxSize().padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            AuraAccountHero(Modifier.weight(0.42f).fillMaxHeight(), currentAccount, actions)
            AuraAccountList(Modifier.weight(0.58f).fillMaxHeight(), accounts, currentAccount, actions)
        }
    }
}

private fun Modifier.androidx_semantics_heading(): Modifier =
    this.semantics { heading() }

@Composable
private fun AuraAccountHero(modifier: Modifier, account: Account?, actions: AccountActions) {
    val context = LocalContext.current
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(
                androidx.compose.ui.graphics.Brush.radialGradient(
                    listOf(auraTint(0xFF2A0A10), AccPanel), radius = 600f
                )
            )
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (account == null) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(auraTr("ยังไม่มีบัญชี กด \"เพิ่มบัญชี\" ทางขวา", "No accounts yet. Tap \"Add account\" on the right"), color = AccMuted, fontSize = 14.sp)
            }
            return@Column
        }
        val ms = account.isMicrosoftAccount()
        Text(
            auraTr("บัญชี ", "") + com.movtery.zalithlauncher.game.account.getAccountTypeName(account) + auraTr("", " account"),
            color = if (ms) androidx.compose.ui.graphics.Color(0xFF7FB8FF) else androidx.compose.ui.graphics.Color(0xFFBBBBBB),
            fontSize = 12.sp,
            modifier = Modifier
                .align(Alignment.Start)
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(50))
                .background(if (ms) androidx.compose.ui.graphics.Color(0xFF10233A) else AccChip)
                .padding(horizontal = 10.dp, vertical = 4.dp)
        )

        // player model (same data the old left column used)
        val refreshWardrobe by AccountsManager.refreshWardrobe.collectAsStateWithLifecycle()
        val armModel = account.skinModelType?.toArmModel()
        val skinStamp = account.getSkinFile()?.lastModified()
        val capeStamp = account.getCapeFile()?.lastModified()
        val skinBytes by produceState<ByteArray?>(null, account, refreshWardrobe, skinStamp, armModel) {
            value = withContext(Dispatchers.IO) {
                account.getSkinFile()?.takeIf { it.exists() }?.inputStream()?.use { it.readBytes() }
            }
        }
        val capeBytes by produceState<ByteArray?>(null, account, refreshWardrobe, capeStamp) {
            value = withContext(Dispatchers.IO) {
                account.getCapeFile()?.takeIf { it.exists() }?.inputStream()?.use { it.readBytes() }
            }
        }
        PetModelView(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            skin = skinBytes,
            cape = capeBytes,
            arm = armModel,
            yaw = Math.toRadians(35.0).toFloat()
        )
        MarqueeText(
            text = account.username,
            color = AccWhite, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(top = 4.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (account.isSkinChangeAllowed() && !account.isAuthServerAccount()) {
                AuraAccActButton(R.drawable.ic_checkroom, auraTr("เปลี่ยนสกิน", "Skin"), main = true) {
                    actions.onIntent(AccountManageIntent.UpdateAccountSkinOp(AccountSkinOperation.ChangeSkin(account)))
                }
            }
            // offline accounts have nothing to refresh, so the button is left out for them
            if (account.accountType != com.movtery.zalithlauncher.game.account.AccountType.LOCAL.tag) {
                AuraAccActButton(R.drawable.ic_refresh, auraTr("อัปเดต", "Update")) {
                    actions.onIntent(AccountManageIntent.RefreshAccount(account))
                }
            }
            AuraAccActButton(R.drawable.ic_copy_all_outlined, auraTr("คัดลอกรหัส", "Copy")) {
                copyText(COPY_LABEL_ACCOUNT_UUID, account.profileId, context, true)
            }
            AuraAccActButton(R.drawable.ic_delete_outlined, auraTr("ลบ", "Delete"), danger = true) {
                actions.onIntent(AccountManageIntent.UpdateAccountOp(AccountOperation.Delete(account)))
            }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.AuraAccActButton(
    icon: Int,
    label: String,
    main: Boolean = false,
    danger: Boolean = false,
    onClick: () -> Unit
) {
    // delete stays red in every theme
    val bg = when { main -> AccRed; danger -> androidx.compose.ui.graphics.Color(0xFF2A0F16); else -> AccChip }
    val fg = when { main -> AccWhite; danger -> androidx.compose.ui.graphics.Color(0xFFFF8A9B); else -> androidx.compose.ui.graphics.Color(0xFFDDDDDD) }
    Column(
        modifier = Modifier
            .weight(1f)
            .height(56.dp)
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
            .background(bg)
            .clickable(role = androidx.compose.ui.semantics.Role.Button, onClick = onClick)
            .padding(horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        androidx.compose.material3.Icon(
            painter = androidx.compose.ui.res.painterResource(icon),
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.height(4.dp))
        Text(label, color = fg, fontSize = 12.sp, maxLines = 1,
            fontWeight = if (main) FontWeight.Bold else FontWeight.Normal)
    }
}

@Composable
private fun AuraAccountList(
    modifier: Modifier,
    accounts: List<Account>,
    currentAccount: Account?,
    actions: AccountActions
) {
    Column(
        modifier = modifier
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
            .background(AccPanel)
            .padding(14.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(auraTr("บัญชีของฉัน", "My accounts"), color = AccWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text(
                auraTr("${accounts.size} บัญชี", "${accounts.size} accounts") + if (accounts.size > 1) auraTr(" · แตะเพื่อสลับ", " · tap to switch") else "",
                color = androidx.compose.ui.graphics.Color(0xFF9A9AA2), fontSize = 12.sp
            )
        }
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(accounts, key = { it.uniqueUUID }) { account ->
                AuraAccountRow(account, account.uniqueUUID == currentAccount?.uniqueUUID) {
                    AccountsManager.setCurrentAccount(account)
                }
            }
            item {
                val dash = auraTint(0xFF5A2A36)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(androidx.compose.foundation.shape.RoundedCornerShape(13.dp))
                        .drawBehind {
                            drawRoundRect(
                                color = dash,
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(13.dp.toPx()),
                                style = androidx.compose.ui.graphics.drawscope.Stroke(
                                    width = 1.5.dp.toPx(),
                                    pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                                )
                            )
                        }
                        .clickable(role = androidx.compose.ui.semantics.Role.Button) {
                            actions.onIntent(AccountManageIntent.UpdateLoginMenuOp(LoginMenuOperation.Login))
                        },
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.material3.Icon(
                        painter = androidx.compose.ui.res.painterResource(R.drawable.ic_add),
                        contentDescription = null, tint = AccPink, modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(auraTr("เพิ่มบัญชี", "Add account"), color = AccPink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        if (accounts.size <= 1) {
            Text(
                auraTr("มีได้หลายบัญชี เช่น ของพี่กับของน้อง แตะบัญชีในรายการนี้เพื่อสลับคนเล่น", "You can have several accounts, for example yours and a sibling's. Tap an account in this list to switch player"),
                color = AccMuted, fontSize = 12.5.sp, lineHeight = 19.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                    .background(androidx.compose.ui.graphics.Color(0xFF16161A))
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
private fun AuraAccountRow(account: Account, selected: Boolean, onClick: () -> Unit) {
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(13.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(shape)
            .background(if (selected) AccRedSoft else AccRow)
            .border(1.dp, if (selected) AccRed else androidx.compose.ui.graphics.Color.Transparent, shape)
            .clickable(role = androidx.compose.ui.semantics.Role.RadioButton) { if (!selected) onClick() }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        com.movtery.zalithlauncher.ui.screens.content.elements.PlayerFace(
            modifier = Modifier.clip(androidx.compose.foundation.shape.RoundedCornerShape(7.dp)),
            account = account,
            avatarSize = 34.dp
        )
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(account.username, color = AccWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(com.movtery.zalithlauncher.game.account.getAccountTypeName(account), color = AccMuted, fontSize = 12.sp, maxLines = 1)
        }
        if (selected) Text(
            auraTr("ใช้อยู่", "In use"), color = AccWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(50))
                .background(AccRed)
                .padding(horizontal = 12.dp, vertical = 4.dp)
        ) else Text(auraTr("แตะเพื่อใช้", "Tap to use"), color = AccMuted, fontSize = 12.sp)
    }
}