package smart_travel_platform.user_service.controllers;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import smart_travel_platform.user_service.dtos.requests.CreateUserRequestDto;
import smart_travel_platform.user_service.dtos.requests.UpdateUserRequestDto;
import smart_travel_platform.user_service.dtos.response.BasicResponseDto;
import smart_travel_platform.user_service.dtos.response.UserDetailsResponseDto;
import smart_travel_platform.user_service.exceptions.ApplicationException;
import smart_travel_platform.user_service.services.UserService;


@RestController
@RequestMapping("/api/users")
public class UserController {
    @Autowired
    private UserService userService;

    @PostMapping
    public ResponseEntity<BasicResponseDto> createUser(@Valid @RequestBody CreateUserRequestDto userRequestDto)
            throws ApplicationException {
        BasicResponseDto response = userService.createUser(userRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<Page<UserDetailsResponseDto>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) throws ApplicationException {
        Page<UserDetailsResponseDto> users = userService.getAllUsers(page, size, sortBy, direction);
        return ResponseEntity.status(HttpStatus.OK).body(users);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDetailsResponseDto> getUserById(@PathVariable("id") Long userId)
            throws ApplicationException {
        UserDetailsResponseDto user = userService.getUserById(userId);
        return ResponseEntity.status(HttpStatus.OK).body(user);
    }

    @PutMapping("/{id}")
    public ResponseEntity<BasicResponseDto> updateUserById(
            @PathVariable("id") Long userId,
            @Valid @RequestBody UpdateUserRequestDto updateRequestDto
    ) throws ApplicationException {
        BasicResponseDto response = userService.updateUserById(userId, updateRequestDto);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<BasicResponseDto> deleteUserById(@PathVariable("id") Long userId)
            throws ApplicationException {
        BasicResponseDto response = userService.deleteUser(userId);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

}
