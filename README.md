AdGem Android SDK example
========

A minimal Android app that integrates the AdGem Android SDK: it configures the SDK at launch,
listens to its events, and shows the offer wall from a button. The full documentation is the
[Android SDK integration guide](https://docs.adgem.com/docs/integrate/offer-delivery/pre-built/android-sdk/integration-guide).

Download
--------
[![Maven Central](https://img.shields.io/maven-central/v/com.adgem/adgem-android?style=flat-square)](https://search.maven.org/artifact/com.adgem/adgem-android)

Gradle:
```groovy
implementation 'com.adgem:adgem-android:7.0.0'
```

Maven:
```xml
<dependency>
  <groupId>com.adgem</groupId>
  <artifactId>adgem-android</artifactId>
  <version>7.0.0</version>
  <type>aar</type>
</dependency>
```

Requirements
--------

| | |
|---|---|
| Minimum Android | 6.0 (API 23) |
| `compileSdk` | 33 or later |
| Java | 11 or later |
| Kotlin | 2.0 or later, for a Kotlin app |

R8 and ProGuard rules ship inside the AAR; no extra configuration is needed.

Configure the SDK
--------
Call `configure` once, in `Application.onCreate()`, with your App ID and a listener. The SDK holds
the listener until `close()`, so use your `Application` or an app-scoped object, never an
`Activity`. Events arrive on the main thread.

```kotlin
class ExampleApplication : Application(), AdGemEventListener {
    override fun onCreate() {
        super.onCreate()
        AdGem.configure(this, "YOUR_APP_ID", this)
    }

    override fun onOfferwallEvent(event: AdGemEvent) {
        when (event) {
            is AdGemEvent.OfferwallOpened -> { /* pause audio */ }
            is AdGemEvent.OfferwallClosed -> { /* resume audio, refresh the balance from your server */ }
            is AdGemEvent.OfferwallFailed -> Log.w("MyApp", "No wall: ${event.error.kind}, ${event.reason}")
            else -> Unit
        }
    }
}
```

Register the class in your `AndroidManifest.xml`:
```xml
<application android:name=".ExampleApplication" ... >
```

Keep an `else` branch: new event types can be added in minor releases. The events and their
order are described in
[Events and errors](https://docs.adgem.com/docs/integrate/offer-delivery/pre-built/android-sdk/events-and-errors).

Show the offer wall
--------
Build the player and pass it to every show. Only the player ID is required: stable, unique per
player, 1–255 characters of lowercase letters, digits, `-` and `_`.

```kotlin
val player = PlayerMetadata.Builder("player-8f3a2c")
    .age(32)
    .level(100)
    .isPayer(true)
    .createdAt("2018-11-10 18:39:45")
    .customField1("custom_field_1")
    .build()

AdGem.prepare(player)                 // optional: starts the session so the first show is faster
AdGem.showOfferwall(activity, player) // from a live Activity, when the player taps
```

From Java every method is static: `AdGem.showOfferwall(activity, player)`.

Rewards
--------
The SDK does not report rewards on the device. AdGem sends them to your server as
[postbacks](https://docs.adgem.com/docs/integrate/reward-mechanism/postbacks-v3); refresh the
player's balance from your server when the wall closes.

Log out
--------
Call `AdGem.close()` on logout. It releases the listener, so call `configure` again, with the
listener, before the next show.

Upgrading
--------
From 6.x or earlier, follow the
[migration guide](https://docs.adgem.com/docs/resources/migrations/android-sdk-v6-migration).
