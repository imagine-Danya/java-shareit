package ru.practicum.shareit.booking;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.dto.NewBookingDto;
import ru.practicum.shareit.exception.ForbiddenException;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookingController.class)
class BookingControllerTest {

    private static final String H = "X-Sharer-User-Id";
    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper om;
    @MockBean
    private BookingService bookingService;

    @Test
    void create() throws Exception {
        when(bookingService.create(anyLong(), any()))
                .thenReturn(BookingDto.builder().id(1L).status(BookingStatus.WAITING).build());
        mvc.perform(post("/bookings").header(H, 1).contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(new NewBookingDto(1L,
                                LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2)))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("WAITING"));
    }

    @Test
    void createWithoutHeader() throws Exception {
        mvc.perform(post("/bookings").contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(new NewBookingDto(1L,
                                LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2)))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void approve() throws Exception {
        when(bookingService.approve(anyLong(), anyLong(), anyBoolean()))
                .thenReturn(BookingDto.builder().id(1L).status(BookingStatus.APPROVED).build());
        mvc.perform(patch("/bookings/1").header(H, 1).param("approved", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    void approveForbidden() throws Exception {
        when(bookingService.approve(anyLong(), anyLong(), anyBoolean())).thenThrow(new ForbiddenException("no"));
        mvc.perform(patch("/bookings/1").header(H, 2).param("approved", "true"))
                .andExpect(status().isForbidden());
    }

    @Test
    void getById() throws Exception {
        when(bookingService.getById(anyLong(), anyLong()))
                .thenReturn(BookingDto.builder().id(1L).status(BookingStatus.WAITING).build());
        mvc.perform(get("/bookings/1").header(H, 1)).andExpect(status().isOk());
    }

    @Test
    void getUserBookings() throws Exception {
        when(bookingService.getUserBookings(anyLong(), any())).thenReturn(List.of());
        mvc.perform(get("/bookings").header(H, 1)).andExpect(status().isOk());
    }

    @Test
    void getOwnerBookings() throws Exception {
        when(bookingService.getOwnerBookings(anyLong(), any())).thenReturn(List.of());
        mvc.perform(get("/bookings/owner").header(H, 1)).andExpect(status().isOk());
    }
}