package com.example.util

import android.app.Activity
import android.content.Context
import android.util.Log
import com.unity3d.ads.IUnityAdsInitializationListener
import com.unity3d.ads.IUnityAdsLoadListener
import com.unity3d.ads.IUnityAdsShowListener
import com.unity3d.ads.UnityAds
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object UnityAdsManager {
    // Configurable Placement and Game constants (configured with the IDs in the user's dashboard image)
    const val GAME_ID = "800005794"
    const val BANNER_PLACEMENT_ID = "Banner_Android"
    const val REWARDED_PLACEMENT_ID = "Rewarded_Android"

    private const val TAG = "UnityAdsManager"

    // State flows to observe status reactive-style in Compose UI
    private val _isInitialized = MutableStateFlow(false)
    val isInitialized: StateFlow<Boolean> = _isInitialized

    private val _isAdLoaded = MutableStateFlow(false)
    val isAdLoaded: StateFlow<Boolean> = _isAdLoaded

    private val _adStatusMessage = MutableStateFlow("Unity Ads pending initialization...")
    val adStatusMessage: StateFlow<String> = _adStatusMessage

    fun initialize(context: Context, testMode: Boolean = true) {
        if (_isInitialized.value) {
            Log.d(TAG, "Unity Ads already initialized")
            return
        }

        _adStatusMessage.value = "Initializing Unity Ads SDK..."
        Log.d(TAG, "Initializing Unity Ads with Game ID: $GAME_ID")

        UnityAds.initialize(
            context.applicationContext,
            GAME_ID,
            testMode,
            object : IUnityAdsInitializationListener {
                override fun onInitializationComplete() {
                    Log.d(TAG, "Unity Ads Initialization Complete.")
                    _isInitialized.value = true
                    _adStatusMessage.value = "Unity Ads Initialized. Ready to play!"
                    // Preload the rewarded ad immediately
                    preloadRewardedAd(context)
                }

                override fun onInitializationFailed(
                    error: UnityAds.UnityAdsInitializationError?,
                    message: String?
                ) {
                    val errMsg = message ?: "Unknown error"
                    Log.e(TAG, "Unity Ads Initialization Failed: $error - $errMsg")
                    _isInitialized.value = false
                    _adStatusMessage.value = "Initialization failed: $errMsg"
                }
            }
        )
    }

    fun preloadRewardedAd(context: Context) {
        if (!_isInitialized.value) {
            Log.w(TAG, "Cannot load ad: Unity Ads not initialized yet")
            return
        }

        _adStatusMessage.value = "Loading Rewarded Ad..."
        UnityAds.load(
            REWARDED_PLACEMENT_ID,
            object : IUnityAdsLoadListener {
                override fun onUnityAdsAdLoaded(placementId: String?) {
                    Log.d(TAG, "Rewarded Ad Loaded: $placementId")
                    _isAdLoaded.value = true
                    _adStatusMessage.value = "Rewarded Ad Loaded! Claim Roblox Points."
                }

                override fun onUnityAdsFailedToLoad(
                    placementId: String?,
                    error: UnityAds.UnityAdsLoadError?,
                    message: String?
                ) {
                    val errMsg = message ?: "Unknown load error"
                    Log.e(TAG, "Rewarded Ad Failed to Load: $placementId - $error - $errMsg")
                    _isAdLoaded.value = false
                    _adStatusMessage.value = "Ad failed to load: $errMsg. Click Retry."
                }
            }
        )
    }

    fun showRewardedAd(
        activity: Activity,
        onAdClose: (rewardGranted: Boolean) -> Unit
    ) {
        if (!_isAdLoaded.value) {
            Log.w(TAG, "Show aborted: Rewarded ad not loaded yet")
            _adStatusMessage.value = "Ad not ready yet. Preloading now..."
            preloadRewardedAd(activity)
            onAdClose(false)
            return
        }

        _adStatusMessage.value = "Displaying ad..."
        UnityAds.show(
            activity,
            REWARDED_PLACEMENT_ID,
            object : IUnityAdsShowListener {
                private var userEarnedReward = false

                override fun onUnityAdsShowFailure(
                    placementId: String?,
                    error: UnityAds.UnityAdsShowError?,
                    message: String?
                ) {
                    Log.e(TAG, "Show failed: $placementId - $error - $message")
                    _isAdLoaded.value = false
                    _adStatusMessage.value = "Playback failed: $message"
                    preloadRewardedAd(activity) // reload
                    onAdClose(false)
                }

                override fun onUnityAdsShowStart(placementId: String?) {
                    Log.d(TAG, "Ad playback started: $placementId")
                    _adStatusMessage.value = "Watching ad..."
                }

                override fun onUnityAdsShowClick(placementId: String?) {
                    Log.d(TAG, "Ad clicked: $placementId")
                }

                override fun onUnityAdsShowComplete(
                    placementId: String?,
                    state: UnityAds.UnityAdsShowCompletionState?
                ) {
                    Log.d(TAG, "Ad playback completed state: $state")
                    _isAdLoaded.value = false
                    
                    // Standard Unity Ads policy rule: reward only on COMPLETED
                    if (state == UnityAds.UnityAdsShowCompletionState.COMPLETED) {
                        userEarnedReward = true
                        _adStatusMessage.value = "Reward earned! Submitting entries is now unlocked."
                    } else {
                        userEarnedReward = false
                        _adStatusMessage.value = "Ad skipped before completion. No reward."
                    }
                    
                    // Preload next ad right away for continuous gameplay
                    preloadRewardedAd(activity)
                    onAdClose(userEarnedReward)
                }
            }
        )
    }
}
