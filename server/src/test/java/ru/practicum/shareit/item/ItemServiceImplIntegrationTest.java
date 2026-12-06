package ru.practicum.shareit.item;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.booking.Booking;
import ru.practicum.shareit.booking.BookingRepository;
import ru.practicum.shareit.booking.BookingStatus;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.exception.ValidationException;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserRepository;
import ru.practicum.shareit.user.UserService;
import ru.practicum.shareit.user.dto.UserDto;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class ItemServiceImplIntegrationTest {

    @Autowired
    private ItemService itemService;
    @Autowired
    private UserService userService;
    @Autowired
    private ItemRepository itemRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private BookingRepository bookingRepository;

    private Long user(String email) {
        return userService.create(new UserDto(null, "n", email)).getId();
    }

    @Test
    void createGetAndSearch() {
        Long owner = user("o1@b.com");
        ItemDto item = itemService.create(owner, new ItemDto(null, "Дрель", "мощная дрель", true, null));
        assertEquals("Дрель", itemService.getById(owner, item.getId()).getName());
        assertEquals(1, itemService.getAllByOwner(owner).size());
        assertEquals(1, itemService.search(owner, "дре").size());
        assertTrue(itemService.search(owner, "").isEmpty());
    }

    @Test
    void searchSkipsUnavailable() {
        Long owner = user("o2@b.com");
        itemService.create(owner, new ItemDto(null, "Отвертка", "описание", false, null));
        assertTrue(itemService.search(owner, "отвер").isEmpty());
    }

    @Test
    void updateOnlyOwner() {
        Long owner = user("o3@b.com");
        Long other = user("o4@b.com");
        ItemDto item = itemService.create(owner, new ItemDto(null, "n", "d", true, null));
        assertEquals("x", itemService.update(owner, item.getId(), new ItemDto(null, "x", null, null, null)).getName());
        assertThrows(NotFoundException.class,
                () -> itemService.update(other, item.getId(), new ItemDto(null, "y", null, null, null)));
    }

    @Test
    void commentOnlyAfterFinishedRent() {
        Long owner = user("o5@b.com");
        Long booker = user("b1@b.com");
        ItemDto item = itemService.create(owner, new ItemDto(null, "n", "d", true, null));

        assertThrows(ValidationException.class,
                () -> itemService.addComment(booker, item.getId(), new CommentDto(null, "t", null, null)));

        Item itemEntity = itemRepository.findById(item.getId()).orElseThrow();
        User bookerEntity = userRepository.findById(booker).orElseThrow();
        bookingRepository.save(Booking.builder()
                .item(itemEntity).booker(bookerEntity)
                .start(LocalDateTime.now().minusDays(2))
                .end(LocalDateTime.now().minusDays(1))
                .status(BookingStatus.APPROVED).build());

        CommentDto comment = itemService.addComment(booker, item.getId(), new CommentDto(null, "t", null, null));
        assertEquals("t", comment.getText());
        assertEquals(1, itemService.getById(booker, item.getId()).getComments().size());
    }
}