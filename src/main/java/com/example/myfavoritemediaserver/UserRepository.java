package com.example.myfavoritemediaserver;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.SQLException;
import java.util.*;
import java.util.function.ToDoubleFunction;
import java.util.function.ToLongFunction;

@Repository
public class UserRepository {
    private final JdbcTemplate jdbcTemplate;

    public UserRepository(JdbcTemplate jdbcTemplate){
        this.jdbcTemplate = jdbcTemplate;
    }

    public String createUser(String username, String password, String email){
        try {
            return jdbcTemplate.queryForObject(
                    "INSERT INTO users (username, password, email) VALUES (?, ?, ?) RETURNING id",
                    (rs, rowNum) -> rs.getString("id"), //row mapper
                    username,
                    password,
                    email
            );
        }
        catch(Exception e){
            return null;
        }
    }

    public Map<String, Object> signInUser(String si, String password){
        try {
            Map<String, Object> userIds = jdbcTemplate.queryForMap(
                    "SELECT id, pfp FROM users WHERE (email = ? OR username = ?) AND password = ?",
                    si,
                    si,
                    password
            );
            userIds.putIfAbsent("pfp", null);
            System.out.println("user Ids: " + userIds);
            return userIds;
        }
        catch(Exception e){
            return new HashMap<>();
        }
    }

    public List<String> getAllNames() {
        System.out.print("reached getAllNames");
        List<String> testStrings = jdbcTemplate.query(
                "select username from users",
                (rs, rowNum) -> rs.getString("username")
        );
        System.out.println("test strings: " + testStrings);
        return testStrings;
    }
}
