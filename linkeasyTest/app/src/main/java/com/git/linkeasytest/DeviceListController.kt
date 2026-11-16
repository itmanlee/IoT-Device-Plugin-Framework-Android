package com.git.linkeasytest

import android.text.TextUtils
import com.git.linkeasycommon.bean.BatteryManagement
import com.git.linkeasycommon.bean.DeviceInfo
import com.git.linkeasycommon.bean.DeviceStatBean
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object DeviceListController {
    private val _deviceList = MutableStateFlow<List<DeviceInfo>>(emptyList())
    val deviceList: StateFlow<List<DeviceInfo>> = _deviceList.asStateFlow()

    fun updateDeviceList(list: List<DeviceInfo>) {
        val sortedList = list.sortedBy { it.state }
        _deviceList.value = sortedList
    }

    fun updateStateList(list: List<DeviceStatBean>) {
        val statMap = list.associateBy { it.sn }

        _deviceList.update { devices ->
            devices.map { device ->
                val stat = statMap[device.sn] ?: return@map device

                device.copy(
                    orderState = stat.orderState,
                ).apply { orderEndTime = stat.orderEndTime }
            }
        }
    }

    fun getDeviceList(): List<DeviceInfo> {
        return _deviceList.value
    }

    fun getDeviceInfo(sn: String): DeviceInfo? {
        return _deviceList.value.firstOrNull { it.sn.equals(sn) }
    }

    fun updataOnlineUsersAovPowerInfo(sn: String, mOnlineUsers: Int, mBatteryManagement: BatteryManagement) {
        _deviceList.update { devices ->
            devices.map { device ->
                if (device.sn.equals(sn)) {
                    device.copy(OnlineUsers = mOnlineUsers, AovPowerInfo = mBatteryManagement)
                } else {
                    device
                }
            }
        }
    }
}
