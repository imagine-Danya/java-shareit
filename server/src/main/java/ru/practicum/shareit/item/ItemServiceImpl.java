package ru.practicum.shareit.item;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.booking.Booking;
import ru.practicum.shareit.booking.BookingRepository;
import ru.practicum.shareit.booking.BookingStatus;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.exception.ValidationException;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.CommentMapper;
import ru.practicum.shareit.item.dto.ItemDetailDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.dto.ItemMapper;
import ru.practicum.shareit.item.dto.ItemOwnerDto;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.request.ItemRequest;
import ru.practicum.shareit.request.ItemRequestRepository;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ItemServiceImpl implements ItemService {

    private final ItemRepository itemRepository;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final CommentRepository commentRepository;
    private final ItemRequestRepository itemRequestRepository;

    @Override
    @Transactional
    public ItemDto create(Long userId, ItemDto dto) {
        User owner = getUser(userId);
        Item item = ItemMapper.toItem(dto, owner);
        if (dto.getRequestId() != null) {
            ItemRequest request = itemRequestRepository.findById(dto.getRequestId())
                    .orElseThrow(() -> new NotFoundException("Запрос с id " + dto.getRequestId() + " не найден"));
            item.setRequest(request);
        }
        return ItemMapper.toItemDto(itemRepository.save(item));
    }

    @Override
    @Transactional
    public ItemDto update(Long userId, Long itemId, ItemDto dto) {
        getUser(userId);
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new NotFoundException("Вещь с id " + itemId + " не найдена"));
        if (!item.getOwner().getId().equals(userId)) {
            throw new NotFoundException("Редактировать вещь может только её владелец");
        }
        if (dto.getName() != null) {
            if (dto.getName().isBlank()) {
                throw new ValidationException("Название вещи не может быть пустым");
            }
            item.setName(dto.getName());
        }
        if (dto.getDescription() != null) {
            if (dto.getDescription().isBlank()) {
                throw new ValidationException("Описание вещи не может быть пустым");
            }
            item.setDescription(dto.getDescription());
        }
        if (dto.getAvailable() != null) {
            item.setAvailable(dto.getAvailable());
        }
        return ItemMapper.toItemDto(itemRepository.save(item));
    }

    @Override
    public ItemDetailDto getById(Long userId, Long itemId) {
        getUser(userId);
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new NotFoundException("Вещь с id " + itemId + " не найдена"));
        List<Comment> comments = commentRepository.findAllByItemIdOrderByCreatedDesc(itemId);
        Booking last = null;
        Booking next = null;
        if (userId.equals(item.getOwner().getId())) {
            LocalDateTime now = LocalDateTime.now();
            last = bookingRepository
                    .findFirstByItemIdAndStatusAndStartIsBeforeOrderByEndDesc(itemId, BookingStatus.APPROVED, now)
                    .orElse(null);
            next = bookingRepository
                    .findFirstByItemIdAndStatusAndStartIsAfterOrderByStartAsc(itemId, BookingStatus.APPROVED, now)
                    .orElse(null);
        }
        return ItemMapper.toItemDetailDto(item, last, next, comments);
    }

    @Override
    public List<ItemOwnerDto> getAllByOwner(Long userId) {
        getUser(userId);
        return itemRepository.findAllByOwnerIdOrderByIdAsc(userId).stream()
                .map(item -> {
                    LocalDateTime now = LocalDateTime.now();
                    Booking last = bookingRepository
                            .findFirstByItemIdAndStatusAndStartIsBeforeOrderByEndDesc(item.getId(), BookingStatus.APPROVED, now)
                            .orElse(null);
                    Booking next = bookingRepository
                            .findFirstByItemIdAndStatusAndStartIsAfterOrderByStartAsc(item.getId(), BookingStatus.APPROVED, now)
                            .orElse(null);
                    List<Comment> comments = commentRepository.findAllByItemIdOrderByCreatedDesc(item.getId());
                    return ItemMapper.toItemOwnerDto(item, last, next, comments);
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<ItemDto> search(Long userId, String text) {
        getUser(userId);
        if (text == null || text.isBlank()) {
            return List.of();
        }
        return itemRepository.search(text).stream()
                .map(ItemMapper::toItemDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public CommentDto addComment(Long userId, Long itemId, CommentDto dto) {
        User author = getUser(userId);
        if (dto.getText() == null || dto.getText().isBlank()) {
            throw new ValidationException("Текст комментария не может быть пустым");
        }
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new NotFoundException("Вещь с id " + itemId + " не найдена"));
        boolean rented = bookingRepository.existsByBookerIdAndItemIdAndStatusAndEndIsBefore(
                userId, itemId, BookingStatus.APPROVED, LocalDateTime.now());
        if (!rented) {
            throw new ValidationException("Отзыв может оставить только арендатор после окончания аренды");
        }
        return CommentMapper.toCommentDto(commentRepository.save(CommentMapper.toComment(dto, item, author)));
    }

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь с id " + userId + " не найден"));
    }
}