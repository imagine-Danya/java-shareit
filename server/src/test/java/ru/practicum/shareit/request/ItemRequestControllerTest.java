package ru.practicum.shareit.request;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.request.dto.ItemRequestDto;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ItemRequestController.class)
class ItemRequestControllerTest {

    private static final String H = "X-Sharer-User-Id";
    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper om;
    @MockBean
    private ItemRequestService requestService;

    @Test
    void create() throws Exception {
        when(requestService.create(anyLong(), any())).thenReturn(new ItemRequestDto(1L, "d", null, List.of()));
        mvc.perform(post("/requests").header(H, 1).contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(new ItemRequestDto(null, "d", null, null))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void createWithoutHeader() throws Exception {
        mvc.perform(post("/requests").contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(new ItemRequestDto(null, "d", null, null))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getOwn() throws Exception {
        when(requestService.getOwn(anyLong())).thenReturn(List.of());
        mvc.perform(get("/requests").header(H, 1)).andExpect(status().isOk());
    }

    @Test
    void getAll() throws Exception {
        when(requestService.getAll(anyLong(), anyInt(), anyInt())).thenReturn(List.of());
        mvc.perform(get("/requests/all").header(H, 1).param("from", "0").param("size", "20"))
                .andExpect(status().isOk());
    }

    @Test
    void getById() throws Exception {
        when(requestService.getById(anyLong(), anyLong())).thenReturn(new ItemRequestDto(1L, "d", null, List.of()));
        mvc.perform(get("/requests/1").header(H, 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isArray());
    }

    @Test
    void getUnknown() throws Exception {
        when(requestService.getById(anyLong(), anyLong())).thenThrow(new NotFoundException("no"));
        mvc.perform(get("/requests/9").header(H, 1)).andExpect(status().isNotFound());
    }
}