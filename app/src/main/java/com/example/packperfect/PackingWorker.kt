package com.example.packperfect
import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.packperfect.data.PackPerfectDatabase
import androidx.work.workDataOf

class PackingWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val database = PackPerfectDatabase.getDatabase(applicationContext)
        val tripId = inputData.getInt("tripId", -1)

        if (tripId == -1) {
            return Result.failure()
        }

        val items = database.packingItemDao().getPackingItems(tripId)
        val unpackedItems = items.count { !it.isPacked }

        Log.d("PackingWorker", "Unpacked items: $unpackedItems")

        return Result.success(
            workDataOf("unpackedItems" to unpackedItems)
        )
    }

}