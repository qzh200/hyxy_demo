package com.hyxy.portalssm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 资产信息
 *
 * @TableName t_asset_info
 */
@TableName(value = "t_asset_info")
@Data
public class AssetInfo {
    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 资产名称
     */
    private String assetName;

    /**
     * 资产编号
     */
    private String assetNo;

    /**
     * 资产类型id
     */
    private Long assetTypeId;

    /**
     * 资产状态id
     */
    private Long assetStatusId;

    /**
     * 所属部门id
     */
    private Long deptId;

    /**
     * 资产价值
     */
    private BigDecimal price;

    /**
     * 购入时间
     */
    private Date buyTime;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private Date insertTime;

    @TableField(exist = false)
    private String assetTypeName;

    @TableField(exist = false)
    private String assetStatusName;

    @TableField(exist = false)
    private String deptName;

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
        AssetInfo other = (AssetInfo) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getAssetName() == null ? other.getAssetName() == null : this.getAssetName().equals(other.getAssetName()))
                && (this.getAssetNo() == null ? other.getAssetNo() == null : this.getAssetNo().equals(other.getAssetNo()))
                && (this.getAssetTypeId() == null ? other.getAssetTypeId() == null : this.getAssetTypeId().equals(other.getAssetTypeId()))
                && (this.getAssetStatusId() == null ? other.getAssetStatusId() == null : this.getAssetStatusId().equals(other.getAssetStatusId()))
                && (this.getDeptId() == null ? other.getDeptId() == null : this.getDeptId().equals(other.getDeptId()))
                && (this.getPrice() == null ? other.getPrice() == null : this.getPrice().equals(other.getPrice()))
                && (this.getBuyTime() == null ? other.getBuyTime() == null : this.getBuyTime().equals(other.getBuyTime()))
                && (this.getRemark() == null ? other.getRemark() == null : this.getRemark().equals(other.getRemark()))
                && (this.getInsertTime() == null ? other.getInsertTime() == null : this.getInsertTime().equals(other.getInsertTime()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getAssetName() == null) ? 0 : getAssetName().hashCode());
        result = prime * result + ((getAssetNo() == null) ? 0 : getAssetNo().hashCode());
        result = prime * result + ((getAssetTypeId() == null) ? 0 : getAssetTypeId().hashCode());
        result = prime * result + ((getAssetStatusId() == null) ? 0 : getAssetStatusId().hashCode());
        result = prime * result + ((getDeptId() == null) ? 0 : getDeptId().hashCode());
        result = prime * result + ((getPrice() == null) ? 0 : getPrice().hashCode());
        result = prime * result + ((getBuyTime() == null) ? 0 : getBuyTime().hashCode());
        result = prime * result + ((getRemark() == null) ? 0 : getRemark().hashCode());
        result = prime * result + ((getInsertTime() == null) ? 0 : getInsertTime().hashCode());
        return result;
    }

    @Override
    public String toString() {
        String sb = getClass().getSimpleName() +
                " [" +
                "Hash = " + hashCode() +
                ", id=" + id +
                ", assetName=" + assetName +
                ", assetNo=" + assetNo +
                ", assetTypeId=" + assetTypeId +
                ", assetStatusId=" + assetStatusId +
                ", deptId=" + deptId +
                ", price=" + price +
                ", buyTime=" + buyTime +
                ", remark=" + remark +
                ", insertTime=" + insertTime +
                "]";
        return sb;
    }
}
