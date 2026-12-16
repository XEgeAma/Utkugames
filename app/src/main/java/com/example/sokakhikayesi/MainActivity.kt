package com.example.sokakhikayesi

import android.graphics.Color
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var storyText: TextView
    private lateinit var choiceBox: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.BLACK)
        }

        root.addView(
            SceneView(this),
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 0.5f)
        )

        storyText = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 18f
            setPadding(48, 32, 48, 16)
        }
        // Uzun metinler küçük ekranlarda kesilmesin diye kaydırılabilir alan
        val storyScroll = ScrollView(this).apply {
            addView(
                storyText,
                ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            )
        }
        root.addView(
            storyScroll,
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 0.25f)
        )

        choiceBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 0, 48, 48)
        }
        root.addView(
            choiceBox,
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 0.25f)
        )

        setContentView(root)
        showScene("start")
    }

    private fun showScene(id: String) {
        val scene = Story.scenes[id] ?: return
        storyText.text = scene.text
        choiceBox.removeAllViews()

        scene.choices.forEach { choice ->
            val button = Button(this).apply {
                text = choice.label
                setOnClickListener { showScene(choice.next) }
            }
            choiceBox.addView(
                button,
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            )
        }
    }
}
