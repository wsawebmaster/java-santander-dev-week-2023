package me.dio.service.impl;

import me.dio.domain.model.Account;
import me.dio.domain.model.Card;
import me.dio.domain.model.User;
import me.dio.domain.repository.UserRepository;
import me.dio.service.UserService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public List<User> findAll() {
        return userRepository.findAll(Sort.by("id"));
    }

    @Override
    public User findById(Long id) {
        return userRepository.findById(id).orElseThrow(NoSuchElementException::new);
    }

    @Override
    public User create(User userToCreate) {
        requireData(userToCreate);
        rejectRepeated(userRepository.existsByAccountNumber(userToCreate.getAccount().getNumber()), "Account");
        rejectRepeated(userRepository.existsByCardNumber(userToCreate.getCard().getNumber()), "Card");
        return userRepository.save(userToCreate);
    }

    // Troca todos os dados, mas mantém os ids do usuário, da conta e do cartão
    @Override
    @Transactional
    public User update(Long id, User userToUpdate) {
        var user = findByIdForChange(id);
        requireData(userToUpdate);
        var newAccount = userToUpdate.getAccount();
        var newCard = userToUpdate.getCard();
        rejectRepeated(userRepository.existsByAccountNumberAndIdNot(newAccount.getNumber(), id), "Account");
        rejectRepeated(userRepository.existsByCardNumberAndIdNot(newCard.getNumber(), id), "Card");

        user.setName(userToUpdate.getName());
        if (user.getAccount() == null) {
            user.setAccount(new Account());
        }
        user.getAccount().setNumber(newAccount.getNumber());
        user.getAccount().setAgency(newAccount.getAgency());
        user.getAccount().setBalance(newAccount.getBalance());
        user.getAccount().setLimit(newAccount.getLimit());
        if (user.getCard() == null) {
            user.setCard(new Card());
        }
        user.getCard().setNumber(newCard.getNumber());
        user.getCard().setLimit(newCard.getLimit());
        replaceItems(user.getFeatures(), userToUpdate.getFeatures());
        replaceItems(user.getNews(), userToUpdate.getNews());
        return userRepository.saveAndFlush(user);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        userRepository.delete(findByIdForChange(id));
    }

    private User findByIdForChange(Long id) {
        return userRepository.findByIdForChange(id).orElseThrow(NoSuchElementException::new);
    }

    private static <T> void replaceItems(List<T> current, List<T> replacement) {
        current.clear();
        if (replacement != null) {
            current.addAll(replacement);
        }
    }

    private static void requireData(User user) {
        requireText(user.getName(), "Name");
        requireText(user.getAccount() == null ? null : user.getAccount().getNumber(), "Account number");
        requireText(user.getCard() == null ? null : user.getCard().getNumber(), "Card number");
    }

    private static void rejectRepeated(boolean repeated, String field) {
        if (repeated) {
            throw new IllegalArgumentException("This " + field + " number already exists.");
        }
    }

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required.");
        }
    }
}
