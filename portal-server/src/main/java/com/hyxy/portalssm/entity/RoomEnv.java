package com.hyxy.portalssm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 鏈烘埧鐜??鏁版嵁
 *
 * @TableName t_room_env
 */
@TableName(value = "t_room_env")
@Data
public class RoomEnv {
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
     * 娓╁害(C)
     */
    private Double temperature;

    /**
     * 鐢靛帇(V)
     */
    private Double power;

    /**
     * 瀛樺偍鍗犵敤(%)
     */
    private Double diskUse;

    /**
     * 璁块棶閲
     */
    private Integer requestCount;

    /**
     * CPU鍗犵敤(%)
     */
    private Double cpuUse;

    /**
     * 閲囬泦鏃堕棿
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date collectTime;

    @TableField(exist = false)
    private String roomName;

    @TableField(exist = false)
    private String areaName;

    @TableField(exist = false)
    private String phone;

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
        RoomEnv other = (RoomEnv) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getRoomId() == null ? other.getRoomId() == null : this.getRoomId().equals(other.getRoomId()))
                && (this.getTemperature() == null ? other.getTemperature() == null : this.getTemperature().equals(other.getTemperature()))
                && (this.getPower() == null ? other.getPower() == null : this.getPower().equals(other.getPower()))
                && (this.getDiskUse() == null ? other.getDiskUse() == null : this.getDiskUse().equals(other.getDiskUse()))
                && (this.getRequestCount() == null ? other.getRequestCount() == null : this.getRequestCount().equals(other.getRequestCount()))
                && (this.getCpuUse() == null ? other.getCpuUse() == null : this.getCpuUse().equals(other.getCpuUse()))
                && (this.getCollectTime() == null ? other.getCollectTime() == null : this.getCollectTime().equals(other.getCollectTime()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getRoomId() == null) ? 0 : getRoomId().hashCode());
        result = prime * result + ((getTemperature() == null) ? 0 : getTemperature().hashCode());
        result = prime * result + ((getPower() == null) ? 0 : getPower().hashCode());
        result = prime * result + ((getDiskUse() == null) ? 0 : getDiskUse().hashCode());
        result = prime * result + ((getRequestCount() == null) ? 0 : getRequestCount().hashCode());
        result = prime * result + ((getCpuUse() == null) ? 0 : getCpuUse().hashCode());
        result = prime * result + ((getCollectTime() == null) ? 0 : getCollectTime().hashCode());
        return result;
    }

    @Override
    public String toString() {
        String sb = getClass().getSimpleName() +
                " [" +
                "Hash = " + hashCode() +
                ", id=" + id +
                ", roomId=" + roomId +
                ", temperature=" + temperature +
                ", power=" + power +
                ", diskUse=" + diskUse +
                ", requestCount=" + requestCount +
                ", cpuUse=" + cpuUse +
                ", collectTime=" + collectTime +
                "]";
        return sb;
    }
}