package com.example.chillflow.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

/**
 * Manager for handling advertisements within ChillFlow.
 * Enforces Zero-Interstitial Policy and Offline Resilience.
 */
class AdManager(private val context: Context) {

    companion object {
        private const val TAG = "AdManager"
        const val TEST_NATIVE_AD_UNIT_ID = "ca-app-pub-3940256099942544/2247696110"
        const val TEST_REWARDED_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"
    }

    /**
     * Loads a native ad with immediate failure callback for offline resilience.
     */
    fun loadNativeAd(
        adUnitId: String,
        onAdLoaded: (NativeAd) -> Unit,
        onAdFailed: () -> Unit
    ) {
        Log.d(TAG, "Loading native ad for unit: $adUnitId")

        val adLoader = AdLoader.Builder(context, adUnitId)
            .forNativeAd { nativeAd ->
                Log.d(TAG, "Native ad loaded successfully.")
                onAdLoaded(nativeAd)
            }
            .withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(adError: LoadAdError) {
                    Log.e(TAG, "Native ad failed to load: ${adError.message}")
                    onAdFailed()
                }
            })
            .withNativeAdOptions(NativeAdOptions.Builder().build())
            .build()

        adLoader.loadAd(AdRequest.Builder().build())
    }

    private var preloadedRewardedAd: RewardedAd? = null

    /**
     * Preloads a rewarded ad for later use.
     */
    fun preloadRewardedAd(adUnitId: String) {
        val adRequest = AdRequest.Builder().build()
        RewardedAd.load(context, adUnitId, adRequest, object : RewardedAdLoadCallback() {
            override fun onAdFailedToLoad(adError: LoadAdError) {
                Log.e(TAG, "Preload Rewarded ad failed to load: ${adError.message}")
                preloadedRewardedAd = null
            }

            override fun onAdLoaded(rewardedAd: RewardedAd) {
                Log.d(TAG, "Preload Rewarded ad loaded successfully.")
                preloadedRewardedAd = rewardedAd
            }
        })
    }

    /**
     * Shows a rewarded ad to unlock content.
     */
    fun showRewardedAd(
        activity: Activity,
        adUnitId: String,
        onRewardEarned: () -> Unit,
        onAdClosedOrFailed: () -> Unit
    ) {
        val rewardedAd = preloadedRewardedAd
        if (rewardedAd != null) {
            rewardedAd.show(activity) { rewardItem ->
                Log.d(TAG, "User earned reward: ${rewardItem.amount} ${rewardItem.type}")
                onRewardEarned()
            }
            preloadedRewardedAd = null // Consume it
            preloadRewardedAd(adUnitId) // Preload the next one
        } else {
            Log.w(TAG, "Preloaded ad not available, attempting immediate load and show.")
            val adRequest = AdRequest.Builder().build()
            RewardedAd.load(context, adUnitId, adRequest, object : RewardedAdLoadCallback() {
                override fun onAdFailedToLoad(adError: LoadAdError) {
                    Log.e(TAG, "Rewarded ad failed to load: ${adError.message}")
                    onAdClosedOrFailed()
                }

                override fun onAdLoaded(ad: RewardedAd) {
                    ad.show(activity) { onRewardEarned() }
                    preloadRewardedAd(adUnitId)
                }
            })
        }
    }
}
