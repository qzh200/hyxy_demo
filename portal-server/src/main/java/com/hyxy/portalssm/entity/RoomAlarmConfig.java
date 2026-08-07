package com.hyxy.portalssm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 鍛婅?鐩戞祴閰嶇疆
 *
 * @TableName t_room_alarm_config
 */
@TableName(value = "t_room_alarm_config")
@Data
public class RoomAlarmConfig {
    /**
     * 涓婚敭
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 鏄?惁鍚?姩锛?鍏抽棴 1鍚?姩
     */
    private Integer enabled;

    /**
     * 鐩戞祴闂撮殧(绉?
     */
    private Integer intervalSeconds;

    /**
     * 杩炵画瓒呭嚭闃堝?娆℃暟
     */
    private Integer consecutiveCount;

    /**
     * 鏇存柊鏃堕棿
     */
    private Date updateTime;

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
        RoomAlarmConfig other = (RoomAlarmConfig) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getEnabled() == null ? other.getEnabled() == null : this.getEnabled().equals(other.getEnabled()))
                && (this.getIntervalSeconds() == null ? other.getIntervalSeconds() == null : this.getIntervalSeconds().equals(other.getIntervalSeconds()))
                && (this.getConsecutiveCount() == null ? other.getConsecutiveCount() == null : this.getConsecutiveCount().equals(other.getConsecutiveCount()))
                && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getEnabled() == null) ? 0 : getEnabled().hashCode());
        result = prime * result + ((getIntervalSeconds() == null) ? 0 : getIntervalSeconds().hashCode());
        result = prime * result + ((getConsecutiveCount() == null) ? 0 : getConsecutiveCount().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        return result;
    }

    @Override
    public String toString() {
        String sb = getClass().getSimpleName() +
                " [" +
                "Hash = " + hashCode() +
                ", id=" + id +
                ", enabled=" + enabled +
                ", intervalSeconds=" + intervalSeconds +
                ", consecutiveCount=" + consecutiveCount +
                ", updateTime=" + updateTime +
                "]";
        return sb;
    }
}