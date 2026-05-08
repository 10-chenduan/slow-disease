package com.hospital.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 插入/更新时自动填充时间字段（配合实体 {@link com.baomidou.mybatisplus.annotation.TableField#fill()}）
 */
@Component
public class MybatisPlusMetaObjectHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        LocalDateTime now = LocalDateTime.now();
        strictInsertFill(metaObject, "createTime", LocalDateTime.class, now);
        strictInsertFill(metaObject, "updateTime", LocalDateTime.class, now);
        // Some entities do not have joinTime/measureTime/assessmentDate fields.
        // Avoid unconditional getValue() which triggers MyBatis reflection exceptions.
        if (metaObject.hasSetter("joinTime") && metaObject.hasGetter("joinTime")) {
            strictInsertFill(metaObject, "joinTime", LocalDateTime.class, now);
        }
        if (metaObject.hasSetter("measureTime") && metaObject.hasGetter("measureTime")
                && metaObject.getValue("measureTime") == null) {
            metaObject.setValue("measureTime", now);
        }
        if (metaObject.hasSetter("assessmentDate") && metaObject.hasGetter("assessmentDate")
                && metaObject.getValue("assessmentDate") == null) {
            metaObject.setValue("assessmentDate", LocalDate.now());
        }
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
    }
}
