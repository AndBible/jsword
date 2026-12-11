package org.crosswire.common.progress

import org.crosswire.jsword.JSMsg
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class ProgressTextsTest {
    @AfterTest fun restore() = ProgressTexts.reset()

    @Test
    fun withoutAnAppTheTextsFallBackToJSMsg() {
        ProgressTexts.reset()
        assertEquals(JSMsg.gettext("Installing book: {0}", "KJV"), ProgressTexts.installingBookText("KJV"))
        assertEquals(JSMsg.gettext("Downloading files"), ProgressTexts.downloadingFilesText())
        assertEquals(JSMsg.gettext("Initializing"), ProgressTexts.initializingText())
        assertEquals(JSMsg.gettext("Copying config file"), ProgressTexts.copyingConfigFileText())
        assertEquals(JSMsg.gettext("Done"), ProgressTexts.doneText())
    }

    @Test
    fun appProvidedTextsWin() {
        ProgressTexts.installingBook = { "APP install $it" }
        ProgressTexts.downloadingFiles = { "APP download" }
        ProgressTexts.initializing = { "APP init" }
        ProgressTexts.copyingConfigFile = { "APP conf" }
        assertEquals("APP install KJV", ProgressTexts.installingBookText("KJV"))
        assertEquals("APP download", ProgressTexts.downloadingFilesText())
        assertEquals("APP init", ProgressTexts.initializingText())
        assertEquals("APP conf", ProgressTexts.copyingConfigFileText())
    }

    @Test
    fun aFinishedJobShowsTheAppsDoneText() {
        ProgressTexts.done = { "APP done" }
        val job = JobManager.createJob("progress-texts-done")
        job.done()
        assertEquals("APP done", job.sectionName)
    }

    @Test
    fun aThrowingProviderFallsBackToJSMsgAndNeverBreaksDone() {
        ProgressTexts.installingBook = { error("closed") }
        ProgressTexts.downloadingFiles = { error("closed") }
        ProgressTexts.initializing = { error("closed") }
        ProgressTexts.copyingConfigFile = { error("closed") }
        ProgressTexts.done = { error("closed") }
        assertEquals(JSMsg.gettext("Installing book: {0}", "KJV"), ProgressTexts.installingBookText("KJV"))
        assertEquals(JSMsg.gettext("Downloading files"), ProgressTexts.downloadingFilesText())
        assertEquals(JSMsg.gettext("Initializing"), ProgressTexts.initializingText())
        assertEquals(JSMsg.gettext("Copying config file"), ProgressTexts.copyingConfigFileText())
        val job = JobManager.createJob("progress-texts-throwing-done")
        job.done()
        assertEquals(JSMsg.gettext("Done"), job.sectionName)
    }
}
