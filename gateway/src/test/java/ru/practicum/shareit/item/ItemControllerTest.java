package ru.practicum.shareit.item;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.shareit.client.ItemClient;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDto;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ItemController.class)
class ItemControllerTest {

    private static final String H = "X-Sharer-User-Id";
    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper om;
    @MockBean
    private ItemClient client;

    @Test
    void validCreateProxies() throws Exception {
        when(client.create(anyLong(), any())).thenReturn(ResponseEntity.ok(Map.of("id", 1)));
        mvc.perform(post("/items").header(H, 1).contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(new ItemDto(null, "n", "d", true, null))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void blankName400() throws Exception {
        mvc.perform(post("/items").header(H, 1).contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(new ItemDto(null, "", "d", true, null))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void missingDescription400() throws Exception {
        mvc.perform(post("/items").header(H, 1).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"n\",\"available\":true}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void missingAvailable400() throws Exception {
        mvc.perform(post("/items").header(H, 1).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"n\",\"description\":\"d\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void missingHeader400() throws Exception {
        mvc.perform(post("/items").contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(new ItemDto(null, "n", "d", true, null))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void blankComment400() throws Exception {
        mvc.perform(post("/items/1/comment").header(H, 1).contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(new CommentDto(""))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void searchProxies() throws Exception {
        when(client.search(anyLong(), any())).thenReturn(ResponseEntity.ok(List.of()));
        mvc.perform(get("/items/search").header(H, 1).param("text", "x")).andExpect(status().isOk());
    }
}