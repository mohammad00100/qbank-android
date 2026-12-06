package shop.jokerx.qbank.data.remote

import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*
import shop.jokerx.qbank.data.remote.dto.*

/**
 * Official OpenAPI 3.1 REST contract for https://jokerx.shop/api/v1/
 * Strictly standard-user endpoints only (zero /admin or /supervisor routes).
 */
interface QbankV1ApiService {

    // --- Auth & Security ---
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequestDto): ApiEnvelope<TokenPairDto>

    @POST("auth/logout")
    suspend fun logout(): ApiEnvelope<Map<String, String>>

    @POST("auth/logout-all")
    suspend fun logoutAll(): ApiEnvelope<Map<String, String>>

    @GET("auth/sessions")
    suspend fun getSessions(): ApiEnvelope<AuthSessionsDataDto>

    @PUT("me/password")
    suspend fun changePassword(@Body request: ChangePasswordRequestDto): ApiEnvelope<Map<String, String>>

    @GET("me")
    suspend fun getMe(): ApiEnvelope<PrivateProfileDto>

    @Multipart
    @POST("me/avatar")
    suspend fun uploadAvatar(@Part avatar: MultipartBody.Part): ApiEnvelope<PrivateProfileDto>

    // --- Feed, Discussions & Compressed Media ---
    @GET("feed")
    suspend fun getFeed(
        @Query("cursor") cursor: String? = null,
        @Query("sort") sort: String? = null
    ): ApiEnvelope<FeedPageDto>

    @GET("posts/{id}")
    suspend fun getPost(@Path("id") postId: String): ApiEnvelope<PostDto>

    @POST("discussions")
    suspend fun createDiscussion(@Body request: DiscussionCreateRequestDto): ApiEnvelope<PostDto>

    @Multipart
    @POST("discussions/{id}/image")
    suspend fun uploadDiscussionImage(
        @Path("id") discussionId: String,
        @Part image: MultipartBody.Part
    ): ApiEnvelope<PostDto>

    @PUT("posts/{id}/like")
    suspend fun likePost(@Path("id") postId: String): ApiEnvelope<LikeToggleDataDto>

    @DELETE("posts/{id}/like")
    suspend fun unlikePost(@Path("id") postId: String): ApiEnvelope<LikeToggleDataDto>

    @PUT("posts/{id}/saved")
    suspend fun savePost(@Path("id") postId: String): ApiEnvelope<SaveToggleDataDto>

    @DELETE("posts/{id}/saved")
    suspend fun unsavePost(@Path("id") postId: String): ApiEnvelope<SaveToggleDataDto>

    @POST("posts/{id}/report")
    suspend fun reportPost(@Path("id") postId: String, @Body request: ReportPostRequestDto): ApiEnvelope<Map<String, String>>

    // --- Member Profiles, Follow & Block ---
    @GET("users/{id}")
    suspend fun getUserProfile(@Path("id") userId: String): ApiEnvelope<PublicUserProfileDto>

    @GET("users/{id}/posts")
    suspend fun getUserPosts(@Path("id") userId: String, @Query("cursor") cursor: String? = null): ApiEnvelope<FeedPageDto>

    @PUT("users/{id}/follow")
    suspend fun followUser(@Path("id") userId: String): ApiEnvelope<FollowStateDto>

    @DELETE("users/{id}/follow")
    suspend fun unfollowUser(@Path("id") userId: String): ApiEnvelope<FollowStateDto>

    @PUT("users/{id}/block")
    suspend fun blockUser(@Path("id") userId: String): ApiEnvelope<Map<String, String>>

    // --- Comments ---
    @GET("posts/{id}/comments")
    suspend fun getComments(@Path("id") postId: String, @Query("cursor") cursor: String? = null): ApiEnvelope<CommentsPageDto>

    @POST("posts/{id}/comments")
    suspend fun createComment(@Path("id") postId: String, @Body request: CommentCreateRequestDto): ApiEnvelope<CommentDto>

    // --- Search & Notifications ---
    @GET("search")
    suspend fun search(@Query("q") query: String): ApiEnvelope<SearchDataDto>

    @GET("notifications")
    suspend fun getNotifications(@Query("cursor") cursor: String? = null): ApiEnvelope<NotificationsPageDto>

    @POST("notifications/read-all")
    suspend fun markAllNotificationsRead(): ApiEnvelope<Map<String, String>>

    // --- Exams, Attempts, Feedback, Materials, Certificates, Group Exams ---
    @GET("exams/directory")
    suspend fun getExamsDirectory(): ApiEnvelope<ExamDirectoryDto>

    @GET("me/group-exams")
    suspend fun getGroupExams(): ApiEnvelope<GroupExamsDataDto>

    @POST("exams/{id}/attempts")
    suspend fun startAttempt(@Path("id") examId: String, @Body request: AttemptStartRequestDto): ApiEnvelope<AttemptDto>

    @GET("attempts/{id}")
    suspend fun getAttempt(@Path("id") attemptId: String): ApiEnvelope<AttemptDto>

    @PUT("attempts/{id}/answers")
    suspend fun saveAnswers(@Path("id") attemptId: String, @Body request: AnswersBatchRequestDto): ApiEnvelope<AttemptDto>

    @POST("attempts/{id}/submit")
    suspend fun submitAttempt(@Path("id") attemptId: String, @Body request: AnswersBatchRequestDto): ApiEnvelope<AttemptDto>

    @GET("attempts/{id}/result")
    suspend fun getAttemptResult(@Path("id") attemptId: String): ApiEnvelope<AttemptDto>

    @POST("attempts/{id}/feedback")
    suspend fun submitQuestionFeedback(@Path("id") attemptId: String, @Body request: QuestionFeedbackRequestDto): ApiEnvelope<Map<String, String>>

    @GET("modules/{slug}/materials")
    suspend fun getModuleMaterials(@Path("slug") slug: String): ApiEnvelope<StudyMaterialsPageDto>

    @PUT("materials/{id}/completed")
    suspend fun markMaterialCompleted(@Path("id") materialId: String): ApiEnvelope<Map<String, String>>

    @DELETE("materials/{id}/completed")
    suspend fun unmarkMaterialCompleted(@Path("id") materialId: String): ApiEnvelope<Map<String, String>>

    @GET("me/certificates")
    suspend fun getMyCertificates(): ApiEnvelope<CertificatesPageDto>

    @GET("certificates/verify")
    suspend fun verifyCertificate(@Query("code") code: String): ApiEnvelope<CertificateItemDto>

    @GET("mistakes")
    suspend fun getMistakes(@Query("cursor") cursor: String? = null): ApiEnvelope<MistakesProjectionDto>

    @PUT("mistakes/{id}/resolved")
    suspend fun resolveMistake(@Path("id") mistakeId: String): ApiEnvelope<Map<String, String>>

    @GET("dashboard")
    suspend fun getDashboard(): ApiEnvelope<DashboardProjectionDto>

    // --- Conditional ETag Lightweight Sync ---
    @GET("sync")
    suspend fun sync(@Header("If-None-Match") ifNoneMatch: String? = null): Response<ApiEnvelope<SyncVersionDto>>

    // --- V6: Registration, Tracks/Licences, Password Recovery ---
    @GET("paths")
    suspend fun getPaths(): ApiEnvelope<PathsListDataDto>

    @GET("licences")
    suspend fun getLicences(@Query("path_id") pathId: Int? = null): ApiEnvelope<LicencesListDataDto>

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequestDto): ApiEnvelope<TokenPairDto>

    @POST("auth/forgot-password")
    suspend fun forgotPassword(@Body request: ForgotPasswordRequestDto): ApiEnvelope<Map<String, String>>

    @POST("auth/reset-password")
    suspend fun resetPassword(@Body request: ResetPasswordRequestDto): ApiEnvelope<Map<String, String>>

    // --- V6: Edit/Delete Own Discussion & Deep Link Resolver ---
    @PATCH("discussions/{id}")
    suspend fun updateDiscussion(@Path("id") id: String, @Body request: DiscussionUpdateRequestDto): ApiEnvelope<PostDto>

    @DELETE("discussions/{id}")
    suspend fun deleteDiscussion(@Path("id") id: String): ApiEnvelope<Map<String, String>>

    @GET("resolve")
    suspend fun resolveDeepLink(@Query("url") url: String): ApiEnvelope<DeepLinkResolveDto>

    // --- V6: 2FA (MFA) & Play Store Privacy Data Requests ---
    @POST("security/mfa/setup")
    suspend fun mfaSetup(@Body request: MfaSetupRequestDto): ApiEnvelope<MfaSetupResponseDto>

    @POST("security/mfa/enable")
    suspend fun mfaEnable(@Body request: MfaEnableRequestDto): ApiEnvelope<MfaEnableResponseDto>

    @POST("security/mfa/disable")
    suspend fun mfaDisable(@Body request: MfaDisableRequestDto): ApiEnvelope<Map<String, String>>

    @GET("data/requests")
    suspend fun getDataRequests(): ApiEnvelope<DataRequestsListDto>

    @POST("data/requests")
    suspend fun createDataRequest(@Body request: DataRequestCreateDto): ApiEnvelope<DataRequestItemDto>

    @DELETE("data/requests/{id}")
    suspend fun cancelDataRequest(@Path("id") id: String): ApiEnvelope<Map<String, String>>

    // --- V6: Community Decisions & Appeals ---
    @GET("moderation/decisions")
    suspend fun getModerationDecisions(): ApiEnvelope<ModerationDecisionsListDto>

    @POST("moderation/decisions/{id}/appeals")
    suspend fun appealDecision(@Path("id") id: String, @Body request: ModerationAppealRequestDto): ApiEnvelope<Map<String, String>>

    // --- V6: Billing Allowance, Subscription & Plans ---
    @GET("billing/allowance")
    suspend fun getBillingAllowance(): ApiEnvelope<BillingAllowanceEnvelopeDto>

    @GET("billing/subscription")
    suspend fun getSubscription(): ApiEnvelope<SubscriptionInfoDto>

    @GET("billing/plans")
    suspend fun getBillingPlans(): ApiEnvelope<BillingPlansListDto>

    // --- V8: Results History, Edit Profile (PATCH /me), Article Reader ---
    @GET("results")
    suspend fun getResults(@Query("cursor") cursor: String? = null): ApiEnvelope<ResultsPageDto>

    @PATCH("me")
    suspend fun updateProfile(@Body request: ProfilePatchRequestDto): ApiEnvelope<PrivateProfileDto>

    @GET("articles/{slug}")
    suspend fun getArticleBySlug(@Path("slug") slug: String): ApiEnvelope<PostDto>

    // --- V9: Platform Config & Verified Checkout Flow ---
    @GET("config")
    suspend fun getPlatformConfig(): ApiEnvelope<PlatformConfigDto>

    @POST("billing/checkouts")
    suspend fun createCheckout(@Body request: CheckoutCreateRequestDto): ApiEnvelope<CheckoutSessionDto>

    @POST("billing/checkouts/{id}/link")
    suspend fun getCheckoutLink(@Path("id") checkoutId: String): ApiEnvelope<CheckoutSessionDto>

    @GET("billing/checkouts/{id}/status")
    suspend fun getCheckoutStatus(@Path("id") checkoutId: String): ApiEnvelope<CheckoutSessionDto>

    // --- V10: Crypto Checkout, Billing Customer Portal & Subscription Controls ---
    @POST("billing/crypto-checkouts")
    suspend fun createCryptoCheckout(@Body request: CryptoCheckoutCreateRequestDto): ApiEnvelope<CryptoCheckoutDto>

    @GET("billing/crypto-checkouts/{id}/status")
    suspend fun getCryptoCheckoutStatus(@Path("id") checkoutId: String): ApiEnvelope<CryptoCheckoutDto>

    @POST("billing/customer-portal/session")
    suspend fun createCustomerPortalSession(@Body body: Map<String, String> = emptyMap()): ApiEnvelope<CustomerPortalSessionDto>

    @POST("billing/subscription/cancel")
    suspend fun cancelSubscription(@Body body: Map<String, String> = emptyMap()): ApiEnvelope<BillingStateResponseDto>

    @POST("billing/subscription/resume")
    suspend fun resumeSubscription(@Body body: Map<String, String> = emptyMap()): ApiEnvelope<BillingStateResponseDto>

    // --- V10: Comment Like & Hide Own Comment ---
    @PUT("comments/{id}/like")
    suspend fun likeComment(@Path("id") commentId: String, @Body body: Map<String, String> = emptyMap()): ApiEnvelope<CommentLikeStateDto>

    @DELETE("comments/{id}/like")
    suspend fun unlikeComment(@Path("id") commentId: String): ApiEnvelope<CommentLikeStateDto>

    @DELETE("comments/{id}")
    suspend fun hideComment(@Path("id") commentId: String): ApiEnvelope<CommentHideResultDto>

    // --- V10: Followers & Following Lists ---
    @GET("users/{id}/followers")
    suspend fun getUserFollowers(@Path("id") userId: String, @Query("cursor") cursor: String? = null): ApiEnvelope<FollowConnectionsPageDto>

    @GET("users/{id}/following")
    suspend fun getUserFollowing(@Path("id") userId: String, @Query("cursor") cursor: String? = null): ApiEnvelope<FollowConnectionsPageDto>

    // --- V10: Full Question-by-Question Result Review ---
    @GET("attempts/{id}/result")
    suspend fun getAttemptResultReview(@Path("id") attemptId: String): ApiEnvelope<AttemptResultReviewDto>

    // --- V11: Learning Progress & Module Exams ---
    @GET("learning/progress")
    suspend fun getLearningProgress(): ApiEnvelope<LearningProgressListDto>

    @GET("modules/{slug}/exams")
    suspend fun getModuleExams(@Path("slug") slug: String): ApiEnvelope<ModuleExamsListDto>

    // --- V11: Email Verification Security ---
    @POST("security/email/request")
    suspend fun requestEmailVerification(@Body body: Map<String, String> = emptyMap()): ApiEnvelope<EmailVerifyQueueDto>

    @POST("security/email/confirm")
    suspend fun confirmEmailVerification(@Body request: EmailVerifyConfirmRequestDto): ApiEnvelope<EmailVerifyConfirmDto>

    // --- V11: Promotions ---
    @POST("billing/promotion/claim")
    suspend fun claimPromotion(@Body request: PromotionClaimRequestDto): ApiEnvelope<PromotionDto>

    @POST("billing/promotion/close")
    suspend fun closePromotion(@Body request: PromotionCloseRequestDto): ApiEnvelope<PromotionCloseDto>

    // --- V11: Certificate Detail & Public Verification ---
    @GET("certificates/{id}")
    suspend fun getCertificateDetail(@Path("id") certificateId: String): ApiEnvelope<CertificateDetailDto>

    @GET("certificates/verify")
    suspend fun verifyCertificateByCode(@Query("code") code: String): ApiEnvelope<CertificateDetailDto>

    // --- V11: Single Notification Read & UI Localization ---
    @PATCH("notifications/{id}/read")
    suspend fun markNotificationRead(@Path("id") notificationId: String, @Body body: Map<String, String> = emptyMap()): ApiEnvelope<NotificationReadResultDto>

    @POST("localization/ui")
    suspend fun translateUiLabels(@Body request: UiLocalizationRequestDto): ApiEnvelope<UiLocalizationResponseDto>

    // --- V12: Articles Archive, Ads Manifest, Attempt History, Privacy Export & Official Share ---
    @GET("articles")
    suspend fun getArticles(@Query("cursor") cursor: String? = null): ApiEnvelope<FeedPageDto>

    @GET("ads/active")
    suspend fun getActiveAds(): AdsManifestDto

    @GET("attempts")
    suspend fun getAttempts(@Query("cursor") cursor: String? = null): ApiEnvelope<AttemptsPageDto>

    @GET("data/exports/{id}")
    suspend fun downloadPrivacyExport(@Path("id") exportId: String): Response<ResponseBody>

    @GET("posts/{id}/share")
    suspend fun getPostSharePayload(@Path("id") postId: String): ApiEnvelope<PostSharePayloadDto>

    // --- V13: Full Modules Directory ---
    @GET("modules")
    suspend fun getModulesDirectory(): ApiEnvelope<ModulesListDto>
}
