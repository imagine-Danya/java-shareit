package ru.practicum.shareit.user;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.exception.ConflictException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.exception.ValidationException;
import ru.practicum.shareit.user.dto.UserDto;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class UserServiceTest {

    @Autowired
    private UserService userService;

    static Stream<Arguments> invalidNewUsers() {
        return Stream.of(
                Arguments.of(new UserDto(null, " ", "a@b.com")),
                Arguments.of(new UserDto(null, null, "a@b.com")),
                Arguments.of(new UserDto(null, "n", " ")),
                Arguments.of(new UserDto(null, "n", null))
        );
    }

    @ParameterizedTest(name = "create invalid user #{index}: {0}")
    @MethodSource("invalidNewUsers")
    void createInvalidUserThrowsValidation(UserDto dto) {
        assertThrows(ValidationException.class, () -> userService.create(dto));
    }

    static Stream<Arguments> invalidUpdates() {
        return Stream.of(
                Arguments.of(new UserDto(null, " ", null)),
                Arguments.of(new UserDto(null, null, " "))
        );
    }

    @ParameterizedTest(name = "update invalid user #{index}: {0}")
    @MethodSource("invalidUpdates")
    void updateInvalidUserThrowsValidation(UserDto dto) {
        Long id = userService.create(new UserDto(null, "n", "upd@b.com")).getId();
        assertThrows(ValidationException.class, () -> userService.update(id, dto));
    }

    @Test
    void createDuplicateEmailThrowsConflict() {
        userService.create(new UserDto(null, "n", "dup@b.com"));
        assertThrows(ConflictException.class,
                () -> userService.create(new UserDto(null, "n2", "dup@b.com")));
    }

    @Test
    void updateEmailToExistingThrowsConflict() {
        userService.create(new UserDto(null, "n1", "e1@b.com"));
        Long second = userService.create(new UserDto(null, "n2", "e2@b.com")).getId();
        assertThrows(ConflictException.class,
                () -> userService.update(second, new UserDto(null, null, "e1@b.com")));
    }

    @Test
    void updateOwnEmailIsAllowed() {
        Long id = userService.create(new UserDto(null, "n", "own@b.com")).getId();
        assertEquals("own@b.com", userService.update(id, new UserDto(null, null, "own@b.com")).getEmail());
    }

    @Test
    void getUnknownThrowsNotFound() {
        assertThrows(NotFoundException.class, () -> userService.getById(999999L));
    }

    @Test
    void getAllAndDelete() {
        Long id = userService.create(new UserDto(null, "n", "del@b.com")).getId();
        assertEquals(1, userService.getAll().size());
        userService.delete(id);
        assertThrows(NotFoundException.class, () -> userService.getById(id));
    }
}