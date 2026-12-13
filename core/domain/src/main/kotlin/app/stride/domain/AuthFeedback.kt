package app.stride.domain

object AuthFeedback {
    fun explain(code:String):String? = when(code) {
        "invalid_credentials" -> "Email or password didn’t match. If you’re new, choose Create account first."
        "email_not_confirmed" -> "Confirm your email, then return here and sign in with your password."
        "email_address_not_authorized" -> "Email delivery is restricted for this project. The project owner needs to configure email delivery."
        "weak_password" -> "Choose a stronger password with at least 8 characters."
        "over_email_send_rate_limit", "over_request_rate_limit" -> "Too many attempts. Wait before trying again."
        "signup_disabled" -> "New accounts are currently disabled."
        "email_address_invalid", "validation_failed" -> "Check the email format and password requirements."
        else -> null
    }
}
