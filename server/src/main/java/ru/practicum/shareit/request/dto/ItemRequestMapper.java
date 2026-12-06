package ru.practicum.shareit.request.dto;

import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.request.ItemRequest;

import java.util.List;
import java.util.stream.Collectors;

public class ItemRequestMapper {
    public static ItemRequestDto toItemRequestDto(ItemRequest r, List<Item> items) {
        return new ItemRequestDto(r.getId(), r.getDescription(), r.getCreated(),
                items.stream()
                        .map(i -> new ItemShortDto(i.getId(), i.getName(), i.getOwner().getId()))
                        .collect(Collectors.toList()));
    }
}