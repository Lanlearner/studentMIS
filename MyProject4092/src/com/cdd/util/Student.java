package com.cdd.util;

public class Student {
    //学生信息属性，对应数据库表中的字段
    private int id;
    private String name;
    private String sex;
    private int age;
    private String dept;
    private String phone;
    private String email; // 新增Email属性
    private String remark;

    // 无参构造函数
    public Student() {}

    //全参构造函数，用于初始化学生对象的所有属性
    public Student(int id, String name, String sex, int age, String dept, String phone, String email, String remark) {
        this.id = id;
        this.name = name;
        this.sex = sex;
        this.age = age;
        this.dept = dept;
        this.phone = phone;
        this.email = email; // 新增Email参数
        this.remark = remark;
    }

    // Getter 和 Setter 方法
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSex() {
        return sex;
    }

    public void setSex(String sex) {
        this.sex = sex;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getDept() {
        return dept;
    }

    public void setDept(String dept) {
        this.dept = dept;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    // 新增Email的getter和setter方法
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}