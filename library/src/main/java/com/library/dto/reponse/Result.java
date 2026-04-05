package com.library.dto.reponse;  // 包声明，表示该类属于com.library.dto.reponse包
import lombok.AllArgsConstructor;  // 导入Lombok的@AllArgsConstructor注解，用于生成全参数构造方法
import lombok.Data;  // 导入Lombok的@Data注解，用于生成getter、setter等方法
import lombok.NoArgsConstructor;  // 导入Lombok的@NoArgsConstructor注解，用于生成无参构造方法
/**
 * 通用响应结果类
 * @param <T> 泛型类型，表示响应数据的数据类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> {
    // 响应状态码
    private Integer code;  // 状态码，通常用于表示请求处理状态，如200表示成功，500表示失败
    // 响应消息
    private String message;  // 响应消息，对处理结果的描述信息
    // 响应数据
    private T data;  // 响应数据，使用泛型T表示可以接受任何类型的数据

    /**
     * 成功响应（带数据）
     * @param data 响应数据
     * @param <T> 数据类型
     * @return Result对象
     */
    public static <T>Result<T> success (T data){
        return new Result<>(200, "操作成功", data);
    }

    /**
     * 成功响应（不带数据）
     * @param <T> 数据类型
     * @return Result对象
     */
    public static <T> Result<T> success() {
        return new Result<>(200, "操作成功", null);
    }

    /**
     * 失败响应
     * @param message
     * @return
     */
    public static <T> Result<T> fail(String message) {
        return new Result<>(500, message, null);
    }

    /**
     * 失败响应
     * @param code
     * @param message
     * @return
     */
    public static <T> Result<T> fail(Integer code, String message) {
        return new Result<>(code, message, null);
    }
}
