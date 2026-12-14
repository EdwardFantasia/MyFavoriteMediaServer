package com.example.myfavoritemediaserver;

public class UserRecord {
    public record UserSignup(String username, String pass, String email){};
    public record UserSignin(String si, String pass){};
}
