package ru.practicum.shareit.user;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.exception.ConflictException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.exception.ValidationException;
import ru.practicum.shareit.user.dto.UserDto;
import ru.practicum.shareit.user.dto.UserMapper;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    @Transactional
    public UserDto create(UserDto dto) {
        if (dto.getName() == null || dto.getName().isBlank()) {
            throw new ValidationException("Имя пользователя не может быть пустым");
        }
        if (dto.getEmail() == null || dto.getEmail().isBlank()) {
            throw new ValidationException("Email не может быть пустым");
        }
        userRepository.findByEmailIgnoreCase(dto.getEmail()).ifPresent(u -> {
            throw new ConflictException("Пользователь с email " + dto.getEmail() + " уже существует");
        });
        return UserMapper.toUserDto(userRepository.save(UserMapper.toUser(dto)));
    }

    @Override
    @Transactional
    public UserDto update(Long userId, UserDto dto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь с id " + userId + " не найден"));
        if (dto.getEmail() != null) {
            if (dto.getEmail().isBlank()) {
                throw new ValidationException("Email не может быть пустым");
            }
            userRepository.findByEmailIgnoreCase(dto.getEmail())
                    .filter(u -> !u.getId().equals(userId))
                    .ifPresent(u -> {
                        throw new ConflictException("Email " + dto.getEmail() + " уже занят другим пользователем");
                    });
            user.setEmail(dto.getEmail());
        }
        if (dto.getName() != null) {
            if (dto.getName().isBlank()) {
                throw new ValidationException("Имя пользователя не может быть пустым");
            }
            user.setName(dto.getName());
        }
        return UserMapper.toUserDto(userRepository.save(user));
    }

    @Override
    public UserDto getById(Long userId) {
        return UserMapper.toUserDto(userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь с id " + userId + " не найден")));
    }

    @Override
    public List<UserDto> getAll() {
        return userRepository.findAll(Sort.by(Sort.Direction.ASC, "id")).stream()
                .map(UserMapper::toUserDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void delete(Long userId) {
        userRepository.deleteById(userId);
    }
}