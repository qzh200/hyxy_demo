package com.hyxy.portalssm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 *
 * @TableName t_order
 */
@TableName(value = "t_order")
@Data
public class Order {
    /**
     * 主键（自增）
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 故障设备的id
     */
    private Long equipmentId;

    /**
     * 发布人id
     */
    private Long publicUserId;

    /**
     * 处理人id
     */
    private Long targetUserId;

    /**
     * 工单状态id
     */
    private Long orderStatusId;

    /**
     * 工单创建时间
     */
    private Date insertTime;

    /**
     * 故障描述（发布人填写）
     */
    private String description;

    /**
     * 故障原因（处理人填写）
     */
    private String reason;

    /**
     * 故障发现时间
     */
    private Date problemTime;

    /**
     * 处理时间
     */
    private Date handleTime;

    /**
     * 处理结果
     */
    private String handleResult;

    /**
     * 备注（发布人备注）
     */
    private String remark;

    @TableField(exist = false)
    private String orderStatusName;

    @TableField(exist = false)
    private String publicUsername;

    @TableField(exist = false)
    private String targetUsername;

    @TableField(exist = false)
    private String equipmentName;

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
        Order other = (Order) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getEquipmentId() == null ? other.getEquipmentId() == null : this.getEquipmentId().equals(other.getEquipmentId()))
                && (this.getPublicUserId() == null ? other.getPublicUserId() == null : this.getPublicUserId().equals(other.getPublicUserId()))
                && (this.getTargetUserId() == null ? other.getTargetUserId() == null : this.getTargetUserId().equals(other.getTargetUserId()))
                && (this.getOrderStatusId() == null ? other.getOrderStatusId() == null : this.getOrderStatusId().equals(other.getOrderStatusId()))
                && (this.getInsertTime() == null ? other.getInsertTime() == null : this.getInsertTime().equals(other.getInsertTime()))
                && (this.getDescription() == null ? other.getDescription() == null : this.getDescription().equals(other.getDescription()))
                && (this.getReason() == null ? other.getReason() == null : this.getReason().equals(other.getReason()))
                && (this.getProblemTime() == null ? other.getProblemTime() == null : this.getProblemTime().equals(other.getProblemTime()))
                && (this.getHandleTime() == null ? other.getHandleTime() == null : this.getHandleTime().equals(other.getHandleTime()))
                && (this.getHandleResult() == null ? other.getHandleResult() == null : this.getHandleResult().equals(other.getHandleResult()))
                && (this.getRemark() == null ? other.getRemark() == null : this.getRemark().equals(other.getRemark()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getEquipmentId() == null) ? 0 : getEquipmentId().hashCode());
        result = prime * result + ((getPublicUserId() == null) ? 0 : getPublicUserId().hashCode());
        result = prime * result + ((getTargetUserId() == null) ? 0 : getTargetUserId().hashCode());
        result = prime * result + ((getOrderStatusId() == null) ? 0 : getOrderStatusId().hashCode());
        result = prime * result + ((getInsertTime() == null) ? 0 : getInsertTime().hashCode());
        result = prime * result + ((getDescription() == null) ? 0 : getDescription().hashCode());
        result = prime * result + ((getReason() == null) ? 0 : getReason().hashCode());
        result = prime * result + ((getProblemTime() == null) ? 0 : getProblemTime().hashCode());
        result = prime * result + ((getHandleTime() == null) ? 0 : getHandleTime().hashCode());
        result = prime * result + ((getHandleResult() == null) ? 0 : getHandleResult().hashCode());
        result = prime * result + ((getRemark() == null) ? 0 : getRemark().hashCode());
        return result;
    }

    @Override
    public String toString() {
        String sb = getClass().getSimpleName() +
                " [" +
                "Hash = " + hashCode() +
                ", id=" + id +
                ", equipmentId=" + equipmentId +
                ", publicUserId=" + publicUserId +
                ", targetUserId=" + targetUserId +
                ", orderStatusId=" + orderStatusId +
                ", insertTime=" + insertTime +
                ", description=" + description +
                ", reason=" + reason +
                ", problemTime=" + problemTime +
                ", handleTime=" + handleTime +
                ", handleResult=" + handleResult +
                ", remark=" + remark +
                "]";
        return sb;
    }
}