# Copilot 888 Casino

Native Android application foundation for the Copilot / 888 Casino portfolio app.

## Current scope
- Kotlin + Jetpack Compose Android shell.
- Gradle Android build and APK artifact workflow.
- No provider credentials, signing private keys, wallet endpoints, payments, or wagering flows are included in the Android client.

## Integration reference
The sibling `Hub88-Examples` repository contains RSA-SHA256 request-signing examples and sample public-key validation material. It is an integration reference, not the app itself.

Hub88's Operator API requires operator onboarding and assigned regional API base URLs. Request signing uses RSA-SHA256 over the exact raw request body and the `X-Hub88-Signature` header. Private signing keys must remain in a trusted backend, never inside the APK. Confirm the operator/provider role, approved credentials, and product requirements before adding integration endpoints.

## Build
`gradle --no-daemon assembleDebug`

The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.
