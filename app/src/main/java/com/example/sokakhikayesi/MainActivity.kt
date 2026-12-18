package com.example.sokakhikayesi

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity

private val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
private val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT

/**
 * İki mod arasında geçiş yapar:
 *  - Harita modu (GameView): serbest dolaşım, inceleme noktaları.
 *  - Hikâye modu (storyPanel): sahne görseli, metin, seçenekler, sesli anlatım.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var game: GameView
    private lateinit var sceneView: SceneView
    private lateinit var storyPanel: LinearLayout
    private lateinit var storyText: TextView
    private lateinit var choiceBox: LinearLayout
    private lateinit var voice: Voice

    private var currentScene = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        voice = Voice(this)

        game = GameView(this).apply {
            onInteract = { sceneId -> showScene(sceneId) }
        }

        sceneView = SceneView(this)

        storyText = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 18f
            setLineSpacing(0f, 1.15f)
        }

        choiceBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val textColumn = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 32, 48, 48)
            addView(storyText, LinearLayout.LayoutParams(MATCH, WRAP))
            addView(
                choiceBox,
                LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = 32 }
            )
        }

        val scroll = ScrollView(this).apply {
            addView(textColumn, ViewGroup.LayoutParams(MATCH, WRAP))
        }

        storyPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.BLACK)
            addView(sceneView, LinearLayout.LayoutParams(MATCH, 0, 0.45f))
            addView(scroll, LinearLayout.LayoutParams(MATCH, 0, 0.55f))
        }

        val root = FrameLayout(this).apply {
            setBackgroundColor(Color.BLACK)
            addView(game, FrameLayout.LayoutParams(MATCH, MATCH))
            addView(storyPanel, FrameLayout.LayoutParams(MATCH, MATCH))
        }
        setContentView(root)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (storyPanel.visibility == View.VISIBLE && currentScene != "start") {
                    showMap()
                } else {
                    finish()
                }
            }
        })

        showScene("start")
    }

    private fun showScene(id: String) {
        if (id == Story.MAP) {
            showMap()
            return
        }
        val scene = Story.scenes[id] ?: return

        currentScene = id
        game.visibility = View.GONE
        storyPanel.visibility = View.VISIBLE

        sceneView.setArt(scene.art)
        storyText.text = scene.text

        choiceBox.removeAllViews()
        scene.choices.forEach { choice ->
            val button = Button(this).apply {
                text = choice.label
                setOnClickListener { showScene(choice.next) }
            }
            choiceBox.addView(button, LinearLayout.LayoutParams(MATCH, WRAP))
        }

        voice.speak(id, scene.text)
    }

    private fun showMap() {
        voice.stop()
        currentScene = ""
        storyPanel.visibility = View.GONE
        game.resetInput()
        game.visibility = View.VISIBLE
    }

    override fun onDestroy() {
        voice.shutdown()
        super.onDestroy()
    }
}
