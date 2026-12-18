package com.netflix.clone.presentation.home.components

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.netflix.clone.R

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouTubePreview(
    videoId: String,
    onPosterClick: () -> Unit,
    onUnavailable: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var muted by remember(videoId) { mutableStateOf(true) }
    var playerView by remember(videoId) { mutableStateOf<WebView?>(null) }

    Box(modifier = modifier.background(androidx.compose.ui.graphics.Color.Black)) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = {
                WebView(context).apply {
                    setBackgroundColor(AndroidColor.BLACK)
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.mediaPlaybackRequiresUserGesture = false
                    settings.allowFileAccess = false
                    isVerticalScrollBarEnabled = false
                    isHorizontalScrollBarEnabled = false
                    webChromeClient = WebChromeClient()
                    webViewClient =
                        object : WebViewClient() {
                            override fun onReceivedError(
                                view: WebView,
                                request: android.webkit.WebResourceRequest,
                                error: android.webkit.WebResourceError,
                            ) {
                                if (request.isForMainFrame) onUnavailable()
                            }
                        }
                    addJavascriptInterface(
                        PreviewBridge(onUnavailable),
                        "PreviewBridge",
                    )
                    loadDataWithBaseURL(
                        "https://www.youtube.com",
                        playerHtml(videoId),
                        "text/html",
                        "UTF-8",
                        null,
                    )
                    playerView = this
                }
            },
            update = { webView ->
                playerView = webView
                webView.evaluateJavascript("window.setPreviewMuted($muted);", null)
            },
            onRelease = { webView ->
                webView.stopLoading()
                webView.loadUrl("about:blank")
                webView.destroy()
                if (playerView === webView) playerView = null
            },
        )

        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .clickable(onClick = onPosterClick),
        )

        IconButton(
            onClick = {
                muted = !muted
                playerView?.evaluateJavascript("window.setPreviewMuted($muted);", null)
            },
            modifier = Modifier.align(Alignment.BottomEnd).padding(4.dp),
        ) {
            Icon(
                imageVector = if (muted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                contentDescription =
                    stringResource(if (muted) R.string.unmute_preview else R.string.mute_preview),
                tint = androidx.compose.ui.graphics.Color.White,
            )
        }
    }

    DisposableEffect(lifecycleOwner, playerView) {
        val observer =
            LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                        playerView?.evaluateJavascript("if(window.previewPlayer){window.previewPlayer.pauseVideo();}", null)
                        playerView?.onPause()
                    }
                    Lifecycle.Event.ON_RESUME -> {
                        playerView?.onResume()
                        playerView?.evaluateJavascript("if(window.previewPlayer){window.previewPlayer.playVideo();}", null)
                    }
                    else -> Unit
                }
            }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
}

private class PreviewBridge(
    private val onUnavailable: () -> Unit,
) {
    @JavascriptInterface
    fun onUnavailable() {
        Handler(Looper.getMainLooper()).post { onUnavailable() }
    }
}

private fun playerHtml(videoId: String): String =
    """
    <!doctype html>
    <html>
      <head>
        <meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1">
        <style>
          html, body, #player { width:100%; height:100%; margin:0; padding:0; overflow:hidden; background:#000; }
        </style>
      </head>
      <body>
        <div id="player"></div>
        <script>
          var previewPlayer = null;
          var previewMuted = true;
          var previewReady = false;
          setTimeout(function() {
            if (!previewReady && window.PreviewBridge) window.PreviewBridge.onUnavailable();
          }, 12000);
          window.setPreviewMuted = function(muted) {
            previewMuted = muted;
            if (!previewPlayer) return;
            if (muted) previewPlayer.mute(); else previewPlayer.unMute();
          };
          function onYouTubeIframeAPIReady() {
            previewPlayer = new YT.Player('player', {
              width: '100%',
              height: '100%',
              videoId: '$videoId',
              playerVars: {
                autoplay: 1,
                controls: 0,
                disablekb: 1,
                fs: 0,
                playsinline: 1,
                rel: 0,
                modestbranding: 1
              },
              events: {
                onReady: function(event) {
                  previewReady = true;
                  if (previewMuted) event.target.mute();
                  event.target.playVideo();
                },
                onError: function() {
                  if (window.PreviewBridge) window.PreviewBridge.onUnavailable();
                }
              }
            });
          }
        </script>
        <script src="https://www.youtube.com/iframe_api"></script>
      </body>
    </html>
    """.trimIndent()
