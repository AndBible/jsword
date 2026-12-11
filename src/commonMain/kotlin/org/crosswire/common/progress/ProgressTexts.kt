package org.crosswire.common.progress

import org.crosswire.jsword.JSMsg

/**
 * The user-visible job and section names JSword shows while installing and downloading books.
 *
 * Each text defaults to its (untranslatable here) `JSMsg` bundle entry so JSword stays usable without an app. An app
 * that translates its own strings replaces the providers, e.g. `ProgressTexts.installingBook = { strings.installingBook(it) }`
 * (see `configureJswordProgressTexts` in `:sharedLogic`). Providers are read on every use, so they may resolve lazily.
 */
object ProgressTexts {
    /** Job name while a book installs; the argument is the book's name. */
    @kotlin.concurrent.Volatile
    var installingBook: ((String) -> String)? = null

    /** Job/section name while files are downloaded. */
    @kotlin.concurrent.Volatile
    var downloadingFiles: (() -> String)? = null

    /** Section name at the start of a book install. */
    @kotlin.concurrent.Volatile
    var initializing: (() -> String)? = null

    /** Section name while a book's config file is copied into place. */
    @kotlin.concurrent.Volatile
    var copyingConfigFile: (() -> String)? = null

    /** Section name of a finished job. */
    @kotlin.concurrent.Volatile
    var done: (() -> String)? = null

    /** A provider that throws must never break job handling (`Job.done()` runs in finally blocks): fall back instead. */
    private inline fun safely(block: () -> String?): String? = runCatching(block).getOrNull()

    /** Removes every app-provided text, restoring the `JSMsg` fallbacks. */
    fun reset() {
        installingBook = null
        downloadingFiles = null
        initializing = null
        copyingConfigFile = null
        done = null
    }

    fun installingBookText(name: String): String =
        safely { installingBook?.invoke(name) } ?: JSMsg.gettext("Installing book: {0}", name)

    fun downloadingFilesText(): String =
        safely { downloadingFiles?.invoke() } ?: JSMsg.gettext("Downloading files")

    fun initializingText(): String =
        safely { initializing?.invoke() } ?: JSMsg.gettext("Initializing")

    fun copyingConfigFileText(): String =
        safely { copyingConfigFile?.invoke() } ?: JSMsg.gettext("Copying config file")

    fun doneText(): String =
        safely { done?.invoke() } ?: JSMsg.gettext("Done")
}
