package com.example.lab27

import android.app.Activity
import android.os.Bundle
import com.example.lab27.databinding.ActivityMainBinding
class MainActivity : Activity() {
    private var worker: Thread? = null
    private var count = 0

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.limit.setText("1000000")
        binding.counter.setOnClickListener {
            count++
            binding.clicks.text = "Нажатий: $count"
        }
        binding.calculate.setOnClickListener {
            val n = binding.limit.text.toString().toIntOrNull()
            if (n == null || n !in 2..5000000) {
                binding.limit.error = "Введите число от 2 до 5 000 000"
                return@setOnClickListener
            }
            binding.calculate.isEnabled = false
            binding.limit.isEnabled = false
            binding.result.text = "Идёт расчёт…"
            binding.progress.progress = 0
            worker = Thread { calculate(n) }.also { it.start() }
        }
    }

    private fun calculate(n: Int) {
        var total = 0
        val step = maxOf(1, n / 100)
        for (i in 2..n) {
            if (Thread.currentThread().isInterrupted) return
            var d = 2
            while (d * d <= i && i % d != 0) d++
            if (d * d > i) total++
            if (i % step == 0) {
                val percent = i * 100 / n
                runOnUiThread { binding.progress.progress = percent }
            }
        }
        runOnUiThread {
            binding.result.text = "Простых чисел до $n включительно: $total"
            binding.progress.progress = 100
            binding.calculate.isEnabled = true
            binding.limit.isEnabled = true
        }
    }

    override fun onDestroy() {
        worker?.interrupt()
        super.onDestroy()
    }
}
