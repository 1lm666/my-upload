package com.lm.blogmanagement.Utils;


import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import java.util.Date;
import java.util.Map;

public class JwtUtil {

    private static String SECRET_KEY = System.getenv("JWT_SECRET_KEY");
    static {
        if (SECRET_KEY == null || SECRET_KEY.isEmpty()) {
            SECRET_KEY = "your_jwt_secret_key_here";
        }
    }

    private static final long EXPIRATION = 1000 * 60 * 60 * 24;

    /**
     * 生成Token
     */
    public static String generateToken(Map<String, Object> claims) {
        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION))
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY)
                .compact();
    }

    /**
     * 解析Token
     */
    public static Claims parseToken(String token) {
        return Jwts.parser()
                .setSigningKey(SECRET_KEY)
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * 获取用户ID
     */
    public static Integer getUserId(String token) {
        return parseToken(token).get("userId", Integer.class);
    }

    /**
     * 获取管理员ID
     */
    public static Integer getAdminId(String token) {
        return parseToken(token).get("adminId", Integer.class);
    }

    /**
     * 获取用户名
     */
    public static String getUsername(String token) {
        return parseToken(token).get("username", String.class);
    }

    /**
     * 获取身份类型：user 或 admin
     * 用于权限隔离
     */
    public static String getType(String token) {
        return parseToken(token).get("type", String.class);
    }
    public static void removeToken(String token) {

    }
}