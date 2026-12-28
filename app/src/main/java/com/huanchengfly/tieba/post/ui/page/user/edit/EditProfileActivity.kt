package com.huanchengfly.tieba.post.ui.page.user.edit

import com.huanchengfly.tieba.post.ui.theme.flow.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Icon
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.github.panpf.sketch.compose.AsyncImage
import com.eygraber.compose.placeholder.material.placeholder
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.BaseComposeActivity
import com.huanchengfly.tieba.post.arch.collectIn
import com.huanchengfly.tieba.post.arch.collectPartialAsState
import com.huanchengfly.tieba.post.toastShort
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.common.theme.utils.ThemeUtils
import com.huanchengfly.tieba.post.ui.widgets.compose.ActionItem
import com.huanchengfly.tieba.post.ui.widgets.compose.BackNavigationIcon
import com.huanchengfly.tieba.post.ui.widgets.compose.BaseTextField
import com.huanchengfly.tieba.post.ui.widgets.compose.CounterTextField
import com.huanchengfly.tieba.post.ui.widgets.compose.Dialog
import com.huanchengfly.tieba.post.ui.widgets.compose.DialogNegativeButton
import com.huanchengfly.tieba.post.ui.widgets.compose.TitleCentredToolbar
import com.huanchengfly.tieba.post.ui.widgets.compose.picker.ListSinglePicker
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberDialogState
import com.huanchengfly.tieba.post.utils.AccountUtil
import com.huanchengfly.tieba.post.utils.ColorUtils
import com.huanchengfly.tieba.post.utils.PermissionUtils
import com.huanchengfly.tieba.post.utils.PickMediasRequest
import com.huanchengfly.tieba.post.utils.StringUtil
import com.huanchengfly.tieba.post.utils.registerPickMediasLauncher
import com.huanchengfly.tieba.post.utils.requestPermission
import com.huanchengfly.tieba.post.utils.shouldUsePhotoPicker
import com.yalantis.ucrop.UCrop
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onEach
import java.io.File

@AndroidEntryPoint
class EditProfileActivity : BaseComposeActivity() {
    private val uCropLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (it.resultCode == Activity.RESULT_OK) {
                viewModel.send(EditProfileIntent.UploadPortrait(File(cacheDir, "cropped_portrait")))
            } else if (it.resultCode == UCrop.RESULT_ERROR) {
                val cropError = UCrop.getError(it.data!!)
                cropError!!.printStackTrace()
            }
        }

    private val pickMediasLauncher =
        registerPickMediasLauncher { (_, uris) ->
            if (uris.isNotEmpty()) {
                val sourceUri = uris[0]
                Glide.with(this)
                    .asFile()
                    .load(sourceUri)
                    .into(object : CustomTarget<File>() {
                        override fun onLoadCleared(placeholder: Drawable?) {}

                        override fun onResourceReady(
                            resource: File,
                            transition: Transition<in File>?
                        ) {
                            val sourceFileUri = Uri.fromFile(resource)
                            val destUri = Uri.fromFile(File(cacheDir, "cropped_portrait"))
                            val intent = UCrop.of(sourceFileUri, destUri)
                                .withAspectRatio(1f, 1f)
                                .withOptions(UCrop.Options().apply {
                                    setShowCropFrame(true)
                                    setShowCropGrid(true)
                                    setToolbarColor(
                                        ThemeUtils.getColorByAttr(
                                            this@EditProfileActivity,
                                            R.attr.colorPrimary
                                        )
                                    )
                                    setToolbarWidgetColor(
                                        ThemeUtils.getColorByAttr(
                                            this@EditProfileActivity,
                                            R.attr.colorTextOnPrimary
                                        )
                                    )
                                    setActiveControlsWidgetColor(
                                        ThemeUtils.getColorByAttr(
                                            this@EditProfileActivity,
                                            R.attr.colorAccent
                                        )
                                    )
                                    setLogoColor(
                                        ThemeUtils.getColorByAttr(
                                            this@EditProfileActivity,
                                            R.attr.colorPrimary
                                        )
                                    )
                                    setCompressionFormat(Bitmap.CompressFormat.JPEG)
                                }
                                )
                                .getIntent(this@EditProfileActivity)
                            uCropLauncher.launch(intent)
                        }
                    })
            }
            }

    private val viewModel: EditProfileViewModel by viewModels()

    private val intents by lazy {
        merge(
            flowOf(EditProfileIntent.Init(AccountUtil.getUid() ?: "0"))
        )
    }
    private val handler = Handler(Looper.getMainLooper())
    @Composable
    override fun Content() {
        PageEditProfile(viewModel, onBackPressed = { onBackPressedDispatcher.onBackPressed() })
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handler.post {
            intents.onEach(viewModel::send).launchIn(lifecycleScope)
        }
        viewModel.uiEventFlow
            .filterIsInstance<EditProfileEvent>()
            .collectIn(this) { handleEvent(it) }
    }

    private fun handleEvent(event: EditProfileEvent) {
        when (event) {
            is EditProfileEvent.Init.Fail -> {
                toastShort(event.toast)
            }

            is EditProfileEvent.Submit.Result -> {
                if (event.success) {
                    if (event.changed) toastShort(R.string.toast_success)
                    finish()
                } else {
                    toastShort(event.message)
                }
            }

            EditProfileEvent.UploadPortrait.Pick -> {
                if (shouldUsePhotoPicker()) {
                    pickMediasLauncher.launch(PickMediasRequest(mediaType = PickMediasRequest.ImageOnly))
                } else {
                    requestPermission {
                        permissions = if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                            listOf(
                                PermissionUtils.READ_EXTERNAL_STORAGE,
                                PermissionUtils.WRITE_EXTERNAL_STORAGE
                            )
                        } else if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                            listOf(
                                PermissionUtils.READ_EXTERNAL_STORAGE
                            )
                        } else {
                            listOf(PermissionUtils.READ_MEDIA_IMAGES)
                        }
                        description = context.getString(R.string.tip_permission_storage)
                        onGranted = {
                            pickMediasLauncher.launch(PickMediasRequest(mediaType = PickMediasRequest.ImageOnly))
                        }
                        onDenied = {
                            toastShort(R.string.toast_no_permission_upload_portrait)
                        }
                    }
                }
            }

            is EditProfileEvent.UploadPortrait.Fail -> toastShort(event.error)
            is EditProfileEvent.UploadPortrait.Success -> toastShort(event.message)
        }
    }
}

@Composable
fun EditProfileCard(
    portrait: String,
    name: String,
    nickName: String,
    sex: Int,
    intro: String,
    //birthdayShowStatus: Boolean,
    //birthdayTime: Long,
    loading: Boolean,
    onNickNameChange: ((String) -> Unit)? = null,
    onIntroChange: ((String) -> Unit)? = null,
    onUploadPortrait: (() -> Unit)? = null,
    onModifySex: (() -> Unit)? = null,
    color: Color = ExtendedTheme.colors.background,
) {
    val context = LocalContext.current
    val glass = LocalFlowDesign.current == FlowDesign.Glass
    val palette = androidx.compose.material3.MaterialTheme.colorScheme
    val type = androidx.compose.material3.MaterialTheme.typography
    val sexLabel = stringResource(when (sex) {
        1 -> R.string.profile_sex_male
        2 -> R.string.profile_sex_female
        else -> R.string.profile_sex_unset
    })
    val shimmer = Modifier.placeholder(visible = loading, color = palette.onSurface.copy(alpha = 0.08f))
    val avatar: @Composable () -> Unit = {
        Box(Modifier.size(if (glass) 88.dp else 80.dp)) {
            AsyncImage(imageUri = StringUtil.getAvatarUrl(portrait), contentDescription = null,
                modifier = Modifier.fillMaxSize().clip(CircleShape).then(shimmer))
            if (!glass) {
                Icon(Icons.Rounded.PhotoCamera, null,
                    Modifier.align(Alignment.BottomEnd).size(32.dp).background(palette.primary, CircleShape)
                        .padding(FlowSpacing.small), tint = palette.onPrimary)
            }
        }
    }
    val nicknameField: @Composable () -> Unit = {
        BaseTextField(value = nickName, onValueChange = { onNickNameChange?.invoke(it) },
            modifier = Modifier.fillMaxWidth().then(shimmer), enabled = !loading,
            singleLine = true, maxLines = 1, textStyle = type.bodyLarge.copy(color = palette.onSurface))
    }
    val bio: @Composable () -> Unit = {
        CounterTextField(value = intro, onValueChange = { onIntroChange?.invoke(it) },
            maxLength = 500, countWhitespace = false, enabled = !loading,
            textStyle = type.bodyLarge.copy(color = palette.onSurface),
            onLengthBeyondRestrict = { context.toastShort(R.string.toast_intro_length_beyond_restrict) },
            placeholder = { Text(stringResource(R.string.tip_no_intro), color = palette.onSurfaceVariant) },
            modifier = Modifier.fillMaxWidth().then(shimmer))
    }
    if (glass) {
        Column(Modifier.fillMaxWidth().background(color), horizontalAlignment = Alignment.CenterHorizontally) {
            Column(Modifier.clip(FlowGlassShapes.item).clickable(enabled = !loading) { onUploadPortrait?.invoke() },
                horizontalAlignment = Alignment.CenterHorizontally) {
                avatar()
                Text(stringResource(R.string.upload_portrait), Modifier.padding(FlowSpacing.postPadding),
                    color = palette.primary, style = type.bodyMedium)
            }
            Column(Modifier.fillMaxWidth().clip(FlowGlassShapes.group).background(ExtendedTheme.colors.card)) {
                GlassProfileRow(R.string.title_username) {
                    Text(name, shimmer, color = palette.onSurfaceVariant, style = type.bodyLarge)
                }
                GlassProfileRow(R.string.title_nickname) { nicknameField() }
                GlassProfileRow(R.string.profile_sex, last = true,
                    modifier = Modifier.clickable(enabled = !loading) { onModifySex?.invoke() }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(sexLabel, Modifier.weight(1f).then(shimmer), color = palette.primary, style = type.bodyLarge)
                        Icon(ImageVector.vectorResource(R.drawable.ic_round_chevron_right), null, tint = palette.onSurfaceVariant)
                    }
                }
            }
            Text(stringResource(R.string.title_intro), Modifier.align(Alignment.Start)
                .padding(horizontal = FlowSpacing.gutter, vertical = FlowSpacing.medium),
                style = type.labelLarge, color = palette.onSurfaceVariant)
            Box(Modifier.fillMaxWidth().clip(FlowGlassShapes.group).background(ExtendedTheme.colors.card)
                .padding(FlowSpacing.gutter)) { bio() }
        }
    } else {
        Column(Modifier.fillMaxWidth().background(color), verticalArrangement = Arrangement.spacedBy(FlowSpacing.postPadding)) {
            Row(Modifier.fillMaxWidth().clip(FlowShapes.panel).background(palette.primaryContainer)
                .clickable(enabled = !loading) { onUploadPortrait?.invoke() }.padding(FlowSpacing.gutter),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(FlowSpacing.gutter)) {
                avatar()
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.title_username), style = type.labelMedium, color = palette.onPrimaryContainer)
                    Text(name, shimmer, style = type.titleLarge, color = palette.onPrimaryContainer)
                    Text(stringResource(R.string.upload_portrait), style = type.labelLarge, color = palette.onPrimaryContainer)
                }
            }
            PixelProfileField(R.string.title_nickname) { nicknameField() }
            PixelProfileField(R.string.profile_sex, Modifier.clickable(enabled = !loading) { onModifySex?.invoke() }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(sexLabel, Modifier.weight(1f).then(shimmer), color = palette.onSurface, style = type.bodyLarge)
                    Icon(Icons.Rounded.ArrowDropDown, null, tint = palette.onSurfaceVariant)
                }
            }
            PixelProfileField(R.string.title_intro) { bio() }
        }
    }
}

@Composable
private fun GlassProfileRow(label: Int, modifier: Modifier = Modifier, last: Boolean = false, field: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth().then(modifier).heightIn(min = FlowSpacing.touch)
        .padding(horizontal = FlowSpacing.gutter, vertical = FlowSpacing.medium),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(FlowSpacing.medium)) {
        Text(stringResource(label), Modifier.weight(0.32f), color = ExtendedTheme.colors.text)
        Box(Modifier.weight(0.68f)) { field() }
    }
    if (!last) androidx.compose.material3.HorizontalDivider(Modifier.padding(start = FlowSpacing.gutter),
        color = androidx.compose.material3.MaterialTheme.colorScheme.outlineVariant)
}

@Composable
private fun PixelProfileField(label: Int, modifier: Modifier = Modifier, field: @Composable () -> Unit) {
    val palette = androidx.compose.material3.MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().clip(FlowShapes.item).background(palette.surfaceContainerHigh)
        .then(modifier).padding(FlowSpacing.gutter), verticalArrangement = Arrangement.spacedBy(FlowSpacing.small)) {
        Text(stringResource(label), style = androidx.compose.material3.MaterialTheme.typography.labelLarge, color = palette.primary)
        field()
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun PageEditProfile(
    viewModel: EditProfileViewModel,
    onBackPressed: () -> Unit,
) {
    val isLoading by viewModel.uiState.collectPartialAsState(
        EditProfileState::isLoading,
        initial = false
    )
    if (!isLoading) {
        val uiState by viewModel.uiState.collectAsState()
        var sex by remember { mutableIntStateOf(uiState.sex) }
        val birthdayTime by remember { mutableLongStateOf(uiState.birthdayTime) }
        val birthdayShowStatus by remember { mutableStateOf(uiState.birthdayShowStatus) }
        var intro by remember { mutableStateOf(uiState.intro) }
        var nickName by remember { mutableStateOf(uiState.nickName) }
        Scaffold(
            topBar = {
                TitleCentredToolbar(
                    title = stringResource(id = R.string.title_activity_edit_profile),
                    navigationIcon = { BackNavigationIcon { onBackPressed() } },
                    actions = {
                        ActionItem(
                            icon = if (LocalFlowDesign.current == FlowDesign.Glass) Icons.Rounded.Check
                                else ImageVector.vectorResource(id = R.drawable.ic_round_save_24),
                            contentDescription = stringResource(id = R.string.button_save_profile)
                        ) {
                            if (sex != uiState.sex ||
                                birthdayTime != uiState.birthdayTime ||
                                birthdayShowStatus != uiState.birthdayShowStatus ||
                                intro != uiState.intro ||
                                nickName != uiState.nickName
                            ) {
                                if (nickName.isNotEmpty()) {
                                    viewModel.send(
                                        EditProfileIntent.Submit(
                                            sex,
                                            birthdayTime,
                                            birthdayShowStatus,
                                            intro ?: "",
                                            nickName
                                        )
                                    )
                                }
                            } else {
                                viewModel.send(EditProfileIntent.SubmitWithoutChange)
                            }
                        }
                    }
                )
            },
        ) { contentPadding ->
            Column(
                modifier = Modifier
                    .padding(contentPadding)
                    .padding(horizontal = dimensionResource(id = R.dimen.card_margin))
                    .imePadding()
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState(), flingBehavior = platformFling())
            ) {
                val dialogState = rememberDialogState()
                Dialog(
                    dialogState = dialogState,
                    title = { Text(text = stringResource(id = R.string.title_modify_sex)) },
                    buttons = {
                        DialogNegativeButton(text = stringResource(id = R.string.button_cancel))
                    }
                ) {
                    ListSinglePicker(
                        itemTitles = persistentListOf(
                            stringResource(id = R.string.profile_sex_male),
                            stringResource(id = R.string.profile_sex_female)
                        ),
                        itemValues = persistentListOf(1, 2),
                        selectedPosition = if (sex == 1) 0 else if (sex == 2) 1 else -1,
                        onItemSelected = { _, _, value, _ ->
                            sex = value
                            dismiss()
                        }
                    )
                }
                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.card_margin)))
                EditProfileCard(
                    portrait = uiState.portrait,
                    name = uiState.name,
                    nickName = nickName,
                    sex = sex,
                    intro = intro ?: "",
                    loading = uiState.isLoading,
                    onNickNameChange = { nickName = it },
                    onIntroChange = { intro = it },
                    onUploadPortrait = { viewModel.send(EditProfileIntent.UploadPortraitStart) },
                    onModifySex = { dialogState.show = true }
                )
                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.card_margin)))
            }
        }
    } else {
        Scaffold(
            topBar = {
                TitleCentredToolbar(
                    title = stringResource(id = R.string.title_activity_edit_profile),
                    navigationIcon = { BackNavigationIcon { onBackPressed() } }
                )
            },
        ) { contentPadding ->
            Column(
                modifier = Modifier
                    .padding(contentPadding)
                    .padding(horizontal = dimensionResource(id = R.dimen.card_margin))
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState(), flingBehavior = platformFling())
            ) {
                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.card_margin)))
                EditProfileCard(
                    portrait = "",
                    name = "",
                    nickName = "",
                    sex = 0,
                    intro = "",
                    loading = true
                )
                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.card_margin)))
            }
        }
    }
}

@Preview
@Composable
fun EditProfileCardPreview() {
    EditProfileCard(
        portrait = "",
        name = "test",
        nickName = "test",
        sex = 1,
        intro = "test",
        loading = false,
        color = Color.White
    )
}

@Preview
@Composable
fun EditProfileCardLoadingPreview() {
    EditProfileCard(
        portrait = "",
        name = "",
        nickName = "",
        sex = 0,
        intro = "",
        loading = true,
        color = Color.White
    )
}
