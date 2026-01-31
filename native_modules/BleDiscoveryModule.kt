package com.airjamproject.native

import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.bridge.ReactContextBaseJavaModule
import com.facebook.react.bridge.ReactMethod
import com.facebook.react.bridge.Promise

class BleDiscoveryModule(reactContext: ReactApplicationContext) : ReactContextBaseJavaModule(reactContext) {

    override fun getName(): String {
        return "BleDiscoveryModule"
    }

    @ReactMethod
    fun startDiscovery(promise: Promise) {
        // TODO: Implement BLE Scanning
        promise.resolve(null)
    }

    @ReactMethod
    fun stopDiscovery(promise: Promise) {
        // TODO: Stop BLE Scanning
        promise.resolve(null)
    }

    @ReactMethod
    fun startAdvertising(deviceName: String, promise: Promise) {
        // TODO: Implement BLE Advertising
        promise.resolve(null)
    }

    @ReactMethod
    fun stopAdvertising(promise: Promise) {
        // TODO: Stop BLE Advertising
        promise.resolve(null)
    }

    @ReactMethod
    fun getDiscoveryState(promise: Promise) {
        // TODO: Return current state
        promise.resolve(null)
    }
}
