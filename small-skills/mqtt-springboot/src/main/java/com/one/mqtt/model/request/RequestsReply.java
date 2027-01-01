package com.one.mqtt.model.request;

import com.one.mqtt.common.error.IErrorInfo;
import com.one.mqtt.common.model.ResponseResult;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author sean
 * @version 1.1
 * @date 2022/6/13
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RequestsReply<T> {

    private Integer result;

    private T output;


    public static RequestsReply<Object> error(IErrorInfo errorInfo) {
        return RequestsReply.builder()
                .result(errorInfo.getErrorCode())
                .output(errorInfo.getErrorMsg())
                .build();
    }

    public static <T> RequestsReply<Object> success(T data) {
        return RequestsReply.builder()
                .result(ResponseResult.CODE_SUCCESS)
                .output(data)
                .build();
    }
    public static RequestsReply<Object> success() {
        return RequestsReply.builder()
                .result(ResponseResult.CODE_SUCCESS)
                .output("success")
                .build();
    }
}
