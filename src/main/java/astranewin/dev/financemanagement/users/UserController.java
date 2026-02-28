package astranewin.dev.financemanagement.users;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public UpdateUserResponse createUser(
            @RequestBody @Valid SaveUserRequest saveUserRequest
    ) {
        return userService.create(saveUserRequest);
    }

    @GetMapping("/{id}")
    public UserResponse findUserById(
            @PathVariable Long id
    ) {
        return userService.findById(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(
            @PathVariable Long id
    ) {
        userService.delete(id);
    }

    @PutMapping("/{id}")
    public UpdateUserResponse updateUser(
            @PathVariable Long id,
            @RequestBody @Valid SaveUserRequest saveUserRequest
    ) {
        return userService.update(id, saveUserRequest);
    }
}
