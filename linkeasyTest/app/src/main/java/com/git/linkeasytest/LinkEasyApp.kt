package com.git.linkeasytest

import android.app.Application
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import androidx.lifecycle.ProcessLifecycleOwner
import com.git.linkeasybase.BaseModule
import com.git.linkeasyconfig.config.FeatureConfig
import com.git.linkeasyconfig.config.MyConfig
import com.git.linkeasyconfig.config.ServiceUrl
import com.git.linkeasyfeatureadddevice.AddDeviceApi
import com.git.linkeasyfeaturealarm.AlarmApi
import com.git.linkeasyfeaturedeviceaddress.DeviceAddressApi
import com.git.linkeasyfeaturemisc.MiscApi
import com.git.linkeasyfeatureplayback.PlaybackApi
import com.git.linkeasyfeaturepreview.PreviewApi
import com.git.linkeasyfeatureset.SetApi
import com.git.linkeasyfeaturesharedevice.ShareDeviceApi
import com.git.linkeasymqtt.MqttModule
import com.git.linkeasyrtc.RtcModule
import com.git.linkeasyrtm.RtmModule
import com.git.linkeasysdk.LinkEasySdk

/**
 * 应用入口。进程启动时初始化 LinkEasy SDK，并注册添加设备相关的宿主回调。
 * 需在 AndroidManifest 的 application 节点中声明 android:name=".LinkEasyApp"。
 */
class LinkEasyApp : Application() {
    val callback = SdkCallBack()

    companion object {
        lateinit var app: LinkEasyApp
            private set

        @JvmStatic
        fun getInstance(): LinkEasyApp {
            return app
        }

    }

    var mFrontOrBackgroundDesk: Boolean = true
        private set
    lateinit var myConfig: MyConfig
        private set

    override fun onCreate() {
        super.onCreate()
        app = this
        myConfig = MyConfig(
            appName = "linkeasy",
            applicationId = packageName,
            appVendor = "LINKEASY",
            url = ServiceUrl(baseUrl = "http://ai-cn.yeelinkvision.com", cloudUrl = "http://oss-h5.yeelinkvision.com"),
            primaryThemeColor = 0xFFC82226.toInt(),
            secondaryThemeColor = 0xFF868BFF.toInt(),
            appRtcId = "e5948fec52584be4a29543a66c458bd2",
            featureConfig = FeatureConfig(deviceAddress = true)
        )
        LinkEasySdk.initSdk(applicationContext, myConfig)
        ShareDeviceApi.init(applicationContext)
        AddDeviceApi.init(applicationContext)
        PreviewApi.init(applicationContext)
        AlarmApi.init(applicationContext)
        SetApi.init(applicationContext)
        DeviceAddressApi.init(applicationContext)
        MiscApi.init(applicationContext)
        PlaybackApi.init(applicationContext)
        BaseModule.setHostCallback(callback)
        AddDeviceApi.setHostCallback(callback)
        PreviewApi.setHostCallback(callback)
        RtmModule.setHostCallback(callback)
        ShareDeviceApi.setHostCallback(callback)
        AlarmApi.setHostCallback(callback)
        SetApi.setHostCallback(callback)
        MiscApi.setHostCallback(callback)
        PlaybackApi.setHostCallback(callback)
        MqttModule.setHostCallback(callback)
        initFrontBackMonitoring()
        loginRtcRtm()

    }

    private fun initFrontBackMonitoring() {
        ProcessLifecycleOwner.get().lifecycle.addObserver(object : LifecycleObserver {
            @OnLifecycleEvent(Lifecycle.Event.ON_STOP)
            private fun onAppBackground() {
                mFrontOrBackgroundDesk = false
                LinkEasySdk.onAppBackground()
            }

            @OnLifecycleEvent(Lifecycle.Event.ON_START)
            private fun onAppForeground() {
                mFrontOrBackgroundDesk = true
                LinkEasySdk.onAppForeground()

            }
        })

    }

    /**
     * 用于刷新RTC/RTM的token，建议用户登录后调用
     */
    fun loginRtcRtm() {
        RtcModule.startMonitor()
        RtcModule.getNewToken()
        RtmModule.getNewToken()
    }

}
