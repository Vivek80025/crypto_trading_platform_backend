package com.vivek.Treading_Backend.controller;
import com.vivek.Treading_Backend.model.User;
import com.vivek.Treading_Backend.service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@AllArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping("api/users/profile")
    public ResponseEntity<User> getUserProfileByJwt(@RequestHeader("Authorization") String jwt) throws Exception {
        User user = userService.findUserProfileByJwt(jwt);
        return ResponseEntity.ok(user);
    }
}
