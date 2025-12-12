package com.example.uni_mdp

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GoldRateWidget : AppWidgetProvider() {
    
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }
    
    private fun updateAppWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        scope.launch {
            val views = RemoteViews(context.packageName, R.layout.gold_rate_widget)
            
            // First, try to get from database (cached value)
            val cachedRate = withContext(Dispatchers.IO) {
                try {
                    GoldRateRepository.getLatestGoldRate()
                } catch (e: Exception) {
                    e.printStackTrace()
                    null
                }
            }
            
            if (cachedRate != null) {
                views.setTextViewText(R.id.widget_gold_rate, String.format("%.2f ₽", cachedRate.rate))
                views.setTextViewText(R.id.widget_title, "Курс золота")
                appWidgetManager.updateAppWidget(appWidgetId, views)
            } else {
                views.setTextViewText(R.id.widget_gold_rate, "...")
                views.setTextViewText(R.id.widget_title, "Загрузка")
                appWidgetManager.updateAppWidget(appWidgetId, views)
            }
            
            // Try to fetch new rate
            val goldRate = withContext(Dispatchers.IO) {
                try {
                    GoldRateRepository.fetchAndSaveGoldRate()
                } catch (e: Exception) {
                    e.printStackTrace()
                    null
                }
            }
            
            if (goldRate != null) {
                views.setTextViewText(R.id.widget_gold_rate, String.format("%.2f ₽", goldRate))
                views.setTextViewText(R.id.widget_title, "Курс золота")
            } else if (cachedRate == null) {
                // No cached and no new data
                views.setTextViewText(R.id.widget_gold_rate, "Ошибка")
                views.setTextViewText(R.id.widget_title, "")
            }
            
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
