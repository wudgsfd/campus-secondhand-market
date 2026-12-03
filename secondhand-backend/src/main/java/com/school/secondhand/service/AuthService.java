package com.school.secondhand.service;

import com.school.secondhand.dto.LoginDTO;
import com.school.secondhand.dto.PasswordDTO;
import com.school.secondhand.dto.ProfileDTO;
import com.school.secondhand.dto.RegisterDTO;
import com.school.secondhand.vo.UserVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * 认证模块：注册、登录、资料、密码、上传
 */
public interface AuthService {

    /** 注册，返回用户基本信息 */
    UserVO register(RegisterDTO dto);

    /** 登录，返回 token 与用户信息 */
    Map<String, Object> login(LoginDTO dto);

    /** 当前登录用户信息 */
    UserVO me();

    /** 修改个人资料 */
    UserVO updateProfile(ProfileDTO dto);

    /** 修改密码 */
    void updatePassword(PasswordDTO dto);

    /** 图片上传，返回可访问 URL */
    String upload(MultipartFile file);
}
