package ru.practicum.shareit.user;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.user.dto.UserDto;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper om;
    @MockBean
    private UserService userService;

    @Test
    void create() throws Exception {
        when(userService.create(any())).thenReturn(new UserDto(1L, "n", "a@b.com"));
        mvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(new UserDto(null, "n", "a@b.com"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void update() throws Exception {
        when(userService.update(anyLong(), any())).thenReturn(new UserDto(1L, "new", "a@b.com"));
        mvc.perform(patch("/users/1").contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(new UserDto(null, "new", null))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("new"));
    }

    @Test
    void getById() throws Exception {
        when(userService.getById(anyLong())).thenReturn(new UserDto(1L, "n", "a@b.com"));
        mvc.perform(get("/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("a@b.com"));
    }

    @Test
    void getUnknown() throws Exception {
        when(userService.getById(anyLong())).thenThrow(new NotFoundException("no"));
        mvc.perform(get("/users/9")).andExpect(status().isNotFound());
    }

    @Test
    void getAll() throws Exception {
        when(userService.getAll()).thenReturn(List.of(new UserDto(1L, "n", "a@b.com")));
        mvc.perform(get("/users")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void deleteOk() throws Exception {
        mvc.perform(delete("/users/1")).andExpect(status().isOk());
        verify(userService).delete(1L);
    }

    @Test
    void conflict409() throws Exception {
        when(userService.create(any())).thenThrow(new ru.practicum.shareit.exception.ConflictException("dup"));
        mvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(new UserDto(null, "n", "a@b.com"))))
                .andExpect(status().isConflict());
    }

    @Test
    void validation400() throws Exception {
        when(userService.create(any())).thenThrow(new ru.practicum.shareit.exception.ValidationException("bad"));
        mvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(new UserDto(null, "n", "a@b.com"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void internal500() throws Exception {
        when(userService.getById(anyLong())).thenThrow(new RuntimeException("boom"));
        mvc.perform(get("/users/1")).andExpect(status().isInternalServerError());
    }
}