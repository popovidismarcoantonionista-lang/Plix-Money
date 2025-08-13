plugins {
	id("com.android.application")
	id("org.jetbrains.kotlin.android")
	// Do NOT apply google-services by default to keep builds working without google-services.json
	// id("com.google.gms.google-services")
}

android {
	namespace = "com.plixmoney"
	compileSdk = 34

	defaultConfig {
		applicationId = "com.plixmoney"
		minSdk = 24
		targetSdk = 34
		versionCode = 1
		versionName = "1.0.0"

		vectorDrawables.useSupportLibrary = true

		// Default Unity placements
		buildConfigField("String", "UNITY_REWARDED_PLACEMENT_ID", "\"Rewarded_Android\"")
		buildConfigField("String", "UNITY_INTERSTITIAL_PLACEMENT_ID", "\"Interstitial_Android\"")
	}

	buildTypes {
		debug {
			isMinifyEnabled = false
			// Defaults for local/mock runs
			buildConfigField("Boolean", "USE_FIREBASE", "false")
			buildConfigField("String", "UNITY_GAME_ID", "\"1234567\"")
			buildConfigField("Boolean", "UNITY_TEST_MODE", "true")
		}
		release {
			isMinifyEnabled = false
			// Set to true and apply google services when you add google-services.json
			buildConfigField("Boolean", "USE_FIREBASE", "false")
			buildConfigField("String", "UNITY_GAME_ID", "\"REPLACE_WITH_YOUR_UNITY_GAME_ID\"")
			buildConfigField("Boolean", "UNITY_TEST_MODE", "false")
			proguardFiles(
				getDefaultProguardFile("proguard-android-optimize.txt"),
				"proguard-rules.pro"
			)
		}
	}

	flavorDimensions += listOf("env")
	productFlavors {
		create("mock") {
			dimension = "env"
			buildConfigField("Boolean", "USE_FIREBASE", "false")
		}
		create("prod") {
			dimension = "env"
			// Switch to true when google-services.json is present and plugin is applied
			buildConfigField("Boolean", "USE_FIREBASE", "true")
		}
	}

	compileOptions {
		sourceCompatibility = JavaVersion.VERSION_17
		targetCompatibility = JavaVersion.VERSION_17
	}
	kotlinOptions {
		jvmTarget = "17"
		freeCompilerArgs = freeCompilerArgs + listOf("-Xjvm-default=all")
	}

	buildFeatures {
		compose = true
		buildConfig = true
	}
	composeOptions {
		kotlinCompilerExtensionVersion = "1.5.14"
	}
	packaging {
		resources {
			excludes += "/META-INF/{AL2.0,LGPL2.1}"
		}
	}
}

dependencies {
	// Compose BOM
	implementation(platform("androidx.compose:compose-bom:2024.06.00"))
	implementation("androidx.compose.ui:ui")
	implementation("androidx.compose.ui:ui-graphics")
	implementation("androidx.compose.ui:ui-tooling-preview")
	implementation("androidx.compose.material3:material3")
	implementation("androidx.compose.material:material-icons-extended")
	implementation("androidx.activity:activity-compose:1.9.0")
	implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.3")
	implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.3")
	implementation("androidx.navigation:navigation-compose:2.7.7")

	// Kotlin Coroutines
	implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
	implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.8.1")

	// Firebase (optional - enabled in prod flavor with google-services.json)
	implementation(platform("com.google.firebase:firebase-bom:33.1.2"))
	implementation("com.google.firebase:firebase-auth-ktx")
	implementation("com.google.firebase:firebase-firestore-ktx")

	// Unity Ads SDK
	implementation("com.unity3d.ads:unity-ads:4.9.2")

	// Debugging
	debugImplementation("androidx.compose.ui:ui-tooling")
	debugImplementation("androidx.compose.ui:ui-test-manifest")
}