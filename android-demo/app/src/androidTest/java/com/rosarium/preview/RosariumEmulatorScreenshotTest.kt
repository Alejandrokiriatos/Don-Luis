package com.rosarium.preview

import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class RosariumEmulatorScreenshotTest {
    @Test
    fun capturePlayerScreen() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val device = UiDevice.getInstance(instrumentation)

        val launchIntent = context.packageManager
            .getLaunchIntentForPackage(context.packageName)
            ?: error("ROSARIUM preview activity was not found")

        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        context.startActivity(launchIntent)

        assertTrue(
            "ROSARIUM did not appear on the emulator",
            device.wait(Until.hasObject(By.pkg(context.packageName).depth(0)), 15_000),
        )
        device.waitForIdle(3_000)

        val output = File(context.getExternalFilesDir(null), "rosarium-emulator-preview.png")
        output.parentFile?.mkdirs()
        assertTrue("Android emulator could not save the screenshot", device.takeScreenshot(output))
        assertTrue("Screenshot file is empty", output.exists() && output.length() > 10_000)
    }
}
