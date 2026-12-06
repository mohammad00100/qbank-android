package shop.jokerx.qbank.ui.screens
import androidx.compose.material.icons.automirrored.filled.List

import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import coil.compose.AsyncImage
import shop.jokerx.qbank.R
import shop.jokerx.qbank.data.local.PostEntity
import shop.jokerx.qbank.data.repository.toEntity
import shop.jokerx.qbank.ui.components.*
import shop.jokerx.qbank.ui.theme.CockpitNavy
import shop.jokerx.qbank.ui.theme.QbankCobalt
import shop.jokerx.qbank.core.security.BiometricLockHelper
import shop.jokerx.qbank.core.theme.AppLanguage
import shop.jokerx.qbank.core.theme.AppThemeMode
import shop.jokerx.qbank.core.storage.DraftStore
import shop.jokerx.qbank.core.storage.LocalCacheHelper
import shop.jokerx.qbank.core.theme.ReadingFontScale
import shop.jokerx.qbank.core.theme.ThemePrefs
import shop.jokerx.qbank.core.worker.StudyReminderWorker
import shop.jokerx.qbank.ui.viewmodel.MainViewModel

enum class BottomTab { HOME, SEARCH, QBANK, ALERTS, PROFILE }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppShell(initialDeepLink: String? = null, initialShortcut: String? = null, viewModel: MainViewModel = hiltViewModel()) {
    var activeTab by remember { mutableStateOf(BottomTab.HOME) }
    var showLoginDialog by remember { mutableStateOf(false) }
    var showComposerDialog by remember { mutableStateOf(false) }
    var showComplianceSheet by remember { mutableStateOf(false) }
    var editingPost by remember { mutableStateOf<PostEntity?>(null) }
    var lightboxImageUrl by remember { mutableStateOf<String?>(null) }
    var showEditProfile by remember { mutableStateOf(false) }
    var showProgressSheet by remember { mutableStateOf(false) }
    var showCertificateSheet by remember { mutableStateOf(false) }
    var showArticlesSheet by remember { mutableStateOf(false) }
    var showPaywallSheet by remember { mutableStateOf(false) }
    var showModulesSheet by remember { mutableStateOf(false) }
    val activeArticle by viewModel.activeArticle.collectAsStateWithLifecycle()
    val platformNotice by viewModel.platformNotice.collectAsStateWithLifecycle()
    val isTablet = LocalConfiguration.current.screenWidthDp >= 720
    val licences by viewModel.licences.collectAsStateWithLifecycle()
    val allowance by viewModel.allowance.collectAsStateWithLifecycle()
    val subscription by viewModel.subscription.collectAsStateWithLifecycle()
    val plans by viewModel.plans.collectAsStateWithLifecycle()
    val decisions by viewModel.decisions.collectAsStateWithLifecycle()
    val dataRequests by viewModel.dataRequests.collectAsStateWithLifecycle()
    val mfaSecret by viewModel.mfaSecret.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val session by viewModel.session.collectAsStateWithLifecycle()
    val commentsState by viewModel.commentsState.collectAsStateWithLifecycle()
    val commentLikedIds by viewModel.commentLikedIds.collectAsStateWithLifecycle()
    val followSheet by viewModel.followSheet.collectAsStateWithLifecycle()
    val activeResultReview by viewModel.activeResultReview.collectAsStateWithLifecycle()
    val learningProgress by viewModel.learningProgress.collectAsStateWithLifecycle()
    val selectedModuleExams by viewModel.selectedModuleExams.collectAsStateWithLifecycle()
    val activePromotion by viewModel.activePromotion.collectAsStateWithLifecycle()
    val activeCertificate by viewModel.activeCertificate.collectAsStateWithLifecycle()
    val certificateError by viewModel.certificateVerifyError.collectAsStateWithLifecycle()
    val articlesArchive by viewModel.articlesArchive.collectAsStateWithLifecycle()
    val articlesNextCursor by viewModel.articlesNextCursor.collectAsStateWithLifecycle()
    val activeSponsorAd by viewModel.activeSponsorAd.collectAsStateWithLifecycle()
    val modulesDirectory by viewModel.modulesDirectory.collectAsStateWithLifecycle()
    val memberSheet by viewModel.memberSheet.collectAsStateWithLifecycle()
    val materialsSheet by viewModel.materialsSheet.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val context = LocalContext.current

    LaunchedEffect(initialDeepLink) { if (!initialDeepLink.isNullOrBlank()) viewModel.handleIncomingDeepLink(initialDeepLink) }
    LaunchedEffect(initialShortcut) {
        when (initialShortcut) {
            "new_post" -> { activeTab = BottomTab.HOME; if (session.isSignedIn) showComposerDialog = true else showLoginDialog = true }
            "qbank", "mistakes" -> { activeTab = BottomTab.QBANK }
        }
    }
    // Predictive Back Gesture: return to Home tab smoothly before leaving app
    BackHandler(enabled = activeTab != BottomTab.HOME) {
        activeTab = BottomTab.HOME
    }
    LaunchedEffect(Unit) {
        viewModel.loadPlatformConfig()
        viewModel.checkActivePromotion()
        viewModel.refreshSponsorAd()
    }
    LaunchedEffect(Unit) { viewModel.uiMessage.collect { snackbarHostState.showSnackbar(it) } }

    val sharePost: (PostEntity) -> Unit = { post ->
        viewModel.preparePostShare(post.id, post.title, post.publicUrl) { title, url ->
            val intent = Intent(Intent.ACTION_SEND).apply {
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_TEXT, "$title\n$url")
                type = "text/plain"
            }
            context.startActivity(Intent.createChooser(intent, title))
        }
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column {
                TopAppBar(
                    scrollBehavior = scrollBehavior,
                    title = { Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge, color = QbankCobalt) },
                    actions = {
                        TextButton(onClick = { viewModel.loadArticlesArchive(true); showArticlesSheet = true }) {
                            Text(stringResource(R.string.articles_short), style = MaterialTheme.typography.labelLarge)
                        }
                        IconButton(onClick = { activeTab = BottomTab.SEARCH }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Outlined.Search, stringResource(R.string.nav_search))
                        }
                        if (!session.isSignedIn) {
                            TextButton(onClick = { showLoginDialog = true }, modifier = Modifier.padding(end = 6.dp)) {
                                Text(stringResource(R.string.sign_in), fontWeight = FontWeight.SemiBold)
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        scrolledContainerColor = MaterialTheme.colorScheme.surface
                    )
                )
                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
            }
        },
        bottomBar = {
            if (!isTablet) Column {
                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
                val navItemColors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
                    NavigationBarItem(
                        colors = navItemColors,
                        selected = activeTab == BottomTab.HOME,
                        onClick = { activeTab = BottomTab.HOME },
                        icon = { Icon(if (activeTab == BottomTab.HOME) Icons.Filled.Home else Icons.Outlined.Home, null) },
                        label = { Text(stringResource(R.string.nav_home), maxLines = 1) }
                    )
                    NavigationBarItem(
                        colors = navItemColors,
                        selected = activeTab == BottomTab.SEARCH,
                        onClick = { activeTab = BottomTab.SEARCH },
                        icon = { Icon(if (activeTab == BottomTab.SEARCH) Icons.Filled.Search else Icons.Outlined.Search, null) },
                        label = { Text(stringResource(R.string.nav_search), maxLines = 1) }
                    )
                    NavigationBarItem(
                        colors = navItemColors,
                        selected = activeTab == BottomTab.QBANK,
                        onClick = { activeTab = BottomTab.QBANK },
                        icon = { Icon(Icons.AutoMirrored.Filled.List, null) },
                        label = { Text(stringResource(R.string.nav_qbank), maxLines = 1) }
                    )
                    NavigationBarItem(
                        colors = navItemColors,
                        selected = activeTab == BottomTab.ALERTS,
                        onClick = { activeTab = BottomTab.ALERTS; viewModel.refreshNotifications() },
                        icon = { Icon(if (activeTab == BottomTab.ALERTS) Icons.Filled.Notifications else Icons.Outlined.Notifications, null) },
                        label = { Text(stringResource(R.string.nav_notifications), maxLines = 1) }
                    )
                    NavigationBarItem(
                        colors = navItemColors,
                        selected = activeTab == BottomTab.PROFILE,
                        onClick = { activeTab = BottomTab.PROFILE; viewModel.loadProfileExtras() },
                        icon = { Icon(if (activeTab == BottomTab.PROFILE) Icons.Filled.Person else Icons.Outlined.Person, null) },
                        label = { Text(stringResource(R.string.nav_profile), maxLines = 1) }
                    )
                }
            }
        }
    ) { padding ->
        Row(Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.background)) {
            if (isTablet) {
                NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                    NavigationRailItem(selected = activeTab == BottomTab.HOME, onClick = { activeTab = BottomTab.HOME }, icon = { Icon(Icons.Filled.Home, null) }, label = { Text(stringResource(R.string.nav_home)) })
                    NavigationRailItem(selected = activeTab == BottomTab.SEARCH, onClick = { activeTab = BottomTab.SEARCH }, icon = { Icon(Icons.Filled.Search, null) }, label = { Text(stringResource(R.string.nav_search)) })
                    NavigationRailItem(selected = activeTab == BottomTab.QBANK, onClick = { activeTab = BottomTab.QBANK }, icon = { Icon(Icons.AutoMirrored.Filled.List, null) }, label = { Text(stringResource(R.string.nav_qbank)) })
                    NavigationRailItem(selected = activeTab == BottomTab.ALERTS, onClick = { activeTab = BottomTab.ALERTS; viewModel.refreshNotifications() }, icon = { Icon(Icons.Filled.Notifications, null) }, label = { Text(stringResource(R.string.nav_notifications)) })
                    NavigationRailItem(selected = activeTab == BottomTab.PROFILE, onClick = { activeTab = BottomTab.PROFILE; viewModel.loadProfileExtras() }, icon = { Icon(Icons.Filled.Person, null) }, label = { Text(stringResource(R.string.nav_profile)) })
                }
            }
            Column(Modifier.weight(1f).fillMaxHeight()) {
                AnimatedVisibility(visible = !platformNotice.isNullOrBlank()) {
                    Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primaryContainer).padding(horizontal = 16.dp, vertical = 8.dp)) {
                        Text(platformNotice.orEmpty(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
                AnimatedVisibility(visible = activePromotion?.show == true) {
                    Row(
                        modifier = Modifier.fillMaxWidth().background(QbankCobalt.copy(alpha = 0.10f)).padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = activePromotion?.reason?.takeIf { it.isNotBlank() } ?: stringResource(R.string.promo_banner_default),
                            style = MaterialTheme.typography.labelMedium,
                            color = QbankCobalt,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { viewModel.loadV6AccountExtras(); showPaywallSheet = true }) {
                            Text(stringResource(R.string.view_plans))
                        }
                        IconButton(onClick = viewModel::dismissActivePromotion, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Filled.Close, null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            AnimatedVisibility(visible = activeSponsorAd != null) {
                activeSponsorAd?.let { ad ->
                    Row(
                        modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant).padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(ad.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            if (ad.body.isNotBlank()) Text(ad.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                        }
                        if (!ad.targetUrl.isNullOrBlank() && ad.targetUrl.startsWith("https://")) {
                            TextButton(onClick = { CustomTabsIntent.Builder().build().launchUrl(context, Uri.parse(ad.targetUrl)) }) {
                                Text(ad.ctaLabel ?: "Open")
                            }
                        }
                        IconButton(onClick = viewModel::dismissSponsorAd, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Filled.Close, null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
            AnimatedVisibility(visible = !isOnline) {
                Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.errorContainer).padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Warning, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.offline_banner), style = MaterialTheme.typography.labelMedium)
                }
            }
            when (activeTab) {
                BottomTab.HOME -> HomeFeedTab(
                    viewModel = viewModel,
                    onOpenComposer = { if (session.isSignedIn) showComposerDialog = true else showLoginDialog = true },
                    onEditPost = { editingPost = it },
                    onOpenLightbox = { lightboxImageUrl = it },
                    onShare = sharePost
                )
                BottomTab.SEARCH -> DiscoverTab(viewModel = viewModel, onShare = sharePost)
                BottomTab.QBANK -> QbankStudyTab(viewModel = viewModel, isSignedIn = session.isSignedIn, onSignInClick = { showLoginDialog = true }, onOpenProgress = { viewModel.loadLearningProgress(); showProgressSheet = true }, onOpenModules = { viewModel.loadModulesDirectory(); showModulesSheet = true })
                BottomTab.ALERTS -> NotificationsTab(viewModel = viewModel)
                BottomTab.PROFILE -> ProfileTab(viewModel = viewModel, onSignInClick = { showLoginDialog = true }, onOpenCompliance = { viewModel.loadV6AccountExtras(); showComplianceSheet = true }, onEditProfile = { showEditProfile = true }, onOpenCertificateVerify = { showCertificateSheet = true }, onOpenUpgrade = { viewModel.loadV6AccountExtras(); showPaywallSheet = true }, onOpenProgress = { viewModel.loadLearningProgress(); showProgressSheet = true }, onEditPost = { editingPost = it }, onOpenLightbox = { lightboxImageUrl = it }, onShare = sharePost)
            }
            }
        }
    }

    ZoomableImageLightbox(imageUrl = lightboxImageUrl, onDismiss = { lightboxImageUrl = null })
    ArticleReaderScreen(article = activeArticle, onDismiss = viewModel::closeArticle)

    CommentsBottomSheet(
        state = commentsState,
        currentUserId = session.userId,
        likedCommentIds = commentLikedIds,
        onDismiss = viewModel::closeComments,
        onLoadMore = viewModel::loadMoreComments,
        onReplyTo = viewModel::setReplyTarget,
        onToggleLikeComment = viewModel::toggleCommentLike,
        onHideOwnComment = viewModel::hideOwnComment,
        onSubmit = viewModel::submitComment
    )

    MemberProfileBottomSheet(
        state = memberSheet,
        onDismiss = viewModel::closeMemberProfile,
        onToggleFollow = viewModel::toggleFollowMember,
        onBlock = viewModel::blockActiveMember,
        onOpenConnections = { uid, uname, tab ->
            viewModel.closeMemberProfile()
            viewModel.openFollowConnections(uid, uname, tab)
        }
    )

    FollowConnectionsSheet(
        state = followSheet,
        onDismiss = viewModel::closeFollowConnections,
        onSwitchTab = viewModel::switchFollowTab,
        onLoadMore = viewModel::loadMoreFollowConnections,
        onOpenMember = { uid ->
            viewModel.closeFollowConnections()
            viewModel.openMemberProfile(uid)
        }
    )

    PastResultReviewSheet(
        review = activeResultReview,
        onDismiss = viewModel::closePastResultReview
    )

    LearningProgressSheet(
        isOpen = showProgressSheet,
        items = learningProgress,
        selectedModuleExams = selectedModuleExams,
        onDismiss = { showProgressSheet = false; viewModel.clearSelectedModuleExams() },
        onOpenModuleExams = viewModel::loadModuleExams,
        onClearModuleExams = viewModel::clearSelectedModuleExams,
        onStartExam = { examId -> viewModel.startExam(examId) }
    )

    CertificateViewerSheet(
        isOpen = showCertificateSheet,
        certificate = activeCertificate,
        errorMessage = certificateError,
        onDismiss = { showCertificateSheet = false; viewModel.clearActiveCertificate() },
        onVerifyCode = viewModel::verifyCertificateDetailCode
    )

    ArticlesArchiveSheet(
        isOpen = showArticlesSheet,
        articles = articlesArchive,
        hasMore = !articlesNextCursor.isNullOrBlank(),
        onDismiss = { showArticlesSheet = false },
        onLoadMore = { viewModel.loadArticlesArchive(reset = false) },
        onOpenArticle = { art ->
            val slug = art.publicUrl.substringAfterLast("/").ifBlank { art.id }
            viewModel.openArticle(slug)
        }
    )

    PaywallUpgradeSheet(
        isOpen = showPaywallSheet,
        plans = plans,
        onDismiss = { showPaywallSheet = false },
        onUpgradeCard = { planId ->
            viewModel.startPlanCheckout(planId) { httpsUrl ->
                CustomTabsIntent.Builder().build().launchUrl(context, Uri.parse(httpsUrl))
            }
        },
        onUpgradeCrypto = { planId ->
            viewModel.startCryptoCheckout(planId) { httpsUrl ->
                CustomTabsIntent.Builder().build().launchUrl(context, Uri.parse(httpsUrl))
            }
        }
    )

    ModulesDirectorySheet(
        isOpen = showModulesSheet,
        modules = modulesDirectory,
        onDismiss = { showModulesSheet = false },
        onOpenModuleMaterials = { slug, name -> viewModel.openModuleMaterials(slug, name) }
    )

    StudyMaterialsBottomSheet(
        state = materialsSheet,
        onDismiss = viewModel::closeMaterials,
        onToggleComplete = viewModel::toggleMaterialDone
    )

    if (showLoginDialog) {
        UnifiedAuthDialog(
            licences = licences,
            onLoadLicences = viewModel::loadLicences,
            onDismiss = { showLoginDialog = false },
            onSignIn = { email, pass, otp -> viewModel.signIn(email, pass, otp) { showLoginDialog = false } },
            onRegister = { name, email, pass, licId -> viewModel.registerAccount(name, email, pass, licId) { showLoginDialog = false } },
            onForgotPassword = viewModel::requestPasswordReset
        )
    }

    AccountComplianceSheet(
        isOpen = showComplianceSheet,
        allowance = allowance,
        subscription = subscription,
        plans = plans,
        decisions = decisions,
        dataRequests = dataRequests,
        mfaSecret = mfaSecret,
        onDismiss = { showComplianceSheet = false },
        onStartMfa = viewModel::startMfaSetup,
        onConfirmMfa = viewModel::confirmEnableMfa,
        onRequestData = viewModel::requestPrivacyData,
        onUpgradePlan = { planId ->
            viewModel.startPlanCheckout(planId) { httpsUrl ->
                CustomTabsIntent.Builder().build().launchUrl(context, Uri.parse(httpsUrl))
            }
        },
        onUpgradeCrypto = { planId ->
            viewModel.startCryptoCheckout(planId) { httpsUrl ->
                CustomTabsIntent.Builder().build().launchUrl(context, Uri.parse(httpsUrl))
            }
        },
        onOpenBillingPortal = {
            viewModel.openBillingPortal { httpsUrl ->
                CustomTabsIntent.Builder().build().launchUrl(context, Uri.parse(httpsUrl))
            }
        },
        onCancelSubscription = viewModel::cancelUserSubscription,
        onResumeSubscription = viewModel::resumeUserSubscription,
        onRequestEmailVerify = viewModel::requestEmailVerificationCode,
        onConfirmEmailVerify = viewModel::confirmEmailVerificationCode,
        onDownloadExport = { exportId ->
            viewModel.downloadPrivacyExportFile(exportId) { file ->
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/json"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(intent, file.name))
            }
        },
        onAppeal = viewModel::appealDecision
    )

    editingPost?.let { target ->
        var t by remember(target.id) { mutableStateOf(target.title) }
        var b by remember(target.id) { mutableStateOf(target.fullBody ?: target.bodyPreview) }
        AlertDialog(
            onDismissRequest = { editingPost = null },
            title = { Text("Edit Discussion") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(t, { t = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(b, { b = it }, label = { Text("Body") }, minLines = 4, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = { Button(onClick = { viewModel.editOwnPost(target, t, b) { editingPost = null } }, enabled = b.isNotBlank()) { Text("Save") } },
            dismissButton = { TextButton(onClick = { editingPost = null }) { Text("Cancel") } }
        )
    }

    if (showEditProfile) {
        EditProfileDialog(
            initialName = session.name,
            initialUsername = session.username.orEmpty(),
            licences = licences,
            onLoadLicences = viewModel::loadLicences,
            onDismiss = { showEditProfile = false },
            onSave = { n, u, ph, b, c, licId, pub, sLic, sInst, cInst ->
                viewModel.saveProfileEdits(n, u, ph, b, c, licId, pub, sLic, sInst, cInst) { showEditProfile = false }
            }
        )
    }

    if (showComposerDialog) {
        NewDiscussionDialog(
            onDismiss = { showComposerDialog = false },
            onPublish = { title, body, imgUri -> viewModel.publishDiscussion(title, body, imgUri) { showComposerDialog = false } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeFeedTab(viewModel: MainViewModel, onOpenComposer: () -> Unit, onEditPost: (PostEntity) -> Unit, onOpenLightbox: (String) -> Unit, onShare: (PostEntity) -> Unit) {
    val lazyPosts = viewModel.feedFlow.collectAsLazyPagingItems()
    val session by viewModel.session.collectAsStateWithLifecycle()
    val isRefreshing = lazyPosts.loadState.refresh is LoadState.Loading
    var activeFilter by remember { mutableStateOf("all") }

    PullToRefreshBox(isRefreshing = isRefreshing, onRefresh = { lazyPosts.refresh() }, modifier = Modifier.fillMaxSize()) {
        LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
            item(key = "composer_and_filters") {
                Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface)) {
                    ComposerPromptCard(session.avatarUrl, session.name, onOpenComposer)
                    HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
                    LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val chips = listOf("all" to "All", "discussion" to "Discussions", "article" to "Articles")
                        items(chips) { (key, label) ->
                            FilterChip(selected = activeFilter == key, onClick = { activeFilter = key }, label = { Text(label) }, shape = RoundedCornerShape(999.dp))
                        }
                    }
                }
            }
            if (isRefreshing && lazyPosts.itemCount == 0) {
                items(3) { PostCardSkeleton() }
            } else if (lazyPosts.itemCount == 0) {
                item(key = "empty") {
                    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(stringResource(R.string.empty_feed), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(14.dp))
                        Button(onClick = { lazyPosts.retry() }, shape = RoundedCornerShape(999.dp)) { Text(stringResource(R.string.retry)) }
                    }
                }
            }
            items(count = lazyPosts.itemCount, key = { i -> lazyPosts.peek(i)?.id ?: "idx_$i" }) { i ->
                val post = lazyPosts[i] ?: return@items
                if (activeFilter != "all" && post.type != activeFilter) return@items
                PostCard(
                    post = post,
                    onAuthorClick = { viewModel.openMemberProfile(post.authorId) },
                    onLike = { viewModel.onLike(post) },
                    onComment = { viewModel.openComments(post) },
                    onSave = { viewModel.onSave(post) },
                    onShare = { onShare(post) },
                    isOwnPost = session.isSignedIn && post.authorId == session.userId,
                    onEdit = { onEditPost(post) },
                    onDelete = { viewModel.deleteOwnPost(post) },
                    onImageClick = { onOpenLightbox(it) },
                    onReport = { viewModel.reportPost(post.id, "inappropriate") },
                    onExpandBody = { if (post.type == "article" && post.slug.isNotBlank()) viewModel.openArticle(post.slug) else viewModel.onExpandPost(post) }
                )
            }
            if (lazyPosts.loadState.append is LoadState.Loading) {
                item(key = "append_skeleton") { PostCardSkeleton() }
            }
        }
    }
}

@Composable
private fun DiscoverTab(viewModel: MainViewModel, onShare: (PostEntity) -> Unit) {
    val query by viewModel.searchQuery.collectAsStateWithLifecycle()
    val data by viewModel.searchData.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(horizontal = 16.dp, vertical = 10.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = viewModel::onSearchQueryChanged,
                placeholder = { Text(stringResource(R.string.search_placeholder)) },
                leadingIcon = { Icon(Icons.Outlined.Search, null) },
                singleLine = true,
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
        LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)) {
            items(data.posts.items, key = { it.id }) { dto ->
                val entity = dto.toEntity(0)
                PostCard(
                    post = entity,
                    onAuthorClick = { viewModel.openMemberProfile(entity.authorId) },
                    onLike = { viewModel.onLike(entity) },
                    onComment = { viewModel.openComments(entity) },
                    onSave = { viewModel.onSave(entity) },
                    onShare = { onShare(entity) },
                    onReport = { viewModel.reportPost(entity.id, "inappropriate") },
                    onExpandBody = { viewModel.onExpandPost(entity) }
                )
            }
        }
    }
}

@Composable
private fun NotificationsTab(viewModel: MainViewModel) {
    val items by viewModel.notifications.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        if (items.isNotEmpty()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = viewModel::markAllNotificationsRead) { Text(stringResource(R.string.mark_all_read)) }
            }
            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
        }
        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
            if (items.isEmpty()) {
                item { Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { Text(stringResource(R.string.empty_notifications), color = MaterialTheme.colorScheme.onSurfaceVariant) } }
            }
            items(items, key = { it.id }) { n ->
                Column(
                    modifier = Modifier.fillMaxWidth().background(if (!n.read) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f) else Color.Transparent).clickable { if (!n.read) viewModel.markSingleNotificationRead(n.id) }.padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Text(n.title, style = MaterialTheme.typography.titleMedium)
                    if (n.body.isNotBlank()) { Spacer(Modifier.height(3.dp)); Text(n.body, style = MaterialTheme.typography.bodyMedium) }
                    Spacer(Modifier.height(4.dp))
                    Text(n.createdAt.take(10), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                HorizontalDivider(modifier = Modifier.padding(start = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
            }
        }
    }
}

@Composable
private fun ProfileTab(viewModel: MainViewModel, onSignInClick: () -> Unit, onOpenCompliance: () -> Unit, onEditProfile: () -> Unit, onOpenCertificateVerify: () -> Unit, onOpenUpgrade: () -> Unit, onOpenProgress: () -> Unit, onEditPost: (PostEntity) -> Unit, onOpenLightbox: (String) -> Unit, onShare: (PostEntity) -> Unit) {
    val session by viewModel.session.collectAsStateWithLifecycle()
    val saved by viewModel.savedPosts.collectAsStateWithLifecycle()
    val certificates by viewModel.certificates.collectAsStateWithLifecycle()
    val activeSessions by viewModel.sessions.collectAsStateWithLifecycle()
    var certCode by remember { mutableStateOf("") }
    var showPasswordDialog by remember { mutableStateOf(false) }

    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) viewModel.uploadAvatar(uri)
    }

    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 28.dp)) {
        item {
            Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface)) {
                Box(Modifier.fillMaxWidth().height(88.dp).background(Brush.horizontalGradient(listOf(CockpitNavy, QbankCobalt))))
                Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .clickable(enabled = session.isSignedIn) {
                                avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (!session.avatarUrl.isNullOrBlank()) {
                            AsyncImage(session.avatarUrl, session.name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        } else {
                            Text(session.name.ifBlank { "Q" }.take(1).uppercase(), style = MaterialTheme.typography.headlineSmall, color = QbankCobalt)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(if (session.isSignedIn) session.name else "Guest Member", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        if (session.isSignedIn) "@${session.username.ifBlank { session.email }} · ${session.membership}" else stringResource(R.string.guest_notice),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (session.isSignedIn) {
                            Button(onClick = onEditProfile, shape = RoundedCornerShape(999.dp)) { Text("Edit Profile") }
                            OutlinedButton(onClick = viewModel::signOut, shape = RoundedCornerShape(999.dp)) { Text(stringResource(R.string.sign_out)) }
                        } else {
                            Button(onClick = onSignInClick, shape = RoundedCornerShape(999.dp)) { Text(stringResource(R.string.sign_in)) }
                        }
                        OutlinedButton(onClick = viewModel::clearCache, shape = RoundedCornerShape(999.dp)) { Text(stringResource(R.string.clear_cache)) }
                    }
                }
            }
        }

        // Biometric Lock & Local Daily Study Reminder (Zero Server Load)
        item {
            val ctx = LocalContext.current
            var bioOn by remember { mutableStateOf(BiometricLockHelper.isBiometricLockEnabled(ctx)) }
            var remOn by remember { mutableStateOf(BiometricLockHelper.isDailyReminderEnabled(ctx)) }
            Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(horizontal = 16.dp, vertical = 10.dp)) {
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Biometric App Lock", style = MaterialTheme.typography.bodyLarge)
                    Switch(checked = bioOn, onCheckedChange = {
                        bioOn = it
                        BiometricLockHelper.setBiometricLockEnabled(ctx, it)
                    })
                }
                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Daily Study Reminder (Local)", style = MaterialTheme.typography.bodyLarge)
                    Switch(checked = remOn, onCheckedChange = {
                        remOn = it
                        BiometricLockHelper.setDailyReminderEnabled(ctx, it)
                        StudyReminderWorker.setEnabled(ctx, it)
                    })
                }
            }
        }

        // Theme Mode Switcher (System / Light / OLED Dark)
        item {
            val ctx = LocalContext.current
            val currentMode by ThemePrefs.mode.collectAsStateWithLifecycle()
    val readingFontScale by ThemePrefs.fontScale.collectAsStateWithLifecycle()
    val currentLanguage by ThemePrefs.language.collectAsStateWithLifecycle()
    var cacheSizeLabel by remember { mutableStateOf(LocalCacheHelper.getCacheSizeMb(ctx)) }
            Row(
                modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Appearance", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AppThemeMode.entries.forEach { m ->
                        FilterChip(
                            selected = currentMode == m,
                            onClick = { ThemePrefs.setMode(ctx, m) },
                            label = { Text(if (m == AppThemeMode.OLED_BLACK) "OLED" else m.name.lowercase().replaceFirstChar { it.uppercase() }) }
                        )
                    }
                }
            }
            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
            Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(stringResource(R.string.reading_font_size_title), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = readingFontScale == ReadingFontScale.STANDARD, onClick = { ThemePrefs.setFontScale(ctx, ReadingFontScale.STANDARD) }, label = { Text(stringResource(R.string.font_standard)) })
                    FilterChip(selected = readingFontScale == ReadingFontScale.COMFORTABLE, onClick = { ThemePrefs.setFontScale(ctx, ReadingFontScale.COMFORTABLE) }, label = { Text(stringResource(R.string.font_comfortable)) })
                    FilterChip(selected = readingFontScale == ReadingFontScale.LARGE, onClick = { ThemePrefs.setFontScale(ctx, ReadingFontScale.LARGE) }, label = { Text(stringResource(R.string.font_large)) })
                }
            }
            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
            Row(
                modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(R.string.language_title), style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = currentLanguage == lang,
                            onClick = {
                                ThemePrefs.setLanguage(ctx, lang)
                                viewModel.syncUiLocaleWithServer(lang.tag)
                            },
                            label = { Text(lang.label) }
                        )
                    }
                }
            }
            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
            Row(
                modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(stringResource(R.string.storage_cache_title), style = MaterialTheme.typography.titleMedium)
                    Text(cacheSizeLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                OutlinedButton(
                    onClick = {
                        LocalCacheHelper.clearCache(ctx)
                        cacheSizeLabel = LocalCacheHelper.getCacheSizeMb(ctx)
                    },
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(stringResource(R.string.clear_cache))
                }
            }
        }

        // Language Switcher
        item {
            Row(
                modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(R.string.language_label), style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(onClick = { AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("ar")) }, shape = RoundedCornerShape(999.dp)) { Text("العربية") }
                    FilledTonalButton(onClick = { AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("en")) }, shape = RoundedCornerShape(999.dp)) { Text("English") }
                }
            }
        }

        // Certificates & Code Verifier (Full-Bleed)
        item {
            Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(16.dp)) {
                Text("Certificates", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                certificates.forEach { cert ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text(cert.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text("${cert.shortCode} · ${cert.issuedAt.take(10)}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(cert.status, style = MaterialTheme.typography.labelMedium, color = QbankCobalt)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(certCode, { certCode = it }, placeholder = { Text("Verify certificate code…") }, singleLine = true, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = { viewModel.verifyCertificateCode(certCode) }, enabled = certCode.isNotBlank()) { Text("Verify") }
                }
            }
        }

        // Security & Active Sessions (Full-Bleed)
        if (session.isSignedIn) {
            item {
                Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(16.dp)) {
                    Text("Security & Active Sessions (${activeSessions.size})", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    activeSessions.take(4).forEach { s ->
                        Text("${s.deviceName} · ${s.lastUsedAt.take(10)}${if (s.current) " (This device)" else ""}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { showPasswordDialog = true }, shape = RoundedCornerShape(999.dp)) { Text("Change Password") }
                        OutlinedButton(onClick = viewModel::logoutAllDevices, shape = RoundedCornerShape(999.dp)) { Text("Sign Out All") }
                    }
                    Spacer(Modifier.height(10.dp))
                    FilledTonalButton(onClick = onOpenCompliance, shape = RoundedCornerShape(999.dp), modifier = Modifier.fillMaxWidth()) { Text("Plan, 2FA, Decisions & Privacy") }
                }
            }
        }

        if (saved.isNotEmpty()) {
            item {
                Text(stringResource(R.string.saved_posts_title), style = MaterialTheme.typography.titleMedium, modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(horizontal = 16.dp, vertical = 12.dp))
            }
            items(saved, key = { "saved_${it.id}" }) { post ->
                PostCard(
                    post = post,
                    onAuthorClick = { viewModel.openMemberProfile(post.authorId) },
                    onLike = { viewModel.onLike(post) },
                    onComment = { viewModel.openComments(post) },
                    onSave = { viewModel.onSave(post) },
                    onShare = { onShare(post) },
                    isOwnPost = session.isSignedIn && post.authorId == session.userId,
                    onEdit = { onEditPost(post) },
                    onDelete = { viewModel.deleteOwnPost(post) },
                    onImageClick = { onOpenLightbox(it) },
                    onReport = { viewModel.reportPost(post.id, "inappropriate") },
                    onExpandBody = { if (post.type == "article" && post.slug.isNotBlank()) viewModel.openArticle(post.slug) else viewModel.onExpandPost(post) }
                )
            }
        }
    }

    if (showPasswordDialog) {
        var cur by remember { mutableStateOf("") }
        var nxt by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPasswordDialog = false },
            title = { Text("Change Password") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(cur, { cur = it }, label = { Text("Current password") }, visualTransformation = PasswordVisualTransformation(), singleLine = true)
                    OutlinedTextField(nxt, { nxt = it }, label = { Text("New password") }, visualTransformation = PasswordVisualTransformation(), singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = { viewModel.changePassword(cur, nxt) { showPasswordDialog = false } }, enabled = cur.isNotBlank() && nxt.length >= 8) { Text("Update") }
            },
            dismissButton = { TextButton(onClick = { showPasswordDialog = false }) { Text(stringResource(R.string.cancel)) } }
        )
    }
}

@Composable
private fun SignInDialog(onDismiss: () -> Unit, onSubmit: (String, String, String?) -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.sign_in)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.sign_in_subtitle), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(email, { email = it }, label = { Text(stringResource(R.string.email_label)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(password, { password = it }, label = { Text(stringResource(R.string.password_label)) }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(otp, { otp = it }, label = { Text(stringResource(R.string.otp_label)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = { Button(onClick = { onSubmit(email, password, otp) }, enabled = email.isNotBlank() && password.isNotBlank()) { Text(stringResource(R.string.sign_in)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } }
    )
}

@Composable
private fun NewDiscussionDialog(onDismiss: () -> Unit, onPublish: (String, String, Uri?) -> Unit) {
    val ctx = LocalContext.current
    var title by remember { mutableStateOf(DraftStore.loadPostTitle(ctx)) }
    var body by remember { mutableStateOf(DraftStore.loadPostBody(ctx)) }
    var selectedImage by remember { mutableStateOf<Uri?>(null) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        selectedImage = uri
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.new_discussion_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(title, { title = it; DraftStore.savePostDraft(ctx, it, body) }, label = { Text(stringResource(R.string.discussion_title_hint)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(body, { body = it; DraftStore.savePostDraft(ctx, title, it) }, label = { Text(stringResource(R.string.discussion_body_hint)) }, minLines = 4, modifier = Modifier.fillMaxWidth())
                OutlinedButton(
                    onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Add, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (selectedImage != null) "Image attached (WebP <= 400KB)" else "Attach compressed photo")
                }
            }
        },
        confirmButton = { Button(onClick = { onPublish(title, body, selectedImage) }, enabled = body.isNotBlank()) { Text(stringResource(R.string.publish)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } }
    )
}
