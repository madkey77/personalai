package com.personalai.core.performance

import android.content.Context
import android.os.BatteryManager
import android.os.Debug
import android.os.SystemClock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import timber.log.Timber
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Performance monitoring utility for tracking app performance metrics
 * and battery optimization.
 */
@Singleton
class PerformanceMonitor @Inject constructor(
    private val context: Context
) {

    private val _performanceMetrics = MutableStateFlow(PerformanceMetrics())
    val performanceMetrics: StateFlow<PerformanceMetrics> = _performanceMetrics.asStateFlow()

    private val operationTimings = ConcurrentHashMap<String, Long>()
    private val memorySnapshots = mutableListOf<MemorySnapshot>()
    private val batterySnapshots = mutableListOf<BatterySnapshot>()

    private var isMonitoring = false

    /**
     * Start performance monitoring.
     */
    fun startMonitoring() {
        if (isMonitoring) return

        isMonitoring = true
        Timber.d("Performance monitoring started")

        // Initial snapshots
        takeMemorySnapshot("monitoring_start")
        takeBatterySnapshot("monitoring_start")
    }

    /**
     * Stop performance monitoring.
     */
    fun stopMonitoring() {
        if (!isMonitoring) return

        isMonitoring = false
        Timber.d("Performance monitoring stopped")

        // Final snapshots
        takeMemorySnapshot("monitoring_stop")
        takeBatterySnapshot("monitoring_stop")

        // Generate summary
        generatePerformanceSummary()
    }

    /**
     * Start timing an operation.
     */
    fun startOperation(operationName: String) {
        operationTimings[operationName] = SystemClock.elapsedRealtime()
        Timber.v("Started operation: $operationName")
    }

    /**
     * End timing an operation and log the duration.
     */
    fun endOperation(operationName: String): Long {
        val startTime = operationTimings.remove(operationName)
        if (startTime == null) {
            Timber.w("No start time found for operation: $operationName")
            return 0L
        }

        val duration = SystemClock.elapsedRealtime() - startTime
        Timber.d("Operation '$operationName' took ${duration}ms")

        // Update metrics
        updateOperationMetrics(operationName, duration)

        return duration
    }

    /**
     * Take a memory snapshot for analysis.
     */
    fun takeMemorySnapshot(tag: String) {
        val runtime = Runtime.getRuntime()
        val nativeHeap = Debug.getNativeHeapSize()
        val nativeAllocated = Debug.getNativeHeapAllocatedSize()
        val nativeFree = Debug.getNativeHeapFreeSize()

        val snapshot = MemorySnapshot(
            tag = tag,
            timestamp = System.currentTimeMillis(),
            totalMemory = runtime.totalMemory(),
            freeMemory = runtime.freeMemory(),
            usedMemory = runtime.totalMemory() - runtime.freeMemory(),
            maxMemory = runtime.maxMemory(),
            nativeHeapSize = nativeHeap,
            nativeHeapAllocated = nativeAllocated,
            nativeHeapFree = nativeFree
        )

        memorySnapshots.add(snapshot)
        Timber.v("Memory snapshot taken: $tag - Used: ${snapshot.usedMemory / 1024 / 1024}MB")
    }

    /**
     * Take a battery snapshot for analysis.
     */
    fun takeBatterySnapshot(tag: String) {
        val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager

        val snapshot = BatterySnapshot(
            tag = tag,
            timestamp = System.currentTimeMillis(),
            batteryLevel = batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: -1,
            isCharging = batteryManager?.isCharging ?: false,
            batteryHealth = batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_STATUS) ?: -1,
            temperature = batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW) ?: -1
        )

        batterySnapshots.add(snapshot)
        Timber.v("Battery snapshot taken: $tag - Level: ${snapshot.batteryLevel}%")
    }

    /**
     * Log current memory usage.
     */
    fun logCurrentMemoryUsage(tag: String = "memory_check") {
        takeMemorySnapshot(tag)
        val latest = memorySnapshots.lastOrNull()
        if (latest != null) {
            val usedMB = latest.usedMemory / 1024 / 1024
            val maxMB = latest.maxMemory / 1024 / 1024
            val usagePercent = (latest.usedMemory * 100 / latest.maxMemory)

            Timber.i("Memory usage: ${usedMB}MB / ${maxMB}MB (${usagePercent}%)")

            if (usagePercent > 80) {
                Timber.w("High memory usage detected: ${usagePercent}%")
            }
        }
    }

    /**
     * Check if the device is in battery saving mode.
     */
    fun isBatterySavingMode(): Boolean {
        val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        return batteryManager?.isCharging == false && getCurrentBatteryLevel() < 20
    }

    /**
     * Get current battery level.
     */
    fun getCurrentBatteryLevel(): Int {
        val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        return batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: -1
    }

    /**
     * Get performance recommendations based on current state.
     */
    fun getPerformanceRecommendations(): List<PerformanceRecommendation> {
        val recommendations = mutableListOf<PerformanceRecommendation>()

        // Memory recommendations
        val latestMemory = memorySnapshots.lastOrNull()
        if (latestMemory != null) {
            val usagePercent = (latestMemory.usedMemory * 100 / latestMemory.maxMemory)
            if (usagePercent > 80) {
                recommendations.add(
                    PerformanceRecommendation.MemoryOptimization(
                        "High memory usage (${usagePercent}%). Consider reducing audio buffer size or clearing old data."
                    )
                )
            }
        }

        // Battery recommendations
        val batteryLevel = getCurrentBatteryLevel()
        if (batteryLevel < 20 && !isBatterySavingMode()) {
            recommendations.add(
                PerformanceRecommendation.BatteryOptimization(
                    "Low battery (${batteryLevel}%). Consider reducing recording quality or sync frequency."
                )
            )
        }

        // Operation performance recommendations
        val metrics = _performanceMetrics.value
        if (metrics.averageOperationTime > 1000) {
            recommendations.add(
                PerformanceRecommendation.PerformanceOptimization(
                    "Some operations are taking longer than expected. Consider optimizing database queries."
                )
            )
        }

        return recommendations
    }

    private fun updateOperationMetrics(operationName: String, duration: Long) {
        val current = _performanceMetrics.value
        val newMetrics = current.copy(
            totalOperations = current.totalOperations + 1,
            totalOperationTime = current.totalOperationTime + duration,
            averageOperationTime = (current.totalOperationTime + duration) / (current.totalOperations + 1),
            slowestOperation = if (duration > current.slowestOperationTime) {
                operationName to duration
            } else {
                current.slowestOperation
            },
            slowestOperationTime = maxOf(duration, current.slowestOperationTime)
        )

        _performanceMetrics.value = newMetrics
    }

    private fun generatePerformanceSummary() {
        val metrics = _performanceMetrics.value

        Timber.i("""
            Performance Summary:
            - Total operations: ${metrics.totalOperations}
            - Average operation time: ${metrics.averageOperationTime}ms
            - Slowest operation: ${metrics.slowestOperation.first} (${metrics.slowestOperation.second}ms)
            - Memory snapshots: ${memorySnapshots.size}
            - Battery snapshots: ${batterySnapshots.size}
        """.trimIndent())

        // Log memory trends
        if (memorySnapshots.size > 1) {
            val first = memorySnapshots.first()
            val last = memorySnapshots.last()
            val memoryIncrease = last.usedMemory - first.usedMemory
            Timber.i("Memory usage change: ${memoryIncrease / 1024 / 1024}MB")
        }
    }
}

data class PerformanceMetrics(
    val totalOperations: Long = 0,
    val totalOperationTime: Long = 0,
    val averageOperationTime: Long = 0,
    val slowestOperation: Pair<String, Long> = "" to 0L,
    val slowestOperationTime: Long = 0
)

data class MemorySnapshot(
    val tag: String,
    val timestamp: Long,
    val totalMemory: Long,
    val freeMemory: Long,
    val usedMemory: Long,
    val maxMemory: Long,
    val nativeHeapSize: Long,
    val nativeHeapAllocated: Long,
    val nativeHeapFree: Long
)

data class BatterySnapshot(
    val tag: String,
    val timestamp: Long,
    val batteryLevel: Int,
    val isCharging: Boolean,
    val batteryHealth: Int,
    val temperature: Int
)

sealed class PerformanceRecommendation {
    data class MemoryOptimization(val message: String) : PerformanceRecommendation()
    data class BatteryOptimization(val message: String) : PerformanceRecommendation()
    data class PerformanceOptimization(val message: String) : PerformanceRecommendation()
}