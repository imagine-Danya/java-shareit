package ru.practicum.shareit.request;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.ItemService;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.user.UserService;
import ru.practicum.shareit.user.dto.UserDto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class ItemRequestServiceImplIntegrationTest {

    @Autowired
    private ItemRequestService requestService;
    @Autowired
    private UserService userService;
    @Autowired
    private ItemService itemService;

    private Long user(String email) {
        return userService.create(new UserDto(null, "n", email)).getId();
    }

    @Test
    void createAndGetOwn() {
        Long userId = user("r1@b.com");
        ItemRequestDto created = requestService.create(userId, new ItemRequestDto(null, "нужна дрель", null, null));
        assertNotNull(created.getId());
        assertEquals(1, requestService.getOwn(userId).size());
    }

    @Test
    void itemAnswerAppearsInRequest() {
        Long owner = user("r2@b.com");
        Long requestor = user("r3@b.com");
        ItemRequestDto request = requestService.create(requestor, new ItemRequestDto(null, "дрель", null, null));
        itemService.create(owner, new ItemDto(null, "Дрель", "d", true, request.getId()));

        ItemRequestDto found = requestService.getById(owner, request.getId());
        assertEquals(1, found.getItems().size());
        assertEquals("Дрель", found.getItems().get(0).getName());
        assertEquals(owner, found.getItems().get(0).getOwnerId());
    }

    @Test
    void getAllExcludesOwnAndPaginates() {
        Long u1 = user("r4@b.com");
        Long u2 = user("r5@b.com");
        requestService.create(u1, new ItemRequestDto(null, "x", null, null));
        requestService.create(u1, new ItemRequestDto(null, "y", null, null));
        assertEquals(0, requestService.getAll(u1, 0, 20).size());
        assertEquals(2, requestService.getAll(u2, 0, 20).size());
        assertEquals(1, requestService.getAll(u2, 0, 1).size());
        assertTrue(requestService.getAll(u2, 5, 20).isEmpty());
    }

    @Test
    void getUnknownRequest() {
        Long userId = user("r6@b.com");
        assertThrows(NotFoundException.class, () -> requestService.getById(userId, 999999L));
    }
}