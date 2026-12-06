package ru.practicum.shareit.booking;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.dto.NewBookingDto;
import ru.practicum.shareit.exception.ForbiddenException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.exception.ValidationException;
import ru.practicum.shareit.item.ItemService;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.user.UserService;
import ru.practicum.shareit.user.dto.UserDto;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class BookingServiceImplIntegrationTest {

    @Autowired
    private BookingService bookingService;
    @Autowired
    private UserService userService;
    @Autowired
    private ItemService itemService;

    private Long user(String email) {
        return userService.create(new UserDto(null, "n", email)).getId();
    }

    private Long item(Long owner, boolean available) {
        return itemService.create(owner, new ItemDto(null, "n", "d", available, null)).getId();
    }

    @Test
    void createApproveAndGet() {
        Long owner = user("bo1@b.com");
        Long booker = user("bb1@b.com");
        Long itemId = item(owner, true);

        BookingDto created = bookingService.create(booker, new NewBookingDto(itemId,
                LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2)));
        assertEquals(BookingStatus.WAITING, created.getStatus());

        assertThrows(ForbiddenException.class, () -> bookingService.approve(booker, created.getId(), true));
        assertEquals(BookingStatus.APPROVED, bookingService.approve(owner, created.getId(), true).getStatus());

        assertEquals(created.getId(), bookingService.getById(booker, created.getId()).getId());
        assertEquals(created.getId(), bookingService.getById(owner, created.getId()).getId());
        assertEquals(1, bookingService.getUserBookings(booker, "ALL").size());
        assertEquals(1, bookingService.getOwnerBookings(owner, "FUTURE").size());
    }

    @Test
    void unavailableItem() {
        Long owner = user("bo2@b.com");
        Long booker = user("bb2@b.com");
        Long itemId = item(owner, false);
        assertThrows(ValidationException.class, () -> bookingService.create(booker, new NewBookingDto(itemId,
                LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2))));
    }

    @Test
    void invalidDates() {
        Long owner = user("bo3@b.com");
        Long booker = user("bb3@b.com");
        Long itemId = item(owner, true);
        LocalDateTime future = LocalDateTime.now().plusDays(1);
        assertThrows(ValidationException.class, () -> bookingService.create(booker, new NewBookingDto(itemId, future, future)));
        assertThrows(ValidationException.class, () -> bookingService.create(booker, new NewBookingDto(itemId,
                LocalDateTime.now().minusDays(2), LocalDateTime.now().minusDays(1))));
    }

    @Test
    void unknownUser() {
        Long owner = user("bo4@b.com");
        Long itemId = item(owner, true);
        assertThrows(NotFoundException.class, () -> bookingService.create(999999L, new NewBookingDto(itemId,
                LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2))));
    }
}