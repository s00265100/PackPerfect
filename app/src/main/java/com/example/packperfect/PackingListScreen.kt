package com.example.packperfect

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.packperfect.data.PackingItem
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Constraints
import androidx.work.workDataOf
import androidx.work.WorkInfo
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass

@Composable
fun PackingListScreen(
    windowSize: WindowWidthSizeClass,
    tripId: Int,
    packingItems: List<PackingItem>,
    onAddItemClicked: () -> Unit,
    onItemChecked: (PackingItem) -> Unit,
    onDeleteItemClicked: (PackingItem) -> Unit,
    onEditItemClicked: (PackingItem) -> Unit,
    onBackClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isCompact = windowSize == WindowWidthSizeClass.Compact

    var packingResult by remember {
        mutableStateOf("")
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Packing List",
            style = MaterialTheme.typography.headlineLarge
        )

        // display packing items
        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {
            items(
                items = packingItems,
                key = { item -> item.id }
            ) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Checkbox(
                            checked = item.isPacked,
                            onCheckedChange = { checked ->
                                onItemChecked(
                                    item.copy(isPacked = checked)
                                )
                            }
                        )

                        Column {
                            Text(
                                text = item.itemName,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text("Quantity: ${item.quantity}")
                            Text("Category: ${item.category}")

                            // display saved photo
                            item.photoPath?.let { path ->

                                val bitmap = remember(path) {
                                    BitmapFactory.decodeFile(path)
                                }

                                bitmap?.let {
                                    Spacer(modifier = Modifier.height(8.dp))

                                    Image(
                                        bitmap = it.asImageBitmap(),
                                        contentDescription = item.itemName,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(150.dp)
                                    )
                                }
                            }

                            Row {
                                TextButton(
                                    onClick = {
                                        onEditItemClicked(item)
                                    }
                                ) {
                                    Text("Edit")
                                }

                                TextButton(
                                    onClick = {
                                        onDeleteItemClicked(item)
                                    }
                                ) {
                                    Text(
                                        text = "Delete",
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        if (packingResult.isNotEmpty()) {
            Text(packingResult)
        }

        val checkItems: () -> Unit = {
            val constraints = Constraints.Builder()
                .setRequiresBatteryNotLow(true)
                .build()

            val request = OneTimeWorkRequestBuilder<PackingWorker>()
                .setConstraints(constraints)
                .setInputData(workDataOf("tripId" to tripId))
                .build()

            val workManager = WorkManager.getInstance(context)

            workManager.enqueue(request)

            workManager.getWorkInfoByIdLiveData(request.id)
                .observe(lifecycleOwner) { workInfo ->
                    if (workInfo != null) {
                        packingResult = when (workInfo.state) {
                            WorkInfo.State.ENQUEUED -> "Waiting to check items"
                            WorkInfo.State.RUNNING -> "Checking packing list"
                            WorkInfo.State.SUCCEEDED -> {
                                val count = workInfo.outputData
                                    .getInt("unpackedItems", 0)

                                "Unpacked items: $count"
                            }

                            WorkInfo.State.FAILED -> "Packing check failed"
                            WorkInfo.State.BLOCKED -> "Packing check blocked"
                            WorkInfo.State.CANCELLED -> "Packing check cancelled"
                        }
                    }

                }
        }

        if (isCompact) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Button(
                    onClick = checkItems,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Check Unpacked Items")
                }

                Button(
                    onClick = onAddItemClicked,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Add Item")
                }

                OutlinedButton(
                    onClick = onBackClicked,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Back")
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = checkItems,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Check Unpacked Items")
                }

                Button(
                    onClick = onAddItemClicked,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Add Item")
                }

                OutlinedButton(
                    onClick = onBackClicked,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Back")
                }
            }
        }

    }
}