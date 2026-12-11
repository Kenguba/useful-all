package asia.jpedu.mail.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.MarkEmailUnread
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Outbox
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.unit.offset
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import asia.jpedu.mail.ui.theme.jmailDialogShape
import asia.jpedu.mail.data.model.AddressItemDto
import asia.jpedu.mail.data.model.ParsedMail
import asia.jpedu.mail.data.parser.MimeMailParser
import asia.jpedu.mail.ui.theme.AvatarPalette
import kotlin.math.abs
import asia.jpedu.mail.ui.theme.JmailTokens
import asia.jpedu.mail.ui.theme.StarYellow
import asia.jpedu.mail.ui.theme.SwipeDeleteRed
import asia.jpedu.mail.ui.theme.SwipeDeleteRedDark
import asia.jpedu.mail.ui.theme.SwipeReadGreen

private val AvatarRingBrush = Brush.sweepGradient(
    listOf(Color(0xFF4285F4), Color(0xFF34A853), Color(0xFFFBBC05), Color(0xFFEA4335), Color(0xFF4285F4))
)

@Composable
fun JmailDialog(
    onDismiss: () -> Unit,
    snackbarHostState: SnackbarHostState? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    if (snackbarHostState == null) {
        Dialog(onDismissRequest = onDismiss) {
            Surface(shape = jmailDialogShape(), color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(JmailTokens.current.pd24), content = content)
            }
        }
    } else {
        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
        ) {
            Box(
                Modifier.fillMaxSize().clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
            ) {
                Surface(
                    shape = jmailDialogShape(),
                    color = MaterialTheme.colorScheme.background,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 24.dp)
                        .fillMaxWidth()
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {})
                ) {
                    Column(Modifier.padding(JmailTokens.current.pd24), content = content)
                }
                JmailSnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
                )
            }
        }
    }
}


// 风格统一单点组件：弹窗头/动作行/确认弹窗/链接键/筛选片/开关/勾选全 App 只此一处定义
@Composable
fun JmailDialogHeader(title: String, subtitle: String? = null, icon: ImageVector? = null, danger: Boolean = false) {
    val cs = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        if (icon != null) {
            Surface(shape = JmailTokens.current.sRd16, color = if (danger) cs.errorContainer else cs.secondaryContainer, modifier = Modifier.size(48.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = if (danger) cs.error else cs.primary, modifier = Modifier.size(24.dp))
                }
            }
        }
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 20.sp, lineHeight = 25.sp, fontWeight = FontWeight.SemiBold, color = cs.onSurface)
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(3.dp))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
fun JmailDialogActions(
    confirmText: String,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
    cancelText: String = "取消",
    danger: Boolean = false,
    enabled: Boolean = true,
    showConfirm: Boolean = true
) {
    val cs = MaterialTheme.colorScheme
    Spacer(Modifier.height(20.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedButton(
            onClick = onCancel, enabled = enabled, modifier = Modifier.weight(1f),
            shape = CircleShape, border = BorderStroke(1.dp, cs.outlineVariant),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = cs.onSurface),
            contentPadding = PaddingValues(vertical = 13.dp)
        ) { Text(cancelText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis) }
        if (showConfirm) {
            Button(
                onClick = onConfirm, enabled = enabled, modifier = Modifier.weight(1f),
                shape = CircleShape,
                colors = if (danger) ButtonDefaults.buttonColors(containerColor = cs.error, contentColor = cs.onError) else ButtonDefaults.buttonColors(),
                contentPadding = PaddingValues(vertical = 13.dp)
            ) { Text(confirmText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis) }
        } else {
            Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
fun JmailConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    danger: Boolean = true,
    enabled: Boolean = true
) {
    JmailDialog(onDismiss = { if (enabled) onDismiss() }) {
        JmailDialogHeader(title, icon = Icons.Default.DeleteOutline, danger = danger)
        Spacer(Modifier.height(16.dp))
        Text(message, style = MaterialTheme.typography.bodyMedium, lineHeight = 22.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        JmailDialogActions(confirmText, onDismiss, onConfirm, danger = danger, enabled = enabled)
    }
}

@Composable
fun JmailLinkButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = ButtonDefaults.TextButtonContentPadding,
    content: @Composable RowScope.() -> Unit
) {
    TextButton(
        onClick = onClick, modifier = modifier, enabled = enabled, shape = CircleShape,
        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.primary),
        contentPadding = contentPadding, content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JmailFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    val cs = MaterialTheme.colorScheme
    FilterChip(
        selected = selected, onClick = onClick, label = label, modifier = modifier,
        leadingIcon = leadingIcon, shape = CircleShape,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = cs.surface, labelColor = cs.onSurfaceVariant, iconColor = cs.onSurfaceVariant,
            selectedContainerColor = cs.secondaryContainer, selectedLabelColor = cs.onSecondaryContainer,
            selectedLeadingIconColor = cs.primary
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true, selected = selected,
            borderColor = cs.outlineVariant, selectedBorderColor = Color.Transparent
        )
    )
}

@Composable
fun JmailSwitch(checked: Boolean, onCheckedChange: ((Boolean) -> Unit)?, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val cs = MaterialTheme.colorScheme
    Switch(
        checked = checked, onCheckedChange = onCheckedChange, modifier = modifier, enabled = enabled,
        colors = SwitchDefaults.colors(
            checkedThumbColor = cs.onPrimary, checkedTrackColor = cs.primary, checkedBorderColor = Color.Transparent,
            uncheckedThumbColor = cs.outline, uncheckedTrackColor = cs.surfaceVariant, uncheckedBorderColor = cs.outlineVariant
        )
    )
}

@Composable
fun JmailCheckbox(checked: Boolean, onCheckedChange: ((Boolean) -> Unit)?, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val cs = MaterialTheme.colorScheme
    Checkbox(
        checked = checked, onCheckedChange = onCheckedChange, modifier = modifier, enabled = enabled,
        colors = CheckboxDefaults.colors(checkedColor = cs.primary, checkmarkColor = cs.onPrimary, uncheckedColor = cs.outline)
    )
}

class DeferredDeleteController<T, K>(
    private val scope: CoroutineScope,
    private val keyOf: (T) -> K,
    private val undoWindowMs: Long = 4500L,
    private val onPendingChanged: (Set<K>) -> Unit,
    private val onCommit: suspend (List<T>) -> Result<Unit>,
    private val onShowUndo: (Int) -> Unit,
    private val onRestored: (String) -> Unit
) {
    private val pending = LinkedHashMap<K, T>()
    private val committing = mutableSetOf<K>()
    private var timerJob: Job? = null

    private fun emitPending() = onPendingChanged(pending.keys + committing)

    fun delete(item: T) {
        pending[keyOf(item)] = item
        emitPending()
        onShowUndo(pending.size)
        timerJob?.cancel()
        timerJob = scope.launch {
            delay(undoWindowMs)
            flushNow()
        }
    }

    fun undo(): Boolean {
        if (pending.isEmpty()) return false
        timerJob?.cancel()
        timerJob = null
        pending.clear()
        emitPending()
        onRestored("已撤销删除")
        return true
    }

    fun flushNow() {
        timerJob?.cancel()
        timerJob = null
        if (pending.isEmpty()) return
        val batch = pending.values.toList()
        val keys = batch.map(keyOf)
        pending.clear()
        committing.addAll(keys)
        emitPending()
        scope.launch {
            val res = onCommit(batch)
            committing.removeAll(keys.toSet())
            emitPending()
            res.onFailure { e -> onRestored("删除失败：${e.message ?: "网络异常"}，已恢复") }
        }
    }

    fun clear() {
        timerJob?.cancel()
        timerJob = null
        if (pending.isEmpty() && committing.isEmpty()) return
        pending.clear()
        committing.clear()
        onPendingChanged(emptySet())
    }
}

@Composable
fun SenderAvatar(
    label: String,
    size: Dp = 40.dp,
    showRing: Boolean = false
) {
    val clean = label.trim()
    val initial = clean.firstOrNull { it.isLetterOrDigit() }?.uppercaseChar()?.toString() ?: "?"
    val bgColor = AvatarPalette[abs(clean.hashCode()) % AvatarPalette.size]
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .then(
                if (showRing) {
                    Modifier
                        .border(2.dp, AvatarRingBrush, CircleShape)
                        .padding(3.dp)
                } else {
                    Modifier
                }
            )
            .clip(CircleShape)
            .background(bgColor)
    ) {
        Text(
            text = initial,
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            fontSize = (size.value * 0.42f).sp
        )
    }
}

@Composable
fun GmailCompactFilterChip(
    label: String,
    selected: Boolean,
    showDropdownArrow: Boolean = false,
    onClick: () -> Unit
) {
    val bgColor = if (selected) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.surface
    }
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)

    Surface(
        shape = CircleShape,
        color = bgColor,
        border = border,
        modifier = Modifier
            .height(32.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (showDropdownArrow) {
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun GmailSearchTopBar(
    query: String,
    placeholder: String,
    avatarLabel: String,
    showBackButton: Boolean = false,
    onMenuOrBackClick: () -> Unit,
    onQueryChange: (String) -> Unit,
    onSearchAction: () -> Unit,
    onClearQuery: () -> Unit,
    onAvatarClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .height(JmailTokens.current.ht44)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onMenuOrBackClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (showBackButton) Icons.AutoMirrored.Filled.ArrowBack else Icons.Default.Menu,
                contentDescription = if (showBackButton) "返回" else "打开菜单",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(22.dp)
            )
        }

        JmailSearchPillField(
            value = query,
            placeholder = placeholder,
            onValueChange = onQueryChange,
            onSearch = onSearchAction,
            onClear = onClearQuery,
            modifier = Modifier.weight(1f)
        )

        Box(
            modifier = Modifier
                .clip(CircleShape)
                .clickable(onClick = onAvatarClick)
                .padding(2.dp)
        ) {
            SenderAvatar(label = avatarLabel, size = 30.dp, showRing = true)
        }
    }
}

@Composable
fun JmailSearchPillField(
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
    onSearch: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    fieldHeight: Dp = 40.dp
) {
    val onSurfaceBg = containerColor == MaterialTheme.colorScheme.surface
    val keyboard = LocalSoftwareKeyboardController.current
    Surface(
        shape = JmailTokens.current.sRd16,
        color = containerColor,
        shadowElevation = if (onSurfaceBg) 0.5.dp else 0.dp,
        tonalElevation = if (onSurfaceBg) 1.dp else 0.dp,
        modifier = modifier.height(fieldHeight)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        ) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSearch(); keyboard?.hide() }),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (value.isNotEmpty()) {
                IconButton(
                    onClick = onClear,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "清空搜索",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun JmailThemeTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    supportingText: String? = null,
    suffix: String? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    isError: Boolean = false,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    trailingIcon: (@Composable () -> Unit)? = null,
    containerColor: Color = MaterialTheme.colorScheme.surface
) {
    val onSurfaceBg = containerColor == MaterialTheme.colorScheme.surface
    val textColor = MaterialTheme.colorScheme.onSurface.let { if (enabled) it else it.copy(alpha = 0.5f) }
    val hintColor = MaterialTheme.colorScheme.onSurfaceVariant.let { if (enabled) it else it.copy(alpha = 0.5f) }
    Column(modifier = modifier) {
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (isError) MaterialTheme.colorScheme.error else hintColor,
                modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
            )
        }
        Surface(
            shape = JmailTokens.current.sRd16,
            color = containerColor,
            shadowElevation = if (onSurfaceBg) 0.5.dp else 0.dp,
            tonalElevation = if (onSurfaceBg) 1.dp else 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .then(if (singleLine) Modifier.height(40.dp) else Modifier.heightIn(min = 40.dp))
        ) {
            Row(
                verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = if (singleLine) 0.dp else 10.dp)
            ) {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart
                ) {
                    if (value.isEmpty() && !placeholder.isNullOrEmpty()) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodyLarge,
                            color = hintColor,
                            maxLines = if (singleLine) 1 else maxLines,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        enabled = enabled,
                        readOnly = readOnly,
                        singleLine = singleLine,
                        minLines = minLines,
                        maxLines = maxLines,
                        visualTransformation = visualTransformation,
                        keyboardOptions = keyboardOptions,
                        keyboardActions = keyboardActions,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = textColor),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (!suffix.isNullOrEmpty()) {
                    Text(
                        text = suffix,
                        style = MaterialTheme.typography.bodyMedium,
                        color = hintColor,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
                if (trailingIcon != null) {
                    Box(modifier = Modifier.padding(start = 4.dp)) { trailingIcon() }
                }
            }
        }
        if (!supportingText.isNullOrBlank()) {
            Text(
                text = supportingText,
                style = MaterialTheme.typography.labelSmall,
                color = if (isError) MaterialTheme.colorScheme.error else hintColor,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )
        }
    }
}

@Composable
fun SelectionTopBar(
    selectedCount: Int,
    canToggleRead: Boolean,
    hasUnreadSelected: Boolean,
    onClearSelection: () -> Unit,
    onDeleteSelected: () -> Unit,
    onToggleReadSelected: () -> Unit,
    deleteContentDescription: String = "删除选中邮件",
    menuContent: (@Composable (dismiss: () -> Unit) -> Unit)? = null
) {
    var moreExpanded by remember { mutableStateOf(false) }
    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(JmailTokens.current.ht44)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClearSelection) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "退出多选",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "$selectedCount",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            if (canToggleRead) {
                IconButton(onClick = onToggleReadSelected) {
                    Icon(
                        imageVector = if (hasUnreadSelected) Icons.Default.MarkEmailRead else Icons.Default.MarkEmailUnread,
                        contentDescription = if (hasUnreadSelected) "标为已读" else "标为未读",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(onClick = onDeleteSelected) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = deleteContentDescription,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (menuContent != null) {
                Box {
                    IconButton(onClick = { moreExpanded = true }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "更多操作",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    JmailDropdownMenu(
                        expanded = moreExpanded,
                        onDismissRequest = { moreExpanded = false }
                    ) {
                        menuContent { moreExpanded = false }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JmailSwipeActionRow(
    itemKey: Any,
    onSwipeDelete: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    slideOutOnDelete: Boolean = true,
    resetSignal: Int = 0,
    onSwipeStartToEnd: (() -> Unit)? = null,
    startToEndIcon: ImageVector? = null,
    startToEndDescription: String = "",
    startToEndColor: Color = SwipeReadGreen,
    pillShape: Shape = CircleShape,
    padH: Dp = 10.dp,
    padV: Dp = 3.dp,
    content: @Composable () -> Unit
) {
    val latestSlideOut by rememberUpdatedState(slideOutOnDelete)
    val latestOnStartToEnd by rememberUpdatedState(onSwipeStartToEnd)
    val latestOnDelete by rememberUpdatedState(onSwipeDelete)

    var isDismissed by remember(itemKey) { mutableStateOf(false) }
    var deleteDispatched by remember(itemKey) { mutableStateOf(false) }
    var lastResetSignal by remember(itemKey) { mutableStateOf(resetSignal) }

    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current

    val dismissState = remember(itemKey, density) {
        SwipeToDismissBoxState(
            initialValue = SwipeToDismissBoxValue.Settled,
            density = density,
            confirmValueChange = { value ->
                when (value) {
                    SwipeToDismissBoxValue.StartToEnd -> { latestOnStartToEnd?.invoke(); false }
                    SwipeToDismissBoxValue.EndToStart -> if (latestSlideOut) true else { latestOnDelete(); false }
                    SwipeToDismissBoxValue.Settled -> true
                }
            },
            positionalThreshold = { totalDistance -> totalDistance * 0.35f }
        )
    }
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    val swipeDirection by remember(dismissState) {
        derivedStateOf { dismissState.dismissDirection }
    }
    val thresholdCrossed by remember(dismissState) {
        derivedStateOf {
            (dismissState.targetValue == SwipeToDismissBoxValue.StartToEnd && latestOnStartToEnd != null) ||
                dismissState.targetValue == SwipeToDismissBoxValue.EndToStart
        }
    }
    val iconScaleState = animateFloatAsState(
        targetValue = if (thresholdCrossed) 1.12f else 0.86f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "swipeIconScale"
    )

    LaunchedEffect(thresholdCrossed) {
        if (thresholdCrossed) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    LaunchedEffect(dismissState.currentValue) {
        if (dismissState.currentValue == SwipeToDismissBoxValue.EndToStart &&
            latestSlideOut &&
            !deleteDispatched
        ) {
            deleteDispatched = true
            isDismissed = true
            latestOnDelete()
        }
    }

    LaunchedEffect(resetSignal) {
        if (resetSignal != lastResetSignal) {
            lastResetSignal = resetSignal
            if (isDismissed || deleteDispatched || dismissState.currentValue != SwipeToDismissBoxValue.Settled) {
                dismissState.snapTo(SwipeToDismissBoxValue.Settled)
                deleteDispatched = false
                isDismissed = false
            }
        }
    }

    LaunchedEffect(isDismissed) {
        if (isDismissed) {
            delay(12000L)
            dismissState.snapTo(SwipeToDismissBoxValue.Settled)
            deleteDispatched = false
            isDismissed = false
        }
    }

    val deleteBgColor = if (isDark) SwipeDeleteRedDark else SwipeDeleteRed
    val padHPx = with(density) { padH.roundToPx() }
    val padVPx = with(density) { padV.roundToPx() }
    val gapPx = with(density) { 6.dp.roundToPx() }
    val fadeRangePx = with(density) { 24.dp.toPx() }.coerceAtLeast(1f)

    AnimatedVisibility(
        visible = !isDismissed,
        enter = expandVertically(animationSpec = tween(200)) + fadeIn(animationSpec = tween(140)),
        exit = shrinkVertically(animationSpec = tween(200)) + fadeOut(animationSpec = tween(140)),
        modifier = modifier
    ) {
        SwipeToDismissBox(
            state = dismissState,
            enableDismissFromStartToEnd = enabled && onSwipeStartToEnd != null,
            enableDismissFromEndToStart = enabled,
            gesturesEnabled = enabled,
            backgroundContent = {
                val isDelete = swipeDirection == SwipeToDismissBoxValue.EndToStart
                val isStart = swipeDirection == SwipeToDismissBoxValue.StartToEnd && startToEndIcon != null
                val pillColor = when {
                    isDelete -> deleteBgColor
                    isStart -> startToEndColor
                    else -> Color.Transparent
                }
                Box(modifier = Modifier.fillMaxSize()) {
                    if (isDelete || isStart) {
                        Box(
                            modifier = Modifier
                                .layout { measurable, constraints ->
                                    val raw = runCatching { dismissState.requireOffset() }.getOrDefault(0f)
                                    val offsetPx = if (raw.isFinite()) raw else 0f
                                    val maxPillW = (constraints.maxWidth - padHPx * 2).coerceAtLeast(0)
                                    val pillH = (constraints.maxHeight - padVPx * 2).coerceAtLeast(0)
                                    val pillW = (abs(offsetPx) - gapPx).roundToInt().coerceIn(0, maxPillW)
                                    val placeable = measurable.measure(Constraints.fixed(pillW, pillH))
                                    layout(constraints.maxWidth, constraints.maxHeight) {
                                        if (pillW > 0) {
                                            val x = if (offsetPx >= 0f) padHPx else constraints.maxWidth - padHPx - pillW
                                            placeable.placeRelative(x, padVPx)
                                        }
                                    }
                                }
                                .clip(pillShape)
                                .clipToBounds()
                                .background(pillColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isDelete) Icons.Default.DeleteOutline else startToEndIcon!!,
                                contentDescription = if (isDelete) "滑动删除" else startToEndDescription,
                                tint = Color.White,
                                modifier = Modifier
                                    .requiredSize(22.dp)
                                    .graphicsLayer {
                                        val raw = runCatching { dismissState.requireOffset() }.getOrDefault(0f)
                                        val revealed = if (raw.isFinite()) (abs(raw) - gapPx).coerceAtLeast(0f) else 0f
                                        alpha = (revealed / fadeRangePx).coerceIn(0f, 1f)
                                        val s = iconScaleState.value
                                        scaleX = s
                                        scaleY = s
                                    }
                            )
                        }
                    }
                }
            }
        ) {
            content()
        }
    }
}

@Composable
fun SwipeableMailListRow(
    mail: ParsedMail,
    isStarred: Boolean,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onAvatarClick: () -> Unit,
    onStarClick: () -> Unit,
    onSwipeDelete: () -> Unit,
    menuContent: (@Composable (dismiss: () -> Unit) -> Unit)? = null,
    slideOutOnDelete: Boolean = true,
    resetSignal: Int = 0,
    modifier: Modifier = Modifier
) {
    JmailSwipeActionRow(
        itemKey = mail.id,
        onSwipeDelete = onSwipeDelete,
        modifier = modifier,
        enabled = !isSelectionMode,
        slideOutOnDelete = slideOutOnDelete,
        resetSignal = resetSignal,
        onSwipeStartToEnd = onStarClick,
        startToEndIcon = if (isStarred) Icons.Default.StarBorder else Icons.Default.Star,
        startToEndDescription = if (isStarred) "取消星标" else "添加星标"
    ) {
        MailListRow(
            mail = mail,
            isStarred = isStarred,
            isSelected = isSelected,
            isSelectionMode = isSelectionMode,
            onClick = onClick,
            onLongClick = onLongClick,
            onAvatarClick = onAvatarClick,
            onStarClick = onStarClick,
            menuContent = menuContent
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MailListRow(
    mail: ParsedMail,
    isStarred: Boolean,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onAvatarClick: () -> Unit,
    onStarClick: () -> Unit,
    menuContent: (@Composable (dismiss: () -> Unit) -> Unit)? = null,
    sampleMode: Boolean = false
) {
    var rowMenuExpanded by remember { mutableStateOf(false) }
    val cardBg = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
    } else {
        MaterialTheme.colorScheme.surface
    }
    val primaryWeight = if (mail.isUnread) FontWeight.Bold else FontWeight.Medium
    val subjectWeight = if (mail.isUnread) FontWeight.SemiBold else FontWeight.Normal

    Surface(
        shape = JmailTokens.current.sRd16,
        color = cardBg,
        tonalElevation = if (isSelected) 2.dp else 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 3.dp)
            .clip(JmailTokens.current.sRd16)
            .then(if (sampleMode) Modifier else Modifier.combinedClickable(onClick = onClick, onLongClick = onLongClick))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (sampleMode) 2.dp else 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(40.dp)
                    .clip(CircleShape)
                    .then(if (sampleMode) Modifier else Modifier.clickable(onClick = onAvatarClick))
            ) {
                if (isSelected) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "已选中",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                } else {
                    SenderAvatar(label = mail.senderName.ifBlank { mail.senderEmail }, size = 40.dp)
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = mail.senderName.ifBlank { mail.senderEmail.ifBlank { "(未知发件人)" } },
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.5.sp),
                        fontWeight = primaryWeight,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    if (mail.isUnread) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                    }
                    Text(
                        text = mail.dateDisplay,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (mail.isUnread) FontWeight.Bold else FontWeight.Normal,
                        color = if (mail.isUnread) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                if (!sampleMode) Text(
                    text = mail.subject,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = subjectWeight,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!sampleMode) Spacer(modifier = Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = mail.snippet.ifBlank { "(无正文摘要)" },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (!isSelectionMode && !sampleMode) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = if (isStarred) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = if (isStarred) "取消星标" else "添加星标",
                            tint = if (isStarred) StarYellow else MaterialTheme.colorScheme.outline,
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onStarClick)
                                .padding(1.dp)
                        )
                        if (menuContent != null) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Box {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "邮件操作",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .clickable { rowMenuExpanded = true }
                                        .padding(1.dp)
                                )
                                JmailDropdownMenu(
                                    expanded = rowMenuExpanded,
                                    onDismissRequest = { rowMenuExpanded = false }
                                ) {
                                    menuContent { rowMenuExpanded = false }
                                }
                            }
                        }
                    }
                }

                if (mail.attachments.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val previewAtts = mail.attachments.take(2)
                        previewAtts.forEach { att ->
                            Surface(
                                shape = JmailTokens.current.sRd16,
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                                modifier = Modifier.weight(1f, fill = false)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AttachFile,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = att.filename,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        if (mail.attachments.size > 2) {
                            Surface(
                                shape = JmailTokens.current.sRd16,
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = "+${mail.attachments.size - 2}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }

            }
        }
    }
}

@Composable
fun MailboxListRow(
    item: AddressItemDto,
    onClick: () -> Unit,
    onCopyAddress: () -> Unit,
    onViewCredential: () -> Unit,
    onConfigSender: () -> Unit,
    onClearInbox: () -> Unit,
    onClearSentItems: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val (updatedShort, _) = remember(item.updatedAt, item.createdAt) {
        MimeMailParser.formatDatePair((item.updatedAt ?: item.createdAt).orEmpty())
    }

    Surface(
        shape = JmailTokens.current.sRd16,
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 3.dp)
            .clip(JmailTokens.current.sRd16)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SenderAvatar(label = item.name, size = 40.dp)
            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (updatedShort.isNotBlank()) {
                        Text(
                            text = "更新 $updatedShort",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    val src = item.source?.takeIf { it.isNotBlank() }
                    if (src != null) {
                        Text(
                            text = "来源 $src",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = CircleShape,
                color = if (item.mailCount > 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = "${item.mailCount} 封",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (item.mailCount > 0) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "更多操作",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                JmailDropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    JmailDropdownMenuItem(
                        text = "复制邮箱地址",
                        icon = Icons.Default.ContentCopy,
                        onClick = {
                            menuExpanded = false
                            onCopyAddress()
                        }
                    )
                    JmailMenuDivider()
                    JmailDropdownMenuItem(
                        text = "查看地址凭据 (JWT)",
                        icon = Icons.Default.Key,
                        onClick = {
                            menuExpanded = false
                            onViewCredential()
                        }
                    )
                    JmailMenuDivider()
                    JmailDropdownMenuItem(
                        text = "发信权限与额度",
                        icon = Icons.Default.Tune,
                        onClick = {
                            menuExpanded = false
                            onConfigSender()
                        }
                    )
                    JmailMenuDivider()
                    JmailDropdownMenuItem(
                        text = "清空收件箱",
                        icon = Icons.Default.CleaningServices,
                        onClick = {
                            menuExpanded = false
                            onClearInbox()
                        }
                    )
                    JmailMenuDivider()
                    JmailDropdownMenuItem(
                        text = "清空发件箱",
                        icon = Icons.Default.Outbox,
                        onClick = {
                            menuExpanded = false
                            onClearSentItems()
                        }
                    )
                    JmailMenuDivider()
                    JmailDropdownMenuItem(
                        text = "删除此邮箱",
                        icon = Icons.Default.DeleteOutline,
                        destructive = true,
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}

private val JmailMenuHairline = 0.5.dp
private val M3DropdownVerticalPadding = 8.dp

private fun Modifier.cropDropdownVerticalPadding(): Modifier = layout { measurable, constraints ->
    val padPx = M3DropdownVerticalPadding.roundToPx()
    val placeable = measurable.measure(constraints.offset(vertical = padPx * 2))
    val height = (placeable.height - padPx * 2).coerceAtLeast(0)
    layout(placeable.width, height) {
        placeable.placeRelative(0, -padPx)
    }
}

@Composable
fun JmailDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    offset: DpOffset = DpOffset(0.dp, 0.dp),
    scrollState: ScrollState = rememberScrollState(),
    content: @Composable ColumnScope.() -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val isDark = cs.surface.luminance() < 0.5f
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier
            .widthIn(min = 200.dp, max = 300.dp)
            .cropDropdownVerticalPadding(),
        offset = offset,
        scrollState = scrollState,
        shape = JmailTokens.current.sRd24,
        containerColor = if (isDark) cs.surfaceVariant else Color.White,
        tonalElevation = 0.dp,
        shadowElevation = 8.dp,
        border = BorderStroke(
            JmailMenuHairline,
            if (isDark) cs.outlineVariant else cs.outlineVariant.copy(alpha = 0.55f)
        ),
        content = content
    )
}

@Composable
fun JmailDropdownMenuItem(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    selected: Boolean = false,
    destructive: Boolean = false
) {
    val cs = MaterialTheme.colorScheme
    val textColor = if (destructive) cs.error else cs.onSurface
    val iconColor = if (destructive) cs.error else cs.onSurfaceVariant
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = iconColor
            )
            Spacer(modifier = Modifier.width(14.dp))
        }
        Text(
            text = text,
            color = textColor,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun JmailMenuDivider(modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val isDark = cs.surface.luminance() < 0.5f
    HorizontalDivider(
        modifier = modifier,
        thickness = JmailMenuHairline,
        color = if (isDark) cs.outlineVariant else cs.outlineVariant.copy(alpha = 0.85f)
    )
}

@Composable
fun JmailSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val tk = JmailTokens.current
    SnackbarHost(
        hostState = hostState,
        modifier = modifier.fillMaxWidth()
    ) { data ->
        val actionLabel = data.visuals.actionLabel
        val hasAction = !actionLabel.isNullOrBlank()
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = tk.mgSnackH, top = tk.mgSnackTop, end = tk.mgSnackH, bottom = tk.mgSnackBottom)
                .defaultMinSize(minHeight = 48.dp),
            shape = JmailTokens.current.sRd12,
            color = MaterialTheme.colorScheme.inverseSurface,
            contentColor = MaterialTheme.colorScheme.inverseOnSurface,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = if (hasAction) 4.dp else 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = data.visuals.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.inverseOnSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 12.dp)
                )
                if (!actionLabel.isNullOrBlank()) {
                    TextButton(
                        onClick = { data.performAction() },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.inversePrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = actionLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun JmailCompactBottomBar(
    isAllMails: Boolean,
    unreadCount: Int,
    onSelectAllMails: () -> Unit,
    onSelectMailboxes: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .defaultMinSize(minHeight = 50.dp)
                    .selectableGroup(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CompactBottomBarItem(
                    label = "全部邮件",
                    icon = Icons.Default.Inbox,
                    selected = isAllMails,
                    badgeCount = unreadCount,
                    onClick = onSelectAllMails,
                    modifier = Modifier.weight(1f)
                )
                CompactBottomBarItem(
                    label = "邮箱列表",
                    icon = Icons.Default.AlternateEmail,
                    selected = !isAllMails,
                    badgeCount = 0,
                    onClick = onSelectMailboxes,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun CompactBottomBarItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    badgeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val indicatorColor = if (selected) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        Color.Transparent
    }
    val iconTint = if (selected) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val labelColor = if (selected) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Column(
        modifier = modifier
            .defaultMinSize(minHeight = 50.dp)
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.Tab
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(width = 52.dp, height = 24.dp)
                .background(color = indicatorColor, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            BadgedBox(
                badge = {
                    if (badgeCount > 0) {
                        Badge(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        ) {
                            Text(
                                text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                                fontSize = 9.sp,
                                lineHeight = 10.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            lineHeight = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = labelColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}
