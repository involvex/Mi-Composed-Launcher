package com.micomposed.launcher.data.workspace.import

import org.junit.Assert.assertEquals
import org.junit.Test

class LauncherIntentParserTest {
    @Test
    fun parseComponent_extractsPackageAndClass() {
        val result =
            LauncherIntentParser.parseComponent(
                "#Intent;action=android.intent.action.MAIN;component=com.test.app/.MainActivity;end",
            )
        assertEquals("com.test.app" to "com.test.app.MainActivity", result)
    }
}
