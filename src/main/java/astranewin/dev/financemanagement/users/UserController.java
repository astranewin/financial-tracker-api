package astranewin.dev.financemanagement.users;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {
    private static final Logger log = LoggerFactory.getLogger(UserController.class);
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<UpdateUserResponse> createUser(
            @RequestBody @Valid SaveUserRequest saveUserRequest
    ) {
        log.info("Called method createUser. Data={}", saveUserRequest);
        UpdateUserResponse newUser = userService.create(saveUserRequest);
        return ResponseEntity
                .status(HttpStatus.CREATED) // 201
                .body(newUser);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> findUserById(
            @PathVariable Long id
    ) {
        UserResponse user = userService.findById(id);
        return ResponseEntity
                .status(HttpStatus.OK) // 200
                .body(user);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable Long id
    ) {
        userService.delete(id);
        return ResponseEntity
                .status(HttpStatus.OK) // 200
                .build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<UpdateUserResponse> updateUser(
            @PathVariable Long id,
            @RequestBody SaveUserRequest saveUserRequest
    ) {
        UpdateUserResponse userResponse = userService.update(id, saveUserRequest);
        return ResponseEntity
                .status(HttpStatus.OK) // 200
                .body(userResponse);
    }
}
