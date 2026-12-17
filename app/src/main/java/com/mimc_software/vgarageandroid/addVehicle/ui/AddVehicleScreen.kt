package com.mimc_software.vgarageandroid.addVehicle.ui

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.mimc_software.vgarageandroid.R
import com.mimc_software.vgarageandroid.ui.theme.customComponents.CustomOutlinedTextField
import com.mimc_software.vgarageandroid.ui.theme.customComponents.DatePickerFieldToModal
import androidx.core.net.toUri
import com.mimc_software.vgarageandroid.ui.theme.customComponents.galleryLauncher
import java.io.IOException

@Composable
fun AddVehicle(
    addVehicleViewModel: AddVehicleViewModel,
    onBack: () -> Unit,
    onSaved: (Int) -> Unit
) {
    val state by addVehicleViewModel.uiState.collectAsState()
    val formStatus by addVehicleViewModel.formStatus.collectAsState()
    val isEditing = addVehicleViewModel.isEditing

    LaunchedEffect(formStatus) {
        val saved = formStatus as? AddVehicleUiState.Saved
        if (saved != null) onSaved(saved.messageRes)
    }

    Column(Modifier.fillMaxSize()) {
        AppBar(isEditing, onBack)
        Box(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
                )
        ) {
            when (val status = formStatus) {
                AddVehicleUiState.Loading, is AddVehicleUiState.Saved -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is AddVehicleUiState.Unavailable -> {
                    Text(
                        text = stringResource(status.messageRes),
                        modifier = Modifier.padding(20.dp),
                        color = MaterialTheme.colorScheme.error
                    )
                }
                is AddVehicleUiState.Ready, AddVehicleUiState.Saving -> {
                    Body(
                        addVehicleViewModel = addVehicleViewModel,
                        state = state,
                        saving = status == AddVehicleUiState.Saving,
                        saveErrorRes = (status as? AddVehicleUiState.Ready)?.saveErrorRes
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppBar(isEditing: Boolean, onBack: () -> Unit) {
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = colorResource(R.color.appColor),
            titleContentColor = colorResource(R.color.textWhite)
        ),
        title = {
            val titleRes = if (isEditing) R.string.vehicle_edit_title else R.string.vehicle_create_title
            Text(stringResource(titleRes))
        },
        navigationIcon = {
            IconButton(
                onClick = onBack,
                colors = IconButtonColors(
                    containerColor = Color.Transparent,
                    contentColor = colorResource(R.color.textWhite),
                    disabledContainerColor = Color.Transparent,
                    disabledContentColor = colorResource(R.color.textWhite)
                )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Default.ArrowBack,
                    contentDescription = stringResource(R.string.action_back)
                )
            }
        }
    )
}

@Composable
private fun Body(
    addVehicleViewModel: AddVehicleViewModel,
    state: AddVehicleDataUiState,
    saving: Boolean,
    @StringRes saveErrorRes: Int?
) {
    val imagePicker = galleryLauncher { uri ->
        addVehicleViewModel._onVehicleImageChange(uri.toString())
    }
    val pickImage = {
        imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            LoadImageVehicle(
                imageUriString = state.vehicleImage,
                modifier = Modifier.size(120.dp),
                onPickImage = pickImage
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ElevatedButton(
                    onClick = {
                        if (state.vehicleImage == null) {
                            pickImage()
                        } else {
                            addVehicleViewModel._onVehicleImageChange(null)
                        }
                    },
                    Modifier.fillMaxWidth(0.6f),
                    colors = ButtonColors(
                        containerColor = colorResource(R.color.white),
                        contentColor = colorResource(R.color.appColor),
                        disabledContainerColor = Color.Transparent,
                        disabledContentColor = Color.Transparent
                    )
                ) {
                    val actionRes = if (state.vehicleImage == null) {
                        R.string.vehicle_photo_add_action
                    } else {
                        R.string.vehicle_photo_remove_action
                    }
                    Text(stringResource(actionRes))
                }

                CameraButton(addVehicleViewModel)
            }
        }

        HorizontalDivider(Modifier, DividerDefaults.Thickness, colorResource(R.color.appColor))

        AddVehicleForm(addVehicleViewModel, state, saving, saveErrorRes)
    }
}

@Composable
private fun LoadImageVehicle(
    imageUriString: String?,
    modifier: Modifier = Modifier,
    onPickImage: () -> Unit,
    size: Dp = 100.dp,
    borderColor: Color = colorResource(R.color.appColor),
    borderWidth: Dp = 3.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(borderWidth, borderColor, CircleShape)
            .clickable(onClick = onPickImage),
        contentAlignment = Alignment.Center
    ) {
        if (!imageUriString.isNullOrEmpty()) {
            val context = LocalContext.current
            val bitmap = remember(imageUriString) {
                try {
                    context.contentResolver.openInputStream(imageUriString.toUri())?.use { input ->
                        BitmapFactory.decodeStream(input)
                    }
                } catch (_: IOException) {
                    null
                } catch (_: SecurityException) {
                    null
                }
            }

            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = stringResource(R.string.vehicle_photo_description),
                    modifier = Modifier.size(size),
                    contentScale = ContentScale.Crop
                )
            } else {
                // fallback si no se pudo decodificar
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.add_photo_alternate_24px),
                    contentDescription = stringResource(R.string.camera_description),
                    modifier = Modifier.size(size),
                    tint = colorResource(R.color.appColor)
                )
            }
        } else {
            // fallback si no hay imagen
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.add_photo_alternate_24px),
                contentDescription = stringResource(R.string.camera_description),
                modifier = Modifier.size(size),
                tint = colorResource(R.color.appColor)
            )
        }
    }
}

@Composable
private fun AddVehicleForm(
    addVehicleViewModel: AddVehicleViewModel,
    state: AddVehicleDataUiState,
    saving: Boolean,
    @StringRes saveErrorRes: Int?
) {
    var vehicleNameFieldIsTouched by rememberSaveable { mutableStateOf(false) }
    var vehicleModelFieldIsTouched by rememberSaveable { mutableStateOf(false) }
    OutlinedTextField(
        value = state.vehicleName,
        onValueChange = { addVehicleViewModel._onVehicleNameChange(it) },
        label = { Text(stringResource(R.string.vehicle_brand_label)) },
        leadingIcon = {
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.directions_car_24px),
                contentDescription = stringResource(R.string.vehicle_icon_description)
            )
        },
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { focusState ->
                if (focusState.isFocused) {
                    vehicleNameFieldIsTouched = true
                }
            },
        singleLine = true,
        colors = CustomOutlinedTextField.outlinedTextFieldColorsForm(),
        isError = addVehicleViewModel.vehicleNameHasError && vehicleNameFieldIsTouched,
        supportingText = {
            if (addVehicleViewModel.vehicleNameHasError && vehicleNameFieldIsTouched) {
                Text(
                    text = stringResource(R.string.vehicle_name_required),
                    color = Color.Red
                )
            }
        }
    )

    OutlinedTextField(
        value = state.vehicleBrand,
        onValueChange = { addVehicleViewModel._onVehicleBrandChange(it) },
        label = { Text(stringResource(R.string.vehicle_model_label)) },
        leadingIcon = {
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.car_tag_24px),
                contentDescription = stringResource(R.string.vehicle_icon_description)
            )
        },
        modifier = Modifier.fillMaxWidth()
            .onFocusChanged { focusState ->
                if (focusState.isFocused) {
                    vehicleModelFieldIsTouched = true
                }
            },
        singleLine = true,
        colors = CustomOutlinedTextField.outlinedTextFieldColorsForm(),
        isError = addVehicleViewModel.vehicleModelHasError && vehicleModelFieldIsTouched,
        supportingText = {
            if (addVehicleViewModel.vehicleModelHasError && vehicleModelFieldIsTouched) {
                Text(
                    text = stringResource(R.string.vehicle_model_required),
                    color = Color.Red
                )
            }
        }
    )

    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        DatePickerFieldToModal(
            modifier = Modifier.weight(1f),
            value = state.vehicleYear,
            onValueChange = { addVehicleViewModel._onVehicleYearChange(it) },
            label = stringResource(R.string.vehicle_year_label),
            hasError = addVehicleViewModel.vehicleYearHasError
        )

        DatePickerFieldToModal(
            modifier = Modifier.weight(1f),
            value = state.vehicleRevision,
            onValueChange = { addVehicleViewModel._onVehicleRevisionChange(it) },
            label = stringResource(R.string.vehicle_inspection_label),
            hasError = addVehicleViewModel.vehicleRevisionHasError
        )
    }

    OutlinedTextField(
        value = state.vehicleOthers,
        onValueChange = { addVehicleViewModel._onVehicleOthersChange(it) },
        label = { Text(stringResource(R.string.field_notes)) },
        modifier = Modifier.fillMaxWidth(),
        minLines = 3,
        colors = CustomOutlinedTextField.outlinedTextFieldColorsForm(),
    )

    if (saveErrorRes != null) {
        Text(stringResource(saveErrorRes), color = MaterialTheme.colorScheme.error)
    }

    FilledTonalButton(
        onClick = addVehicleViewModel::onSave,
        Modifier.fillMaxWidth(),
        enabled = !saving && addVehicleViewModel.validateForm(),
        colors = ButtonColors(
            containerColor = colorResource(R.color.appColor),
            contentColor = colorResource(R.color.white),
            disabledContainerColor = Color.Transparent,
            disabledContentColor = Color.Transparent
        )
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.save_24px),
                contentDescription = null
            )
            Text(
                when {
                    saving -> stringResource(R.string.action_saving)
                    addVehicleViewModel.isEditing -> stringResource(R.string.action_save_changes)
                    else -> stringResource(R.string.vehicle_add_action)
                }
            )
        }
    }
}

@Composable
fun CameraButton(addVehicleViewModel: AddVehicleViewModel) {
    val context = LocalContext.current

    val permissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            addVehicleViewModel.onCameraOpen()
        } else {
            Toast.makeText(context, R.string.camera_permission_denied, Toast.LENGTH_SHORT).show()
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        bitmap?.let {
            addVehicleViewModel.onPhotoCaptured(saveBitmapToGallery(context, it))
        }
    }

    LaunchedEffect(Unit) {
        addVehicleViewModel.uiCameraEvent.collect { event ->
            when (event) {
                is AddVehicleUiCameraEvent.OpenCamera -> {
                    cameraLauncher.launch(null)
                }
            }
        }
    }

    FilledTonalButton(
        onClick = {
            when {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED -> {
                    addVehicleViewModel.onCameraOpen()
                }

                else -> {
                    permissionsLauncher.launch(Manifest.permission.CAMERA)
                }
            }
        },
        Modifier.fillMaxWidth(0.6f),
        colors = ButtonColors(
            containerColor = colorResource(R.color.appColor),
            contentColor = colorResource(R.color.white),
            disabledContainerColor = Color.Transparent,
            disabledContentColor = Color.Transparent
        )
    ) {
        Icon(
            imageVector = ImageVector.vectorResource(R.drawable.photo_camera_24px),
            contentDescription = stringResource(R.string.camera_open_action)
        )
    }
}

fun saveBitmapToGallery(
    context: Context,
    bitmap: Bitmap
): Uri {
    val contentValues = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, "vehicle_${System.currentTimeMillis()}.jpg")
        put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
        put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/vGarage")
        put(MediaStore.Images.Media.IS_PENDING, 1)
    }
    val resolver = context.contentResolver
    val collection = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
    val imageUri = resolver.insert(collection, contentValues)

    if (imageUri != null) {
        resolver.openOutputStream(imageUri)?.use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out)
        }
        contentValues.clear()
        contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
        resolver.update(imageUri, contentValues, null, null)
    }
    return imageUri!!
}
