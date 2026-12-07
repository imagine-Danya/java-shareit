package ru.practicum.shareit.booking;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.booking.dto.NewBookingDto;
import ru.practicum.shareit.exception.ForbiddenException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.exception.ValidationException;
import ru.practicum.shareit.item.ItemRepository;
import ru.practicum.shareit.item.ItemService;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserRepository;
import ru.practicum.shareit.user.UserService;
import ru.practicum.shareit.user.dto.UserDto;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class BookingServiceTest {

    @Autowired
    private BookingService bookingService;
    @Autowired
    private UserService userService;
    @Autowired
    private ItemService itemService;
    @Autowired
    private BookingRepository bookingRepository;
    @Autowired
    private ItemRepository itemRepository;
    @Autowired
    private UserRepository userRepository;

    private Long user(String email) {
        return userService.create(new UserDto(null, "n", email)).getId();
    }

    private Long item(Long owner, boolean available) {
        return itemService.create(owner, new ItemDto(null, "n", "d", available, null)).getId();
    }

    private void save(Long itemId, Long booker, LocalDateTime start, LocalDateTime end, BookingStatus status) {
        Item it = itemRepository.findById(itemId).orElseThrow();
        User b = userRepository.findById(booker).orElseThrow();
        bookingRepository.save(Booking.builder()
                .item(it).booker(b).start(start).end(end).status(status).build());
    }

    @Test
    void allStates() {
        Long o = user("s1@b.com");
        Long b = user("s2@b.com");
        Long it = item(o, true);
        LocalDateTime now = LocalDateTime.now();
        save(it, b, now.plusDays(1), now.plusDays(2), BookingStatus.WAITING);
        save(it, b, now.minusDays(2), now.minusDays(1), BookingStatus.APPROVED);
        save(it, b, now.minusDays(1), now.plusDays(1), BookingStatus.APPROVED);
        save(it, b, now.plusDays(3), now.plusDays(4), BookingStatus.REJECTED);

        assertEquals(4, bookingService.getUserBookings(b, "ALL").size());
        assertEquals(2, bookingService.getUserBookings(b, "FUTURE").size());
        assertEquals(1, bookingService.getUserBookings(b, "PAST").size());
        assertEquals(1, bookingService.getUserBookings(b, "CURRENT").size());
        assertEquals(1, bookingService.getUserBookings(b, "WAITING").size());
        assertEquals(1, bookingService.getUserBookings(b, "REJECTED").size());
        assertEquals(4, bookingService.getOwnerBookings(o, "ALL").size());
        assertEquals(1, bookingService.getOwnerBookings(o, "CURRENT").size());
        assertThrows(ValidationException.class, () -> bookingService.getUserBookings(b, "FOO"));
        assertThrows(NotFoundException.class, () -> bookingService.getUserBookings(999999L, "ALL"));
    }

    @Test
    void createValidations() {
        Long o = user("s3@b.com");
        Long b = user("s4@b.com");
        Long av = item(o, true);
        Long un = item(o, false);
        LocalDateTime f = LocalDateTime.now().plusDays(1);

        assertThrows(ValidationException.class,
                () -> bookingService.create(b, new NewBookingDto(un, f, f.plusDays(1))));
        assertThrows(NotFoundException.class,
                () -> bookingService.create(o, new NewBookingDto(av, f, f.plusDays(1))));
        assertThrows(NotFoundException.class,
                () -> bookingService.create(999999L, new NewBookingDto(av, f, f.plusDays(1))));
        assertThrows(NotFoundException.class,
                () -> bookingService.create(b, new NewBookingDto(999999L, f, f.plusDays(1))));
        assertThrows(ValidationException.class,
                () -> bookingService.create(b, new NewBookingDto(av, f, f)));
        assertThrows(ValidationException.class,
                () -> bookingService.create(b, new NewBookingDto(av, f.minusDays(3), f.minusDays(2))));
        assertThrows(ValidationException.class,
                () -> bookingService.create(b, new NewBookingDto(av, f.minusDays(1), f.plusDays(1))));
        assertThrows(ValidationException.class,
                () -> bookingService.create(b, new NewBookingDto(av, null, f)));
    }

    @Test
    void approveAndGetBranches() {
        Long o = user("s5@b.com");
        Long b = user("s6@b.com");
        Long third = user("s7@b.com");
        Long it = item(o, true);
        LocalDateTime f = LocalDateTime.now().plusDays(1);
        Long id = bookingService.create(b, new NewBookingDto(it, f, f.plusDays(1))).getId();

        assertThrows(ForbiddenException.class, () -> bookingService.approve(b, id, true));
        assertThrows(NotFoundException.class, () -> bookingService.approve(o, 999999L, true));
        assertEquals(BookingStatus.REJECTED, bookingService.approve(o, id, false).getStatus());
        assertThrows(ValidationException.class, () -> bookingService.approve(o, id, true));
        assertThrows(NotFoundException.class, () -> bookingService.getById(third, id));
        assertThrows(NotFoundException.class, () -> bookingService.getById(b, 999999L));
        assertEquals(id, bookingService.getById(o, id).getId());
    }
}