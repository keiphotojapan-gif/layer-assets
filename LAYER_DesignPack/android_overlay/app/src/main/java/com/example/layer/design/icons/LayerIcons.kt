package com.example.layer.design.icons

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.layer.design.v4.layer4ReducedMotion

// LAYER v4: hand-authored vector resources, no tile/background. Existing names preserved.
enum class LayerIconName {
    Map,
    Drop,
    Pick,
    Spaces,
    Friends,
    Chat,
    Library,
    Search,
    Settings,
    Profile,
    Notifications,
    Camera,
    Photo,
    Video,
    Audio,
    File,
    Music,
    Link,
    Capsule,
    Location,
    Compass,
    Radar,
    Refresh,
    Share,
    Copy,
    Move,
    Lock,
    Unlock,
    Ghost,
    Layers,
    Filter,
    Calendar,
    Clock,
    Close,
    Back,
    Plus,
    Minus,
    More,
    Download,
    Upload,
    Check,
    Warning,
    Edit,
    Delete,
    Report,
    Block,
    Visibility,
    History,
    Globe,
    Send,
    Grid,
    List,
    Heart,
    Star,
    Flame,
    Pdf,
    Zip,
    ChevronRight,
    ChevronDown,
    Offline,
    EyeOff,
    Pin,
    Battery,
    Speed,
    BellOff,
    Volume,
    Mute,
    Play,
    Pause,
    Stop,
    Menu,
    PersonAdd,
    Info,
    Help,
    Sort,
    Logout,
    SettingsSliders,
    BrandMark
}

private fun iconResource(name: LayerIconName, filled: Boolean): Int = when (name) {
    LayerIconName.Map -> if (filled) R.drawable.layer4_map_active else R.drawable.layer4_map
    LayerIconName.Drop -> if (filled) R.drawable.layer4_drop_active else R.drawable.layer4_drop
    LayerIconName.Pick -> if (filled) R.drawable.layer4_pick_active else R.drawable.layer4_pick
    LayerIconName.Spaces -> if (filled) R.drawable.layer4_spaces_active else R.drawable.layer4_spaces
    LayerIconName.Friends -> if (filled) R.drawable.layer4_friends_active else R.drawable.layer4_friends
    LayerIconName.Chat -> if (filled) R.drawable.layer4_chat_active else R.drawable.layer4_chat
    LayerIconName.Library -> if (filled) R.drawable.layer4_library_active else R.drawable.layer4_library
    LayerIconName.Search -> if (filled) R.drawable.layer4_search_active else R.drawable.layer4_search
    LayerIconName.Settings -> if (filled) R.drawable.layer4_settings_active else R.drawable.layer4_settings
    LayerIconName.Profile -> if (filled) R.drawable.layer4_profile_active else R.drawable.layer4_profile
    LayerIconName.Notifications -> if (filled) R.drawable.layer4_notifications_active else R.drawable.layer4_notifications
    LayerIconName.Camera -> if (filled) R.drawable.layer4_camera_active else R.drawable.layer4_camera
    LayerIconName.Photo -> if (filled) R.drawable.layer4_photo_active else R.drawable.layer4_photo
    LayerIconName.Video -> if (filled) R.drawable.layer4_video_active else R.drawable.layer4_video
    LayerIconName.Audio -> if (filled) R.drawable.layer4_audio_active else R.drawable.layer4_audio
    LayerIconName.File -> if (filled) R.drawable.layer4_file_active else R.drawable.layer4_file
    LayerIconName.Music -> if (filled) R.drawable.layer4_music_active else R.drawable.layer4_music
    LayerIconName.Link -> if (filled) R.drawable.layer4_link_active else R.drawable.layer4_link
    LayerIconName.Capsule -> if (filled) R.drawable.layer4_capsule_active else R.drawable.layer4_capsule
    LayerIconName.Location -> if (filled) R.drawable.layer4_location_active else R.drawable.layer4_location
    LayerIconName.Compass -> if (filled) R.drawable.layer4_compass_active else R.drawable.layer4_compass
    LayerIconName.Radar -> if (filled) R.drawable.layer4_radar_active else R.drawable.layer4_radar
    LayerIconName.Refresh -> if (filled) R.drawable.layer4_refresh_active else R.drawable.layer4_refresh
    LayerIconName.Share -> if (filled) R.drawable.layer4_share_active else R.drawable.layer4_share
    LayerIconName.Copy -> if (filled) R.drawable.layer4_copy_active else R.drawable.layer4_copy
    LayerIconName.Move -> if (filled) R.drawable.layer4_move_active else R.drawable.layer4_move
    LayerIconName.Lock -> if (filled) R.drawable.layer4_lock_active else R.drawable.layer4_lock
    LayerIconName.Unlock -> if (filled) R.drawable.layer4_unlock_active else R.drawable.layer4_unlock
    LayerIconName.Ghost -> if (filled) R.drawable.layer4_ghost_active else R.drawable.layer4_ghost
    LayerIconName.Layers -> if (filled) R.drawable.layer4_layers_active else R.drawable.layer4_layers
    LayerIconName.Filter -> if (filled) R.drawable.layer4_filter_active else R.drawable.layer4_filter
    LayerIconName.Calendar -> if (filled) R.drawable.layer4_calendar_active else R.drawable.layer4_calendar
    LayerIconName.Clock -> if (filled) R.drawable.layer4_clock_active else R.drawable.layer4_clock
    LayerIconName.Close -> if (filled) R.drawable.layer4_close_active else R.drawable.layer4_close
    LayerIconName.Back -> if (filled) R.drawable.layer4_back_active else R.drawable.layer4_back
    LayerIconName.Plus -> if (filled) R.drawable.layer4_plus_active else R.drawable.layer4_plus
    LayerIconName.Minus -> if (filled) R.drawable.layer4_minus_active else R.drawable.layer4_minus
    LayerIconName.More -> if (filled) R.drawable.layer4_more_active else R.drawable.layer4_more
    LayerIconName.Download -> if (filled) R.drawable.layer4_download_active else R.drawable.layer4_download
    LayerIconName.Upload -> if (filled) R.drawable.layer4_upload_active else R.drawable.layer4_upload
    LayerIconName.Check -> if (filled) R.drawable.layer4_check_active else R.drawable.layer4_check
    LayerIconName.Warning -> if (filled) R.drawable.layer4_warning_active else R.drawable.layer4_warning
    LayerIconName.Edit -> if (filled) R.drawable.layer4_edit_active else R.drawable.layer4_edit
    LayerIconName.Delete -> if (filled) R.drawable.layer4_delete_active else R.drawable.layer4_delete
    LayerIconName.Report -> if (filled) R.drawable.layer4_report_active else R.drawable.layer4_report
    LayerIconName.Block -> if (filled) R.drawable.layer4_block_active else R.drawable.layer4_block
    LayerIconName.Visibility -> if (filled) R.drawable.layer4_visibility_active else R.drawable.layer4_visibility
    LayerIconName.History -> if (filled) R.drawable.layer4_history_active else R.drawable.layer4_history
    LayerIconName.Globe -> if (filled) R.drawable.layer4_globe_active else R.drawable.layer4_globe
    LayerIconName.Send -> if (filled) R.drawable.layer4_send_active else R.drawable.layer4_send
    LayerIconName.Grid -> if (filled) R.drawable.layer4_grid_active else R.drawable.layer4_grid
    LayerIconName.List -> if (filled) R.drawable.layer4_list_active else R.drawable.layer4_list
    LayerIconName.Heart -> if (filled) R.drawable.layer4_heart_active else R.drawable.layer4_heart
    LayerIconName.Star -> if (filled) R.drawable.layer4_star_active else R.drawable.layer4_star
    LayerIconName.Flame -> if (filled) R.drawable.layer4_flame_active else R.drawable.layer4_flame
    LayerIconName.Pdf -> if (filled) R.drawable.layer4_pdf_active else R.drawable.layer4_pdf
    LayerIconName.Zip -> if (filled) R.drawable.layer4_zip_active else R.drawable.layer4_zip
    LayerIconName.ChevronRight -> if (filled) R.drawable.layer4_chevron_right_active else R.drawable.layer4_chevron_right
    LayerIconName.ChevronDown -> if (filled) R.drawable.layer4_chevron_down_active else R.drawable.layer4_chevron_down
    LayerIconName.Offline -> if (filled) R.drawable.layer4_offline_active else R.drawable.layer4_offline
    LayerIconName.EyeOff -> if (filled) R.drawable.layer4_eye_off_active else R.drawable.layer4_eye_off
    LayerIconName.Pin -> if (filled) R.drawable.layer4_pin_active else R.drawable.layer4_pin
    LayerIconName.Battery -> if (filled) R.drawable.layer4_battery_active else R.drawable.layer4_battery
    LayerIconName.Speed -> if (filled) R.drawable.layer4_speed_active else R.drawable.layer4_speed
    LayerIconName.BellOff -> if (filled) R.drawable.layer4_bell_off_active else R.drawable.layer4_bell_off
    LayerIconName.Volume -> if (filled) R.drawable.layer4_volume_active else R.drawable.layer4_volume
    LayerIconName.Mute -> if (filled) R.drawable.layer4_mute_active else R.drawable.layer4_mute
    LayerIconName.Play -> if (filled) R.drawable.layer4_play_active else R.drawable.layer4_play
    LayerIconName.Pause -> if (filled) R.drawable.layer4_pause_active else R.drawable.layer4_pause
    LayerIconName.Stop -> if (filled) R.drawable.layer4_stop_active else R.drawable.layer4_stop
    LayerIconName.Menu -> if (filled) R.drawable.layer4_menu_active else R.drawable.layer4_menu
    LayerIconName.PersonAdd -> if (filled) R.drawable.layer4_person_add_active else R.drawable.layer4_person_add
    LayerIconName.Info -> if (filled) R.drawable.layer4_info_active else R.drawable.layer4_info
    LayerIconName.Help -> if (filled) R.drawable.layer4_help_active else R.drawable.layer4_help
    LayerIconName.Sort -> if (filled) R.drawable.layer4_sort_active else R.drawable.layer4_sort
    LayerIconName.Logout -> if (filled) R.drawable.layer4_logout_active else R.drawable.layer4_logout
    LayerIconName.SettingsSliders -> if (filled) R.drawable.layer4_settings_sliders_active else R.drawable.layer4_settings_sliders
    LayerIconName.BrandMark -> if (filled) R.drawable.layer4_brand_mark_active else R.drawable.layer4_brand_mark
}

@Composable
fun LayerIcon(
    name: LayerIconName,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color = LocalContentColor.current,
    filled: Boolean = false
) {
    val reduced = layer4ReducedMotion()
    val scale by animateFloatAsState(if (filled && !reduced) 1.06f else 1f,
        animationSpec = spring(dampingRatio = 0.80f, stiffness = 430f), label = "layer4_icon")
    Icon(painter = painterResource(iconResource(name, filled)), contentDescription = contentDescription,
        tint = tint, modifier = modifier.size(size).graphicsLayer { scaleX = scale; scaleY = scale })
}
