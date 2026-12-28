package ru.practicum.shareit.request;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.ItemRepository;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.request.dto.ItemRequestCreateDto;
import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.request.dto.ItemResponseDto;
import ru.practicum.shareit.request.model.ItemRequest;
import ru.practicum.shareit.user.UserRepository;
import ru.practicum.shareit.user.model.User;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ItemRequestServiceImpl implements ItemRequestService {
    private final UserRepository userRepository;
    private final ItemRequestRepository itemRequestRepository;
    private final ItemRepository itemRepository;

    private final ItemRequestMapper itemRequestMapper;

    @Override
    public ItemRequestDto create(Long userId, ItemRequestCreateDto dto) {
        log.info("Запрос на создание запроса о предмете");
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь не найден"));

        ItemRequest itemRequest = itemRequestMapper.toItemRequest(dto);
        itemRequest.setRequester(user);
        itemRequest.setCreated(LocalDateTime.now());

        ItemRequest savedRequest = itemRequestRepository.save(itemRequest);
        ItemRequestDto result = itemRequestMapper.toDto(savedRequest);

        result.setItems(List.of());

        log.info("Пользователь с Id {} создал запрос с Id: {}", userId, savedRequest.getId());
        return result;
    }

    @Override
    public List<ItemRequestDto> getMyItemRequest(Long userId) {
        log.info("Запрос на получение списка запросов пользователя с Id: {}", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь не найден"));

        List<ItemRequest> requests = itemRequestRepository.findAllByRequesterIdOrderByCreatedDesc(userId);

        List<ItemRequestDto> result = new ArrayList<>();

        if (!requests.isEmpty()) {
            for (ItemRequest request : requests) {
                List<ItemResponseDto> answers = new ArrayList<>();
                ItemRequestDto itemRequestDto = itemRequestMapper.toDto(request);
                List<Item> requestItems = itemRepository.findByRequestId(request.getId());

                for (Item item : requestItems) {
                    ItemResponseDto itemResponseDto = itemRequestMapper.toItemResponse(item);
                    answers.add(itemResponseDto);
                }

                itemRequestDto.setItems(answers);
                result.add(itemRequestDto);
            }
        }
        log.info("Найдено {} запросов для пользователя с id {}", result.size(), userId);
        return result;
    }

    @Override
    public List<ItemRequestDto> getAllItemRequest(Long userId) {
        log.info("Получение списка запросов других пользователей, кроме пользователя с Id: {}", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь не найден"));

        List<ItemRequest> requests = itemRequestRepository.findAllByRequesterIdNotOrderByCreatedDesc(userId);

        List<ItemRequestDto> result = new ArrayList<>();

        if (!requests.isEmpty()) {
            for (ItemRequest request : requests) {
                List<ItemResponseDto> answers = new ArrayList<>();
                ItemRequestDto itemRequestDto = itemRequestMapper.toDto(request);
                List<Item> requestItems = itemRepository.findByRequestId(request.getId());

                for (Item item : requestItems) {
                    ItemResponseDto itemResponseDto = itemRequestMapper.toItemResponse(item);
                    answers.add(itemResponseDto);
                }

                itemRequestDto.setItems(answers);
                result.add(itemRequestDto);
            }
        }
        log.info("Найдено {} запросов", result.size());
        return result;
    }

    @Override
    public ItemRequestDto getById(Long userId, Long requestId) {
        log.info("Получение запроса с id {} пользователем с id {}",  requestId, userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь не найден"));

        ItemRequest request = itemRequestRepository.findById(requestId)
                .orElseThrow(() -> new NotFoundException("Запрос не найден"));

        List<Item> requestItems = itemRepository.findByRequestId(request.getId());
        List<ItemResponseDto> answers = new ArrayList<>();

        for (Item item : requestItems) {
            ItemResponseDto itemResponseDto = itemRequestMapper.toItemResponse(item);
            answers.add(itemResponseDto);
        }

        ItemRequestDto requestDto = itemRequestMapper.toDto(request);
        requestDto.setItems(answers);
        log.info("Запрос с id {} получен", requestId);
        return requestDto;
    }
}
