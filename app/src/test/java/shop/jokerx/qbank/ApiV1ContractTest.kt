package shop.jokerx.qbank

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import shop.jokerx.qbank.core.media.ImageCompressor
import shop.jokerx.qbank.data.remote.dto.*

class ApiV1ContractTest {
    private val json = Json { ignoreUnknownKeys = true; coerceInputValues = true }

    @Test
    fun parsesRealJokerXApiV1FeedEnvelope() {
        val sample = """{"ok":true,"data":{"items":[{"id":"pst_1","type":"discussion","title":"SHELL Model","body_preview":"Handover checklist","likes_count":4,"comments_count":2,"author":{"id":"usr_1","name":"Reem","verified":true,"membership":"free"}}],"pagination":{"next_cursor":"cur_2"}}}"""
        val parsed = json.decodeFromString(ApiEnvelope.serializer(FeedPageDto.serializer()), sample)
        assertTrue(parsed.ok)
        assertEquals(1, parsed.data?.items?.size)
        assertEquals("cur_2", parsed.data?.pagination?.nextCursor)
    }

    @Test
    fun imageCompressorDownscales4KPhotos() {
        assertTrue(ImageCompressor.calculateInSampleSize(4032, 3024, 1280) >= 2)
    }

    @Test
    fun v10ToV14ContractsParseWithKotlinxSerialization() {
        val crypto = json.decodeFromString(
            CryptoCheckoutDto.serializer(),
            """{"public_id":"chk_1","status":"pending","checkout_url":"https://pay.coingate.com/1","amount_minor":999,"currency":"USD"}"""
        )
        assertEquals("chk_1", crypto.publicId)
        assertEquals("USD", crypto.currency)

        val review = json.decodeFromString(
            AttemptResultReviewDto.serializer(),
            """{"id":"att_1","exam_name":"Air Law","score":88.0,"passed":true,"question_count":20,"correct_count":18,"questions":[{"position":1,"body":"Q1","selected_answer":0,"correct_answer":0,"outcome":"correct","options":["A","B"]}]}"""
        )
        assertEquals("Air Law", review.examName)
        assertEquals(1, review.questions.size)

        val progress = json.decodeFromString(
            LearningProgressListDto.serializer(),
            """{"items":[{"module_id":"m1","slug":"air-law","module_name":"Air Law","chapter_id":1,"chapter":"Rules of the Air","materials":10,"completed":7}]}"""
        )
        assertEquals(7, progress.items[0].completed)

        val cert = json.decodeFromString(
            CertificateDetailDto.serializer(),
            """{"id":"crt_123","verification_code":"QB-ABCDEF123456","verification_url":"https://jokerx.shop/c/1","issued_at":"2026-12-01","revoked":false}"""
        )
        assertEquals("QB-ABCDEF123456", cert.verificationCode)

        val share = json.decodeFromString(
            PostSharePayloadDto.serializer(),
            """{"id":"post_1","type":"discussion","title":"ATPL Air Law","url":"https://jokerx.shop/discussion/1"}"""
        )
        assertEquals("ATPL Air Law", share.title)

        val ads = json.decodeFromString(
            AdsManifestDto.serializer(),
            """{"version":"1","refresh_after_seconds":3600,"enabled":false,"ads":[]}"""
        )
        assertEquals(false, ads.enabled)
    }
}
