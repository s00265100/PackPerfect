package com.example.packperfect
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.packperfect.data.PackingItem
import androidx.compose.ui.Alignment

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.content.Context
import java.io.File
import java.io.FileOutputStream
@Composable
fun AddItemScreen(
    tripId: Int,
    onSaveItem: (PackingItem) -> Unit,
    onCancelClicked: () -> Unit,
    modifier: Modifier = Modifier,
    existingItem: PackingItem? = null
) {
    var itemName by rememberSaveable {
        mutableStateOf(existingItem?.itemName ?: "")
    }

    var quantity by rememberSaveable {
        mutableStateOf(existingItem?.quantity ?: 1)
    }

    var category by rememberSaveable {
        mutableStateOf(existingItem?.category ?: "")
    }

    var expanded by remember {
        mutableStateOf(false)
    }

    val categories = listOf(
        "Essential",
        "Medium Essential",
        "Non-essential"
    )
    val context = LocalContext.current
    val manager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    val lifecycleOwner = LocalLifecycleOwner.current

    var showCamera by remember {
        mutableStateOf(false)
    }

    var allowed by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    var photo by remember {
        mutableStateOf<Bitmap?>(null)
    }

    var message by remember {
        mutableStateOf("")
    }

    val camera = remember {
        LifecycleCameraController(context)
    }

    val permission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        allowed = granted

        if (!granted) {
            message = "Camera permission denied"
        }
    }
    LaunchedEffect(showCamera, allowed) {
        if (showCamera && allowed) {
            try {
                camera.bindToLifecycle(lifecycleOwner)
            } catch (e: Exception) {
                message = "Camera unavailable"
            }
        }
    }

    DisposableEffect(camera) {
        onDispose {
            camera.unbind()
        }
    }

    var movement by remember {
        mutableStateOf<Float?>(null)
    }

    var light by remember {
        mutableStateOf<Float?>(null)
    }
    DisposableEffect(Unit) {

        val listener = object : SensorEventListener {

            override fun onSensorChanged(event: SensorEvent) {

                when (event.sensor.type) {

                    Sensor.TYPE_ACCELEROMETER -> {
                        movement = event.values[0]
                    }

                    Sensor.TYPE_LIGHT -> {
                        light = event.values[0]
                    }
                }
            }

            override fun onAccuracyChanged(
                sensor: Sensor?,
                accuracy: Int
            ) {}
        }

        manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            ?.let { sensor ->

                manager.registerListener(
                    listener,
                    sensor,
                    SensorManager.SENSOR_DELAY_NORMAL
                )
            }

        manager.getDefaultSensor(Sensor.TYPE_LIGHT)
            ?.let { sensor ->

                manager.registerListener(
                    listener,
                    sensor,
                    SensorManager.SENSOR_DELAY_NORMAL
                )
            }

        onDispose {
            manager.unregisterListener(listener)
        }
    }
      Column(  modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = if (existingItem == null)
                "Add Packing Item"
            else
                "Edit Packing Item",
            style = MaterialTheme.typography.headlineLarge
        )

        OutlinedTextField(
            value = itemName,
            onValueChange = { itemName = it },
            label = { Text("Item Name") },
            modifier = Modifier.fillMaxWidth()
        )

        // quantity selector
        Text("Quantity")

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = { quantity-- },
                enabled = quantity > 1
            ) {
                Text("-")
            }

            Text(
                text = quantity.toString(),
                style = MaterialTheme.typography.titleLarge
            )

            OutlinedButton(
                onClick = { quantity++ },
                enabled = quantity < 20
            ) {
                Text("+")
            }
        }

        // category dropdown
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (category.isEmpty()) "Select Category"
                    else category
                )
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                categories.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            category = option
                            expanded = false
                        }
                    )
                }
            }
        }

        OutlinedButton(
            onClick = {
                showCamera = true

                if (!allowed) {
                    permission.launch(Manifest.permission.CAMERA)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Add Photo")
        }

        if (showCamera && allowed) {

            val movementValue = movement

            val lightValue = light
            Text("Movement: $movementValue m/s²")
            Text("Light: $lightValue lux")

            if (movementValue == null) {
                Text("Movement sensor unavailable")
            } else if (movementValue !in -2f..2f) {
                Text(
                    text = "Keep your phone upright",
                    color = MaterialTheme.colorScheme.error
                )
            } else {
                Text("Phone position is good")
            }

            if (lightValue == null) {
                Text("Light sensor unavailable")
            } else if (lightValue < 50f) {
                Text(
                    text = "Too dark, find better lighting",
                    color = MaterialTheme.colorScheme.error
                )
            } else {
                Text("Lighting is good")
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .clipToBounds()
            ) {
                AndroidView(
                    factory = { context ->
                        PreviewView(context).apply {
                            implementationMode =
                                PreviewView.ImplementationMode.COMPATIBLE

                            controller = camera
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    message = ""

                    camera.takePicture(
                        ContextCompat.getMainExecutor(context),

                        object : ImageCapture.OnImageCapturedCallback() {

                            override fun onCaptureSuccess(
                                image: ImageProxy
                            ) {
                                try {
                                    val bitmap = image.toBitmap()

                                    val rotation =
                                        image.imageInfo.rotationDegrees

                                    val matrix = Matrix().apply {
                                        postRotate(rotation.toFloat())
                                    }

                                    photo = Bitmap.createBitmap(
                                        bitmap,
                                        0,
                                        0,
                                        bitmap.width,
                                        bitmap.height,
                                        matrix,
                                        true
                                    )

                                    message = "Photo captured"

                                } finally {
                                    image.close()
                                }
                            }

                            override fun onError(
                                exception: ImageCaptureException
                            ) {
                                message = "Photo capture failed"
                            }
                        }
                    )
                }
            ) {
                Text("Take Photo")
            }

            photo?.let { bitmap ->
                Spacer(
                    modifier = Modifier.height(24.dp)
                )

                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Captured Photo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                )
            }
        }

        // save new or existing packing item
          // save new or existing packing item
          Button(
              onClick = {
                  var photoPath = existingItem?.photoPath

                  photo?.let { bitmap ->

                      val file = File(
                          context.filesDir,
                          "photo_${System.currentTimeMillis()}.jpg"
                      )

                      FileOutputStream(file).use { output ->
                          bitmap.compress(
                              Bitmap.CompressFormat.JPEG,
                              90,
                              output
                          )
                      }

                      photoPath = file.absolutePath
                  }

                  onSaveItem(
                      PackingItem(
                          id = existingItem?.id ?: 0,
                          tripId = tripId,
                          itemName = itemName.trim(),
                          quantity = quantity,
                          category = category.trim(),
                          isPacked = existingItem?.isPacked ?: false,
                          photoPath = photoPath
                      )
                  )
              },
              enabled = itemName.isNotBlank() &&
                      category.isNotBlank() &&
                      quantity in 1..20,
              modifier = Modifier.fillMaxWidth()
          ) {
              Text(
                  if (existingItem == null) "Save Item"
                  else "Update Item"
              )
          }
          OutlinedButton(
              onClick = onCancelClicked,
              modifier = Modifier.fillMaxWidth()
          ) {
              Text("Cancel")
          }
      }
}