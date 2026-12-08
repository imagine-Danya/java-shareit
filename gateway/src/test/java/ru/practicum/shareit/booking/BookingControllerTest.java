package ru.practicum.shareit.booking;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.shareit.booking.dto.BookItemRequestDto;

import java.time.LocalDateTime;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookingController.class)
class BookingControllerTest {

    private static final String H = "X-Sharer-User-Id";
    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper om;
    @MockBean
    private BookingClient client;

    @Test
    void validCreateProxies() throws Exception {
        when(client.bookItem(anyLong(), any())).thenReturn(ResponseEntity.ok(Map.of("id", 1)));
        mvc.perform(post("/bookings").header(H, 1).contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(new BookItemRequestDto(1L,
                                LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2)))))
                .andExpect(status().isOk());
    }

    @Test
    void startEqualsEnd400() throws Exception {
        LocalDateTime t = LocalDateTime.now().plusDays(1);
        mvc.perform(post("/bookings").header(H, 1).contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(new BookItemRequestDto(1L, t, t))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void endInPast400() throws Exception {
        mvc.perform(post("/bookings").header(H, 1).contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(new BookItemRequestDto(1L,
                                LocalDateTime.now().minusDays(2), LocalDateTime.now().minusDays(1)))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void missingStart400() throws Exception {
        mvc.perform(post("/bookings").header(H, 1).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"itemId\":1,\"end\":\"" + LocalDateTime.now().plusDays(2) + "\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unknownState400() throws Exception {
        mvc.perform(get("/bookings").header(H, 1).param("state", "FOO")).andExpect(status().isBadRequest());
    }

    @Test
    void negativeFrom400() throws Exception {
        mvc.perform(get("/bookings").header(H, 1).param("from", "-1")).andExpect(status().isBadRequest());
    }

    @Test
    void approveProxies() throws Exception {
        when(client.approveBooking(anyLong(), anyLong(), anyBoolean())).thenReturn(ResponseEntity.ok(Map.of("id", 1)));
        mvc.perform(patch("/bookings/1").header(H, 1).param("approved", "true")).andExpect(status().isOk());
    }
}