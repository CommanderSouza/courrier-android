package app.k9mail

import com.fsck.k9.BuildConfig
import local.courrier.android.EscaleViews
import local.courrier.android.ShareWithEscale
import net.thunderbird.app.common.FeatureFlagApplication
import org.koin.android.ext.android.get
import org.koin.core.module.Module

class K9App : FeatureFlagApplication() {
    override val appName: String = "k9"
    override val appVersion: String = BuildConfig.VERSION_NAME
    override val buildType: String = BuildConfig.BUILD_TYPE

    override fun onCreate() {
        super.onCreate()
        EscaleViews.start(this)
        ShareWithEscale.start(this, get())
    }

    override fun provideAppModule(): Module = appModule
}
