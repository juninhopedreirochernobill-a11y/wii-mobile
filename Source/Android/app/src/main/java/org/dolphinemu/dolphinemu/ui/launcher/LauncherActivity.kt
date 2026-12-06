// SPDX-License-Identifier: GPL-2.0-or-later

package org.dolphinemu.dolphinemu.ui.launcher

import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.materialswitch.MaterialSwitch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.dolphinemu.dolphinemu.R
import org.dolphinemu.dolphinemu.activities.EmulationActivity
import org.dolphinemu.dolphinemu.features.settings.model.BooleanSetting
import org.dolphinemu.dolphinemu.features.settings.model.IntSetting
import org.dolphinemu.dolphinemu.features.settings.model.NativeConfig
import org.dolphinemu.dolphinemu.features.settings.model.Settings
import org.dolphinemu.dolphinemu.features.settings.model.StringSetting
import org.dolphinemu.dolphinemu.ui.main.MainActivity
import org.dolphinemu.dolphinemu.utils.AfterDirectoryInitializationRunner

/**
 * Small launcher shown when the app opens: pick the folder that contains the extracted game,
 * press Play, and optionally adjust the graphics options that are applied before boot.
 */
class LauncherActivity : AppCompatActivity() {
    private lateinit var prefs: SharedPreferences

    private lateinit var folderButton: MaterialButton
    private lateinit var folderPath: TextView
    private lateinit var gameTitle: TextView
    private lateinit var gameMeta: TextView
    private lateinit var gameFile: TextView
    private lateinit var gameBadge: TextView
    private lateinit var gameSpinner: Spinner
    private lateinit var scanRow: View
    private lateinit var scanStatus: TextView
    private lateinit var playButton: MaterialButton

    private lateinit var backendSpinner: Spinner
    private lateinit var resolutionSpinner: Spinner
    private lateinit var aspectSpinner: Spinner
    private lateinit var msaaSpinner: Spinner
    private lateinit var shaderSpinner: Spinner

    private lateinit var vsyncSwitch: MaterialSwitch
    private lateinit var widescreenSwitch: MaterialSwitch
    private lateinit var fpsSwitch: MaterialSwitch
    private lateinit var touchControlsSwitch: MaterialSwitch

    private var games: List<Game> = emptyList()
    private var selectedGame: Game? = null
    private var scanJob: Job? = null
    private var scanGeneration = 0
    private var isLaunching = false

    private val backendValues = arrayOf("OGL", "Vulkan")
    private val backendLabels = arrayOf("OpenGL (compatível)", "Vulkan (mais rápido)")
    private val resolutionValues = intArrayOf(1, 2, 3, 4)
    private val resolutionLabels = arrayOf("1x (nativo) • recomendado", "2x • potente", "3x • high-end", "4x • muito pesado")
    private val aspectValues = intArrayOf(0, 1, 2, 3)
    private val aspectLabels = arrayOf("Automática", "Forçar 16:9", "Forçar 4:3", "Esticar")
    private val msaaValues = intArrayOf(1, 2, 4)
    private val msaaLabels = arrayOf("Desligado", "2x", "4x")
    private val shaderValues = intArrayOf(0, 2, 1, 3)
    private val shaderLabels = arrayOf(
        "Especializado (leve)",
        "Híbrido (recomendado)",
        "Ubershaders (pesado)",
        "Pular desenho"
    )

    private val folderPicker =
        registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
            if (uri == null) return@registerForActivityResult

            try {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                try {
                    contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: SecurityException) {
                    // Some providers grant access only for this session. Scanning can still work.
                }
            }

            prefs.edit().putString(KEY_TREE_URI, uri.toString()).apply()
            folderButton.text = getString(R.string.launcher_change_folder)
            folderPath.text = getString(R.string.launcher_folder_prefix, folderName(uri))
            scanFolder(uri)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_launcher)

        val root = findViewById<View>(R.id.launcherRoot)
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        ViewCompat.requestApplyInsets(root)

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)

        folderButton = findViewById(R.id.folderButton)
        folderPath = findViewById(R.id.folderPath)
        gameTitle = findViewById(R.id.gameTitle)
        gameMeta = findViewById(R.id.gameMeta)
        gameFile = findViewById(R.id.gameFile)
        gameBadge = findViewById(R.id.gameBadge)
        gameSpinner = findViewById(R.id.gameSpinner)
        scanRow = findViewById(R.id.scanRow)
        scanStatus = findViewById(R.id.scanStatus)
        playButton = findViewById(R.id.playButton)

        backendSpinner = findViewById(R.id.backendSpinner)
        resolutionSpinner = findViewById(R.id.resolutionSpinner)
        aspectSpinner = findViewById(R.id.aspectSpinner)
        msaaSpinner = findViewById(R.id.msaaSpinner)
        shaderSpinner = findViewById(R.id.shaderSpinner)

        vsyncSwitch = findViewById(R.id.vsyncSwitch)
        widescreenSwitch = findViewById(R.id.widescreenSwitch)
        fpsSwitch = findViewById(R.id.fpsSwitch)
        touchControlsSwitch = findViewById(R.id.touchControlsSwitch)

        setupGraphicsPreferences()

        folderButton.setOnClickListener { folderPicker.launch(null) }
        playButton.setOnClickListener { play() }
        findViewById<MaterialButton>(R.id.advancedButton).setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }

        restoreSavedFolder()
    }

    override fun onResume() {
        super.onResume()
        if (!isLaunching) {
            playButton.text = getString(R.string.launcher_play)
            playButton.isEnabled = selectedGame != null
        }
    }

    override fun onDestroy() {
        scanJob?.cancel()
        super.onDestroy()
    }

    private fun setupGraphicsPreferences() {
        setupSpinner(backendSpinner, backendLabels, KEY_BACKEND, 0)
        setupSpinner(resolutionSpinner, resolutionLabels, KEY_RESOLUTION, 0)
        setupSpinner(aspectSpinner, aspectLabels, KEY_ASPECT, 0)
        setupSpinner(msaaSpinner, msaaLabels, KEY_MSAA, 0)
        setupSpinner(shaderSpinner, shaderLabels, KEY_SHADER, 1)

        setupSwitch(vsyncSwitch, KEY_VSYNC, false)
        setupSwitch(widescreenSwitch, KEY_WIDESCREEN, false)
        setupSwitch(fpsSwitch, KEY_SHOW_FPS, true)
        setupSwitch(touchControlsSwitch, KEY_TOUCH_CONTROLS, true)
    }

    private fun setupSpinner(spinner: Spinner, labels: Array<String>, key: String, default: Int) {
        val adapter = ArrayAdapter(this, R.layout.item_spinner, labels)
        adapter.setDropDownViewResource(R.layout.item_spinner_dropdown)
        spinner.adapter = adapter
        spinner.setSelection(prefs.getInt(key, default).coerceIn(0, labels.lastIndex), false)
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                prefs.edit().putInt(key, position).apply()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
    }

    private fun setupSwitch(view: MaterialSwitch, key: String, default: Boolean) {
        view.isChecked = prefs.getBoolean(key, default)
        view.setOnCheckedChangeListener { _, checked ->
            prefs.edit().putBoolean(key, checked).apply()
        }
    }

    private fun restoreSavedFolder() {
        val saved = prefs.getString(KEY_TREE_URI, null)
        if (saved == null) {
            renderEmpty(noGames = false)
            return
        }

        val uri = try {
            Uri.parse(saved)
        } catch (_: Exception) {
            prefs.edit().remove(KEY_TREE_URI).apply()
            renderEmpty(noGames = false)
            return
        }

        if (!hasReadPermission(uri)) {
            prefs.edit().remove(KEY_TREE_URI).apply()
            folderPath.text = getString(R.string.launcher_no_folder)
            renderEmpty(noGames = false)
            return
        }

        folderButton.text = getString(R.string.launcher_change_folder)
        folderPath.text = getString(R.string.launcher_folder_prefix, folderName(uri))
        scanFolder(uri)
    }

    private fun hasReadPermission(uri: Uri): Boolean =
        contentResolver.persistedUriPermissions.any { it.uri == uri && it.isReadPermission }

    private fun folderName(uri: Uri): String {
        val documentName = try {
            DocumentFile.fromTreeUri(this, uri)?.name
        } catch (_: Exception) {
            null
        }

        if (!documentName.isNullOrBlank()) return documentName

        val segment = uri.lastPathSegment ?: return getString(R.string.launcher_folder_short)
        return segment.substringAfterLast('/').substringAfterLast(':').ifBlank {
            getString(R.string.launcher_folder_short)
        }
    }

    private fun scanFolder(uri: Uri) {
        val generation = ++scanGeneration
        scanJob?.cancel()
        selectedGame = null
        playButton.isEnabled = false
        showScanning(true)

        scanJob = lifecycleScope.launch {
            val found = withContext(Dispatchers.IO) {
                try {
                    GameScanner(this@LauncherActivity).scan(uri)
                } catch (_: Exception) {
                    emptyList()
                }
            }

            if (generation != scanGeneration) return@launch

            showScanning(false)
            showGames(found)
        }
    }

    private fun showScanning(scanning: Boolean) {
        scanRow.visibility = if (scanning) View.VISIBLE else View.GONE
        scanStatus.text = getString(R.string.launcher_scanning)
        folderButton.isEnabled = !scanning
    }

    private fun showGames(found: List<Game>) {
        games = found
        gameSpinner.onItemSelectedListener = null

        if (found.isEmpty()) {
            selectedGame = null
            gameSpinner.visibility = View.GONE
            renderEmpty(noGames = true)
            return
        }

        selectedGame = found.first()
        renderGame(found.first())

        if (found.size > 1) {
            val labels = found.map {
                "${it.displayName} — ${GameScanner.formatSize(it.size)}"
            }
            val adapter = ArrayAdapter(this, R.layout.item_spinner, labels)
            adapter.setDropDownViewResource(R.layout.item_spinner_dropdown)
            gameSpinner.adapter = adapter
            gameSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    val game = games.getOrNull(position) ?: return
                    selectedGame = game
                    renderGame(game)
                }

                override fun onNothingSelected(parent: AdapterView<*>?) = Unit
            }
            gameSpinner.setSelection(0, false)
            gameSpinner.visibility = View.VISIBLE
        } else {
            gameSpinner.visibility = View.GONE
        }
    }

    private fun renderGame(game: Game) {
        gameBadge.alpha = 1f
        gameTitle.text = game.displayName
        gameMeta.text = if (game.gameId != null) {
            getString(
                R.string.launcher_game_meta,
                game.gameId,
                GameScanner.formatSize(game.size)
            )
        } else {
            getString(R.string.launcher_game_meta_no_id, GameScanner.formatSize(game.size))
        }
        gameMeta.visibility = View.VISIBLE
        gameFile.text = game.fileName
        gameFile.visibility = View.VISIBLE
        playButton.isEnabled = true
    }

    private fun renderEmpty(noGames: Boolean) {
        gameBadge.alpha = 0.45f
        gameTitle.text = getString(
            if (noGames) R.string.launcher_no_games_found else R.string.launcher_no_game
        )
        gameMeta.visibility = View.GONE
        gameFile.text = getString(
            if (noGames) R.string.launcher_no_games_hint else R.string.launcher_no_game_hint
        )
        gameFile.visibility = View.VISIBLE
        playButton.isEnabled = false
    }

    private fun play() {
        val game = selectedGame ?: run {
            Toast.makeText(this, R.string.launcher_game_missing, Toast.LENGTH_SHORT).show()
            return
        }

        if (isLaunching) return
        isLaunching = true
        playButton.isEnabled = false
        playButton.text = getString(R.string.launcher_preparing)

        AfterDirectoryInitializationRunner().runWithLifecycle(this) {
            try {
                val settings = Settings()
                settings.loadSettings()
                applyGraphicsSettings(settings)
                applyInputSettings(settings)
                settings.saveSettings(null)

                // The touch overlay reads the extension from WiimoteNew.ini. Write it last so no
                // other settings save can overwrite it, then persist the file.
                NativeConfig.setInt(
                    NativeConfig.LAYER_BASE,
                    Settings.FILE_WIIMOTE,
                    "Wiimote1",
                    "Source",
                    1
                )
                NativeConfig.setString(
                    NativeConfig.LAYER_BASE,
                    Settings.FILE_WIIMOTE,
                    "Wiimote1",
                    "Extension",
                    "Nunchuk"
                )
                NativeConfig.save(NativeConfig.LAYER_BASE)

                EmulationActivity.launch(this, game.uri.toString(), false)
            } catch (t: Throwable) {
                Toast.makeText(
                    this,
                    getString(
                        R.string.launcher_launch_error,
                        t.message ?: t.javaClass.simpleName
                    ),
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                isLaunching = false
                playButton.text = getString(R.string.launcher_play)
                playButton.isEnabled = selectedGame != null
            }
        }
    }

    private fun applyGraphicsSettings(settings: Settings) {
        StringSetting.MAIN_GFX_BACKEND.setString(
            settings,
            backendValues[backendSpinner.selectedItemPosition.coerceIn(backendValues.indices)]
        )
        IntSetting.GFX_EFB_SCALE.setInt(
            settings,
            resolutionValues[resolutionSpinner.selectedItemPosition.coerceIn(resolutionValues.indices)]
        )
        IntSetting.GFX_ASPECT_RATIO.setInt(
            settings,
            aspectValues[aspectSpinner.selectedItemPosition.coerceIn(aspectValues.indices)]
        )
        IntSetting.GFX_MSAA.setInt(
            settings,
            msaaValues[msaaSpinner.selectedItemPosition.coerceIn(msaaValues.indices)]
        )
        IntSetting.GFX_SHADER_COMPILATION_MODE.setInt(
            settings,
            shaderValues[shaderSpinner.selectedItemPosition.coerceIn(shaderValues.indices)]
        )

        BooleanSetting.GFX_VSYNC.setBoolean(settings, vsyncSwitch.isChecked)
        BooleanSetting.GFX_WIDESCREEN_HACK.setBoolean(settings, widescreenSwitch.isChecked)
        BooleanSetting.GFX_SHOW_FPS.setBoolean(settings, fpsSwitch.isChecked)
    }

    private fun applyInputSettings(settings: Settings) {
        BooleanSetting.MAIN_SHOW_INPUT_OVERLAY.setBoolean(settings, touchControlsSwitch.isChecked)
        // 4 means "Wii Remote 1" in Dolphin's Android overlay controller numbering.
        IntSetting.MAIN_OVERLAY_WII_CONTROLLER.setInt(settings, 4)
        runCatching { IntSetting.WIIMOTE_1_SOURCE.setInt(settings, 1) }
    }

    companion object {
        private const val PREFS_NAME = "wiimobile_launcher"
        private const val KEY_TREE_URI = "tree_uri"
        private const val KEY_BACKEND = "backend"
        private const val KEY_RESOLUTION = "resolution"
        private const val KEY_ASPECT = "aspect"
        private const val KEY_MSAA = "msaa"
        private const val KEY_SHADER = "shader"
        private const val KEY_VSYNC = "vsync"
        private const val KEY_WIDESCREEN = "widescreen"
        private const val KEY_SHOW_FPS = "show_fps"
        private const val KEY_TOUCH_CONTROLS = "touch_controls"
    }
}
