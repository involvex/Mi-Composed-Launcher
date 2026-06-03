package com.micomposed.launcher.data.theme

import com.micomposed.launcher.core.model.ThemePackV1
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class ThemePackParserTest {
  private val json = Json { ignoreUnknownKeys = true }

  @Test
  fun parsesThemePackV1() {
    val text =
        """
        {
          "id": "test",
          "name": "Test",
          "primary": 1,
          "onPrimary": 2,
          "secondary": 3,
          "onSecondary": 4,
          "background": 5,
          "onBackground": 6,
          "surface": 7,
          "onSurface": 8
        }
        """.trimIndent()
    val theme = json.decodeFromString<ThemePackV1>(text)
    assertEquals("test", theme.id)
    assertEquals("Test", theme.name)
  }
}
