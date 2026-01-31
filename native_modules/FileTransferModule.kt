package com.airjamproject.native

import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.bridge.ReactContextBaseJavaModule
import com.facebook.react.bridge.ReactMethod
import com.facebook.react.bridge.Promise
import com.facebook.react.bridge.ReadableArray

class FileTransferModule(reactContext: ReactApplicationContext) : ReactContextBaseJavaModule(reactContext) {

    override fun getName(): String {
        return "FileTransferModule"
    }

    @ReactMethod
    fun sendFiles(connectionId: String, filePaths: ReadableArray, promise: Promise) {
        // TODO: Implement file sending logic
        promise.resolve(null)
    }

    @ReactMethod
    fun acceptTransfer(transferId: String, promise: Promise) {
        // TODO: Accept logic
        promise.resolve(null)
    }

    @ReactMethod
    fun rejectTransfer(transferId: String, promise: Promise) {
        // TODO: Reject logic
        promise.resolve(null)
    }

    @ReactMethod
    fun cancelTransfer(transferId: String, promise: Promise) {
        // TODO: Cancel logic
        promise.resolve(null)
    }

    @ReactMethod
    fun getTransferState(transferId: String, promise: Promise) {
        // TODO: Return transfer state
        promise.resolve(null)
    }
}
