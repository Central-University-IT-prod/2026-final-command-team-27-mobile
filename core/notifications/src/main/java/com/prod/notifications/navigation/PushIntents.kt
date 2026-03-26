package com.prod.notifications.navigation

import android.app.PendingIntent
import android.content.Context
import android.content.Intent

object PushIntents {
    private const val ACTION_OPEN_CHAT = "com.prod.notifications.OPEN_CHAT"
    private const val ACTION_OPEN_MATCH = "com.prod.notifications.OPEN_MATCH"
    private const val EXTRA_MATCH_ID = "push_match_id"

    fun createChatPendingIntent(
        context: Context,
        matchId: String
    ): PendingIntent? {
        val launchIntent = context.packageManager
            .getLaunchIntentForPackage(context.packageName)
            ?.apply {
                action = ACTION_OPEN_CHAT
                putExtra(EXTRA_MATCH_ID, matchId)
                addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP
                )
            }
            ?: return null

        return PendingIntent.getActivity(
            context,
            matchId.hashCode(),
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun createMatchPendingIntent(
        context: Context,
        matchId: String
    ): PendingIntent? {
        val launchIntent = context.packageManager
            .getLaunchIntentForPackage(context.packageName)
            ?.apply {
                action = ACTION_OPEN_MATCH
                putExtra(EXTRA_MATCH_ID, matchId)
                addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP
                )
            }
            ?: return null

        return PendingIntent.getActivity(
            context,
            "$matchId#match".hashCode(),
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun createLauncherPendingIntent(context: Context): PendingIntent? {
        val intent = context.packageManager
            .getLaunchIntentForPackage(context.packageName)
            ?.apply {
                addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP
                )
            }
            ?: return null

        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun extractNavigation(intent: Intent?): PendingPushNavigation? {
        val target = when (intent?.action) {
            ACTION_OPEN_CHAT -> PushNavigationTarget.CHAT
            ACTION_OPEN_MATCH -> PushNavigationTarget.MATCH
            else -> return null
        }

        val matchId = intent.getStringExtra(EXTRA_MATCH_ID)
            ?.takeIf { it.isNotBlank() }
            ?: return null

        return PendingPushNavigation(
            matchId = matchId,
            target = target,
            nonce = System.nanoTime(),
        )
    }
}
