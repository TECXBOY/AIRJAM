package com.airjamproject.native

import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.bridge.ReactContextBaseJavaModule
import com.facebook.react.bridge.ReactMethod
import com.facebook.react.bridge.Promise

class WifiDirectModule(reactContext: ReactApplicationContext) : ReactContextBaseJavaModule(reactContext) {

    override fun getName(): String {
        return "WifiDirectModule"
    }

    @ReactMethod
    fun connectToDevice(deviceId: String, promise: Promise) {
        // TODO: Implement Wi-Fi Direct Connection
        promise.resolve(null)
    }

    @ReactMethod
    fun disconnect(connectionId: String, promise: Promise) {
        // TODO: Teardown connection
        promise.resolve(null)
    }

    @ReactMethod
    fun getActiveConnections(promise: Promise) {
        // TODO: Return active connections
        promise.resolve(null)
    }
}
