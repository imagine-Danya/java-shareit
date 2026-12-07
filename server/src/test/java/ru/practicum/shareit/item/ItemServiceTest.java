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
import ru.practicum.shareit.request.ItemRequest;
import ru.practicum.shareit.request.ItemRequestRepository;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserRepository;
import ru.practicum.shareit.user.UserService;
import ru.practicum.shareit.user.dto.UserDto;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class ItemServiceTest {
    @Autowired
    ItemService itemService;
    @Autowired
    UserService userService;
    @Autowired
    UserRepository userRepository;
    @Autowired
    ItemRepository itemRepository;
    @Autowired
    BookingRepository bookingRepository;
    @Autowired
    ItemRequestRepository requestRepository;

    private Long user(String e) {
        return userService.create(new UserDto(null, "n", e)).getId();
    }

    @Test
    void createWithRequestAndValidations() {
        Long o = user("i1@b.com");
        User owner = userRepository.findById(o).orElseThrow();
        ItemRequest req = requestRepository.save(ItemRequest.builder().description("d").requestor(owner).created(LocalDateTime.now()).build());
        assertNotNull(itemService.create(o, new ItemDto(null, "n", "d", true, req.getId())).getRequestId());
        assertThrows(NotFoundException.class, () -> itemService.create(o, new ItemDto(null, "n", "d", true, 999999L)));
        assertThrows(NotFoundException.class, () -> itemService.create(999999L, new ItemDto(null, "n", "d", true, null)));
    }

    @Test
    void updateValidations() {
        Long o = user("i2@b.com");
        Long other = user("i3@b.com");
        Long id = itemService.create(o, new ItemDto(null, "n", "d", true, null)).getId();
        assertThrows(NotFoundException.class, () -> itemService.update(other, id, new ItemDto(null, "x", null, null, null)));
        assertThrows(NotFoundException.class, () -> itemService.update(o, 999999L, new ItemDto(null, "x", null, null, null)));
        assertThrows(ValidationException.class, () -> itemService.update(o, id, new ItemDto(null, " ", null, null, null)));
        assertThrows(ValidationException.class, () -> itemService.update(o, id, new ItemDto(null, null, " ", null, null)));
        assertEquals(false, itemService.update(o, id, new ItemDto(null, null, null, false, null)).getAvailable());
    }

    @Test
    void ownerBookingsAndComments() {
        Long o = user("i4@b.com");
        Long b = user("i5@b.com");
        Long id = itemService.create(o, new ItemDto(null, "n", "d", true, null)).getId();
        Item it = itemRepository.findById(id).orElseThrow();
        User booker = userRepository.findById(b).orElseThrow();
        LocalDateTime now = LocalDateTime.now();
        bookingRepository.save(Booking.builder().item(it).booker(booker).start(now.minusDays(2)).end(now.minusDays(1)).status(BookingStatus.APPROVED).build());
        bookingRepository.save(Booking.builder().item(it).booker(booker).start(now.plusDays(1)).end(now.plusDays(2)).status(BookingStatus.APPROVED).build());
        assertNotNull(itemService.getById(o, id).getLastBooking());
        assertNotNull(itemService.getById(o, id).getNextBooking());
        assertNull(itemService.getById(b, id).getLastBooking());
        assertEquals(1, itemService.getAllByOwner(o).size());
        assertThrows(ValidationException.class, () -> itemService.addComment(b, id, new CommentDto(null, " ", null, null)));
        assertEquals("t", itemService.addComment(b, id, new CommentDto(null, "t", null, null)).getText());
        assertThrows(NotFoundException.class, () -> itemService.addComment(b, 999999L, new CommentDto(null, "t", null, null)));
        assertThrows(NotFoundException.class, () -> itemService.getById(o, 999999L));
        assertThrows(NotFoundException.class, () -> itemService.getAllByOwner(999999L));
        assertThrows(NotFoundException.class, () -> itemService.search(999999L, "x"));
    }
}