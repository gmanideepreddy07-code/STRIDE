package app.stride.domain

import org.junit.Assert.*
import org.junit.Test

class AuthFeedbackTest {
    @Test fun separatesConfirmationAndPassword() {
        assertTrue(AuthFeedback.explain("invalid_credentials")!!.contains("password"))
        assertTrue(AuthFeedback.explain("email_not_confirmed")!!.contains("Confirm"))
    }
    @Test fun unknownServerTextIsNeverDisplayed() {
        assertNull(AuthFeedback.explain("unexpected private text"))
    }
    @Test fun handlesDeliveryRestrictions() {
        assertTrue(AuthFeedback.explain("email_address_not_authorized")!!.contains("delivery"))
        assertTrue(AuthFeedback.explain("over_email_send_rate_limit")!!.contains("Wait"))
    }
}
