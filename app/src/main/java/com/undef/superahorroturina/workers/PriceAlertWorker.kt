// Tarea en segundo plano que corre una vez por día.
// Busca productos más baratos en otro supermercado y, si encuentra, muestra una notificación.
package com.undef.superahorroturina.workers

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.undef.superahorroturina.MainActivity
import com.undef.superahorroturina.R
import com.undef.superahorroturina.data.network.dto.PriceComparisonItemDto
import com.undef.superahorroturina.data.repository.ApiResult
import com.undef.superahorroturina.data.repository.PriceComparisonRepository
import com.undef.superahorroturina.model.PriceFilters
import com.undef.superahorroturina.util.toTitleCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit

@HiltWorker
class PriceAlertWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted params: WorkerParameters,
    private val repository: PriceComparisonRepository
) : CoroutineWorker(context, params) {

    // Lo que hace la tarea cada vez que se ejecuta.
    override suspend fun doWork(): Result {
        val result = repository.getComparisons(PriceFilters(), offset = 0)
        if (result is ApiResult.Success) {
            val bestDeal = result.data.comparisons.maxByOrNull { it.savingsPct }
            if (bestDeal != null && bestDeal.savingsPct >= MIN_SAVINGS_PCT) showNotification(bestDeal)
        }
        return Result.success()
    }

    private fun showNotification(deal: PriceComparisonItemDto) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Desde Android 8 toda notificación pertenece a un canal.
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID, context.getString(R.string.alert_channel), NotificationManager.IMPORTANCE_DEFAULT
            )
        )

        // Al tocar la notificación se abre la app en la comparativa de precios.
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra(MainActivity.EXTRA_OPEN_PRICES, true)
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val message = context.getString(
            R.string.alert_message, deal.productName, deal.savingsPct, deal.cheapestAt.toTitleCase()
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_klarity_logo)
            .setContentTitle(context.getString(R.string.alert_title))
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        manager.notify(NOTIFICATION_ID, notification)
    }

    companion object {
        private const val WORK_NAME = "price_alert_daily"
        private const val CHANNEL_ID = "price_alerts"
        private const val NOTIFICATION_ID = 1
        private const val MIN_SAVINGS_PCT = 10 // avisa solo si se ahorra al menos este porcentaje

        // Programa la tarea: una vez por día y solo con internet.
        fun start(context: Context) {
            val onlyWithInternet = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
            val request = PeriodicWorkRequestBuilder<PriceAlertWorker>(1, TimeUnit.DAYS)
                .setConstraints(onlyWithInternet)
                .build()
            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, request)
        }

        fun stop(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }
}
