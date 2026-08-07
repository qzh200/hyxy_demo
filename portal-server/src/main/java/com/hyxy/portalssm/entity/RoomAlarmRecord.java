package com.hyxy.portalssm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 鏈烘埧鍛婅?璇?煶鎷ㄦ墦璁板綍
 *
 * @TableName t_room_alarm_record
 */
@TableName(value = "t_room_alarm_record")
@Data
public class RoomAlarmRecord {
    /**
     * 涓婚敭
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 鏈烘埧id
     */
    private Long roomId;

    /**
     * 鏈烘埧鍚嶇О
     */
    private String roomName;

    /**
     * 鏈烘埧鍖哄煙
     */
    private String areaName;

    /**
     * 鎶ヨ?鐜??鍙傛暟
     */
    private String warnParam;

    /**
     * 瓒呭嚭鐨勬渶澶у?
     */
    private String exceedValue;

    /**
     * 闃堝?
     */
    private String thresholdValue;

    /**
     * 鎷ㄦ墦鍙风爜
     */
    private String phone;

    /**
     * 璇?煶鏂囧瓧
     */
    private String voiceContent;

    /**
     * 鎷ㄦ墦鐘舵?锛?澶辫触 1鎴愬姛 2妯℃嫙鎴愬姛
     */
    private Integer callStatus;

    /**
     * 闃块噷浜戝懠鍙獻D
     */
    private String callId;

    /**
     * 杩斿洖娑堟伅
     */
    private String callMsg;

    /**
     * 鎷ㄦ墦鏃堕棿
     */
    private Date callTime;

    @Override
    public boolean equals(Object that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        if (getClass() != that.getClass()) {
            return false;
        }
        RoomAlarmRecord other = (RoomAlarmRecord) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getRoomId() == null ? other.getRoomId() == null : this.getRoomId().equals(other.getRoomId()))
                && (this.getRoomName() == null ? other.getRoomName() == null : this.getRoomName().equals(other.getRoomName()))
                && (this.getAreaName() == null ? other.getAreaName() == null : this.getAreaName().equals(other.getAreaName()))
                && (this.getWarnParam() == null ? other.getWarnParam() == null : this.getWarnParam().equals(other.getWarnParam()))
                && (this.getExceedValue() == null ? other.getExceedValue() == null : this.getExceedValue().equals(other.getExceedValue()))
                && (this.getThresholdValue() == null ? other.getThresholdValue() == null : this.getThresholdValue().equals(other.getThresholdValue()))
                && (this.getPhone() == null ? other.getPhone() == null : this.getPhone().equals(other.getPhone()))
                && (this.getVoiceContent() == null ? other.getVoiceContent() == null : this.getVoiceContent().equals(other.getVoiceContent()))
                && (this.getCallStatus() == null ? other.getCallStatus() == null : this.getCallStatus().equals(other.getCallStatus()))
                && (this.getCallId() == null ? other.getCallId() == null : this.getCallId().equals(other.getCallId()))
                && (this.getCallMsg() == null ? other.getCallMsg() == null : this.getCallMsg().equals(other.getCallMsg()))
                && (this.getCallTime() == null ? other.getCallTime() == null : this.getCallTime().equals(other.getCallTime()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getRoomId() == null) ? 0 : getRoomId().hashCode());
        result = prime * result + ((getRoomName() == null) ? 0 : getRoomName().hashCode());
        result = prime * result + ((getAreaName() == null) ? 0 : getAreaName().hashCode());
        result = prime * result + ((getWarnParam() == null) ? 0 : getWarnParam().hashCode());
        result = prime * result + ((getExceedValue() == null) ? 0 : getExceedValue().hashCode());
        result = prime * result + ((getThresholdValue() == null) ? 0 : getThresholdValue().hashCode());
        result = prime * result + ((getPhone() == null) ? 0 : getPhone().hashCode());
        result = prime * result + ((getVoiceContent() == null) ? 0 : getVoiceContent().hashCode());
        result = prime * result + ((getCallStatus() == null) ? 0 : getCallStatus().hashCode());
        result = prime * result + ((getCallId() == null) ? 0 : getCallId().hashCode());
        result = prime * result + ((getCallMsg() == null) ? 0 : getCallMsg().hashCode());
        result = prime * result + ((getCallTime() == null) ? 0 : getCallTime().hashCode());
        return result;
    }

    @Override
    public String toString() {
        String sb = getClass().getSimpleName() +
                " [" +
                "Hash = " + hashCode() +
                ", id=" + id +
                ", roomId=" + roomId +
                ", roomName=" + roomName +
                ", areaName=" + areaName +
                ", warnParam=" + warnParam +
                ", exceedValue=" + exceedValue +
                ", thresholdValue=" + thresholdValue +
                ", phone=" + phone +
                ", voiceContent=" + voiceContent +
                ", callStatus=" + callStatus +
                ", callId=" + callId +
                ", callMsg=" + callMsg +
                ", callTime=" + callTime +
                "]";
        return sb;
    }
}