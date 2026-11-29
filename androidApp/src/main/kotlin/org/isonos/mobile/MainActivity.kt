package org.isonos.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import org.isonos.mobile.audio.AndroidTonePlayer

class MainActivity : ComponentActivity() {

    private lateinit var tonePlayer: AndroidTonePlayer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        tonePlayer = AndroidTonePlayer()

        setContent {
            App(
                onPlayNote = { frequencyHz ->
                    tonePlayer.play(frequencyHz)
                },
                onStop = {
                    tonePlayer.stop()
                },
            )
        }
    }

    override fun onStop() {
        tonePlayer.stop()
        super.onStop()
    }

    override fun onDestroy() {
        tonePlayer.release()
        super.onDestroy()
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App(
        onPlayNote = {},
        onStop = {},
    )
}