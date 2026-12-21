package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import com.example.layer.design.v4.LocalLayer4ReducedMotion
import com.example.layer.design.v4.Layer4Object
import com.example.layer.design.v4.Layer4Asset
import com.example.layer.design.v4.Layer4Playback
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.layer.adapters.SupabaseStorageAdapter
import com.example.layer.app.LayerViewModel
import com.example.layer.core.location.PositioningManager
import com.example.layer.data.repository.LayerLocalPrefs
import com.example.layer.data.repository.LayerRepository
import com.example.layer.data.repository.PreferencesRepository
import com.example.layer.design.components.FloatingStatusBanner
import com.example.layer.design.components.PlayfulParticleBurst
import com.example.layer.design.graphics.DropCapsule3D
import com.example.layer.design.icons.LayerIcon
import com.example.layer.design.icons.LayerIconName
import com.example.layer.design.motion.MotionTokens
import com.example.layer.features.auth.AuthScreen
import com.example.layer.features.auth.signOut
import com.example.layer.features.chat.ChatScreen
import com.example.layer.features.drop.DropSheet
import com.example.layer.features.friends.FriendsScreen
import com.example.layer.features.library.LibraryScreen
import com.example.layer.features.map.MapScreen
import com.example.layer.features.pick.ObjectDetailSheet
import com.example.layer.features.settings.NotificationsScreen
import com.example.layer.features.settings.SettingsScreen
import com.example.layer.features.spaces.SpacesScreen
import com.example.ui.theme.LayerTheme
import com.example.ui.theme.LayerThemeTokens
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay

private enum class MainTab { MAP, FRIENDS, CHAT, LIBRARY }
private enum class OverlayScreen { NONE, SPACES, NOTIFICATIONS, SETTINGS }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LayerAppRoot()
        }
    }
}

@Composable
private fun LayerAppRoot() {
    val context = LocalContext.current
    val prefsRepo = remember { PreferencesRepository(context.applicationContext) }
    val prefs by prefsRepo.prefsFlow.collectAsStateWithLifecycle(initialValue = LayerLocalPrefs())
    val systemDark = isSystemInDarkTheme()
    val isDark = prefs.darkModeOverride ?: systemDark

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth -> currentUser = auth.currentUser }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LayerTheme(darkTheme = isDark) {
      CompositionLocalProvider(LocalLayer4ReducedMotion provides prefs.reducedMotion) {
        if (currentUser == null) {
            AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
        } else {
            val uid = currentUser!!.uid
            key(uid) {
                val vm: LayerViewModel = viewModel(
                    key = uid,
                    factory = viewModelFactory {
                        initializer {
                            LayerViewModel(
                                currentUserId = uid,
                                repository = LayerRepository(context.applicationContext),
                                prefsRepo = prefsRepo,
                                positioning = PositioningManager(context.applicationContext),
                                storageAdapter = SupabaseStorageAdapter(context.applicationContext)
                            )
                        }
                    }
                )
                LayerMainShell(viewModel = vm, isDark = isDark)
            }
        }
      }
    }
}

@Composable
private fun LayerMainShell(viewModel: LayerViewModel, isDark: Boolean) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var activeTab by remember { mutableStateOf(MainTab.MAP) }
    var overlay by remember { mutableStateOf(OverlayScreen.NONE) }
    var activeChatRoomId by remember { mutableStateOf<String?>(null) }

    val prefs by viewModel.localPrefs.collectAsStateWithLifecycle()
    val profile by viewModel.myProfile.collectAsStateWithLifecycle()
    val privateSettings by viewModel.privateSettings.collectAsStateWithLifecycle()
    val position by viewModel.position.collectAsStateWithLifecycle()
    val azimuth by viewModel.azimuthDeg.collectAsStateWithLifecycle()
    val posStatus by viewModel.positioningStatus.collectAsStateWithLifecycle()
    val hasPerm by viewModel.hasLocationPermission.collectAsStateWithLifecycle()
    val objects by viewModel.spatialObjects.collectAsStateWithLifecycle()
    val links by viewModel.objectLinks.collectAsStateWithLifecycle()
    val spaces by viewModel.spaces.collectAsStateWithLifecycle()
    val friendships by viewModel.friendships.collectAsStateWithLifecycle()
    val discoverableUsers by viewModel.discoverableUsers.collectAsStateWithLifecycle()
    val presenceList by viewModel.sharedPresence.collectAsStateWithLifecycle()
    val library by viewModel.libraryEntries.collectAsStateWithLifecycle()
    val chats by viewModel.chats.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val selectedObj by viewModel.selectedObject.collectAsStateWithLifecycle()
    val selectedContent by viewModel.selectedContent.collectAsStateWithLifecycle()
    val claiming by viewModel.claiming.collectAsStateWithLifecycle()
    val banner by viewModel.banner.collectAsStateWithLifecycle()
    val lastRipple by viewModel.lastDropRipple.collectAsStateWithLifecycle()
    val burstKey by viewModel.celebrationBurstKey.collectAsStateWithLifecycle()
    val mapFocus by viewModel.mapFocusTarget.collectAsStateWithLifecycle()
    val pendingCoords by viewModel.pendingDropCoords.collectAsStateWithLifecycle()
    val crosshair by viewModel.crosshairMode.collectAsStateWithLifecycle()
    val dropSheetOpen by viewModel.dropSheetOpen.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val sharePrecision by viewModel.activeSharePrecision.collectAsStateWithLifecycle()
    val isUploading by viewModel.isUploading.collectAsStateWithLifecycle()
    val uploadProgress by viewModel.uploadProgress.collectAsStateWithLifecycle()

    val unreadCount = remember(notifications) { notifications.count { !it.seen } }

    val acceptedFriends = remember(friendships, discoverableUsers, viewModel.currentUserId) {
        val ids = friendships.filter { it.status == "ACCEPTED" }
            .flatMap { it.memberUids }
            .filter { it != viewModel.currentUserId }
            .toSet()
        discoverableUsers.filter { it.userId in ids }
    }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val ok = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        viewModel.positioning.startTracking(ok)
    }

    LaunchedEffect(Unit) {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (fine || coarse) {
            viewModel.positioning.startTracking(true)
        } else {
            permLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        }
    }

    LaunchedEffect(banner?.id) {
        if (banner != null) {
            delay(3200L)
            viewModel.clearBanner()
        }
    }

    if (overlay != OverlayScreen.NONE) {
        BackHandler { overlay = OverlayScreen.NONE }
    } else if (activeTab != MainTab.MAP) {
        BackHandler { activeTab = MainTab.MAP }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Keep MapScreen ALWAYS mounted so switching tabs/overlays never destroys MapView
        MapScreen(
            isDark = isDark,
            prefs = prefs,
            profile = profile,
            currentPosition = position,
            azimuthDeg = azimuth,
            positioningStatus = posStatus,
            hasPermission = hasPerm,
            objects = objects,
            links = links,
            spaces = spaces,
            friendsPresence = presenceList,
            selectedObject = selectedObj,
            unreadNotifications = unreadCount,
            searchQuery = searchQuery,
            crosshairMode = crosshair,
            mapFocusTarget = mapFocus,
            lastDropRipple = lastRipple,
            currentUserId = viewModel.currentUserId,
            onSearchChange = viewModel::setSearchQuery,
            onSelectObject = viewModel::selectObject,
            onRequestLocationPermission = {
                permLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
            },
            onRefreshLocation = { viewModel.positioning.requestSingleRefresh() },
            onLongPressDrop = { lat, lng -> viewModel.openDropSheet(lat to lng) },
            onConfirmCrosshairDrop = { lat, lng -> viewModel.openDropSheet(lat to lng) },
            onCancelCrosshair = { viewModel.setCrosshairMode(false) },
            onOpenNotifications = { overlay = OverlayScreen.NOTIFICATIONS },
            onOpenSpaces = { overlay = OverlayScreen.SPACES },
            onOpenProfile = { overlay = OverlayScreen.SETTINGS },
            onToggleLayer = viewModel::toggleLayer,
            onToggle3d = viewModel::setMap3d,
            onToggleVectorTiles = viewModel::setVectorTiles,
            onClearFocus = viewModel::clearMapFocus
        )

        AnimatedVisibility(
            visible = overlay == OverlayScreen.NONE && activeTab == MainTab.FRIENDS,
            enter = fadeIn() + slideInVertically { it / 16 },
            exit = fadeOut() + slideOutVertically { it / 16 }
        ) {
            FriendsScreen(
                currentUserId = viewModel.currentUserId,
                myProfile = profile,
                friendships = friendships,
                discoverableUsers = discoverableUsers,
                presenceList = presenceList,
                sharePrecision = sharePrecision,
                sharingDurationMinutes = prefs.sharingDurationMinutes,
                reducedMotion = prefs.reducedMotion,
                onToggleGhostMode = viewModel::setGhostMode,
                onChangePrecision = viewModel::setSharePrecision,
                onChangeSharingDuration = viewModel::setSharingDurationMinutes,
                onPublishNow = { dur -> viewModel.publishPresenceToFriends(dur) },
                onSendRequest = viewModel::sendFriendRequest,
                onAcceptRequest = viewModel::acceptFriend,
                onRemoveFriend = viewModel::removeFriend,
                onOpenChat = { uid, name ->
                    viewModel.startDirectChat(uid, name) { roomId ->
                        activeChatRoomId = roomId
                        activeTab = MainTab.CHAT
                    }
                },
                onShowOnMap = { lat, lng ->
                    activeTab = MainTab.MAP
                    viewModel.focusMapOn(lat, lng)
                },
                onBlockUser = viewModel::blockUser
            )
        }

        AnimatedVisibility(
            visible = overlay == OverlayScreen.NONE && activeTab == MainTab.CHAT,
            enter = fadeIn() + slideInVertically { it / 16 },
            exit = fadeOut() + slideOutVertically { it / 16 }
        ) {
            ChatScreen(
                currentUserId = viewModel.currentUserId,
                chats = chats,
                activeRoomId = activeChatRoomId,
                currentPosition = position,
                myObjects = objects.filter { it.ownerId == viewModel.currentUserId },
                reducedMotion = prefs.reducedMotion,
                observeMessages = viewModel::observeMessages,
                onOpenRoom = { activeChatRoomId = it },
                onSendMessage = { room, type, text, refId, refTitle, lat, lng ->
                    viewModel.sendMessage(room, type, text, refId, refTitle, null, lat, lng)
                },
                onShowLocationOnMap = { lat, lng ->
                    activeTab = MainTab.MAP
                    viewModel.focusMapOn(lat, lng)
                }
            )
        }

        AnimatedVisibility(
            visible = overlay == OverlayScreen.NONE && activeTab == MainTab.LIBRARY,
            enter = fadeIn() + slideInVertically { it / 16 },
            exit = fadeOut() + slideOutVertically { it / 16 }
        ) {
            LibraryScreen(
                entries = library,
                reducedMotion = prefs.reducedMotion,
                onShowOnMap = { lat, lng ->
                    activeTab = MainTab.MAP
                    viewModel.focusMapOn(lat, lng)
                },
                onReDrop = {
                    activeTab = MainTab.MAP
                    viewModel.openDropSheet(null)
                },
                onDeleteEntry = viewModel::deleteLibraryEntry
            )
        }

        AnimatedVisibility(
            visible = overlay == OverlayScreen.SPACES,
            enter = fadeIn() + slideInVertically { it / 12 },
            exit = fadeOut() + slideOutVertically { it / 12 }
        ) {
            SpacesScreen(
                currentUserId = viewModel.currentUserId,
                currentPosition = position,
                spaces = spaces,
                reducedMotion = prefs.reducedMotion,
                onBack = { overlay = OverlayScreen.NONE },
                onCreateSpace = viewModel::createSpace,
                onToggleJoin = viewModel::toggleJoinSpace,
                onFocusMap = { lat, lng ->
                    overlay = OverlayScreen.NONE
                    activeTab = MainTab.MAP
                    viewModel.focusMapOn(lat, lng)
                }
            )
        }

        AnimatedVisibility(
            visible = overlay == OverlayScreen.NOTIFICATIONS,
            enter = fadeIn() + slideInVertically { -it / 10 },
            exit = fadeOut() + slideOutVertically { -it / 10 }
        ) {
            NotificationsScreen(
                notifications = notifications,
                reducedMotion = prefs.reducedMotion,
                onBack = { overlay = OverlayScreen.NONE },
                onMarkSeen = viewModel::markNotificationSeen
            )
        }

        AnimatedVisibility(
            visible = overlay == OverlayScreen.SETTINGS,
            enter = fadeIn() + slideInVertically { it / 12 },
            exit = fadeOut() + slideOutVertically { it / 12 }
        ) {
            SettingsScreen(
                isDark = isDark,
                prefs = prefs,
                profile = profile,
                privateSettings = privateSettings,
                storageAdapter = viewModel.storageAdapter,
                onBack = { overlay = OverlayScreen.NONE },
                onUpdateProfile = viewModel::updateProfile,
                onSetThemeMode = viewModel::setThemeMode,
                onToggleReducedMotion = viewModel::setReducedMotion,
                onToggleGhostMode = viewModel::setGhostMode,
                onToggleNotifPref = viewModel::updateNotificationPref,
                onSaveSupabaseConfig = viewModel::saveSupabaseConfig,
                onSignOut = {
                    viewModel.positioning.stopTracking()
                    signOut(credentialManager, scope)
                },
                onDeleteAccountData = {
                    viewModel.deleteAccountData {
                        viewModel.positioning.stopTracking()
                        signOut(credentialManager, scope)
                    }
                }
            )
        }

        // LAYER 3.0 Flat Shadowless Bottom Navigation with iconic 3D DropCapsule center
        if (overlay == OverlayScreen.NONE && !crosshair) {
            LayerBottomNavBar(
                activeTab = activeTab,
                onSelectTab = { activeTab = it },
                onDropClick = {
                    activeTab = MainTab.MAP
                    viewModel.openDropSheet(null)
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        PlayfulParticleBurst(
            triggerKey = burstKey,
            reducedMotion = prefs.reducedMotion,
            modifier = Modifier.fillMaxSize()
        )

        FloatingStatusBanner(
            visible = banner != null,
            message = banner?.message ?: "",
            isError = banner?.isError == true,
            onDismiss = viewModel::clearBanner,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 68.dp)
        )
    }

    selectedObj?.let { obj ->
        ObjectDetailSheet(
            obj = obj,
            content = selectedContent,
            pickState = viewModel.computePickState(obj),
            distanceMeters = viewModel.currentDistanceTo(obj),
            accuracyMeters = position?.accuracyMeters,
            currentUserId = viewModel.currentUserId,
            allObjects = objects,
            claiming = claiming,
            onRequestMediaUrl = viewModel::getSignedMediaUrl,
            onDismiss = { viewModel.selectObject(null) },
            onPick = { viewModel.performPick(obj) },
            onDelete = { viewModel.deleteObject(obj.id) },
            onRevoke = { viewModel.revokeObject(obj.id) },
            onRelocateHere = {
                position?.let { viewModel.relocateObject(obj.id, it.latitude, it.longitude) }
            },
            onLinkTo = { targetId, label -> viewModel.linkObjects(obj.id, targetId, label) },
            onReport = { reason -> viewModel.report(obj.id, "OBJECT", reason) },
            onBlockCreator = { viewModel.blockUser(obj.creatorId) },
            onReDropFromHere = {
                viewModel.selectObject(null)
                viewModel.openDropSheet(null)
            }
        )
    }

    if (dropSheetOpen) {
        DropSheet(
            currentPosition = position,
            customCoords = pendingCoords,
            spaces = spaces,
            friends = acceptedFriends,
            storageAdapter = viewModel.storageAdapter,
            isUploading = isUploading,
            uploadProgress = uploadProgress,
            onCancelUpload = viewModel::cancelUpload,
            onDismiss = { viewModel.closeDropSheet() },
            onStartCrosshairPick = {
                viewModel.closeDropSheet()
                activeTab = MainTab.MAP
                viewModel.setCrosshairMode(true)
            },
            onSubmitDrop = viewModel::performDrop,
            onSaveDraft = viewModel::saveDraft
        )
    }
}

@Composable
private fun LayerBottomNavBar(
    activeTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    onDropClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LayerThemeTokens.colors
    val dropInteraction = remember { MutableInteractionSource() }
    val dropPressed by dropInteraction.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    val dropScale by animateFloatAsState(
        targetValue = if (dropPressed) 0.88f else 1f,
        animationSpec = MotionTokens.TactileSpring,
        label = "drop_capsule_scale"
    )

    Surface(
        color = colors.surface.copy(alpha = 0.96f),
        contentColor = colors.textPrimary,
        shadowElevation = 0.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            HorizontalDivider(thickness = 0.5.dp, color = colors.divider)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .height(64.dp)
                    .padding(horizontal = 4.dp)
            ) {
                NavTabItem(LayerIconName.Map, "マップ", activeTab == MainTab.MAP, "nav_map") { onSelectTab(MainTab.MAP) }
                NavTabItem(LayerIconName.Friends, "友達", activeTab == MainTab.FRIENDS, "nav_friends") { onSelectTab(MainTab.FRIENDS) }

                // Central bespoke 3D DropCapsule object (zero black pill ring!)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(56.dp)
                        .graphicsLayer {
                            scaleX = dropScale
                            scaleY = dropScale
                        }
                        .clickable(
                            interactionSource = dropInteraction,
                            indication = null
                        ) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDropClick()
                        }
                        .testTag("nav_drop_fab")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Layer4Object(Layer4Asset.DROP, size = 42.dp, description = null,
                            playback = if (dropPressed) Layer4Playback.ONCE else Layer4Playback.IDLE,
                            eventId = if (dropPressed) 1L else 0L)
                        Text("置く", fontSize = 11.sp, color = colors.textPrimary, fontWeight = FontWeight.SemiBold)
                    }
                }

                NavTabItem(LayerIconName.Chat, "トーク", activeTab == MainTab.CHAT, "nav_chat") { onSelectTab(MainTab.CHAT) }
                NavTabItem(LayerIconName.Library, "コレクション", activeTab == MainTab.LIBRARY, "nav_library") { onSelectTab(MainTab.LIBRARY) }
            }
        }
    }
}

@Composable
private fun NavTabItem(
    icon: LayerIconName,
    label: String,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    val colors = LayerThemeTokens.colors
    val tint = if (selected) colors.textPrimary else colors.textTertiary
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.06f else 1f,
        animationSpec = MotionTokens.CrispSpring,
        label = "nav_tab_scale"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .size(width = 68.dp, height = 56.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .testTag(tag)
    ) {
        Box(
            modifier = Modifier.graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
        ) {
            LayerIcon(
                name = icon,
                contentDescription = label,
                size = 24.dp,
                tint = tint,
                filled = selected
            )
        }
        Spacer(Modifier.height(3.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = tint
        )
        if (selected) {
            Spacer(Modifier.height(2.dp))
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(colors.brandAction)
            )
        }
    }
}
