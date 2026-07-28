package com.example.nova.managers

import android.content.Context
import android.hardware.camera2.CameraManager

object FlashlightManager {

    fun turnOn(context: Context) {

        try {

            val cameraManager =
                context.getSystemService(
                    Context.CAMERA_SERVICE
                ) as CameraManager

            val cameraId =
                cameraManager.cameraIdList.first()

            cameraManager.setTorchMode(
                cameraId,
                true
            )

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun turnOff(context: Context) {

        try {

            val cameraManager =
                context.getSystemService(
                    Context.CAMERA_SERVICE
                ) as CameraManager

            val cameraId =
                cameraManager.cameraIdList.first()

            cameraManager.setTorchMode(
                cameraId,
                false
            )

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}