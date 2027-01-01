package xyz.hvdw.speedalert

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import io.noties.markwon.AbstractMarkwonPlugin
import io.noties.markwon.LinkResolver
import io.noties.markwon.Markwon
import io.noties.markwon.MarkwonConfiguration
import io.noties.markwon.ext.tables.TablePlugin
import io.noties.markwon.image.ImagesPlugin
import io.noties.markwon.image.file.FileSchemeHandler
import java.io.IOException

class DocumentActivity : AppCompatActivity() {

    private lateinit var documentFiles: Set<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val filename = intent.getStringExtra(EXTRA_DOCUMENT)
        if (filename == null || filename != filename.substringAfterLast('/') ||
            !filename.endsWith(".md", ignoreCase = true)
        ) {
            showDocumentError("Invalid document")
            return
        }

        try {
            documentFiles = listDocumentFiles()
            if (filename !in documentFiles) {
                showDocumentError("Document not found")
                return
            }

            val markdown = assets.open("$DOCUMENTS_ASSET_DIRECTORY/$filename")
                .bufferedReader()
                .use { it.readText() }
            showMarkdown(filename, markdown)
        } catch (e: IOException) {
            showDocumentError("Unable to load document: ${e.message}")
        }
    }

    private fun showMarkdown(filename: String, markdown: String) {
        title = filename.removeSuffix(".md")
            .replace('_', ' ')
            .replaceFirstChar { it.uppercase() }

        val content = TextView(this).apply {
            textSize = 16f
            setPadding(16.dp, 16.dp, 16.dp, 16.dp)
        }
        val scrollView = ScrollView(this).apply {
            addView(
                content,
                ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            )
        }
        setContentView(scrollView)

        val markwon = Markwon.builder(this)
            .usePlugin(TablePlugin.create(this))
            .usePlugin(
                ImagesPlugin.create { plugin ->
                    plugin.addSchemeHandler(FileSchemeHandler.createWithAssets(this))
                }
            )
            .usePlugin(object : AbstractMarkwonPlugin() {
                override fun configureConfiguration(builder: MarkwonConfiguration.Builder) {
                    builder.linkResolver(LinkResolver { view, link -> handleLink(view, link) })
                }
            })
            .build()

        markwon.setMarkdown(content, rewriteImageDestinations(markdown))
    }

    private fun handleLink(view: View, link: String) {
        val uri = Uri.parse(link)
        val filename = uri.lastPathSegment?.let { Uri.decode(it) }
        if (filename != null && filename in documentFiles) {
            view.context.startActivity(
                Intent(view.context, DocumentActivity::class.java)
                    .putExtra(EXTRA_DOCUMENT, filename)
            )
        } else if (uri.scheme == "http" || uri.scheme == "https") {
            view.context.startActivity(Intent(Intent.ACTION_VIEW, uri))
        }
    }

    private fun rewriteImageDestinations(markdown: String): String =
        IMAGE_LINK.replace(markdown) { match ->
            val destination = match.groupValues[2].trim()
            val uri = Uri.parse(destination)
            val path = Uri.decode(uri.path ?: destination)
            val pathSegments = path.split('/')
            if (uri.scheme != null || path.startsWith('/') || pathSegments.any { it == ".." }) {
                match.value
            } else {
                val assetPath = Uri.encode(path.removePrefix("./"), "/")
                "${match.groupValues[1]}file:///android_asset/$DOCUMENTS_ASSET_DIRECTORY/$assetPath${match.groupValues[3]}"
            }
        }

    private fun listDocumentFiles(): Set<String> =
        assets.list(DOCUMENTS_ASSET_DIRECTORY)
            ?.filter { it.endsWith(".md", ignoreCase = true) }
            ?.toSet()
            ?: throw IOException("Could not list bundled documents")

    private fun showDocumentError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        finish()
    }

    private val Int.dp: Int
        get() = (this * resources.displayMetrics.density).toInt()

    companion object {
        const val EXTRA_DOCUMENT = "xyz.hvdw.speedalert.extra.DOCUMENT"
        const val DOCUMENTS_ASSET_DIRECTORY = "docs"

        private val IMAGE_LINK = Regex("""(!\[[^\]]*]\()([^)]+)(\))""")
    }
}
