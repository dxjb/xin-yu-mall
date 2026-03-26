package com.wcw.xinyumall.common.utils;

import com.wcw.xinyumall.common.enums.ResultCodeEnum;
import com.wcw.xinyumall.common.exception.BusinessException;
import io.jsonwebtoken.lang.Strings;

public class UserUtil {
    public static void checkPhone(String phone){
        if (!phone.matches("^1[3-9]{2}\\d{8}$")){
            new BusinessException(ResultCodeEnum.PHONE_FORMAT_ERROR);
        }
    }

    public static void checkPassword(String password){
        if (!password.matches("^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{6,20}$")) {
            new BusinessException(ResultCodeEnum.PASSWORD_FORMAT_ERROR);
        }
    }

    public static void checkCode(String code){
        if (!code.matches("^\\d{6}$")){
            new BusinessException(ResultCodeEnum.CHECK_CODE_FORMAT_ERROR);
        }
    }

    public static void checkNickName(String nickName){
        if (!Strings.hasText(nickName)||nickName.length() > 50){
            new BusinessException(ResultCodeEnum.USER_NICK_NAME_FORMAT_ERROR);
        }
    }

    public static void checkGender(Integer gender) {
        if (gender != 0 && gender != 1 && gender != 2) {
            new BusinessException(ResultCodeEnum.USER_GENDER_FORMAT_ERROR);
        }
    }
}
