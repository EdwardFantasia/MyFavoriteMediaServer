package com.example.myfavoritemediaserver;

import com.google.gson.Gson;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private UserRepository userRepository;
    private Gson gson = new Gson();

    @Autowired
    private JwtTokenProvider tokenProvider;

    /*@Autowired
    private AuthenticationManager authenticationManager;*/

    public AuthController(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    @GetMapping(value = "/guest", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> guestSignIn(){
        try {
            //System.out.println("guestSignIn hit");
            String guestToken = this.tokenProvider.generateGuestToken();
            //System.out.println("guest token gen: " + guestToken);
            Map<String, String> body = Map.of("accessToken", guestToken);
            return ResponseEntity.ok(body);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping(value = "/signIn", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> userSignIn(@RequestBody UserRecord.UserSignin userInfo){
        System.out.println("in signIn");
        try {
            Map<String, Object> queryResp = this.userRepository.signInUser(userInfo.si(), userInfo.pass());
            if(queryResp.get("id") == null){
                throw new Exception("");
            }
            Long uid = Long.parseLong(queryResp.get("id").toString());
            HashMap<String, Object> body = new HashMap<>();

            body.put("accessToken", this.tokenProvider.generateUserToken(uid));
            body.put("pfp", queryResp.get("pfp"));
            return ResponseEntity.ok(body);
        } catch (Exception e) {
            System.out.println("auth_controller: error with request: " + e);
            return ResponseEntity.notFound().build();
        }
    }
}
