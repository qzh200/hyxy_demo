package com.hyxy.portalssm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 *
 * @TableName t_room_warn
 */
@TableName(value = "t_room_warn")
@Data
public class RoomWarn {
    /**
     * 主键(自增)
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 最大存储比例
     */
    private Integer maxDisk;

    /**
     * 最大温度
     */
    private Integer maxTemperature;

    /**
     * 最大请求数量
     */
    private Integer maxRequest;

    /**
     * 最大cpu占用率
     */
    private Integer maxCpuUse;

    /**
     * 机房id
     */
    private Long roomId;

    /**
     * 最低电压
     */
    private Integer lowPower;

    @TableField(exist = false)
    private String name;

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
        RoomWarn other = (RoomWarn) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getMaxDisk() == null ? other.getMaxDisk() == null : this.getMaxDisk().equals(other.getMaxDisk()))
                && (this.getMaxTemperature() == null ? other.getMaxTemperature() == null : this.getMaxTemperature().equals(other.getMaxTemperature()))
                && (this.getMaxRequest() == null ? other.getMaxRequest() == null : this.getMaxRequest().equals(other.getMaxRequest()))
                && (this.getMaxCpuUse() == null ? other.getMaxCpuUse() == null : this.getMaxCpuUse().equals(other.getMaxCpuUse()))
                && (this.getRoomId() == null ? other.getRoomId() == null : this.getRoomId().equals(other.getRoomId()))
                && (this.getLowPower() == null ? other.getLowPower() == null : this.getLowPower().equals(other.getLowPower()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getMaxDisk() == null) ? 0 : getMaxDisk().hashCode());
        result = prime * result + ((getMaxTemperature() == null) ? 0 : getMaxTemperature().hashCode());
        result = prime * result + ((getMaxRequest() == null) ? 0 : getMaxRequest().hashCode());
        result = prime * result + ((getMaxCpuUse() == null) ? 0 : getMaxCpuUse().hashCode());
        result = prime * result + ((getRoomId() == null) ? 0 : getRoomId().hashCode());
        result = prime * result + ((getLowPower() == null) ? 0 : getLowPower().hashCode());
        return result;
    }

    @Override
    public String toString() {
        String sb = getClass().getSimpleName() +
                " [" +
                "Hash = " + hashCode() +
                ", id=" + id +
                ", maxDisk=" + maxDisk +
                ", maxTemperature=" + maxTemperature +
                ", maxRequest=" + maxRequest +
                ", maxCpuUse=" + maxCpuUse +
                ", roomId=" + roomId +
                ", lowPower=" + lowPower +
                "]";
        return sb;
    }
}