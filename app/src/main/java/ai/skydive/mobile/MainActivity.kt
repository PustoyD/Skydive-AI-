package ai.skydive.mobile

import android.app.Activity
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import ai.skydive.mobile.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val projectionRequest = 4102

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.accessibilityButton.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        binding.captureButton.setOnClickListener {
            val manager = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
            startActivityForResult(manager.createScreenCaptureIntent(), projectionRequest)
        }

        binding.stopButton.setOnClickListener {
            stopService(Intent(this, ScreenCaptureService::class.java))
            binding.statusText.text = "Демонстрация остановлена"
        }

        binding.sendTaskButton.setOnClickListener {
            val task = binding.taskInput.text.toString().trim()
            if (task.isBlank()) {
                Toast.makeText(this, "Сначала введи задачу", Toast.LENGTH_SHORT).show()
            } else {
                // На следующем этапе здесь будет защищённое WebSocket-соединение с backend.
                binding.statusText.text = "Задача подготовлена: $task"
                Toast.makeText(this, "Backend ещё не подключён. Это демонстрационный каркас.", Toast.LENGTH_LONG).show()
            }
        }
    }

    @Deprecated("Используется для компактного стартового примера")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == projectionRequest && resultCode == Activity.RESULT_OK && data != null) {
            val serviceIntent = Intent(this, ScreenCaptureService::class.java).apply {
                putExtra(ScreenCaptureService.EXTRA_RESULT_CODE, resultCode)
                putExtra(ScreenCaptureService.EXTRA_DATA, data)
            }
            startForegroundService(serviceIntent)
            binding.statusText.text = "Демонстрация экрана активна"
        } else if (requestCode == projectionRequest) {
            binding.statusText.text = "Разрешение на захват экрана не предоставлено"
        }
    }
}
