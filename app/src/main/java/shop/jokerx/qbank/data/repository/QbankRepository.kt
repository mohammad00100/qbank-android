package shop.jokerx.qbank.data.repository

import android.content.Context
import android.net.Uri
import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import shop.jokerx.qbank.core.media.ImageCompressor
import shop.jokerx.qbank.core.network.ApiErrorParser
import shop.jokerx.qbank.core.network.SessionManager
import shop.jokerx.qbank.data.local.NotificationEntity
import shop.jokerx.qbank.data.local.PostEntity
import shop.jokerx.qbank.data.local.QbankDatabase
import shop.jokerx.qbank.data.remote.QbankV1ApiService
import shop.jokerx.qbank.data.remote.dto.*
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QbankRepository @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val api: QbankV1ApiService,
    private val db: QbankDatabase,
    private val sessionManager: SessionManager
) {
    private fun newRequestKey(): String = UUID.randomUUID().toString().replace("-", "")

    @OptIn(ExperimentalPagingApi::class)
    fun observeFeed(): Flow<PagingData<PostEntity>> = Pager(
        config = PagingConfig(pageSize = 15, prefetchDistance = 4, enablePlaceholders = false),
        remoteMediator = FeedRemoteMediator(api, db),
        pagingSourceFactory = { db.postDao().pagingSource() }
    ).flow

    fun observeSavedPosts(): Flow<List<PostEntity>> = db.postDao().observeSavedPosts()
    fun observeNotifications(): Flow<List<NotificationEntity>> = db.notificationDao().observeAll()

    suspend fun signIn(email: String, password: String, otp: String?): Result<PrivateProfileDto> = runCatching {
        val env = api.login(LoginRequestDto(email = email.trim(), password = password, otp = otp?.ifBlank { null }))
        val data = env.data ?: error(env.error?.message ?: "Login failed")
        sessionManager.saveTokens(data.accessToken, data.refreshToken, data.sessionId)
        val profile = data.user ?: api.getMe().data ?: PrivateProfileDto(email = email.trim(), name = email.substringBefore("@"))
        sessionManager.saveProfile(
            userId = profile.id,
            name = profile.name,
            username = profile.username,
            email = profile.email,
            avatarUrl = profile.avatarUrl,
            membership = profile.membership,
            verified = profile.verified,
            unreadNotifications = profile.unreadNotifications
        )
        profile
    }

    suspend fun signOut() {
        runCatching { api.logout() }
        sessionManager.clearSession()
    }

    suspend fun logoutAllDevices(): Result<Unit> = runCatching {
        api.logoutAll()
        sessionManager.clearSession()
    }

    suspend fun getActiveSessions(): Result<List<AuthSessionItemDto>> = runCatching {
        api.getSessions().data?.items ?: emptyList()
    }

    suspend fun changePassword(current: String, next: String): Result<Unit> = runCatching {
        val env = api.changePassword(ChangePasswordRequestDto(current, next))
        if (!env.ok) error(env.error?.message ?: "Password update failed")
        sessionManager.clearSession()
    }

    suspend fun uploadAvatar(imageUri: Uri): Result<PrivateProfileDto> = runCatching {
        val compressed = withContext(Dispatchers.IO) { ImageCompressor.compressUriToTempFile(appContext, imageUri) }
        try {
            val part = MultipartBody.Part.createFormData("avatar", compressed.name, compressed.asRequestBody("image/webp".toMediaType()))
            val env = api.uploadAvatar(part)
            val profile = env.data ?: error(env.error?.message ?: "Avatar upload failed")
            sessionManager.saveProfile(
                userId = profile.id,
                name = profile.name,
                username = profile.username,
                email = profile.email,
                avatarUrl = profile.avatarUrl,
                membership = profile.membership,
                verified = profile.verified,
                unreadNotifications = profile.unreadNotifications
            )
            profile
        } finally {
            compressed.delete()
        }
    }

    suspend fun publishDiscussion(title: String, body: String, imageUri: Uri? = null): Result<PostEntity> = runCatching {
        val env = api.createDiscussion(
            DiscussionCreateRequestDto(
                title = title.trim().ifBlank { null },
                body = body.trim(),
                requestKey = newRequestKey()
            )
        )
        var dto = env.data ?: error(env.error?.message ?: "Could not publish discussion")
        if (imageUri != null) {
            val compressed = withContext(Dispatchers.IO) { ImageCompressor.compressUriToTempFile(appContext, imageUri) }
            try {
                val part = MultipartBody.Part.createFormData("image", compressed.name, compressed.asRequestBody("image/webp".toMediaType()))
                api.uploadDiscussionImage(dto.id, part).data?.let { dto = it }
            } finally {
                compressed.delete()
            }
        }
        val entity = dto.toEntity(sortOrder = -1)
        db.postDao().upsertAll(listOf(entity))
        entity
    }

    suspend fun loadFullPost(post: PostEntity): Result<String> = runCatching {
        if (!post.fullBody.isNullOrBlank()) return@runCatching post.fullBody
        val env = api.getPost(post.id)
        val body = env.data?.body ?: env.data?.bodyPreview ?: error("Unable to load full post")
        db.postDao().updateFullBody(post.id, body)
        body
    }

    suspend fun toggleLike(post: PostEntity): Result<Pair<Boolean, Int>> = runCatching {
        val target = !post.liked
        val optimisticCount = (post.likesCount + if (target) 1 else -1).coerceAtLeast(0)
        db.postDao().updateLikeState(post.id, target, optimisticCount)
        try {
            val env = if (target) api.likePost(post.id) else api.unlikePost(post.id)
            val data = env.data ?: error(env.error?.message ?: "Like failed")
            db.postDao().updateLikeState(post.id, data.liked, data.likesCount)
            data.liked to data.likesCount
        } catch (e: Exception) {
            db.postDao().updateLikeState(post.id, post.liked, post.likesCount)
            throw e
        }
    }

    suspend fun toggleSave(post: PostEntity): Result<Boolean> = runCatching {
        val target = !post.saved
        db.postDao().updateSavedState(post.id, target)
        if (sessionManager.session.value.isSignedIn) {
            try {
                val env = if (target) api.savePost(post.id) else api.unsavePost(post.id)
                val saved = env.data?.saved ?: target
                db.postDao().updateSavedState(post.id, saved)
                return@runCatching saved
            } catch (_: Exception) { }
        }
        target
    }

    suspend fun reportPost(postId: String, reason: String): Result<Unit> = runCatching {
        api.reportPost(postId, ReportPostRequestDto(reason = reason))
    }

    // --- Member Profiles ---
    suspend fun getPublicMember(userId: String): Result<Pair<PublicUserProfileDto, List<PostEntity>>> = runCatching {
        val profile = api.getUserProfile(userId).data ?: error("Member not found")
        val posts = api.getUserPosts(userId).data?.items?.mapIndexed { idx, p -> p.toEntity(idx) } ?: emptyList()
        profile to posts
    }

    suspend fun toggleFollow(userId: String, currentlyFollowing: Boolean): Result<FollowStateDto> = runCatching {
        val env = if (currentlyFollowing) api.unfollowUser(userId) else api.followUser(userId)
        env.data ?: FollowStateDto(following = !currentlyFollowing)
    }

    suspend fun blockMember(userId: String): Result<Unit> = runCatching {
        api.blockUser(userId)
    }

    // --- Comments & Search & Notifications ---
    suspend fun getComments(postId: String, cursor: String? = null): Result<CommentsPageDto> = runCatching {
        api.getComments(postId, cursor).data ?: error("Failed to load comments")
    }

    suspend fun postComment(postId: String, body: String, parentId: String? = null): Result<CommentDto> = runCatching {
        val item = api.createComment(postId, CommentCreateRequestDto(body.trim(), parentId, newRequestKey())).data
            ?: error("Could not post comment")
        db.postDao().incrementCommentsCount(postId)
        item
    }

    suspend fun search(query: String): Result<SearchDataDto> = runCatching {
        api.search(query.trim()).data ?: SearchDataDto()
    }

    suspend fun refreshNotifications(): Result<Unit> = runCatching {
        val items = api.getNotifications().data?.items ?: emptyList()
        db.notificationDao().upsertAll(items.map { it.toEntity() })
    }

    suspend fun markAllNotificationsRead(): Result<Unit> = runCatching {
        api.markAllNotificationsRead()
        db.notificationDao().markAllReadLocal()
    }

    // --- Exams, Group Exams, Feedback, Materials, Certificates, Mistakes, Dashboard ---
    suspend fun getExamsDirectory(): Result<ExamDirectoryDto> = runCatching {
        api.getExamsDirectory().data ?: error("Could not load exams directory")
    }

    suspend fun getGroupExams(): Result<List<GroupExamItemDto>> = runCatching {
        api.getGroupExams().data?.items ?: emptyList()
    }

    suspend fun startAttempt(
        examId: String,
        mode: String? = "exam",
        questionCount: Int? = null
    ): Result<AttemptDto> = runCatching {
        try {
            val req = AttemptStartRequestDto(
                requestKey = newRequestKey(),
                mode = mode,
                questionCount = questionCount
            )
            api.startAttempt(examId, req).data ?: error("Unable to start exam")
        } catch (e: retrofit2.HttpException) {
            if (e.code() == 409 || e.code() == 422) {
                // 1) Check if there is an existing active attempt for this exam and resume it seamlessly
                val active = runCatching {
                    api.getAttempts().data?.items.orEmpty()
                        .firstOrNull { !it.expired && it.examId == examId && (it.status.equals("active", true) || it.status.equals("in_progress", true)) }
                }.getOrNull()
                if (active != null) {
                    return@runCatching api.getAttempt(active.id).data ?: error("Unable to resume active exam")
                }
                // 2) Retry once with minimal payload (only request_key) if mode/question_count wasn't accepted by this exam
                if (mode != null || questionCount != null) {
                    val retry = runCatching {
                        api.startAttempt(examId, AttemptStartRequestDto(requestKey = newRequestKey())).data
                    }.getOrNull()
                    if (retry != null) return@runCatching retry
                }
            }
            error(ApiErrorParser.extractMessage(e, "Unable to start exam"))
        }
    }

    suspend fun saveAttemptAnswers(attemptId: String, answers: List<AnswerItemRequestDto>): Result<AttemptDto> = runCatching {
        api.saveAnswers(attemptId, AnswersBatchRequestDto(answers)).data ?: error("Could not save answers")
    }

    suspend fun submitAttempt(attemptId: String, answers: List<AnswerItemRequestDto>): Result<AttemptDto> = runCatching {
        val submitted = api.submitAttempt(attemptId, AnswersBatchRequestDto(answers)).data ?: error("Could not submit exam")
        runCatching { api.getAttemptResult(attemptId).data }.getOrNull() ?: submitted
    }

    suspend fun submitQuestionFeedback(attemptId: String, position: Int, message: String): Result<Unit> = runCatching {
        api.submitQuestionFeedback(attemptId, QuestionFeedbackRequestDto(position, message.trim()))
    }

    suspend fun getModuleMaterials(slug: String): Result<List<StudyMaterialDto>> = runCatching {
        try {
            val items = api.getModuleMaterials(slug).data?.items ?: emptyList()
            db.offlineStudyDao().upsertMaterials(
                items.map { shop.jokerx.qbank.data.local.StudyMaterialEntity(it.id, slug, it.title, it.summary, it.completed) }
            )
            items
        } catch (e: Exception) {
            val cached = db.offlineStudyDao().getMaterialsByModule(slug)
            if (cached.isNotEmpty()) cached.map { StudyMaterialDto(it.id, it.title, it.summary, null, it.completed) }
            else throw e
        }
    }

    suspend fun toggleMaterialCompleted(materialId: String, completed: Boolean): Result<Unit> = runCatching {
        if (completed) api.markMaterialCompleted(materialId) else api.unmarkMaterialCompleted(materialId)
    }

    suspend fun getMyCertificates(): Result<List<CertificateItemDto>> = runCatching {
        api.getMyCertificates().data?.items ?: emptyList()
    }

    suspend fun verifyCertificate(code: String): Result<CertificateItemDto> = runCatching {
        api.verifyCertificate(code.trim()).data ?: error("Certificate not found")
    }

    suspend fun getMistakes(): Result<MistakesProjectionDto> = runCatching {
        try {
            // Sync any offline-resolved mistakes first
            db.offlineStudyDao().getPendingResolvedMistakes().forEach { pending ->
                runCatching {
                    api.resolveMistake(pending.id)
                    db.offlineStudyDao().deleteMistake(pending.id)
                }
            }
            val remote = api.getMistakes().data ?: error("Could not load mistakes")
            db.offlineStudyDao().upsertMistakes(
                remote.items.map { shop.jokerx.qbank.data.local.MistakeEntity(it.id, it.prompt, it.moduleName, it.explanation) }
            )
            remote
        } catch (e: Exception) {
            val cached = db.offlineStudyDao().getVisibleMistakes()
            if (cached.isNotEmpty()) {
                MistakesProjectionDto(
                    items = cached.map { MistakeItemDto(questionId = it.id.toIntOrNull() ?: 0, body = it.prompt, moduleName = it.moduleName, explanation = it.explanation) }
                )
            } else throw e
        }
    }

    suspend fun resolveMistake(mistakeId: String): Result<Unit> = runCatching {
        try {
            api.resolveMistake(mistakeId)
            db.offlineStudyDao().deleteMistake(mistakeId)
        } catch (_: Exception) {
            // Queue for automatic sync when connection returns
            db.offlineStudyDao().markMistakePendingSync(mistakeId)
        }
    }

    suspend fun getDashboard(): Result<DashboardProjectionDto> = runCatching {
        api.getDashboard().data ?: error("Could not load progress dashboard")
    }

    suspend fun clearLocalCache() {
        db.postDao().clearAll()
        db.remoteKeyDao().clearAll()
        db.notificationDao().clearAll()
    }

    suspend fun performEtagSync(): Boolean = runCatching {
        if (!sessionManager.session.value.isSignedIn) return@runCatching true
        val resp = api.sync(ifNoneMatch = sessionManager.getSyncEtag())
        if (resp.code() == 304) return@runCatching true
        resp.headers()["ETag"]?.let { sessionManager.saveSyncEtag(it) }
        resp.isSuccessful
    }.getOrDefault(false)

    // --- V6: Registration, Licences, Recovery ---
    suspend fun getLicences(): Result<List<LicenceOptionDto>> = runCatching {
        api.getLicences().data?.items ?: emptyList()
    }

    suspend fun register(name: String, email: String, password: String, licenceId: Int): Result<PrivateProfileDto> = runCatching {
        val env = api.register(RegisterRequestDto(name.trim(), email.trim(), password, licenceId, terms = true))
        val data = env.data ?: error(env.error?.message ?: "Registration failed")
        sessionManager.saveTokens(data.accessToken, data.refreshToken, data.sessionId)
        val profile = data.user ?: api.getMe().data ?: PrivateProfileDto(email = email.trim(), name = name.trim())
        sessionManager.saveProfile(
            profile.id, profile.name, profile.username, profile.email,
            profile.avatarUrl, profile.membership, profile.verified, profile.unreadNotifications
        )
        profile
    }

    suspend fun requestPasswordReset(email: String): Result<Unit> = runCatching {
        val env = api.forgotPassword(ForgotPasswordRequestDto(email.trim()))
        if (!env.ok) error(env.error?.message ?: "Unable to send reset email")
    }

    // --- V6: Edit / Delete Own Discussion & Deep Link Resolve ---
    suspend fun updateOwnDiscussion(postId: String, title: String, body: String, version: Int): Result<Unit> = runCatching {
        val env = api.updateDiscussion(postId, DiscussionUpdateRequestDto(title.trim().ifBlank { null }, body.trim(), version))
        val updated = env.data ?: error(env.error?.message ?: "Update failed")
        db.postDao().upsertAll(listOf(updated.toEntity(sortOrder = 0)))
    }

    suspend fun deleteOwnDiscussion(postId: String): Result<Unit> = runCatching {
        api.deleteDiscussion(postId)
        db.postDao().deleteById(postId)
    }

    suspend fun resolveDeepLink(url: String): Result<DeepLinkResolveDto> = runCatching {
        api.resolveDeepLink(url).data ?: error("Unrecognized link")
    }

    // --- V6: 2FA (MFA) & Privacy Data Requests ---
    suspend fun setupMfa(password: String): Result<MfaSetupResponseDto> = runCatching {
        api.mfaSetup(MfaSetupRequestDto(password)).data ?: error("MFA setup failed")
    }

    suspend fun enableMfa(code: String): Result<List<String>> = runCatching {
        api.mfaEnable(MfaEnableRequestDto(code.trim())).data?.recoveryCodes ?: emptyList()
    }

    suspend fun disableMfa(password: String, code: String): Result<Unit> = runCatching {
        val env = api.mfaDisable(MfaDisableRequestDto(password, code.trim()))
        if (!env.ok) error(env.error?.message ?: "Could not disable 2FA")
    }

    suspend fun getDataRequests(): Result<List<DataRequestItemDto>> = runCatching {
        api.getDataRequests().data?.items ?: emptyList()
    }

    suspend fun requestDataAction(type: String): Result<DataRequestItemDto> = runCatching {
        api.createDataRequest(DataRequestCreateDto(type)).data ?: error("Request failed")
    }

    // --- V6: Moderation Decisions & Appeals ---
    suspend fun getModerationDecisions(): Result<List<ModerationDecisionDto>> = runCatching {
        api.getModerationDecisions().data?.items ?: emptyList()
    }

    suspend fun appealModerationDecision(decisionId: String, message: String): Result<Unit> = runCatching {
        val env = api.appealDecision(decisionId, ModerationAppealRequestDto(message.trim()))
        if (!env.ok) error(env.error?.message ?: "Appeal failed")
    }

    // --- V6: Billing Allowance, Subscription & Plans ---
    suspend fun getAllowance(): Result<AttemptAllowanceDto?> = runCatching { api.getBillingAllowance().data?.allowance }
    suspend fun getSubscription(): Result<SubscriptionInfoDto?> = runCatching { api.getSubscription().data }
    suspend fun getPlans(): Result<List<BillingPlanDto>> = runCatching { api.getBillingPlans().data?.items ?: emptyList() }

    // --- V8: Results History, Edit Profile, Article Reader & Widget Snapshot ---
    suspend fun getResultsHistory(): Result<List<ExamResultSummaryDto>> = runCatching {
        api.getResults().data?.items ?: emptyList()
    }

    suspend fun getAttemptResultDetail(attemptId: String): Result<AttemptDto> = runCatching {
        api.getAttemptResult(attemptId).data ?: error("Result details unavailable")
    }

    suspend fun updateMyProfile(
        name: String,
        username: String = "",
        phone: String = "",
        bio: String,
        country: String,
        licenceId: Int? = null,
        isPublic: Boolean? = null,
        showLicence: Boolean? = null,
        showInstitution: Boolean? = null,
        certificateShowInstitution: Boolean = true,
        preferredLocale: String? = null
    ): Result<PrivateProfileDto> = runCatching {
        val env = api.updateProfile(
            ProfilePatchRequestDto(
                name = name.trim().ifBlank { null },
                username = username.trim().ifBlank { null },
                phone = phone.trim().ifBlank { null },
                bio = bio.trim(),
                country = country.trim().ifBlank { null },
                licenceId = licenceId,
                isPublic = isPublic,
                showLicence = showLicence,
                showInstitution = showInstitution,
                certificateShowInstitution = certificateShowInstitution,
                preferredLocale = preferredLocale,
                requestKey = newRequestKey()
            )
        )
        val profile = env.data ?: error(env.error?.message ?: "Profile update failed")
        sessionManager.saveProfile(
            profile.id, profile.name, profile.username, profile.email,
            profile.avatarUrl, profile.membership, profile.verified, profile.unreadNotifications
        )
        profile
    }

    suspend fun getArticle(slug: String): Result<PostDto> = runCatching {
        api.getArticleBySlug(slug).data ?: error("Article not found")
    }

    fun refreshHomeWidget(dash: DashboardProjectionDto) {
        shop.jokerx.qbank.widget.QbankStudyWidgetProvider.updateSnapshot(
            appContext,
            dash.averageScore.toInt(),
            dash.passRate.toInt(),
            dash.completedAttempts
        )
    }

    // --- V9: Remote Config & Verified Custom Tabs Checkout ---
    suspend fun getPlatformConfig(): Result<PlatformConfigDto?> = runCatching {
        api.getPlatformConfig().data
    }

    suspend fun createVerifiedCheckoutUrl(planId: String): Result<Pair<String, String>> = runCatching {
        val created = api.createCheckout(CheckoutCreateRequestDto(planId)).data ?: error("Checkout creation failed")
        val link = created.url ?: api.getCheckoutLink(created.id).data?.url ?: error("No verified checkout URL returned")
        require(link.startsWith("https://")) { "Checkout URL must be HTTPS" }
        created.id to link
    }

    suspend fun checkCheckoutStatus(checkoutId: String): Result<String> = runCatching {
        api.getCheckoutStatus(checkoutId).data?.status ?: "pending"
    }

    // --- V10: Crypto Checkout, Billing Portal & Subscription Actions ---
    suspend fun createCryptoCheckoutUrl(pricePublicId: String): Result<Pair<String, String>> = runCatching {
        val data = api.createCryptoCheckout(CryptoCheckoutCreateRequestDto(pricePublicId)).data
            ?: error("Crypto checkout creation failed")
        val url = data.checkoutUrl ?: error("No verified crypto checkout URL returned")
        require(url.startsWith("https://")) { "Crypto checkout URL must be HTTPS" }
        data.publicId to url
    }

    suspend fun getCryptoCheckoutStatus(checkoutId: String): Result<CryptoCheckoutDto> = runCatching {
        api.getCryptoCheckoutStatus(checkoutId).data ?: error("Crypto status unavailable")
    }

    suspend fun getCustomerPortalUrl(): Result<String> = runCatching {
        val url = api.createCustomerPortalSession().data?.url ?: error("Billing portal unavailable")
        require(url.startsWith("https://")) { "Billing portal URL must be HTTPS" }
        url
    }

    suspend fun cancelSubscription(): Result<BillingStateResponseDto> = runCatching {
        api.cancelSubscription().data ?: error("Unable to cancel subscription")
    }

    suspend fun resumeSubscription(): Result<BillingStateResponseDto> = runCatching {
        api.resumeSubscription().data ?: error("Unable to resume subscription")
    }

    // --- V10: Comment Interactions ---
    suspend fun toggleCommentLike(commentId: String, currentlyLiked: Boolean): Result<CommentLikeStateDto> = runCatching {
        val env = if (currentlyLiked) api.unlikeComment(commentId) else api.likeComment(commentId)
        env.data ?: error("Unable to update comment like")
    }

    suspend fun hideOwnComment(commentId: String): Result<Boolean> = runCatching {
        api.hideComment(commentId).data?.hidden ?: true
    }

    // --- V10: Followers & Following Lists ---
    suspend fun getFollowers(userId: String, cursor: String? = null): Result<FollowConnectionsPageDto> = runCatching {
        api.getUserFollowers(userId, cursor).data ?: FollowConnectionsPageDto()
    }

    suspend fun getFollowing(userId: String, cursor: String? = null): Result<FollowConnectionsPageDto> = runCatching {
        api.getUserFollowing(userId, cursor).data ?: FollowConnectionsPageDto()
    }

    // --- V10: Detailed Question-by-Question Result Review ---
    suspend fun getAttemptResultReview(attemptId: String): Result<AttemptResultReviewDto> = runCatching {
        api.getAttemptResultReview(attemptId).data ?: error("Detailed result review unavailable")
    }

    // --- V11: Learning Progress & Module Exams ---
    suspend fun getLearningProgress(): Result<List<LearningProgressItemDto>> = runCatching {
        api.getLearningProgress().data?.items ?: emptyList()
    }

    suspend fun getModuleExams(slug: String): Result<List<ExamItemDto>> = runCatching {
        api.getModuleExams(slug).data?.items ?: emptyList()
    }

    // --- V11: Email Verification ---
    suspend fun requestEmailVerification(): Result<Boolean> = runCatching {
        api.requestEmailVerification().data?.queued ?: true
    }

    suspend fun confirmEmailVerification(token: String): Result<Boolean> = runCatching {
        api.confirmEmailVerification(EmailVerifyConfirmRequestDto(token.trim())).data?.verified ?: false
    }

    // --- V11: Promotions ---
    suspend fun claimHomePromotion(): Result<PromotionDto?> = runCatching {
        api.claimPromotion(PromotionClaimRequestDto(context = "mobile_home")).data
    }

    suspend fun closePromotion(claimToken: String): Result<Boolean> = runCatching {
        api.closePromotion(PromotionCloseRequestDto(claimToken)).data?.closed ?: true
    }

    // --- V11: Certificates ---
    suspend fun getCertificateDetail(id: String): Result<CertificateDetailDto> = runCatching {
        api.getCertificateDetail(id).data ?: error("Certificate not found")
    }

    suspend fun verifyCertificateDetail(code: String): Result<CertificateDetailDto> = runCatching {
        api.verifyCertificateByCode(code.trim().uppercase()).data ?: error("Invalid certificate code")
    }

    // --- V11: Single Notification Read & UI Localization ---
    suspend fun markNotificationRead(id: String): Result<Boolean> = runCatching {
        api.markNotificationRead(id).data?.read ?: true
    }

    suspend fun translateDynamicLabels(targetLocale: String, texts: List<String>): Result<List<String>> = runCatching {
        if (texts.isEmpty()) return@runCatching emptyList()
        val bounded = texts.take(24).map { it.take(350) }
        api.translateUiLabels(UiLocalizationRequestDto(targetLocale.take(5), bounded)).data?.texts ?: bounded
    }

    // --- V12: Articles Archive, Ads Manifest, Resume Attempts, Privacy Export & Official Share ---
    suspend fun getArticlesPage(cursor: String? = null): Result<FeedPageDto> = runCatching {
        api.getArticles(cursor).data ?: FeedPageDto()
    }

    suspend fun getActiveSponsorAd(): Result<AdCreativeDto?> = runCatching {
        val manifest = api.getActiveAds()
        if (manifest.enabled) manifest.ads.firstOrNull() else null
    }

    suspend fun getActiveInProgressAttempts(): Result<List<AttemptHistoryItemDto>> = runCatching {
        val items = api.getAttempts().data?.items ?: emptyList()
        items.filter { !it.expired && (it.status.equals("in_progress", true) || it.status.equals("active", true)) }
    }

    suspend fun resumeExistingAttempt(attemptId: String): Result<AttemptDto> = runCatching {
        api.getAttempt(attemptId).data ?: error("Unable to resume attempt")
    }

    suspend fun downloadPrivacyExportToCache(exportId: String): Result<java.io.File> = runCatching {
        val resp = api.downloadPrivacyExport(exportId)
        if (!resp.isSuccessful) error("Export file not ready (HTTP ${resp.code()})")
        val bytes = resp.body()?.bytes() ?: error("Empty export payload")
        val outDir = java.io.File(appContext.cacheDir, "shared_cards").apply { mkdirs() }
        val outFile = java.io.File(outDir, "qbank_privacy_export_${exportId.take(16)}.json")
        outFile.writeBytes(bytes)
        outFile
    }

    suspend fun resolveOfficialShareText(postId: String, fallbackTitle: String, fallbackUrl: String): Pair<String, String> {
        val payload = runCatching { api.getPostSharePayload(postId).data }.getOrNull()
        val title = payload?.title?.takeIf { it.isNotBlank() } ?: fallbackTitle
        val url = payload?.url?.takeIf { it.startsWith("https://") } ?: fallbackUrl
        return title to url
    }

    // --- V13: Full Modules Directory ---
    suspend fun getModulesDirectory(): Result<List<StudyModuleDto>> = runCatching {
        api.getModulesDirectory().data?.items ?: emptyList()
    }
}
