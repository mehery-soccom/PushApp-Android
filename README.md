# PushApp-Android SDK

Native Android SDK for push notifications, in-app messages (roadblock, banner, picture-in-picture, floater, bottom sheet, inline, tooltip), event tracking, and device sessions.

Behavior matches the stable `pushapp-ionic` 0.2.0 native core: the same register, device-link, profile, logout, and in-app delivery flow. This library is the Android host API. It does not include the Capacitor plugin.

## Installation

Add JitPack to the root `build.gradle`:

```gradle
allprojects {
    repositories {
        maven { url 'https://jitpack.io' }
    }
}
```

```gradle
dependencies {
    implementation("com.github.mehery-soccom:PushApp-Android:v1.1.0")
}
```

ProGuard:

```
-keep class com.mehery.pushapp.** { *; }
```

## Lifecycle

Call these in order. `login` waits until `/pushapp/api/device/link` succeeds. Call `createOrUpdateCustomerProfile` only after that.

```kotlin
val pushApp = PushApp.getInstance()

pushApp.initialize(
    context = this,
    appId = "yourTenant_yourChannelId",
    pushAppId = "",          // optional, sent as x-app-id
    appSecretKey = "",       // optional, sent as x-app-key
    sandbox = true,          // false uses https://yourTenant.pushapp.ai
    debugMode = BuildConfig.DEBUG,
)

pushApp.ensureNotificationPermission(this)

pushApp.register(fcmToken) { registered ->
    if (!registered) return@register
    pushApp.login(userId) { linked ->
        if (!linked) return@login
        pushApp.createOrUpdateCustomerProfile(
            code = userId,
            additionalInfo = mapOf("name" to "Ada"),
            cohorts = emptyMap(),
        ) { }
    }
}

pushApp.setPageName(activity, "home")
pushApp.sendEvent("page_open", mapOf("page" to "home"))
pushApp.onAppForegrounded()
pushApp.logout { }
```

`appId` is the full channel id. The tenant is the text before the first `_`, for example `demo_1763369170735`. A legacy value `tenant#channelId` is still accepted, and the channel id is the text after `#`. Sandbox traffic uses `https://tenant.pushapp.co.in`. Production traffic and the websocket use `https://tenant.pushapp.ai` and `wss://tenant.pushapp.ai/pushapp`.

`register` posts the FCM token to `/pushapp/api/device/register`. Passing an empty token uses the token already cached by Firebase. The same token is not registered twice. A new token updates the existing registration. The call retries up to three times.

`logout` clears the local user, calls `/pushapp/api/device/delink`, and registers the device again as a guest.

## In-app

Campaigns arrive on the websocket (`rule_triggered` starts a poll) and from `/pushapp/api/v1/notification/in-app/poll` after an event. Overlays include `messageId` and `filterId`, are acknowledged when shown, and are tracked on dismiss or CTA.

Inline HTML is delivered to a `PushAppPlaceHolderView` whose `placeholderId` matches the campaign target. Tooltips draw on a target registered with `PlaceholderViewManager.registerTooltipTarget`. If no target is registered, the SDK emits `PushAppEvents.tooltipFlow` for the host screen to draw.

Push payloads are posted by `MySdkFirebaseMessagingService`. A foreground `in_app` payload is rendered in the activity. Other payloads become a system notification. Taps are tracked as `opened` or `cta`.

## Sample app

The `app` module is a beauty-store demo called Mykaa. Sign in with any username and password. Home, categories, offers, a product page, bag, and account are local sample data with generated product photos. PushApp still initializes on launch, registers the device, and links the user on login.

## Versions

Library version `1.1.0`, aligned with `pushapp-ionic` 0.2.0.
