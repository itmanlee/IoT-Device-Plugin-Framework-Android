package com.git.linkeasytest

import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import com.git.linkeasybase.BaseCallback
import com.git.linkeasycommon.bean.BatteryManagement
import com.git.linkeasycommon.bean.DeviceAllowBatchBean
import com.git.linkeasycommon.bean.DeviceInfo
import com.git.linkeasycommon.bean.Extend4g
import com.git.linkeasycommon.bean.PlaybackTimeResult
import com.git.linkeasycommon.bean.TopicDeviceBean
import com.git.linkeasycommon.bean.TopicDeviceStatusBean
import com.git.linkeasycommon.bean.TopicDeviceStatusBean2
import com.git.linkeasycommon.bean.VideoPlaybackBean
import com.git.linkeasyfeatureadddevice.AddDeviceHostCallback
import com.git.linkeasyfeaturealarm.AlarmHostCallBack
import com.git.linkeasyfeaturemisc.MiscHostCallback
import com.git.linkeasyfeatureplayback.PlaybackApi
import com.git.linkeasyfeatureplayback.PlaybackCallback
import com.git.linkeasyfeaturepreview.PreviewHostCallback
import com.git.linkeasyfeatureset.SetHostCallback
import com.git.linkeasyfeaturesharedevice.ShareDeviceHostCallBack
import com.git.linkeasymqtt.MqttHostCallBack
import com.git.linkeasyrtm.RtmHostCallback
import com.git.linkeasysdk.LinkEasySdk
import com.git.linkeasyuibase.util.ToastUtils
import com.google.gson.Gson

class SdkCallBack() : AddDeviceHostCallback, RtmHostCallback, PreviewHostCallback, ShareDeviceHostCallBack, AlarmHostCallBack,
    SetHostCallback, MiscHostCallback, PlaybackCallback, MqttHostCallBack,BaseCallback {

    var ossbatchList = listOf("03d2", "03ad", "33da")
    var batchList = listOf<String>()
    override fun isDeviceAlreadyAdded(sn: String): Boolean = false

    override fun isSerialNumberValid(sn: String): Boolean {
        return batchList.contains(sn.substring(0, 4))
    }
    private lateinit var activity: MainActivity
    fun setActivity(activity: MainActivity) {
        this.activity = activity
    }

    /**
     * 获取设备批次号
     * batch允许添加的批次号
     * wifiBatch允许wifi的批次号
     * ossBatch允许使用云存的批次号
     * 建议持久化处理，每次启动app更新一下
     */
    fun updataBatch(mDeviceAllowBatchBean: DeviceAllowBatchBean){
        ossbatchList=mDeviceAllowBatchBean.ossBatch
        batchList=mDeviceAllowBatchBean.batch
    }
    override fun addDeviceSuccess(sn: String, did: Int) {
        //添加设备成功
        if (::activity.isInitialized) {
            activity.gotoEditDeviceName(sn, did)
        }
    }

    override fun addDeviceFail(sn: String) {
        //添加设备失败
    }

    override fun addDeviceSuccessForShare() {
        //添加分享设备成功
    }

    override fun addDeviceFailForShare() {
        //添加分享设备失败
    }


    override fun getDeviceInfo(sn: String): DeviceInfo? {
        return DeviceListController.getDeviceList().firstOrNull {
            it.sn.equals(sn)
        }
    }

    override fun deleteDevice(sn: String) {
        //sdk删除设备成功通知宿主
    }

    override fun deviceOnlineStatusChange(mTopicDeviceStatusBean: TopicDeviceStatusBean) {
        //设备在线状态变更
    }

    override fun aovDeiviceStateChange(mTopicDeviceStatusBean: TopicDeviceStatusBean2) {
        //aov设备在线状态变更
    }

    override fun devicePropertyChange(mTopicDeviceBean: TopicDeviceBean) {
        //设备属性变更
    }

    override fun updateDeviceOtherInfoExtend4g(sn: String, e: Extend4g) {
        //更新设备4g属性
    }

    override fun checkDeviceNickNameDuplicate(nickName: String): Boolean {
        return if (TextUtils.isEmpty(nickName)) {
            false
        } else {
            val flag = DeviceListController.getDeviceList().firstOrNull {
                it.aliasName == nickName
            }
            flag != null
        }
    }

    override fun changeDeviceNickName() {
        //刷新设备列表
    }

    override fun updataDeviceName(sn: String, nickName: String) {
        //更新设备昵称
    }

    override fun getAccount(): String {
        //获取用户账号
        return ""
    }

    override fun getAccountType(): Boolean {
        //获取用户账号类型
        return true
    }

    override fun exitShare(sn: String) {
        //用户主动退出分享
    }

    override fun getDataFrontOrBackgroundDesk(): Boolean {
        //获取app当前前后台状态
        return LinkEasyApp.app.mFrontOrBackgroundDesk
    }

    override fun gotoWeb(type: Int, title: String, url: String) {
        //跳转web模块，可以不使用该模块
        if (::activity.isInitialized) {
            activity.gotoWeb(type, title, url)
        }
    }

    override fun gotoDeviceAddress(deviceId: Int, sn: String, type: Int) {
        //跳转设备地址设置模块，可以不使用该模块
        if (::activity.isInitialized) {
            activity.gotoDeviceAddress(deviceId, sn, type)
        }
    }

    override fun getSite(): String {
        //获取用户站点信息
        return "cn"
    }

    override fun getDeviceOrderState(sn: String): Int {
        //获取设备订单状态，云存相关
        return DeviceListController.getDeviceInfo(sn)?.orderState ?: -1
    }


    override fun isSupportCloud(sn: String): Boolean {
        //获取设备批次号是否支持云存
        return ossbatchList.contains(sn.substring(0, 4))
    }

    override fun gotoChannelSet(sn: String, channel: Int, fromType: Int) {
        //跳转通道设置界面
        if (::activity.isInitialized) {
            activity.gotoChannelSet(sn, channel, fromType)
        }
    }

    override fun gotoPlayback(type: Int, deviceInfoBean: VideoPlaybackBean, formType: Int) {
        //跳转回放
        if (::activity.isInitialized) {
            activity.gotoPlayback(type, deviceInfoBean, formType)
        }
    }


    override fun savePlaybackCache(sn: String, date: String, channel: Int, result: PlaybackTimeResult) {
        //设置回放片段缓存
        PlaybackApi.savePlaybackCache(sn, date, channel, result)
    }

    override fun getPlaybackCache(sn: String, date: String, channel: Int): PlaybackTimeResult? {
        //获取回放片段缓存
        return PlaybackApi.getPlaybackCache(sn, date, channel)

    }

    override fun getDeviceList(): List<DeviceInfo>? {
        //获取设备列表
        return DeviceListController.getDeviceList()
    }

    override fun updataOnlineUsersAovPowerInfo(sn: String, mOnlineUsers: Int, mBatteryManagement: BatteryManagement) {
        //更新设备在线人数、电池信息（aov设备）
        DeviceListController.updataOnlineUsersAovPowerInfo(sn, mOnlineUsers, mBatteryManagement)
    }

    override fun getUserId(): Int {
        //获取uid
        return MainActivity.uid
    }

    override fun getUserToken(): String {
        //获取token
        return MainActivity.token
    }
    /**
     * token过期
     * http请求收到后台token过期验证码时回调
     * 建议关闭所有activity，并重新调用登录接口刷新token
     */
    override fun tokenError() {
        Handler(Looper.getMainLooper()).post {
            ToastUtils.getToastUtils().showToast(activity, "token过期")
            LinkEasySdk.closeActivity()
        }

    }
}