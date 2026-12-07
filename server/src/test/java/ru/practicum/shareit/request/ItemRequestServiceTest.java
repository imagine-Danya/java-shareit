package ru.practicum.shareit.request;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.user.UserService;
import ru.practicum.shareit.user.dto.UserDto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class ItemRequestServiceTest {
    @Autowired
    ItemRequestService requestService;
    @Autowired
    UserService userService;

    private Long user(String e) {
        return userService.create(new UserDto(null, "n", e)).getId();
    }

    @Test
    void paginationAndErrors() {
        Long u1 = user("q1@b.com");
        Long u2 = user("q2@b.com");
        requestService.create(u1, new ItemRequestDto(null, "a", null, null));
        requestService.create(u1, new ItemRequestDto(null, "b", null, null));
        assertEquals(2, requestService.getOwn(u1).size());
        assertEquals(2, requestService.getAll(u2, 0, 20).size());
        assertEquals(1, requestService.getAll(u2, 0, 1).size());
        assertTrue(requestService.getAll(u2, 5, 20).isEmpty());
        assertThrows(NotFoundException.class, () -> requestService.getById(u2, 999999L));
        assertThrows(NotFoundException.class, () -> requestService.getOwn(999999L));
        assertThrows(NotFoundException.class, () -> requestService.getAll(999999L, 0, 20));
        assertThrows(NotFoundException.class, () -> requestService.create(999999L, new ItemRequestDto(null, "x", null, null)));
    }
}