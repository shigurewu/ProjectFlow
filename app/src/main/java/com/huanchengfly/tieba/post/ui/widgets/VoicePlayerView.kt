package com.huanchengfly.tieba.post.ui.widgets

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.ColorFilter
import android.net.Uri
import android.util.AttributeSet
import android.util.Log
import android.view.MenuItem
import android.view.View
import android.view.View.OnLongClickListener
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.annotation.IntDef
import androidx.annotation.OptIn
import androidx.appcompat.widget.PopupMenu
import androidx.core.content.ContextCompat
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import com.airbnb.lottie.LottieAnimationView
import com.airbnb.lottie.LottieProperty
import com.airbnb.lottie.SimpleColorFilter
import com.airbnb.lottie.model.KeyPath
import com.airbnb.lottie.value.LottieValueCallback
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.ui.common.theme.utils.ColorStateListUtils
import com.huanchengfly.tieba.post.ui.common.theme.utils.ThemeUtils
import com.huanchengfly.tieba.post.utils.DisplayUtil
import com.huanchengfly.tieba.post.utils.FileUtil
import com.huanchengfly.tieba.post.utils.PopupUtil
import java.lang.ref.WeakReference
import androidx.media3.common.PlaybackException

class VoicePlayerView @JvmOverloads constructor(
    context: Context?,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : RelativeLayout(context, attrs, defStyleAttr), View.OnClickListener, Player.Listener,
    OnLongClickListener, PopupMenu.OnMenuItemClickListener {
    private lateinit var time: TextView
    private lateinit var icon: ImageView
    private lateinit var animationView: LottieAnimationView
    private lateinit var progressBar: ProgressBar

    // Rows are cheap until tapped. No other row holds a reference to this player's lifecycle.
    private var player: ExoPlayer? = null
    private val progress = object : Runnable {
        override fun run() {
            val active = player?.takeIf { it.isPlaying } ?: return
            setText(calculateTime((active.currentPosition / 1000).toInt()))
            postDelayed(this, 250L)
        }
    }

    var url: String? = null
        set(value) {
            if (field != value) release()
            field = value
        }

    var isMini = false
        set(value) {
            field = value
            reloadView()
        }
    var duration = 0
        set(value) {
            field = value
            if (player == null) setText(calculateTime(duration / 1000))
        }

    init {
        initView()
    }

    private fun reloadView() {
        val layoutParams = animationView.layoutParams
        if (isMini) {
            layoutParams.width = DisplayUtil.dp2px(context, 64f)
            layoutParams.height = DisplayUtil.dp2px(context, 12f)
            setPadding(
                DisplayUtil.dp2px(context, 4f), DisplayUtil.dp2px(
                    context, 2f
                ), DisplayUtil.dp2px(context, 4f), DisplayUtil.dp2px(
                    context, 2f
                )
            )
        } else {
            layoutParams.width = DisplayUtil.dp2px(context, 96f)
            layoutParams.height = DisplayUtil.dp2px(context, 18f)
            setPadding(
                DisplayUtil.dp2px(context, 8f), DisplayUtil.dp2px(
                    context, 4f
                ), DisplayUtil.dp2px(context, 8f), DisplayUtil.dp2px(
                    context, 4f
                )
            )
        }
        animationView.layoutParams = layoutParams
    }

    private fun initView() {
        backgroundTintList = ColorStateList.valueOf(
            ThemeUtils.getColorByAttr(
                context,
                R.attr.colorAccent
            )
        )
        setBackgroundResource(R.drawable.bg_audio)
        setOnClickListener(this)
        setOnLongClickListener(this)
        foreground = ContextCompat.getDrawable(context, R.drawable.fg_ripple_radius_50dp)
        inflate(context, R.layout.layout_audio, this)
        time = findViewById(R.id.audio_text)
        icon = findViewById(R.id.audio_play_icon)
        animationView = findViewById<LottieAnimationView>(R.id.audio_wave_anim).apply {
            val colorRes: Int = R.color.default_color_primary
            val csl = ColorStateListUtils.createColorStateList(context, colorRes)
            val filter = SimpleColorFilter(csl.defaultColor)
            val keyPath = KeyPath("**")
            val callback = LottieValueCallback<ColorFilter>(filter)
            addValueCallback(keyPath, LottieProperty.COLOR_FILTER, callback)
        }
        progressBar = findViewById(R.id.audio_play_progress)
        reloadView()
    }

    fun calculateTime(sec: Int): String {
        val min = sec / 60
        return if (min > 0) {
            min.toString() + "'" + sec % 60 + "''"
        } else {
            "$sec''"
        }
    }

    fun setText(text: String?) {
        time.text = text
    }

    override fun onLongClick(v: View): Boolean {
        if (url == null) return false
        val popupMenu = PopupUtil.create(this)
        popupMenu.inflate(R.menu.menu_audio_long_click)
        popupMenu.setOnMenuItemClickListener(this)
        popupMenu.show()
        return true
    }

    override fun onMenuItemClick(item: MenuItem): Boolean {
        if (item.itemId == R.id.menu_download) {
            if (url != null) {
                val uri = Uri.parse(url)
                val md5 = uri.getQueryParameter("voice_md5")
                FileUtil.downloadBySystem(
                    context,
                    FileUtil.FILE_TYPE_AUDIO,
                    url,
                    (md5 ?: System.currentTimeMillis().toString()) + ".mp3"
                )
            }
            return true
        }
        return false
    }

    private fun setState(@IconState state: Int) {
        when (state) {
            STATE_LOADING -> {
                icon.visibility = GONE
                progressBar.visibility = VISIBLE
                animationView.pauseAnimation()
            }

            STATE_PLAYING -> {
                icon.visibility = VISIBLE
                icon.setImageResource(R.drawable.ic_round_pause_circle_filled_18dp)
                progressBar.visibility = GONE
                animationView.playAnimation()
            }

            STATE_PAUSING -> {
                icon.visibility = VISIBLE
                icon.setImageResource(R.drawable.ic_round_play_circle_filled_18dp)
                progressBar.visibility = GONE
                animationView.pauseAnimation()
            }
        }
    }

    override fun onClick(v: View) {
        val source = url?.takeIf { it.isNotBlank() } ?: return
        val active = player
        if (active == null) {
            startPlayback(source)
        } else if (active.playWhenReady && active.playbackState != Player.STATE_ENDED) {
            active.pause()
        } else {
            if (active.playbackState == Player.STATE_ENDED) active.seekTo(0)
            active.play()
        }
    }

    @OptIn(UnstableApi::class)
    private fun startPlayback(source: String) {
        Manager.claim(this)
        try {
            val app = context.applicationContext
            val active = ExoPlayer.Builder(app)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(C.USAGE_MEDIA)
                        .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
                        .build(), true
                )
                .setHandleAudioBecomingNoisy(true)
                .setRenderersFactory(
                    DefaultRenderersFactory(app).setExtensionRendererMode(
                        DefaultRenderersFactory.EXTENSION_RENDERER_MODE_PREFER
                    )
                )
                .build()
            player = active
            active.addListener(this)
            active.setMediaItem(MediaItem.fromUri(source))
            active.playWhenReady = true
            active.prepare()
        } catch (e: RuntimeException) {
            Log.e(TAG, "Could not start voice playback", e)
            release()
        }
    }

    override fun onEvents(player: Player, events: Player.Events) {
        if (player !== this.player) return
        removeCallbacks(progress)
        when {
            player.isPlaying -> {
                animationView.visibility = VISIBLE
                setState(STATE_PLAYING)
                progress.run()
            }
            player.playWhenReady && player.playbackState == Player.STATE_BUFFERING -> setState(STATE_LOADING)
            else -> {
                setState(STATE_PAUSING)
                if (player.playbackState == Player.STATE_ENDED) setText(calculateTime(duration / 1000))
            }
        }
    }

    override fun onPlayerError(error: PlaybackException) {
        Log.w(TAG, "Voice playback failed", error)
        release()
    }

    fun release() = Manager.release(this)

    private fun stopPlayback() {
        removeCallbacks(progress)
        player?.removeListener(this)
        player?.release()
        player = null
        setState(STATE_PAUSING)
        animationView.visibility = GONE
        setText(calculateTime(duration / 1000))
    }

    @IntDef(STATE_LOADING, STATE_PLAYING, STATE_PAUSING)
    @Retention(AnnotationRetention.SOURCE)
    private annotation class IconState

    object Manager {
        private val playback = VoicePlaybackOwner(VoicePlayerView::stopPlayback)
        fun claim(row: VoicePlayerView) = playback.claim(row)
        fun release(row: VoicePlayerView) = playback.release(row)
        fun release() = playback.release()
    }

    companion object {
        const val TAG = "AudioView"
        const val STATE_LOADING = 0
        const val STATE_PLAYING = 1
        const val STATE_PAUSING = 2
    }
}

/** Only the current row can dispose playback. Activity shutdown may always stop it. */
internal class VoicePlaybackOwner<T : Any>(private val stop: (T) -> Unit) {
    private var owner = WeakReference<T>(null)

    fun claim(row: T) {
        if (owner.get() === row) return
        release()
        owner = WeakReference(row)
    }

    fun release(row: T) {
        if (owner.get() === row) release()
    }

    fun release() {
        val previous = owner.get()
        owner.clear()
        if (previous != null) stop(previous)
    }
}
