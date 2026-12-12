package io.github.michelelopsdev.agirebirth.content

import kotlin.test.Test
import kotlin.test.assertTrue

class CreditsTest {
    @Test
    fun `ogni credito ha il testo della sua licenza`() {
        for (credit in loadCredits()) assertTrue(loadLicense(credit.licenseFile).isNotBlank(), credit.name)
    }

    @Test
    fun `la licenza dell'app è la GPL 3`() = assertTrue("Version 3, 29 June 2007" in loadLicense(APP_LICENSE_FILE))
}
