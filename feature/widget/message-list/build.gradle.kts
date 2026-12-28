plugins {
    id(ThunderbirdPlugins.Library.android)
}

dependencies {
    implementation(projects.legacy.core)
    implementation(projects.core.ui.theme.api)
    implementation(projects.legacy.ui.base)
    implementation(projects.legacy.logging)
    implementation(projects.legacy.ui.legacy)
}

android {
    // Courrier runs from Android 12 on, whose widgets take colours and corners
    defaultConfig {
        minSdk = 31
    }
    namespace = "app.k9mail.feature.widget.message.list"
}

codeCoverage {
    branchCoverage = 0
    lineCoverage = 0
}
