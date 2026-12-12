package com.example.ui.util

import android.app.PictureInPictureParams
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.graphics.Rect
import android.os.Build
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.annotation.RequiresApi

object PipHelper {

    tailrec fun Context.findActivity(): ComponentActivity? = when (this) {
        is ComponentActivity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }

    fun isSystemPipSupported(context: Context): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            context.packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)
    }

    fun buildSafeAspectRatio(width: Int, height: Int): Rational {
        if (width <= 0 || height <= 0) return Rational(16, 9)
        val ratio = width.toFloat() / height.toFloat()
        return when {
            ratio < 0.42f -> Rational(100, 239)
            ratio > 2.39f -> Rational(239, 100)
            else -> Rational(width, height)
        }
    }

    fun updateSystemPipParams(
        activity: ComponentActivity,
        shouldAutoEnter: Boolean,
        aspectRatio: Rational,
        sourceRectHint: Rect?
    ) {
        // PiP params APIs were introduced in Android 8.0 (API 26).
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || !isSystemPipSupported(activity)) return
        updateSystemPipParamsApi26(
            activity = activity,
            shouldAutoEnter = shouldAutoEnter,
            aspectRatio = aspectRatio,
            sourceRectHint = sourceRectHint
        )
    }

    fun enterSystemPip(
        activity: ComponentActivity,
        aspectRatio: Rational,
        sourceRectHint: Rect?
    ): Boolean {
        // Keep API 24–25 devices on the normal fullscreen playback path.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || !isSystemPipSupported(activity)) return false
        return enterSystemPipApi26(activity, aspectRatio, sourceRectHint)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun updateSystemPipParamsApi26(
        activity: ComponentActivity,
        shouldAutoEnter: Boolean,
        aspectRatio: Rational,
        sourceRectHint: Rect?
    ) {
        runCatching {
            activity.setPictureInPictureParams(
                buildParams(shouldAutoEnter, aspectRatio, sourceRectHint)
            )
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun enterSystemPipApi26(
        activity: ComponentActivity,
        aspectRatio: Rational,
        sourceRectHint: Rect?
    ): Boolean = runCatching {
        activity.enterPictureInPictureMode(
            buildParams(shouldAutoEnter = true, aspectRatio, sourceRectHint)
        )
    }.getOrDefault(false)

    @RequiresApi(Build.VERSION_CODES.O)
    private fun buildParams(
        shouldAutoEnter: Boolean,
        aspectRatio: Rational,
        sourceRectHint: Rect?
    ): PictureInPictureParams {
        val builder = PictureInPictureParams.Builder()
            .setAspectRatio(aspectRatio)
        if (sourceRectHint != null && !sourceRectHint.isEmpty) {
            builder.setSourceRectHint(sourceRectHint)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            builder.setAutoEnterEnabled(shouldAutoEnter)
            builder.setSeamlessResizeEnabled(true)
        }
        return builder.build()
    }
}
