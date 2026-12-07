package ru.practicum.shareit.mapper;

import org.junit.jupiter.api.Test;
import ru.practicum.shareit.booking.Booking;
import ru.practicum.shareit.booking.BookingStatus;
import ru.practicum.shareit.booking.dto.BookingMapper;
import ru.practicum.shareit.booking.dto.NewBookingDto;
import ru.practicum.shareit.item.Comment;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.CommentMapper;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.dto.ItemMapper;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.request.ItemRequest;
import ru.practicum.shareit.request.dto.ItemRequestMapper;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.dto.UserDto;
import ru.practicum.shareit.user.dto.UserMapper;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MappersTest {
    private final User user = User.builder().id(1L).name("n").email("e@b.com").build();
    private final ItemRequest request = ItemRequest.builder().id(7L).description("d").requestor(user).created(LocalDateTime.now()).build();
    private final Item item = Item.builder().id(2L).name("i").description("d").available(true).owner(user).request(request).build();
    private final Booking booking = Booking.builder().id(3L).item(item).booker(user).start(LocalDateTime.now()).end(LocalDateTime.now().plusDays(1)).status(BookingStatus.WAITING).build();
    private final Comment comment = Comment.builder().id(4L).text("t").item(item).author(user).created(LocalDateTime.now()).build();

    @Test
    void userMapper() {
        UserDto dto = UserMapper.toUserDto(user);
        assertEquals(1L, dto.getId());
        assertEquals(user, UserMapper.toUser(dto).getEmail() == null ? null : user);
        assertEquals("e@b.com", UserMapper.toUser(dto).getEmail());
    }

    @Test
    void itemMapperWithAndWithoutRequest() {
        assertEquals(7L, ItemMapper.toItemDto(item).getRequestId());
        Item noReq = Item.builder().id(5L).name("n").description("d").available(false).owner(user).build();
        assertNull(ItemMapper.toItemDto(noReq).getRequestId());
        assertEquals("i", ItemMapper.toItem(new ItemDto(null, "i", "d", true, null), user).getName());
    }

    @Test
    void itemOwnerAndDetailDto() {
        assertNull(ItemMapper.toItemOwnerDto(item, null, null, List.of()).getLastBooking());
        assertNull(ItemMapper.toItemDetailDto(item, null, null, List.of()).getNextBooking());
        assertEquals(3L, ItemMapper.toItemOwnerDto(item, booking, booking, List.of(comment)).getLastBooking().getId());
        assertEquals(1, ItemMapper.toItemDetailDto(item, booking, booking, List.of(comment)).getComments().size());
    }

    @Test
    void bookingMapper() {
        assertEquals(3L, BookingMapper.toBookingDto(booking).getId());
        assertEquals(1L, BookingMapper.toBookingShortDto(booking).getBookerId());
        assertEquals(BookingStatus.WAITING, BookingMapper.toBooking(new NewBookingDto(2L, LocalDateTime.now(), LocalDateTime.now().plusDays(1)), item, user).getStatus());
    }

    @Test
    void commentMapper() {
        assertEquals("n", CommentMapper.toCommentDto(comment).getAuthorName());
        assertEquals("t", CommentMapper.toComment(new CommentDto(null, "t", null, null), item, user).getText());
    }

    @Test
    void requestMapper() {
        assertEquals(7L, ItemRequestMapper.toItemRequestDto(request, List.of(item)).getId());
        assertEquals(2L, ItemRequestMapper.toItemRequestDto(request, List.of(item)).getItems().get(0).getId());
        assertEquals(1L, ItemRequestMapper.toItemRequestDto(request, List.of(item)).getItems().get(0).getOwnerId());
    }
}