package cn.szu.app.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;

public enum MediaTypeEnum {
    IMAGE(1, "图片"),
    VIDEO(2, "视频"),
    AUDIO(3, "音频");

    @EnumValue
    @JsonValue
    private final int code;

    private final String desc; 

    MediaTypeEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
