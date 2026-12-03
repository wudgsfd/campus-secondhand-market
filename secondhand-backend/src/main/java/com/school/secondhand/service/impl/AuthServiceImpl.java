package com.school.secondhand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.school.secondhand.common.constant.CommonConstant;
import com.school.secondhand.common.exception.BusinessException;
import com.school.secondhand.common.jwt.JwtUtil;
import com.school.secondhand.common.jwt.UserContext;
import com.school.secondhand.common.utils.PasswordUtil;
import com.school.secondhand.dto.LoginDTO;
import com.school.secondhand.dto.PasswordDTO;
import com.school.secondhand.dto.ProfileDTO;
import com.school.secondhand.dto.RegisterDTO;
import com.school.secondhand.entity.SysUser;
import com.school.secondhand.mapper.SysUserMapper;
import com.school.secondhand.service.AuthService;
import com.school.secondhand.vo.UserVO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Service
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper userMapper;
    private final JwtUtil jwtUtil;

    @Value("${file.upload-dir:./uploads}")
    private String uploadDir;

    private static final Set<String> IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "gif", "webp", "bmp");

    public AuthServiceImpl(SysUserMapper userMapper, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public UserVO register(RegisterDTO dto) {
        Long count = userMapper.selectCount(new QueryWrapper<SysUser>().eq("username", dto.getUsername()));
        if (count != null && count > 0) {
            throw new BusinessException(400, "用户名已被注册");
        }
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(PasswordUtil.encode(dto.getPassword()));
        user.setNickname(dto.getNickname() == null || dto.getNickname().isBlank() ? dto.getUsername() : dto.getNickname());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setGender(0);
        user.setRole(CommonConstant.ROLE_USER);
        user.setStatus(CommonConstant.USER_STATUS_NORMAL);
        userMapper.insert(user);
        return UserVO.from(user);
    }

    @Override
    public Map<String, Object> login(LoginDTO dto) {
        SysUser user = userMapper.selectOne(new QueryWrapper<SysUser>().eq("username", dto.getUsername()));
        if (user == null || !PasswordUtil.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException(400, "用户名或密码错误");
        }
        if (Objects.equals(CommonConstant.USER_STATUS_BANNED, user.getStatus())) {
            throw new BusinessException(403, "账号已被封禁，请联系管理员");
        }
        user.setLastLoginTime(LocalDateTime.now());
        userMapper.updateById(user);

        String token = jwtUtil.createToken(user.getId(), user.getUsername(), user.getRole());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", UserVO.from(user));
        return result;
    }

    @Override
    public UserVO me() {
        Long userId = UserContext.getUserId();
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(401, "用户不存在");
        }
        return UserVO.from(user);
    }

    @Override
    public UserVO updateProfile(ProfileDTO dto) {
        Long userId = UserContext.getUserId();
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(401, "用户不存在");
        }
        user.setNickname(dto.getNickname());
        user.setAvatar(dto.getAvatar());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setGender(dto.getGender());
        user.setStudentNo(dto.getStudentNo());
        user.setCollege(dto.getCollege());
        user.setIntro(dto.getIntro());
        userMapper.updateById(user);
        return UserVO.from(user);
    }

    @Override
    public void updatePassword(PasswordDTO dto) {
        Long userId = UserContext.getUserId();
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(401, "用户不存在");
        }
        if (!PasswordUtil.matches(dto.getOldPassword(), user.getPassword())) {
            throw new BusinessException(400, "原密码不正确");
        }
        user.setPassword(PasswordUtil.encode(dto.getNewPassword()));
        userMapper.updateById(user);
    }

    @Override
    public String upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(400, "上传文件不能为空");
        }
        String original = file.getOriginalFilename();
        String ext = original == null ? "" : original.substring(original.lastIndexOf('.') + 1).toLowerCase();
        if (!IMAGE_EXTENSIONS.contains(ext)) {
            throw new BusinessException(400, "仅支持图片格式：jpg/png/gif/webp/bmp");
        }
        try {
            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            String filename = UUID.randomUUID().toString().replace("-", "") + "." + ext;
            File dest = new File(dir, filename);
            file.transferTo(dest);
            // 访问路径前缀 /api 为后端 context-path
            return "/api/uploads/" + filename;
        } catch (IOException e) {
            throw new BusinessException(500, "文件上传失败");
        }
    }
}
