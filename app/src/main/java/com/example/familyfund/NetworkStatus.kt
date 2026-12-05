package com.example.familyfund.common

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * Abhi internet chal raha hai ya nahi (ek baar check).
 * Manifest me ye permission zaroori hai:
 *   <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
 */
fun isNetworkAvailable(context: Context): Boolean {

    val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    val network = manager.activeNetwork ?: return false
    val capabilities = manager.getNetworkCapabilities(network) ?: return false

    return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
}


/**
 * Live internet status. Net band/chalu hote hi value apne aap badal jati hai.
 *
 *   val isOnline = rememberIsOnline()
 *   if (!isOnline.value) { ... }
 */
@Composable
fun rememberIsOnline(): MutableState<Boolean> {

    val context = LocalContext.current

    val isOnline = remember { mutableStateOf(isNetworkAvailable(context)) }

    DisposableEffect(context) {

        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        val callback = object : ConnectivityManager.NetworkCallback() {

            override fun onAvailable(network: Network) {
                isOnline.value = isNetworkAvailable(context)
            }

            override fun onLost(network: Network) {
                isOnline.value = isNetworkAvailable(context)
            }

            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: NetworkCapabilities
            ) {
                isOnline.value = isNetworkAvailable(context)
            }
        }

        manager.registerDefaultNetworkCallback(callback)

        onDispose {
            manager.unregisterNetworkCallback(callback)
        }
    }

    return isOnline
}