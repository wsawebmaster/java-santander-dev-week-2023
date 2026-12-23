package me.dio.service.impl;

import me.dio.domain.model.User;
import me.dio.domain.repository.UserRepository;
import me.dio.service.UserService;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User findById(Long id) {
        return userRepository.findById(id).orElseThrow(NoSuchElementException::new);
    }

    @Override
    public User create(User userToCreate) {
        requireText(userToCreate.getName(), "Name");
        var account = userToCreate.getAccount();
        requireText(account == null ? null : account.getNumber(), "Account number");
        var card = userToCreate.getCard();
        requireText(card == null ? null : card.getNumber(), "Card number");

        if (userRepository.existsByAccountNumber(account.getNumber())) {
            throw new IllegalArgumentException("This Account number already exists.");
        }
        if (userRepository.existsByCardNumber(card.getNumber())) {
            throw new IllegalArgumentException("This Card number already exists.");
        }
        return userRepository.save(userToCreate);
    }

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required.");
        }
    }
}
