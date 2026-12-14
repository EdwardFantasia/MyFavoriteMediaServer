package com.example.myfavoritemediaserver;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.google.gson.Gson;

import java.util.HashMap;

@Slf4j
@RestController
@RequestMapping("/userController")
public class UserController {
    //private final HttpClient client = HttpClient.newHttpClient();
    private UserRepository userRepository;

    private final static Gson gson = new Gson();

    public UserController(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    /*@GetMapping("/usernames")
    public List<String> getUser() {
        try {
            System.out.println("at usernames");
            return this.userRepository.getAllNames();
        } catch (Exception e) {
            return null;
        }
    }*/

    @PostMapping("/createUser")
    public ResponseEntity<?> createUser(@RequestBody UserRecord.UserSignup newUser){
        try {
            /*
            System.out.println("createUser hit");
            System.out.println(String.format("username: %s", newUser.username()));
            System.out.println(String.format("password: %s", newUser.pass()));
            System.out.println(String.format("email: %s", newUser.email()));*/
            String test = this.userRepository.createUser(newUser.username(), newUser.pass(), newUser.email());
            if(test == null){
                throw new Exception("Error creating user");
            }
            //HashMap<String, Long> hashMap = new HashMap<>();
            //hashMap.put("uid", Long.parseLong(test));
            return ResponseEntity.ok(new HashMap<>());
        }
        catch(Exception e){
            log.error(String.valueOf(e));
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/")
    public String getBase() {
        try {
            return "Hello world!";
        } catch (Exception e) {
            return "World exploded";
        }
    }
}
