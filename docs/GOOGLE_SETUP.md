# STRIDE Google setup · 0.32.0

## Sign-in

Google is enabled on the live project as of 14 December 2026. The owner reported successful login. A001T restored the signed-in comparison board after updating. The Audience page confirmed In production on 14 December. Google Health activity and sleep read-only scopes remain unverified. The console displayed 0 of 100 users for unapproved scope access. New-account sign-in and live cloud import still need testing. The button checks availability before opening the browser. Email sign-in remains separate.

Starting from scratch, open [New project](https://console.cloud.google.com/projectcreate), name it STRIDE, select it, and open [Google Auth Platform](https://console.cloud.google.com/auth/overview). Choose Get started if prompted. Enter STRIDE, your support and contact email, and select External for friends outside your organization. Review the terms yourself. If testing mode asks for testers, add the accounts you will use in Audience. Use a web client because Supabase handles the browser callback. Do not put the client secret in the APK or share it in chat.

1. In [Google Cloud](https://console.cloud.google.com/auth/clients), use the STRIDE project's web OAuth client. Configure the audience, allowed testers if required, branding and contact details. Use only the basic identity scopes for login.
2. Register the exact Google authorized redirect URI `https://vlahpafdiflnaoxjcsiv.supabase.co/auth/v1/callback`.
3. In [Supabase providers](https://supabase.com/dashboard/project/vlahpafdiflnaoxjcsiv/auth/providers), enable Google and enter the web client ID and secret directly there. Keep secrets out of chat, source files and Android builds.
4. In [URL configuration](https://supabase.com/dashboard/project/vlahpafdiflnaoxjcsiv/auth/url-configuration), add the exact app redirect `app.stride.demo://login/google`. Preserve the existing email redirect.
5. Use a test account to try Google login, cancellation, return after process recreation and session restore. Confirm sign-out. The app stores the pending PKCE verifier separately from the session and checks its age. Cancellation and process recreation during authorization still need testing.

[Google provider instructions](https://supabase.com/docs/guides/auth/social-login/auth-google) · [Mobile redirects](https://supabase.com/docs/guides/auth/native-mobile-deep-linking)

## Health Connect

In Profile → Health, enable Sync on app open and choose steps and/or sleep in Android. A source app must write those records into Health Connect. Return to STRIDE after leaving the foreground. The app checks seven calendar days including today and saves qualifying dates for personal XP. A successful check limits refreshes to one per 15 minutes. Manual import remains available. Compare uses complete days ending yesterday.

Turning the switch off stops future automatic imports. It does not delete saved dates. Reset private XP or disconnect to clear saved dates and automatic refresh preferences. Comparison-specific refresh settings operate separately. Health permissions, personal XP and imported records remain device-local. Signing out of an online account does not revoke Health Connect access. Health → Google Health cloud offers a separate seven-day import. Android clients must match both app.stride.demo and the distribution certificate. Google authorization is requested on demand. Cloud access depends on verification, consent and account eligibility. Health import alone does not publish anything. Compare can share opened summaries automatically if enabled for this account and phone.
