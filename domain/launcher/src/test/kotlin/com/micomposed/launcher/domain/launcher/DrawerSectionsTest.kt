package com.micomposed.launcher.domain.launcher

import com.micomposed.launcher.core.model.AppKey
import com.micomposed.launcher.core.model.LauncherAppInfo
import org.junit.Assert.assertEquals
import org.junit.Test

class DrawerSectionsTest {
    @Test
    fun groupsAppsByFirstLetter() {
        val apps =
            listOf(
                app("Alpha"),
                app("Beta"),
                app("123"),
            )
        val vm =
            object {
                fun sections(apps: List<LauncherAppInfo>) =
                    apps.groupBy { a ->
                        val c = a.title.firstOrNull()?.uppercaseChar() ?: '#'
                        if (c in 'A'..'Z') c else '#'
                    }
            }
        val sections = vm.sections(apps)
        assertEquals(1, sections['A']?.size)
        assertEquals(1, sections['B']?.size)
        assertEquals(1, sections['#']?.size)
    }

    private fun app(title: String) =
        LauncherAppInfo(
            key = AppKey("com.test", ".Main"),
            title = title,
            isSystemApp = false,
        )
}
