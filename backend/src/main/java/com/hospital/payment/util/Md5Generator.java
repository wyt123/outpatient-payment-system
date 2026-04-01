package com.hospital.payment.util;

public class Md5Generator {
    public static void main(String[] args) {
        String[] passwords = {"admin123", "123456", "password", "test123"};
        
        System.out.println("=== 用户密码MD5加密结果 ===");
        for (String password : passwords) {
            String encrypted = Md5Util.encrypt(password);
            System.out.println("密码: " + password);
            System.out.println("MD5: " + encrypted);
            System.out.println();
        }
        
        // 生成一个测试用户的完整SQL语句
        String testPassword = "test123";
        if (testPassword != null && !testPassword.isEmpty()) {
            String encryptedTestPassword = Md5Util.encrypt(testPassword);
            System.out.println("=== 添加测试用户的SQL语句 ===");
            System.out.println("INSERT INTO sys_admin (username, password, real_name, status) VALUES ");
            System.out.println("('testuser', '" + encryptedTestPassword + "', '测试用户', 1);");
        } else {
            System.out.println("错误：测试密码不能为空");
        }
    }
}