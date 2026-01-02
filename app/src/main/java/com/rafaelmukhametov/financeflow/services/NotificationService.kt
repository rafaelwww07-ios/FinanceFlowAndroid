package com.rafaelmukhametov.financeflow.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.rafaelmukhametov.financeflow.R
import com.rafaelmukhametov.financeflow.util.CurrencyFormatter

object NotificationService {
    private const val CHANNEL_ID = "finance_flow_channel"
    private const val CHANNEL_NAME = "FinanceFlow Notifications"
    
    fun initialize(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifications for budget alerts and reminders"
            }
            
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    fun requestPermission(context: Context) {
        // Permission is automatically granted for notifications on Android
        initialize(context)
    }
    
    fun scheduleBudgetAlert(
        context: Context,
        categoryName: String,
        spent: Double,
        budget: Double,
        period: String,
        currencyCode: String = "USD"
    ) {
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Budget Alert")
            .setContentText(
                "You've spent ${CurrencyFormatter.format(spent, currencyCode)} of " +
                "${CurrencyFormatter.format(budget, currencyCode)} for $categoryName ($period)"
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        
        val notificationManager = NotificationManagerCompat.from(context)
        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
    
    fun scheduleBudgetWarning(
        context: Context,
        categoryName: String,
        percentage: Double
    ) {
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("Budget Warning")
            .setContentText("You've used ${(percentage * 100).toInt()}% of your $categoryName budget")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        
        val notificationManager = NotificationManagerCompat.from(context)
        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
}


