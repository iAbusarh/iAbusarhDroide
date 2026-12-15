
package com.iabusarhdroid.launcher

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import java.io.BufferedReader
import java.io.InputStreamReader
import kotlin.concurrent.thread

class MainActivity : Activity() {

    // KernelSU manager package
    private val managerPackage = "me.weishu.kernelsu"

    private val bg = Color.rgb(8, 13, 24)
    private val panel = Color.rgb(17, 29, 46)
    private val blue = Color.rgb(36, 164, 255)
    private val green = Color.rgb(74, 222, 128)
    private val muted = Color.rgb(157, 176, 199)

    private lateinit var content: LinearLayout
    private lateinit var rootValue: TextView
    private lateinit var susValue: TextView
    private lateinit var modulesBox: LinearLayout
    private lateinit var kernelValue: TextView
    private lateinit var androidValue: TextView
    private lateinit var deviceValue: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scroll = ScrollView(this).apply {
            setBackgroundColor(bg)
            isFillViewport = true
        }

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(22), dp(18), dp(28))
        }

        scroll.addView(content)
        setContentView(scroll)

        buildUi()
        refreshData()
    }

    private fun buildUi() {

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val icon = ImageView(this).apply {
            setImageResource(com.iabusarhdroid.launcher.R.mipmap.ic_launcher)
            scaleType = ImageView.ScaleType.CENTER_CROP
        }

        header.addView(icon, LinearLayout.LayoutParams(dp(66), dp(66)))

        val heading = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, 0, 0)
        }

        heading.addView(text("iAbusarhDroid", 23f, Color.WHITE, true))
        heading.addView(text("ROOT CONTROL CENTER", 11f, blue, true))

        header.addView(
            heading,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        content.addView(header)
        gap(18)

        // Root status

        val rootCard = card()

        rootCard.addView(
            text("حالة صلاحيات الروت", 16f, Color.WHITE, true)
        )

        rootValue = text("جارٍ الفحص…", 25f, green, true)
        rootCard.addView(rootValue)

        rootCard.addView(
            text(
                "يتم التحقق عبر su دون تغيير إعدادات النظام",
                11f,
                muted
            )
        )

        content.addView(rootCard)
        gap(12)

        // KernelSU and SUSFS status

        val statusRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val kCard = card()

        kCard.addView(
            text("KernelSU Next", 14f, Color.WHITE, true)
        )

        kCard.addView(
            text("مدير الروت", 11f, muted)
        )

        val kStatus = text(
            "مرتبط عند الفتح",
            14f,
            green,
            true
        )

        kCard.addView(kStatus)

        val sCard = card()

        sCard.addView(
            text("SUSFS", 14f, Color.WHITE, true)
        )

        sCard.addView(
            text("حالة الدعم", 11f, muted)
        )

        susValue = text(
            "جارٍ الفحص…",
            14f,
            Color.WHITE,
            true
        )

        sCard.addView(susValue)

        statusRow.addView(
            kCard,
            LinearLayout.LayoutParams(0, -2, 1f).apply {
                marginEnd = dp(6)
            }
        )

        statusRow.addView(
            sCard,
            LinearLayout.LayoutParams(0, -2, 1f).apply {
                marginStart = dp(6)
            }
        )

        content.addView(statusRow)
        gap(12)

        // Modules

        val modulesCard = card()

        val titleRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        titleRow.addView(
            text("وحدات الروت", 16f, Color.WHITE, true),
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        val reload = Button(this).apply {
            text = "تحديث"
            isAllCaps = false
            setOnClickListener {
                refreshData()
            }
        }

        titleRow.addView(reload)
        modulesCard.addView(titleRow)

        modulesBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        modulesCard.addView(modulesBox)
        content.addView(modulesCard)
        gap(12)

        // Device information

        val info = card()

        info.addView(
            text("معلومات الجهاز والنواة", 16f, Color.WHITE, true)
        )

        deviceValue = infoLine(
            info,
            "الجهاز",
            "جارٍ القراءة…"
        )

        androidValue = infoLine(
            info,
            "إصدار Android",
            "جارٍ القراءة…"
        )

        kernelValue = infoLine(
            info,
            "النواة",
            "جارٍ القراءة…"
        )

        content.addView(info)
        gap(18)

        // Open KernelSU manager

        val open = Button(this).apply {

            text = "فتح مدير KernelSU الأصلي"

            isAllCaps = false
            textSize = 16f
            setTextColor(Color.WHITE)

            background = rounded(
                0xFF0877C9.toInt(),
                18
            )

            setPadding(
                dp(12),
                dp(14),
                dp(12),
                dp(14)
            )

            setOnClickListener {
                openManager()
            }
        }

        content.addView(
            open,
            LinearLayout.LayoutParams(-1, -2)
        )

        val foot = text(
            "iAbusarhDroid • Realme Note 50",
            10f,
            muted
        )

        foot.gravity = Gravity.CENTER

        content.addView(foot)
        gap(8)
    }

    // Refresh device and root information

    private fun refreshData() {

        rootValue.text = "جارٍ الفحص…"
        susValue.text = "جارٍ الفحص…"

        thread {

            val root = runSu("id")
            val isRoot = root.contains("uid=0")

            val sus = runSu(
                "for p in /sys/fs/susfs /data/adb/susfs4ksu /data/adb/modules/susfs4ksu; do [ -e \"\$p\" ] && echo FOUND:\$p; done"
            )

            val dev =
                runCmd("getprop ro.product.manufacturer") +
                " " +
                runCmd("getprop ro.product.model")

            val android = runCmd(
                "getprop ro.build.version.release"
            )

            val kernel = runCmd("uname -r")

            val modules = if (isRoot) {

                runSu(
                    "for d in /data/adb/modules/*; do " +
                    "[ -d \"\$d\" ] || continue; " +
                    "n=\$(cat \"\$d/module.prop\" 2>/dev/null | sed -n 's/^name=//p' | head -n 1); " +
                    "[ -n \"\$n\" ] || n=\$(basename \"\$d\"); " +
                    "if [ -f \"\$d/disable\" ]; then " +
                    "echo OFF:\$n; " +
                    "else echo ON:\$n; fi; " +
                    "done"
                )

            } else {
                ""
            }

            runOnUiThread {

                rootValue.text =
                    if (isRoot) {
                        "ACTIVE · الروت متاح"
                    } else {
                        "غير متاح أو لم يُمنح الإذن"
                    }

                rootValue.setTextColor(
                    if (isRoot) green else Color.YELLOW
                )

                susValue.text =
                    if (sus.contains("FOUND:")) {
                        "موجود (يلزم تأكيد التحميل)"
                    } else {
                        "لم يُكتشف مسار SUSFS"
                    }

                deviceValue.text =
                    dev.trim().ifBlank { "غير معروف" }

                androidValue.text =
                    android.ifBlank { "غير معروف" }

                kernelValue.text =
                    kernel.ifBlank { "غير متاح" }

                modulesBox.removeAllViews()

                if (!isRoot) {

                    modulesBox.addView(
                        text(
                            "امنح التطبيق صلاحية الروت ثم اضغط تحديث.",
                            12f,
                            muted
                        )
                    )

                } else if (modules.isBlank()) {

                    modulesBox.addView(
                        text(
                            "لم يتم العثور على وحدات أو تعذر قراءتها.",
                            12f,
                            muted
                        )
                    )

                } else {

                    modules.lines()
                        .filter { it.isNotBlank() }
                        .forEach { line ->
                            addModuleRow(line)
                        }
                }
            }
        }
    }

    // Module item

    private fun addModuleRow(line: String) {

        val enabled = line.startsWith("ON:")
        val name = line.substringAfter(':')

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(7), 0, dp(7))
        }

        val label = text(
            name,
            13f,
            Color.WHITE,
            true
        )

        row.addView(
            label,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        val state = text(
            if (enabled) "مفعلة" else "معطلة",
            11f,
            if (enabled) green else Color.YELLOW,
            true
        )

        row.addView(state)

        val toggle = Button(this).apply {

            text = if (enabled) "تعطيل" else "تفعيل"
            isAllCaps = false

            setOnClickListener {

                val path =
                    "/data/adb/modules/" + shellQuote(name)

                val cmd =
                    if (enabled) {
                        "touch $path/disable"
                    } else {
                        "rm -f $path/disable"
                    }

                thread {

                    val result = runSu(cmd)

                    runOnUiThread {

                        Toast.makeText(
                            this@MainActivity,
                            if (result.contains("uid=0") || result.isBlank()) {
                                "تم إرسال الأمر؛ حدّث القائمة"
                            } else {
                                "تعذر تنفيذ العملية"
                            },
                            Toast.LENGTH_SHORT
                        ).show()

                        refreshData()
                    }
                }
            }
        }

        row.addView(toggle)
        modulesBox.addView(row)

        val divider = View(this).apply {
            setBackgroundColor(0xFF29384B.toInt())
        }

        modulesBox.addView(
            divider,
            LinearLayout.LayoutParams(-1, dp(1))
        )
    }

    // Open KernelSU manager

    private fun openManager() {

        val intent =
            packageManager.getLaunchIntentForPackage(
                managerPackage
            )

        if (intent != null) {

            startActivity(intent)

        } else {

            Toast.makeText(
                this,
                "لم يتم العثور على مدير KernelSU. قد يختلف معرّف الحزمة في نسختك.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // Execute root command

    private fun runSu(command: String): String = try {

        runCmd(
            "su -c ${shellQuote(command)}"
        )

    } catch (_: Exception) {
        ""
    }

    // Execute shell command

    private fun runCmd(command: String): String = try {

        val p = Runtime.getRuntime().exec(
            arrayOf("sh", "-c", command)
        )

        val out = BufferedReader(
            InputStreamReader(p.inputStream)
        ).readText()

        p.waitFor()

        out.trim()

    } catch (_: Exception) {
        ""
    }

    // Escape shell arguments

    private fun shellQuote(s: String): String =
        "'" + s.replace("'", "'\\''") + "'"

    // Information row

    private fun infoLine(
        parent: LinearLayout,
        label: String,
        initial: String
    ): TextView {

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(8), 0, dp(8))
        }

        row.addView(
            text(label, 12f, muted),
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        val value = text(
            initial,
            12f,
            Color.WHITE,
            true
        )

        row.addView(value)
        parent.addView(row)

        return value
    }

    // Card design

    private fun card() =
        LinearLayout(this).apply {

            orientation = LinearLayout.VERTICAL

            setPadding(
                dp(15),
                dp(14),
                dp(15),
                dp(14)
            )

            background = rounded(panel, 18)
        }

    // Text helper

    private fun text(
        s: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ) =
        TextView(this).apply {

            text = s
            textSize = size
            setTextColor(color)

            if (bold) {
                typeface = Typeface.DEFAULT_BOLD
            }

            setPadding(
                0,
                dp(3),
                0,
                dp(3)
            )
        }

    // Spacing

    private fun gap(h: Int) {

        content.addView(
            View(this),
            LinearLayout.LayoutParams(1, dp(h))
        )
    }

    // Rounded background

    private fun rounded(
        color: Int,
        radius: Int
    ) =
        GradientDrawable().apply {

            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }

    // Convert dp to pixels

    private fun dp(v: Int): Int =
        (v * resources.displayMetrics.density).toInt()
}
