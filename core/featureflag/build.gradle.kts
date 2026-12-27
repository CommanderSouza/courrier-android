import net.thunderbird.gradle.plugin.featureflag.task.registerGenerateFeatureFlagRawResTask

plugins {
    id(ThunderbirdPlugins.Library.kmpCompose)
    alias(libs.plugins.tb.featureflag.library)
}

featureFlag {
    catalog.set(layout.settingsDirectory.file("config/featureflag/thunderbird_mobile_featureflag.catalog.json"))
}

kotlin {
    android {
        namespace = "net.thunderbird.core.featureflag"
        // Required so the generated `res/raw` catalog is merged into the module's Android resources.
        androidResources.enable = true
    }

    sourceSets {
        commonMain.dependencies {
            api(projects.core.configstore.api)
        }
        commonTest.dependencies {
            implementation(projects.core.configstore.testing)
        }
        androidHostTest.dependencies {
            implementation(libs.robolectric)
        }
    }
}

compose {
    resources {
        packageOfResClass = "net.thunderbird.core.featureflag.resources"
    }
}

codeCoverage {
    lineCoverage = 60
}

tasks.registerGenerateFeatureFlagRawResTask(project = project)
