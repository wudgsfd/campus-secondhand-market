package com.school.secondhand.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** 修改个人资料入参 */
public class ProfileDTO {

    @Size(max = 50, message = "昵称过长")
    private String nickname;
    private String avatar;

    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @Pattern(regexp = "^$|^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$", message = "邮箱格式不正确")
    private String email;

    /** 0 未知 / 1 男 / 2 女 */
    private Integer gender;
    private String studentNo;
    private String college;

    @Size(max = 255, message = "简介过长")
    private String intro;

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Integer getGender() { return gender; }
    public void setGender(Integer gender) { this.gender = gender; }
    public String getStudentNo() { return studentNo; }
    public void setStudentNo(String studentNo) { this.studentNo = studentNo; }
    public String getCollege() { return college; }
    public void setCollege(String college) { this.college = college; }
    public String getIntro() { return intro; }
    public void setIntro(String intro) { this.intro = intro; }
}
