package ru.practicum.shareit.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.exception.ConflictException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.exception.ValidationException;
import ru.practicum.shareit.user.dto.UserDto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class UserServiceTest {
    @Autowired UserService userService;

    @Test
    void validations() {
        assertThrows(ValidationException.class, () -> userService.create(new UserDto(null, " ", "a@b.com")));
        assertThrows(ValidationException.class, () -> userService.create(new UserDto(null, "n", " ")));
        assertThrows(ValidationException.class, () -> userService.create(new UserDto(null, "n", null)));
        userService.create(new UserDto(null, "n", "dup@b.com"));
        assertThrows(ConflictException.class, () -> userService.create(new UserDto(null, "n2", "dup@b.com")));
        Long id = userService.create(new UserDto(null, "n", "own@b.com")).getId();
        assertEquals("own@b.com", userService.update(id, new UserDto(null, null, "own@b.com")).getEmail());
        assertThrows(ValidationException.class, () -> userService.update(id, new UserDto(null, null, " ")));
        assertThrows(ValidationException.class, () -> userService.update(id, new UserDto(null, " ", null)));
        assertThrows(ConflictException.class, () -> userService.update(id, new UserDto(null, null, "dup@b.com")));
        assertThrows(NotFoundException.class, () -> userService.update(999999L, new UserDto(null, "x", null)));
        assertEquals(2, userService.getAll().size());
    }
}