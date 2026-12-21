package ai.skydive.mobile

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.graphics.Path
import android.accessibilityservice.GestureDescription

/**
 * Сервис доступности. Пользователь включает его вручную в настройках Android.
 * Не предназначен для скрытого наблюдения или обхода защит приложений.
 */
class SkydiveAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // TODO: передавать ограниченные метаданные UI в локальный планировщик.
        // Не собирать пароли, банковские данные и содержимое защищённых экранов.
    }

    override fun onInterrupt() = Unit

    fun clickNode(node: AccessibilityNodeInfo): Boolean {
        if (!node.isClickable || !node.isEnabled) return false
        return node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
    }

    fun tap(x: Float, y: Float): Boolean {
        val path = Path().apply { moveTo(x, y) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 80))
            .build()
        return dispatchGesture(gesture, null, null)
    }
}
