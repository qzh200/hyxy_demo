package com.hyxy.portalssm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 *
 * @TableName t_equipment
 */
@TableName(value = "t_equipment")
@Data
public class Equipment {
    /**
     * 主键（自增）
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 设备名称
     */
    private String name;

    /**
     * 设备品牌id
     */
    private Long brandId;

    /**
     * 设备编号
     */
    private String equipmentNo;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private Date insertTime;

    /**
     * 设备描述
     */
    private String description;

    /**
     * 设备状态id
     */
    private Long statusId;

    /**
     * 设备图片（保存url）
     */
    private String img;

    /**
     * 机房id
     */
    private Long roomId;

    /**
     * 设备厂家名称
     */
    private String factory;

    @TableField(exist = false)
    private String brandName;
    @TableField(exist = false)
    private String statusName;
    @TableField(exist = false)
    private String roomName;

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
        Equipment other = (Equipment) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getName() == null ? other.getName() == null : this.getName().equals(other.getName()))
                && (this.getBrandId() == null ? other.getBrandId() == null : this.getBrandId().equals(other.getBrandId()))
                && (this.getEquipmentNo() == null ? other.getEquipmentNo() == null : this.getEquipmentNo().equals(other.getEquipmentNo()))
                && (this.getRemark() == null ? other.getRemark() == null : this.getRemark().equals(other.getRemark()))
                && (this.getInsertTime() == null ? other.getInsertTime() == null : this.getInsertTime().equals(other.getInsertTime()))
                && (this.getDescription() == null ? other.getDescription() == null : this.getDescription().equals(other.getDescription()))
                && (this.getStatusId() == null ? other.getStatusId() == null : this.getStatusId().equals(other.getStatusId()))
                && (this.getImg() == null ? other.getImg() == null : this.getImg().equals(other.getImg()))
                && (this.getRoomId() == null ? other.getRoomId() == null : this.getRoomId().equals(other.getRoomId()))
                && (this.getFactory() == null ? other.getFactory() == null : this.getFactory().equals(other.getFactory()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getName() == null) ? 0 : getName().hashCode());
        result = prime * result + ((getBrandId() == null) ? 0 : getBrandId().hashCode());
        result = prime * result + ((getEquipmentNo() == null) ? 0 : getEquipmentNo().hashCode());
        result = prime * result + ((getRemark() == null) ? 0 : getRemark().hashCode());
        result = prime * result + ((getInsertTime() == null) ? 0 : getInsertTime().hashCode());
        result = prime * result + ((getDescription() == null) ? 0 : getDescription().hashCode());
        result = prime * result + ((getStatusId() == null) ? 0 : getStatusId().hashCode());
        result = prime * result + ((getImg() == null) ? 0 : getImg().hashCode());
        result = prime * result + ((getRoomId() == null) ? 0 : getRoomId().hashCode());
        result = prime * result + ((getFactory() == null) ? 0 : getFactory().hashCode());
        return result;
    }

    @Override
    public String toString() {
        String sb = getClass().getSimpleName() +
                " [" +
                "Hash = " + hashCode() +
                ", id=" + id +
                ", name=" + name +
                ", brandId=" + brandId +
                ", equipmentNo=" + equipmentNo +
                ", remark=" + remark +
                ", insertTime=" + insertTime +
                ", description=" + description +
                ", statusId=" + statusId +
                ", img=" + img +
                ", roomId=" + roomId +
                ", factory=" + factory +
                "]";
        return sb;
    }
}