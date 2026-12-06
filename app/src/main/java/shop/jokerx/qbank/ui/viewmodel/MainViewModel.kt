package shop.jokerx.qbank.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import shop.jokerx.qbank.core.network.ConnectivityMonitor
import shop.jokerx.qbank.core.network.ApiErrorParser
import shop.jokerx.qbank.core.network.SessionManager
import shop.jokerx.qbank.data.local.PostEntity
import shop.jokerx.qbank.data.remote.dto.*
import shop.jokerx.qbank.data.repository.QbankRepository
import javax.inject.Inject

data class CommentsSheetState(
    val activePost: PostEntity? = null,
    val items: List<CommentDto> = emptyList(),
    val isLoading: Boolean = false,
    val nextCursor: String? = null,
    val canComment: Boolean = false,
    val error: String? = null,
    val replyingTo: CommentDto? = null
)

data class MemberProfileSheetState(
    val isOpen: Boolean = false,
    val isLoading: Boolean = false,
    val profile: PublicUserProfileDto? = null,
    val posts: List<PostEntity> = emptyList()
)

data class MaterialsSheetState(
    val isOpen: Boolean = false,
    val moduleName: String = "",
    val isLoading: Boolean = false,
    val items: List<StudyMaterialDto> = emptyList()
)

data class QbankStudyState(
    val isLoading: Boolean = false,
    val directory: ExamDirectoryDto? = null,
    val groupExams: List<GroupExamItemDto> = emptyList(),
    val activeAttempt: AttemptDto? = null,
    val selectedAnswers: Map<Int, Int> = emptyMap(),
    val answerRevision: Int = 1,
    val mistakes: List<MistakeItemDto> = emptyList(),
    val dashboard: DashboardProjectionDto? = null,
    val error: String? = null
)

@HiltViewModel
class MainViewModel @Inject constructor(
    private val repository: QbankRepository,
    connectivityMonitor: ConnectivityMonitor,
    sessionManager: SessionManager
) : ViewModel() {

    val feedFlow: Flow<PagingData<PostEntity>> = repository.observeFeed().cachedIn(viewModelScope)
    val isOnline = connectivityMonitor.isOnlineFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)
    val session = sessionManager.session
    val savedPosts = repository.observeSavedPosts().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val notifications = repository.observeNotifications().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchData = MutableStateFlow(SearchDataDto())
    val searchData: StateFlow<SearchDataDto> = _searchData.asStateFlow()

    private val _commentsState = MutableStateFlow(CommentsSheetState())
    val commentsState: StateFlow<CommentsSheetState> = _commentsState.asStateFlow()

    private val _memberSheet = MutableStateFlow(MemberProfileSheetState())
    val memberSheet: StateFlow<MemberProfileSheetState> = _memberSheet.asStateFlow()

    private val _materialsSheet = MutableStateFlow(MaterialsSheetState())
    val materialsSheet: StateFlow<MaterialsSheetState> = _materialsSheet.asStateFlow()

    private val _studyState = MutableStateFlow(QbankStudyState())
    val studyState: StateFlow<QbankStudyState> = _studyState.asStateFlow()

    private val _certificates = MutableStateFlow<List<CertificateItemDto>>(emptyList())
    val certificates: StateFlow<List<CertificateItemDto>> = _certificates.asStateFlow()

    private val _sessions = MutableStateFlow<List<AuthSessionItemDto>>(emptyList())
    val sessions: StateFlow<List<AuthSessionItemDto>> = _sessions.asStateFlow()

    private val _uiMessage = MutableSharedFlow<String>()
    val uiMessage: SharedFlow<String> = _uiMessage.asSharedFlow()

    init {
        @OptIn(FlowPreview::class)
        viewModelScope.launch {
            _searchQuery.debounce(400).collectLatest { q ->
                if (q.trim().length >= 2) {
                    repository.search(q).onSuccess { _searchData.value = it }
                } else {
                    _searchData.value = SearchDataDto()
                }
            }
        }
    }

    fun onSearchQueryChanged(q: String) { _searchQuery.value = q }

    fun signIn(email: String, pass: String, otp: String?, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.signIn(email, pass, otp)
                .onSuccess {
                    onSuccess()
                    loadStudyHub()
                    loadProfileExtras()
                    refreshNotifications()
                }
                .onFailure { _uiMessage.emit(it.message ?: "Sign in failed") }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            repository.signOut()
            _studyState.value = QbankStudyState()
            _certificates.value = emptyList()
            _sessions.value = emptyList()
            _uiMessage.emit("Signed out")
        }
    }

    fun logoutAllDevices() {
        viewModelScope.launch {
            repository.logoutAllDevices()
                .onSuccess { _uiMessage.emit("Signed out from all devices") }
                .onFailure { _uiMessage.emit(it.message ?: "Logout all failed") }
        }
    }

    fun changePassword(current: String, next: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.changePassword(current, next)
                .onSuccess {
                    onSuccess()
                    _uiMessage.emit("Password changed. Please sign in again.")
                }
                .onFailure { _uiMessage.emit(it.message ?: "Password change failed") }
        }
    }

    fun uploadAvatar(uri: Uri) {
        viewModelScope.launch {
            repository.uploadAvatar(uri)
                .onSuccess { _uiMessage.emit("Profile photo updated") }
                .onFailure { _uiMessage.emit(it.message ?: "Avatar upload failed") }
        }
    }

    fun publishDiscussion(title: String, body: String, imageUri: Uri?, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.publishDiscussion(title, body, imageUri)
                .onSuccess { onSuccess() }
                .onFailure { _uiMessage.emit(it.message ?: "Publish failed") }
        }
    }

    fun onLike(post: PostEntity) {
        viewModelScope.launch {
            if (!session.value.isSignedIn) {
                _uiMessage.emit("Sign in to like discussions")
                return@launch
            }
            repository.toggleLike(post).onFailure { _uiMessage.emit(it.message ?: "Like failed") }
        }
    }

    fun onSave(post: PostEntity) { viewModelScope.launch { repository.toggleSave(post) } }
    fun onExpandPost(post: PostEntity) { if (post.bodyTruncated) viewModelScope.launch { repository.loadFullPost(post) } }

    fun reportPost(postId: String, reason: String) {
        viewModelScope.launch {
            repository.reportPost(postId, reason)
                .onSuccess { _uiMessage.emit("Report submitted for community review") }
                .onFailure { _uiMessage.emit(it.message ?: "Could not submit report") }
        }
    }

    // --- Member Profiles ---
    fun openMemberProfile(userId: String) {
        if (userId.isBlank()) return
        _memberSheet.value = MemberProfileSheetState(isOpen = true, isLoading = true)
        viewModelScope.launch {
            repository.getPublicMember(userId)
                .onSuccess { (prof, posts) ->
                    _memberSheet.value = MemberProfileSheetState(isOpen = true, isLoading = false, profile = prof, posts = posts)
                }
                .onFailure {
                    _memberSheet.value = MemberProfileSheetState()
                    _uiMessage.emit(it.message ?: "Could not open profile")
                }
        }
    }

    fun closeMemberProfile() { _memberSheet.value = MemberProfileSheetState() }

    fun toggleFollowMember() {
        val prof = _memberSheet.value.profile ?: return
        if (!session.value.isSignedIn) {
            viewModelScope.launch { _uiMessage.emit("Sign in to follow members") }
            return
        }
        viewModelScope.launch {
            repository.toggleFollow(prof.id, prof.following)
                .onSuccess { st ->
                    _memberSheet.update { it.copy(profile = prof.copy(following = st.following, followersCount = st.followersCount)) }
                }
                .onFailure { _uiMessage.emit(it.message ?: "Follow action failed") }
        }
    }

    fun blockActiveMember() {
        val prof = _memberSheet.value.profile ?: return
        viewModelScope.launch {
            repository.blockMember(prof.id)
                .onSuccess {
                    closeMemberProfile()
                    _uiMessage.emit("Member blocked")
                }
                .onFailure { _uiMessage.emit(it.message ?: "Block failed") }
        }
    }

    // --- Comments ---
    fun openComments(post: PostEntity) {
        _commentsState.value = CommentsSheetState(activePost = post, isLoading = true)
        loadComments(post.id, cursor = null, append = false)
    }

    fun loadMoreComments() {
        val st = _commentsState.value
        val post = st.activePost ?: return
        val cursor = st.nextCursor ?: return
        if (st.isLoading) return
        _commentsState.update { it.copy(isLoading = true) }
        loadComments(post.id, cursor, append = true)
    }

    private fun loadComments(postId: String, cursor: String?, append: Boolean) {
        viewModelScope.launch {
            repository.getComments(postId, cursor)
                .onSuccess { page ->
                    _commentsState.update { cur ->
                        cur.copy(
                            items = if (append) cur.items + page.items else page.items,
                            isLoading = false,
                            nextCursor = page.pagination?.nextCursor,
                            canComment = page.canComment || session.value.isSignedIn,
                            error = null
                        )
                    }
                }
                .onFailure { err -> _commentsState.update { it.copy(isLoading = false, error = err.message) } }
        }
    }

    fun setReplyTarget(c: CommentDto?) { _commentsState.update { it.copy(replyingTo = c) } }

    fun submitComment(body: String) {
        val st = _commentsState.value
        val post = st.activePost ?: return
        viewModelScope.launch {
            repository.postComment(post.id, body, st.replyingTo?.id)
                .onSuccess { created -> _commentsState.update { it.copy(items = it.items + created, replyingTo = null) } }
                .onFailure { _uiMessage.emit(it.message ?: "Comment failed") }
        }
    }

    fun closeComments() { _commentsState.value = CommentsSheetState() }

    fun refreshNotifications() {
        if (session.value.isSignedIn) viewModelScope.launch { repository.refreshNotifications() }
    }

    fun markAllNotificationsRead() { viewModelScope.launch { repository.markAllNotificationsRead() } }

    // --- Study Hub, Materials, Certificates & Sessions ---
    fun loadStudyHub() {
        if (!session.value.isSignedIn) return
        viewModelScope.launch {
            _studyState.update { it.copy(isLoading = true, error = null) }
            val dir = repository.getExamsDirectory().getOrNull()
            val groups = repository.getGroupExams().getOrNull() ?: emptyList()
            val mistakes = repository.getMistakes().getOrNull()?.items ?: emptyList()
            val dash = repository.getDashboard().getOrNull()
            dash?.let { repository.refreshHomeWidget(it) }
            repository.getResultsHistory().onSuccess { _resultsHistory.value = it }
            _studyState.update {
                it.copy(isLoading = false, directory = dir, groupExams = groups, mistakes = mistakes, dashboard = dash)
            }
        }
    }

    fun openModuleMaterials(slug: String, moduleName: String) {
        if (slug.isBlank()) return
        _materialsSheet.value = MaterialsSheetState(isOpen = true, moduleName = moduleName, isLoading = true)
        viewModelScope.launch {
            repository.getModuleMaterials(slug)
                .onSuccess { items ->
                    _materialsSheet.value = MaterialsSheetState(isOpen = true, moduleName = moduleName, isLoading = false, items = items)
                }
                .onFailure {
                    _materialsSheet.update { st -> st.copy(isLoading = false) }
                    _uiMessage.emit(it.message ?: "No study materials available")
                }
        }
    }

    fun closeMaterials() { _materialsSheet.value = MaterialsSheetState() }

    fun toggleMaterialDone(material: StudyMaterialDto) {
        val next = !material.completed
        _materialsSheet.update { st ->
            st.copy(items = st.items.map { if (it.id == material.id) it.copy(completed = next) else it })
        }
        viewModelScope.launch {
            repository.toggleMaterialCompleted(material.id, next)
                .onFailure { _uiMessage.emit("Could not update progress") }
        }
    }

    fun loadProfileExtras() {
        if (!session.value.isSignedIn) return
        viewModelScope.launch {
            repository.getMyCertificates().onSuccess { _certificates.value = it }
            repository.getActiveSessions().onSuccess { _sessions.value = it }
        }
    }

    fun verifyCertificateCode(code: String) {
        if (code.isBlank()) return
        viewModelScope.launch {
            repository.verifyCertificate(code)
                .onSuccess { cert -> _uiMessage.emit("Verified: ${cert.title} (${cert.status})") }
                .onFailure { _uiMessage.emit(it.message ?: "Certificate code not found") }
        }
    }

    fun startExam(examId: String, mode: String? = "exam", questionCount: Int? = null) {
        viewModelScope.launch {
            _studyState.update { it.copy(isLoading = true) }
            repository.startAttempt(examId, mode, questionCount)
                .onSuccess { attempt ->
                    val preselected = attempt.questions.mapNotNull { q -> q.selected?.let { q.position to it } }.toMap()
                    _studyState.update {
                        it.copy(isLoading = false, activeAttempt = attempt, selectedAnswers = preselected, answerRevision = 1)
                    }
                }
                .onFailure { err ->
                    _studyState.update { it.copy(isLoading = false) }
                    _uiMessage.emit(err.message ?: "Unable to start exam")
                }
        }
    }

    fun selectAnswer(position: Int, optionIndex: Int) {
        val st = _studyState.value
        val attempt = st.activeAttempt ?: return
        val nextRev = st.answerRevision + 1
        _studyState.update { it.copy(selectedAnswers = it.selectedAnswers + (position to optionIndex), answerRevision = nextRev) }
        viewModelScope.launch {
            repository.saveAttemptAnswers(attempt.id, listOf(AnswerItemRequestDto(position, nextRev, optionIndex)))
        }
    }

    fun submitQuestionFeedback(position: Int, message: String) {
        val attempt = _studyState.value.activeAttempt ?: return
        viewModelScope.launch {
            repository.submitQuestionFeedback(attempt.id, position, message)
                .onSuccess { _uiMessage.emit("Question feedback sent to aviation reviewers") }
                .onFailure { _uiMessage.emit(it.message ?: "Feedback failed") }
        }
    }

    fun submitActiveExam() {
        val st = _studyState.value
        val attempt = st.activeAttempt ?: return
        val nextRev = st.answerRevision + 1
        val payload = st.selectedAnswers.map { (pos, sel) -> AnswerItemRequestDto(pos, nextRev, sel) }
        viewModelScope.launch {
            _studyState.update { it.copy(isLoading = true) }
            repository.submitAttempt(attempt.id, payload)
                .onSuccess { finished ->
                    _studyState.update { it.copy(isLoading = false, activeAttempt = finished) }
                    loadStudyHub()
                }
                .onFailure { err ->
                    _studyState.update { it.copy(isLoading = false) }
                    _uiMessage.emit(err.message ?: "Submission failed")
                }
        }
    }

    fun closeExamRunner() { _studyState.update { it.copy(activeAttempt = null) } }

    fun resolveMistake(mistakeId: String) {
        viewModelScope.launch {
            repository.resolveMistake(mistakeId)
                .onSuccess { _studyState.update { st -> st.copy(mistakes = st.mistakes.filterNot { it.id == mistakeId }) } }
                .onFailure { _uiMessage.emit(it.message ?: "Could not resolve mistake") }
        }
    }

    fun clearCache() {
        viewModelScope.launch {
            repository.clearLocalCache()
            _uiMessage.emit("Local cache cleared")
        }
    }

    // --- V6 State & Actions ---
    private val _licences = MutableStateFlow<List<LicenceOptionDto>>(emptyList())
    val licences: StateFlow<List<LicenceOptionDto>> = _licences.asStateFlow()

    private val _allowance = MutableStateFlow<AttemptAllowanceDto?>(null)
    val allowance: StateFlow<AttemptAllowanceDto?> = _allowance.asStateFlow()

    private val _subscription = MutableStateFlow<SubscriptionInfoDto?>(null)
    val subscription: StateFlow<SubscriptionInfoDto?> = _subscription.asStateFlow()

    private val _plans = MutableStateFlow<List<BillingPlanDto>>(emptyList())
    val plans: StateFlow<List<BillingPlanDto>> = _plans.asStateFlow()

    private val _decisions = MutableStateFlow<List<ModerationDecisionDto>>(emptyList())
    val decisions: StateFlow<List<ModerationDecisionDto>> = _decisions.asStateFlow()

    private val _dataRequests = MutableStateFlow<List<DataRequestItemDto>>(emptyList())
    val dataRequests: StateFlow<List<DataRequestItemDto>> = _dataRequests.asStateFlow()

    private val _mfaSecret = MutableStateFlow<String?>(null)
    val mfaSecret: StateFlow<String?> = _mfaSecret.asStateFlow()

    fun loadLicences() {
        if (_licences.value.isNotEmpty()) return
        viewModelScope.launch { repository.getLicences().onSuccess { _licences.value = it } }
    }

    fun registerAccount(name: String, email: String, password: String, licenceId: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.register(name, email, password, licenceId)
                .onSuccess { onSuccess(); loadStudyHub(); loadProfileExtras(); loadV6AccountExtras() }
                .onFailure { _uiMessage.emit(it.message ?: "Registration failed") }
        }
    }

    fun requestPasswordReset(email: String) {
        viewModelScope.launch {
            repository.requestPasswordReset(email)
                .onSuccess { _uiMessage.emit("Password reset instructions sent to $email") }
                .onFailure { _uiMessage.emit(it.message ?: "Reset request failed") }
        }
    }

    fun loadV6AccountExtras() {
        if (!session.value.isSignedIn) return
        viewModelScope.launch {
            repository.getAllowance().onSuccess { _allowance.value = it }
            repository.getSubscription().onSuccess { _subscription.value = it }
            repository.getPlans().onSuccess { _plans.value = it }
            repository.getModerationDecisions().onSuccess { _decisions.value = it }
            repository.getDataRequests().onSuccess { _dataRequests.value = it }
        }
    }

    fun editOwnPost(post: PostEntity, newTitle: String, newBody: String, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.updateOwnDiscussion(post.id, newTitle, newBody, version = 1)
                .onSuccess { onDone(); _uiMessage.emit("Discussion updated") }
                .onFailure { _uiMessage.emit(it.message ?: "Could not update discussion") }
        }
    }

    fun deleteOwnPost(post: PostEntity) {
        viewModelScope.launch {
            repository.deleteOwnDiscussion(post.id)
                .onSuccess { _uiMessage.emit("Discussion deleted") }
                .onFailure { _uiMessage.emit(it.message ?: "Could not delete discussion") }
        }
    }

    fun handleIncomingDeepLink(url: String) {
        viewModelScope.launch {
            repository.resolveDeepLink(url).onSuccess { resolved ->
                when (resolved.type) {
                    "user" -> openMemberProfile(resolved.id)
                    else -> _uiMessage.emit("Opened ${resolved.type}: ${resolved.id}")
                }
            }
        }
    }

    fun startMfaSetup(password: String) {
        viewModelScope.launch {
            repository.setupMfa(password)
                .onSuccess { _mfaSecret.value = it.secret }
                .onFailure { _uiMessage.emit(it.message ?: "2FA setup failed") }
        }
    }

    fun confirmEnableMfa(code: String) {
        viewModelScope.launch {
            repository.enableMfa(code)
                .onSuccess { codes ->
                    _mfaSecret.value = null
                    _uiMessage.emit("2FA enabled (${codes.size} recovery codes issued)")
                }
                .onFailure { _uiMessage.emit(it.message ?: "Invalid 2FA code") }
        }
    }

    fun requestPrivacyData(type: String) {
        viewModelScope.launch {
            repository.requestDataAction(type)
                .onSuccess {
                    _dataRequests.value = listOf(it) + _dataRequests.value
                    _uiMessage.emit(if (type == "delete") "7-day delayed account deletion scheduled" else "Data export requested")
                }
                .onFailure { _uiMessage.emit(it.message ?: "Request failed") }
        }
    }

    fun appealDecision(decisionId: String, message: String) {
        viewModelScope.launch {
            repository.appealModerationDecision(decisionId, message)
                .onSuccess { _uiMessage.emit("Appeal submitted") }
                .onFailure { _uiMessage.emit(it.message ?: "Appeal failed") }
        }
    }

    // --- V8 State & Actions ---
    private val _resultsHistory = MutableStateFlow<List<ExamResultSummaryDto>>(emptyList())
    val resultsHistory: StateFlow<List<ExamResultSummaryDto>> = _resultsHistory.asStateFlow()

    private val _activeArticle = MutableStateFlow<PostDto?>(null)
    val activeArticle: StateFlow<PostDto?> = _activeArticle.asStateFlow()

    fun openArticle(slug: String) {
        if (slug.isBlank()) return
        viewModelScope.launch {
            repository.getArticle(slug)
                .onSuccess { _activeArticle.value = it }
                .onFailure { _uiMessage.emit(it.message ?: "Unable to open article") }
        }
    }

    fun closeArticle() { _activeArticle.value = null }

    fun openPastResult(attemptId: String) {
        viewModelScope.launch {
            repository.getAttemptResultDetail(attemptId)
                .onSuccess { res -> _studyState.update { it.copy(activeAttempt = res) } }
                .onFailure { _uiMessage.emit(it.message ?: "Result details unavailable") }
        }
    }

    fun saveProfileEdits(
        name: String,
        username: String = "",
        phone: String = "",
        bio: String,
        country: String,
        licenceId: Int? = null,
        isPublic: Boolean = true,
        showLicence: Boolean = true,
        showInstitution: Boolean = true,
        certShowInst: Boolean = true,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            repository.updateMyProfile(
                name = name,
                username = username,
                phone = phone,
                bio = bio,
                country = country,
                licenceId = licenceId,
                isPublic = isPublic,
                showLicence = showLicence,
                showInstitution = showInstitution,
                certificateShowInstitution = certShowInst
            )
                .onSuccess { onDone(); _uiMessage.emit("Profile updated") }
                .onFailure { _uiMessage.emit(ApiErrorParser.extractMessage(it, "Could not update profile")) }
        }
    }

    // --- V9: Remote Platform Config & Verified Custom Tabs Checkout ---
    private val _platformNotice = MutableStateFlow<String?>(null)
    val platformNotice: StateFlow<String?> = _platformNotice.asStateFlow()

    fun loadPlatformConfig() {
        viewModelScope.launch {
            repository.getPlatformConfig().onSuccess { cfg ->
                _platformNotice.value = cfg?.maintenanceMessage?.takeIf { it.isNotBlank() }
            }
        }
    }

    fun startPlanCheckout(planId: String, onOpenUrl: (String) -> Unit) {
        viewModelScope.launch {
            repository.createVerifiedCheckoutUrl(planId)
                .onSuccess { (_, url) -> onOpenUrl(url) }
                .onFailure { _uiMessage.emit(it.message ?: "Unable to start checkout") }
        }
    }

    // --- V10: Followers/Following Sheet, Result Review, Comment Interactions & Billing Controls ---
    private val _followSheet = MutableStateFlow(FollowConnectionsSheetState())
    val followSheet: StateFlow<FollowConnectionsSheetState> = _followSheet.asStateFlow()

    private val _activeResultReview = MutableStateFlow<AttemptResultReviewDto?>(null)
    val activeResultReview: StateFlow<AttemptResultReviewDto?> = _activeResultReview.asStateFlow()

    private val _isLoadingResultReview = MutableStateFlow(false)
    val isLoadingResultReview: StateFlow<Boolean> = _isLoadingResultReview.asStateFlow()

    private val _commentLikedIds = MutableStateFlow<Set<String>>(emptySet())
    val commentLikedIds: StateFlow<Set<String>> = _commentLikedIds.asStateFlow()

    fun openFollowConnections(userId: String, userName: String, initialTab: Int = 0) {
        if (userId.isBlank()) return
        _followSheet.value = FollowConnectionsSheetState(
            isOpen = true,
            userId = userId,
            userName = userName,
            activeTab = initialTab,
            isLoading = true
        )
        loadFollowTab(userId, initialTab, reset = true)
    }

    fun switchFollowTab(tab: Int) {
        val current = _followSheet.value
        if (!current.isOpen) return
        _followSheet.update { it.copy(activeTab = tab, isLoading = true, error = null) }
        loadFollowTab(current.userId, tab, reset = true)
    }

    fun loadMoreFollowConnections() {
        val current = _followSheet.value
        val cursor = if (current.activeTab == 0) current.followersNextCursor else current.followingNextCursor
        if (!current.isOpen || current.isLoading || cursor.isNullOrBlank()) return
        loadFollowTab(current.userId, current.activeTab, reset = false, cursor = cursor)
    }

    private fun loadFollowTab(userId: String, tab: Int, reset: Boolean, cursor: String? = null) {
        viewModelScope.launch {
            val res = if (tab == 0) repository.getFollowers(userId, cursor) else repository.getFollowing(userId, cursor)
            res.onSuccess { page ->
                _followSheet.update { st ->
                    if (tab == 0) {
                        st.copy(
                            isLoading = false,
                            followers = if (reset) page.items else st.followers + page.items,
                            followersNextCursor = page.pagination?.nextCursor,
                            error = null
                        )
                    } else {
                        st.copy(
                            isLoading = false,
                            following = if (reset) page.items else st.following + page.items,
                            followingNextCursor = page.pagination?.nextCursor,
                            error = null
                        )
                    }
                }
            }.onFailure { err ->
                _followSheet.update { it.copy(isLoading = false, error = err.message) }
            }
        }
    }

    fun closeFollowConnections() {
        _followSheet.value = FollowConnectionsSheetState()
    }

    fun openPastResultReview(attemptId: String) {
        if (attemptId.isBlank()) return
        _isLoadingResultReview.value = true
        viewModelScope.launch {
            repository.getAttemptResultReview(attemptId)
                .onSuccess { review ->
                    _isLoadingResultReview.value = false
                    _activeResultReview.value = review
                }
                .onFailure { err ->
                    _isLoadingResultReview.value = false
                    _uiMessage.emit(err.message ?: "Unable to load detailed result review")
                }
        }
    }

    fun closePastResultReview() {
        _activeResultReview.value = null
    }

    fun toggleCommentLike(commentId: String) {
        val wasLiked = _commentLikedIds.value.contains(commentId)
        _commentLikedIds.update { if (wasLiked) it - commentId else it + commentId }
        viewModelScope.launch {
            repository.toggleCommentLike(commentId, wasLiked)
                .onFailure {
                    // Rollback optimistic update on failure
                    _commentLikedIds.update { if (wasLiked) it + commentId else it - commentId }
                    _uiMessage.emit(it.message ?: "Could not update comment like")
                }
        }
    }

    fun hideOwnComment(commentId: String) {
        val prev = _commentsState.value.items
        _commentsState.update { st -> st.copy(items = st.items.filterNot { it.id == commentId }) }
        viewModelScope.launch {
            repository.hideOwnComment(commentId)
                .onSuccess { _uiMessage.emit("Comment removed") }
                .onFailure {
                    _commentsState.update { st -> st.copy(items = prev) }
                    _uiMessage.emit(it.message ?: "Could not remove comment")
                }
        }
    }

    fun startCryptoCheckout(pricePublicId: String, onOpenUrl: (String) -> Unit) {
        viewModelScope.launch {
            repository.createCryptoCheckoutUrl(pricePublicId)
                .onSuccess { (_, url) -> onOpenUrl(url) }
                .onFailure { _uiMessage.emit(it.message ?: "Unable to start crypto checkout") }
        }
    }

    fun openBillingPortal(onOpenUrl: (String) -> Unit) {
        viewModelScope.launch {
            repository.getCustomerPortalUrl()
                .onSuccess { url -> onOpenUrl(url) }
                .onFailure { _uiMessage.emit(it.message ?: "Billing portal unavailable") }
        }
    }

    fun cancelUserSubscription() {
        viewModelScope.launch {
            repository.cancelSubscription()
                .onSuccess {
                    loadV6AccountExtras()
                    _uiMessage.emit("Subscription cancellation scheduled")
                }
                .onFailure { _uiMessage.emit(it.message ?: "Could not cancel subscription") }
        }
    }

    fun resumeUserSubscription() {
        viewModelScope.launch {
            repository.resumeSubscription()
                .onSuccess {
                    loadV6AccountExtras()
                    _uiMessage.emit("Subscription resumed")
                }
                .onFailure { _uiMessage.emit(it.message ?: "Could not resume subscription") }
        }
    }

    // --- V11: Learning Progress, Email Verification, Promotions, Certificates & Single Notification Read ---
    private val _learningProgress = MutableStateFlow<List<LearningProgressItemDto>>(emptyList())
    val learningProgress: StateFlow<List<LearningProgressItemDto>> = _learningProgress.asStateFlow()

    private val _selectedModuleExams = MutableStateFlow<Pair<String, List<ExamItemDto>>?>(null)
    val selectedModuleExams: StateFlow<Pair<String, List<ExamItemDto>>?> = _selectedModuleExams.asStateFlow()

    private val _activePromotion = MutableStateFlow<PromotionDto?>(null)
    val activePromotion: StateFlow<PromotionDto?> = _activePromotion.asStateFlow()

    private val _activeCertificate = MutableStateFlow<CertificateDetailDto?>(null)
    val activeCertificate: StateFlow<CertificateDetailDto?> = _activeCertificate.asStateFlow()

    private val _certificateVerifyError = MutableStateFlow<String?>(null)
    val certificateVerifyError: StateFlow<String?> = _certificateVerifyError.asStateFlow()

    fun loadLearningProgress() {
        viewModelScope.launch {
            repository.getLearningProgress()
                .onSuccess { _learningProgress.value = it }
                .onFailure { _uiMessage.emit(it.message ?: "Unable to load learning progress") }
        }
    }

    fun loadModuleExams(slug: String, moduleName: String) {
        if (slug.isBlank()) return
        viewModelScope.launch {
            repository.getModuleExams(slug)
                .onSuccess { _selectedModuleExams.value = moduleName to it }
                .onFailure { _uiMessage.emit(it.message ?: "Unable to load module exams") }
        }
    }

    fun clearSelectedModuleExams() {
        _selectedModuleExams.value = null
    }

    fun requestEmailVerificationCode() {
        viewModelScope.launch {
            repository.requestEmailVerification()
                .onSuccess { _uiMessage.emit("Verification email queued — check your inbox") }
                .onFailure { _uiMessage.emit(it.message ?: "Unable to queue verification email") }
        }
    }

    fun confirmEmailVerificationCode(token: String) {
        if (token.isBlank()) return
        viewModelScope.launch {
            repository.confirmEmailVerification(token)
                .onSuccess { verified ->
                    _uiMessage.emit(if (verified) "Email verified successfully" else "Invalid verification token")
                }
                .onFailure { _uiMessage.emit(it.message ?: "Email verification failed") }
        }
    }

    fun checkActivePromotion() {
        if (!session.value.isSignedIn) return
        viewModelScope.launch {
            repository.claimHomePromotion()
                .onSuccess { promo -> if (promo?.show == true) _activePromotion.value = promo }
        }
    }

    fun dismissActivePromotion() {
        val token = _activePromotion.value?.claimToken
        _activePromotion.value = null
        if (!token.isNullOrBlank()) {
            viewModelScope.launch { repository.closePromotion(token) }
        }
    }

    fun openCertificateDetail(certificateId: String) {
        if (certificateId.isBlank()) return
        _certificateVerifyError.value = null
        viewModelScope.launch {
            repository.getCertificateDetail(certificateId)
                .onSuccess { _activeCertificate.value = it }
                .onFailure { _certificateVerifyError.value = it.message ?: "Certificate not found" }
        }
    }

    fun verifyCertificateDetailCode(code: String) {
        if (code.isBlank()) return
        _certificateVerifyError.value = null
        viewModelScope.launch {
            repository.verifyCertificateDetail(code)
                .onSuccess { _activeCertificate.value = it }
                .onFailure { _certificateVerifyError.value = it.message ?: "Invalid verification code" }
        }
    }

    fun clearActiveCertificate() {
        _activeCertificate.value = null
        _certificateVerifyError.value = null
    }

    fun markSingleNotificationRead(notificationId: String) {
        if (notificationId.isBlank()) return
        viewModelScope.launch {
            repository.markNotificationRead(notificationId)
            refreshNotifications()
        }
    }

    fun syncUiLocaleWithServer(targetLocale: String) {
        viewModelScope.launch {
            repository.translateDynamicLabels(targetLocale, listOf("Qbank", "Community"))
        }
    }

    // --- V12: Articles Archive, Active Sponsor Ad, Resume Attempts, Privacy Export & Official Share ---
    private val _articlesArchive = MutableStateFlow<List<PostDto>>(emptyList())
    val articlesArchive: StateFlow<List<PostDto>> = _articlesArchive.asStateFlow()

    private val _articlesNextCursor = MutableStateFlow<String?>(null)
    val articlesNextCursor: StateFlow<String?> = _articlesNextCursor.asStateFlow()

    private val _activeSponsorAd = MutableStateFlow<AdCreativeDto?>(null)
    val activeSponsorAd: StateFlow<AdCreativeDto?> = _activeSponsorAd.asStateFlow()

    private val _inProgressAttempts = MutableStateFlow<List<AttemptHistoryItemDto>>(emptyList())
    val inProgressAttempts: StateFlow<List<AttemptHistoryItemDto>> = _inProgressAttempts.asStateFlow()

    fun loadArticlesArchive(reset: Boolean = true) {
        val cursor = if (reset) null else _articlesNextCursor.value
        viewModelScope.launch {
            repository.getArticlesPage(cursor)
                .onSuccess { page ->
                    _articlesArchive.value = if (reset) page.items else _articlesArchive.value + page.items
                    _articlesNextCursor.value = page.pagination?.nextCursor
                }
                .onFailure { _uiMessage.emit(it.message ?: "Unable to load articles") }
        }
    }

    fun refreshSponsorAd() {
        viewModelScope.launch {
            repository.getActiveSponsorAd().onSuccess { _activeSponsorAd.value = it }
        }
    }

    fun dismissSponsorAd() {
        _activeSponsorAd.value = null
    }

    fun loadInProgressAttempts() {
        if (!session.value.isSignedIn) return
        viewModelScope.launch {
            repository.getActiveInProgressAttempts().onSuccess { _inProgressAttempts.value = it }
        }
    }

    fun resumeAttempt(attemptId: String) {
        if (attemptId.isBlank()) return
        viewModelScope.launch {
            repository.resumeExistingAttempt(attemptId)
                .onSuccess { attempt -> _studyState.update { it.copy(activeAttempt = attempt) } }
                .onFailure { _uiMessage.emit(it.message ?: "Could not resume attempt") }
        }
    }

    fun downloadPrivacyExportFile(exportId: String, onReady: (java.io.File) -> Unit) {
        viewModelScope.launch {
            repository.downloadPrivacyExportToCache(exportId)
                .onSuccess { file -> onReady(file) }
                .onFailure { _uiMessage.emit(it.message ?: "Export file unavailable yet") }
        }
    }

    fun preparePostShare(postId: String, fallbackTitle: String, fallbackUrl: String, onShareReady: (String, String) -> Unit) {
        viewModelScope.launch {
            val (title, url) = repository.resolveOfficialShareText(postId, fallbackTitle, fallbackUrl)
            onShareReady(title, url)
        }
    }

    // --- V13: Modules Directory ---
    private val _modulesDirectory = MutableStateFlow<List<StudyModuleDto>>(emptyList())
    val modulesDirectory: StateFlow<List<StudyModuleDto>> = _modulesDirectory.asStateFlow()

    fun loadModulesDirectory() {
        viewModelScope.launch {
            repository.getModulesDirectory()
                .onSuccess { _modulesDirectory.value = it }
                .onFailure { _uiMessage.emit(it.message ?: "Unable to load modules directory") }
        }
    }
}

data class FollowConnectionsSheetState(
    val isOpen: Boolean = false,
    val userId: String = "",
    val userName: String = "",
    val activeTab: Int = 0,
    val isLoading: Boolean = false,
    val followers: List<PublicUserProfileDto> = emptyList(),
    val following: List<PublicUserProfileDto> = emptyList(),
    val followersNextCursor: String? = null,
    val followingNextCursor: String? = null,
    val error: String? = null
)
