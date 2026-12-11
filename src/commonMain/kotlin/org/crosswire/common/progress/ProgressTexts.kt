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
    var installingBook: ((String) -> String)? = null

    /** Job/section name while files are downloaded. */
    var downloadingFiles: (() -> String)? = null

    /** Section name at the start of a book install. */
    var initializing: (() -> String)? = null

    /** Section name while a book's config file is copied into place. */
    var copyingConfigFile: (() -> String)? = null

    /** Section name of a finished job. */
    var done: (() -> String)? = null

    /** Removes every app-provided text, restoring the `JSMsg` fallbacks. */
    fun reset() {
        installingBook = null
        downloadingFiles = null
        initializing = null
        copyingConfigFile = null
        done = null
    }

    internal fun installingBookText(name: String): String =
        installingBook?.invoke(name) ?: JSMsg.gettext("Installing book: {0}", name)

    internal fun downloadingFilesText(): String =
        downloadingFiles?.invoke() ?: JSMsg.gettext("Downloading files")

    internal fun initializingText(): String =
        initializing?.invoke() ?: JSMsg.gettext("Initializing")

    internal fun copyingConfigFileText(): String =
        copyingConfigFile?.invoke() ?: JSMsg.gettext("Copying config file")

    internal fun doneText(): String =
        done?.invoke() ?: JSMsg.gettext("Done")
}
