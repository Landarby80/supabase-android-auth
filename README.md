# Supabase Android Auth

A modern Android authentication app built with Jetpack Compose and Supabase, featuring native Google Sign-In, Facebook OAuth, and email/password authentication.

## Features

- **Native Google Sign-In** via Android Credential Manager (system popup)
- **Facebook OAuth** via browser-based flow
- **Email/Password** authentication (Sign In & Sign Up)
- **Welcome screen** with user info and sign-out
- **Modern Material 3 design** with light blue accent color
- **Card-based UI** with rounded corners and shadows
- **Password validation** with inline feedback
- **Brand-colored social buttons** with Google and Facebook logos

## Tech Stack

- **Language:** Kotlin
- **UI Framework:** Jetpack Compose
- **Navigation:** Jetpack Navigation Compose
- **Backend:** Supabase (Authentication)
- **SDK:** supabase-kt v3.5.0 (Kotlin Multiplatform client)
- **HTTP:** Ktor 3.4.2
- **Build:** Gradle Kotlin DSL
- **Min SDK:** 24 | **Target SDK:** 36

## Project Structure

```
app/src/main/java/com/example/supabase/
├── MainActivity.kt              # Entry point, sets up Compose theme
├── data/
│   └── SupabaseModule.kt        # Supabase client singleton with Auth + ComposeAuth plugins
├── ui/
│   ├── auth/
│   │   ├── AuthNavigation.kt    # Session-based routing, handles all auth flows
│   │   ├── Screen.kt            # Route definitions (SignIn, SignUp)
│   │   ├── SignInScreen.kt      # Email/password + Google/Facebook sign-in
│   │   ├── SignUpScreen.kt      # Registration with password validation
│   │   └── WelcomeScreen.kt     # Post-login welcome with sign-out
│   └── theme/
│       ├── Color.kt             # Color definitions
│       ├── Theme.kt             # Light blue Material 3 theme
│       └── Type.kt              # Typography definitions
└── res/
    └── drawable/
        ├── ic_google.xml        # Google logo vector drawable
        └── ic_facebook.xml      # Facebook logo vector drawable
```

## Prerequisites

- Android Studio (latest stable)
- JDK 11 or higher
- A Supabase account and project
- A Google Cloud Platform project

## Setup Instructions

### 1. Supabase Configuration

1. Create a project at [supabase.com](https://supabase.com)
2. Go to **Authentication → Providers**
3. Enable **Email** provider
4. Enable **Google** provider and fill in:
   - **Client ID:** Your Google Web Client ID (from step 2 below)
   - **Client Secret:** Your Google Web Client Secret (from step 2 below)
   - **Authorized Client IDs:** Your Google Android Client ID (from step 2 below)
5. Enable **Facebook** provider and fill in:
   - **App ID:** Your Facebook App ID
   - **App Secret:** Your Facebook App Secret
   - **Redirect URL:** `https://<your-project-ref>.supabase.co/auth/v1/callback`

### 2. Google Cloud Console Setup

#### Step 2.1 — Get SHA-1 Fingerprint

```bash
cd your-project-directory
.\gradlew signingReport
```

Copy the **SHA1** value from the `debug` variant output.

#### Step 2.2 — Create Android OAuth Client ID

1. Go to [console.cloud.google.com](https://console.cloud.google.com)
2. Select your project → **APIs & Services → Credentials**
3. Click **+ Create Credentials → OAuth Client ID**
4. Choose Application type: **Android**
5. Fill in:
   - **Package name:** `com.example.supabase` (must match `applicationId` in `app/build.gradle.kts`)
   - **SHA-1:** Paste the fingerprint from Step 2.1
6. Click **Create** and copy the generated **Client ID**

#### Step 2.3 — Create Web Client ID

1. Again click **+ Create Credentials → OAuth Client ID**
2. Choose Application type: **Web application**
3. Name it (e.g., "Supabase Web Client")
4. Under **Authorized redirect URIs**, add:
   ```
   https://<your-project-ref>.supabase.co/auth/v1/callback
   ```
5. Click **Create** and copy the **Client ID** and **Client Secret**

#### Step 2.4 — Configure Supabase Google Provider

1. Go to your Supabase Dashboard → **Authentication → Providers → Google**
2. Toggle Google **ON**
3. Fill in:
   - **Client ID:** The **Web** Client ID from Step 2.3
   - **Client Secret:** The **Web** Client Secret from Step 2.3
   - **Authorized Client IDs:** The **Android** Client ID from Step 2.2
4. Click **Save**

### 3. Facebook Developer Setup

1. Go to [developers.facebook.com](https://developers.facebook.com)
2. Create a new app with **Consumer** type
3. Add **Facebook Login** product
4. Configure:
   - **Valid OAuth Redirect URIs:** `https://<your-project-ref>.supabase.co/auth/v1/callback`
5. Copy the **App ID** and **App Secret** from Settings → Basic
6. Add them to Supabase Facebook provider settings

### 4. Configure the App

Open `app/src/main/java/com/example/supabase/data/SupabaseModule.kt` and update:

```kotlin
object SupabaseModule {
    val client = createSupabaseClient(
        supabaseUrl = "https://<your-project-ref>.supabase.co",
        supabaseKey = "<your-anon-key>",
    ) {
        install(Auth)
        install(ComposeAuth) {
            googleNativeLogin(
                serverClientId = "<your-web-client-id>.apps.googleusercontent.com",
            )
        }
    }
}
```

### 5. Run the App

1. Open the project in Android Studio
2. Sync Gradle files
3. Connect a device or start an emulator
4. Click **Run** (▶️) or press `Shift + F10`

## Troubleshooting

### "Sign in cancelled" on Google Sign-In

This usually means the Credential Manager cannot retrieve an ID token. Check:

1. SHA-1 fingerprint in Google Cloud Console matches `.\gradlew signingReport` output exactly
2. Package name matches `applicationId` in `app/build.gradle.kts`
3. Android Client ID is added to Supabase's **Authorized Client IDs**
4. You are running the **debug** build (signed with debug keystore)

### "Unauthorized. Invalid API key"

- Verify the Supabase URL and anon key in `SupabaseModule.kt` are correct
- Check that the Web Client ID in `googleNativeLogin()` matches the one in Supabase Google provider settings

## License

All rights reserved. This project is not licensed for redistribution or commercial use without explicit permission from the author.