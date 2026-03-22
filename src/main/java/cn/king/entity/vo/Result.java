package cn.king.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result {

    private Integer ok;
    private String msg;

    public static Result ok() {
        return new Result(200, "ok");
    }

    public static Result fail(String msg) {
        return new Result(1000, msg);
    }

}