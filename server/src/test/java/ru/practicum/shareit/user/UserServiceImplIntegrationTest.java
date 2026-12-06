package ru.practicum.shareit.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.exception.ConflictException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.user.dto.UserDto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class UserServiceImplIntegrationTest {

    @Autowired
    private UserService userService;

    @Test
    void createAndGetById() {
        UserDto created = userService.create(new UserDto(null, "name", "a@b.com"));
        assertNotNull(created.getId());
        UserDto found = userService.getById(created.getId());
        assertEquals("a@b.com", found.getEmail());
        assertEquals("name", found.getName());
    }

    @Test
    void createDuplicateEmail() {
        userService.create(new UserDto(null, "n", "dup@b.com"));
        assertThrows(ConflictException.class,
                () -> userService.create(new UserDto(null, "n2", "dup@b.com")));
    }

    @Test
    void updateNameOnly() {
        UserDto created = userService.create(new UserDto(null, "old", "c@b.com"));
        UserDto updated = userService.update(created.getId(), new UserDto(null, "new", null));
        assertEquals("new", updated.getName());
        assertEquals("c@b.com", updated.getEmail());
    }

    @Test
    void updateEmailToExisting() {
        UserDto first = userService.create(new UserDto(null, "n1", "e1@b.com"));
        UserDto second = userService.create(new UserDto(null, "n2", "e2@b.com"));
        assertThrows(ConflictException.class,
                () -> userService.update(second.getId(), new UserDto(null, null, first.getEmail())));
    }

    @Test
    void getUnknown() {
        assertThrows(NotFoundException.class, () -> userService.getById(999999L));
    }

    @Test
    void delete() {
        UserDto created = userService.create(new UserDto(null, "n", "d@b.com"));
        userService.delete(created.getId());
        assertThrows(NotFoundException.class, () -> userService.getById(created.getId()));
    }
}