package com.example.layer.design.v4

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.Style

/** Invoke on UI thread after setStyle has completed. Re-register after each style change. */
fun installLayer4MapAssets(context: Context, style: Style) {
    // Limit the static symbol atlas to types actually used on the map. Do not animate the whole map atlas.
    val assets = listOf(Layer4Asset.CHAT, Layer4Asset.PHOTO, Layer4Asset.VIDEO, Layer4Asset.AUDIO,
        Layer4Asset.PDF, Layer4Asset.ZIP, Layer4Asset.FILE, Layer4Asset.LINK, Layer4Asset.MUSIC,
        Layer4Asset.HEART, Layer4Asset.PACKAGE, Layer4Asset.PROFILE, Layer4Asset.CAPSULE, Layer4Asset.LOCATION)
    for (asset in assets) {
        val options = BitmapFactory.Options().apply { inScaled = false }
        val original = BitmapFactory.decodeResource(context.resources, asset.poster, options) ?: continue
        val scaled = Bitmap.createScaledBitmap(original, 96, 96, true)
        style.addImage("layer4_${asset.key}", scaled)
    }
}

/** Preserve selected geographic position, bearing and pitch. The SDK interpolates camera motion. */
fun focusLayer4Item(map: MapLibreMap, point: LatLng, zoom: Double, reduceMotion: Boolean) {
    val cp = CameraPosition.Builder(map.cameraPosition).target(point).zoom(zoom.coerceIn(2.0, 20.0)).build()
    val update = CameraUpdateFactory.newCameraPosition(cp)
    if (reduceMotion) map.moveCamera(update) else map.animateCamera(update, 620)
}
