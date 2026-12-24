package com.yourssu.soongsil.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.UnknownHostException

class LmsAuthRepositoryErrorTest {

    // LMS 학기 조회 400 HTML 응답이 세션 만료로 판별되고 안내 문구로 변환되는지 검증합니다.
    @Test
    fun lmsHtmlInvalidRequest_isSessionExpiredAndUserFriendly() {
        val error = IllegalStateException(
            "LMS 학기 조회 실패 (400): <!DOCTYPE html><html><head><title>Invalid request.</title></head><body><h1>Invalid request.</h1></body></html>"
        )

        assertTrue(error.isLmsSessionExpiredError())
        assertEquals(
            "세션이 만료되었거나 일시적인 오류가 발생했습니다. 다시 시도해 주세요.",
            error.toUserFriendlyMessage()
        )
    }

    // 네트워크 단절 예외는 세션 만료 재로그인 대상으로 분류되지 않는지 검증합니다.
    @Test
    fun networkError_isNotSessionExpired() {
        val error = UnknownHostException("Unable to resolve host")

        assertFalse(error.isLmsSessionExpiredError())
        assertEquals(
            "인터넷에 연결되어 있지 않아 데이터를 불러올 수 없습니다.",
            error.toUserFriendlyMessage()
        )
    }

    // 계정 불일치 예외는 재로그인 재시도 대상이 아닌지 검증합니다.
    @Test
    fun loginRequiredError_isNotSessionExpired() {
        val error = LmsLoginRequiredException("아이디 또는 비밀번호가 일치하지 않습니다.")

        assertFalse(error.isLmsSessionExpiredError())
    }

    // 유세인트 WebDynpro 세션 오류는 재시도 대상으로 판별되고 기존 안내 문구를 유지하는지 검증합니다.
    @Test
    fun webDynproSessionError_isSessionExpiredAndKeepsMessage() {
        val error = IllegalStateException("Web Dynpro 화면 세션을 초기화하지 못했습니다.")

        assertTrue(error.isLmsSessionExpiredError())
        assertEquals(
            "현재 유세인트에서 정보 요청을 거절하고 있어요",
            error.toUserFriendlyMessage()
        )
    }
}
