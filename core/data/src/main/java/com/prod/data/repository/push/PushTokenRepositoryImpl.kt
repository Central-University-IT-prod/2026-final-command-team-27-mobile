package com.prod.data.repository.push

import android.util.Log
import com.prod.data.remote.TokenStorage
import com.prod.data.remote.applyToken
import com.prod.data.remote.bodyOrThrow
import com.prod.data.remote.generated.apis.ProfileApi
import com.prod.data.remote.generated.models.UpdateFcmTokenDto
import com.prod.domain.push.repository.PushTokenRepository

class PushTokenRepositoryImpl(
    private val profileApi: ProfileApi,
    private val tokenStorage: TokenStorage,
    private val localStore: PushTokenLocalStore,
) : PushTokenRepository {

    override suspend fun syncToken(token: String) {
        Log.d(TAG, "syncToken: saving token locally (length=${token.length})")
        localStore.saveCurrentToken(token)

        val userId = tokenStorage.getUserId()
        if (userId == null) {
            Log.w(TAG, "syncToken: no userId in tokenStorage, skipping sync")
            return
        }

        if (isAlreadySynced(token, userId.toString())) {
            Log.d(TAG, "syncToken: token already synced for user=$userId, skipping")
            return
        }

        Log.d(TAG, "syncToken: sending PUT /api/v1/profile/fcm-token for user=$userId")
        profileApi.applyToken(tokenStorage)
        val response = profileApi.updateFcmToken(UpdateFcmTokenDto(fcmToken = token))
            .bodyOrThrow()

        Log.d(TAG, "syncToken: response saved=${response.data.saved}")

        localStore.saveLastSyncedState(
            token = token,
            userId = userId.toString(),
        )
        Log.d(TAG, "syncToken: push token synced successfully for user=$userId")
    }

    override fun clearLocalState() {
        localStore.clearSyncedState()
        Log.d(TAG, "clearLocalState: synced state cleared")
    }

    private fun isAlreadySynced(
        token: String,
        userId: String,
    ): Boolean {
        return localStore.getLastSyncedToken() == token
            && localStore.getLastSyncedUserId() == userId
    }

    private companion object {
        const val TAG = "PushTokenRepository"
    }
}
