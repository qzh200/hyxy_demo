package com.hyxy.portalssm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("t_equipment_brand")
public class EquipmentBrand {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String brandName;
}
