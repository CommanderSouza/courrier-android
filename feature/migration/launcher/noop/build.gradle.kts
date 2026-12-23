plugins {
    id(ThunderbirdPlugins.Library.android)
}

android {
    namespace = "app.k9mail.feature.migration.launcher.k9"
}

dependencies {
    implementation(projects.feature.migration.launcher.api)
}

codeCoverage {
    lineCoverage = 0
}
