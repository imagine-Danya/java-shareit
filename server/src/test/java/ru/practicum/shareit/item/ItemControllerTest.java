package ru.practicum.shareit.item;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDetailDto;
import ru.practicum.shareit.item.dto.ItemDto;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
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
    private ItemService itemService;

    @Test
    void create() throws Exception {
        when(itemService.create(anyLong(), any())).thenReturn(new ItemDto(1L, "n", "d", true, null));
        mvc.perform(post("/items").header(H, 1).contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(new ItemDto(null, "n", "d", true, null))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void createWithoutHeader() throws Exception {
        mvc.perform(post("/items").contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(new ItemDto(null, "n", "d", true, null))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void update() throws Exception {
        when(itemService.update(anyLong(), anyLong(), any())).thenReturn(new ItemDto(1L, "x", "d", true, null));
        mvc.perform(patch("/items/1").header(H, 1).contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(new ItemDto(null, "x", null, null, null))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("x"));
    }

    @Test
    void getById() throws Exception {
        when(itemService.getById(anyLong(), anyLong()))
                .thenReturn(new ItemDetailDto(1L, "n", "d", true, null, null, null, List.of()));
        mvc.perform(get("/items/1").header(H, 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.comments").isArray());
    }

    @Test
    void getUnknown() throws Exception {
        when(itemService.getById(anyLong(), anyLong())).thenThrow(new NotFoundException("no"));
        mvc.perform(get("/items/9").header(H, 1)).andExpect(status().isNotFound());
    }

    @Test
    void getAllByOwner() throws Exception {
        when(itemService.getAllByOwner(anyLong())).thenReturn(List.of());
        mvc.perform(get("/items").header(H, 1)).andExpect(status().isOk());
    }

    @Test
    void search() throws Exception {
        when(itemService.search(anyLong(), any())).thenReturn(List.of());
        mvc.perform(get("/items/search").header(H, 1).param("text", "x")).andExpect(status().isOk());
    }

    @Test
    void addComment() throws Exception {
        when(itemService.addComment(anyLong(), anyLong(), any())).thenReturn(new CommentDto(1L, "t", "n", null));
        mvc.perform(post("/items/1/comment").header(H, 1).contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(new CommentDto(null, "t", null, null))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value("t"));
    }
}