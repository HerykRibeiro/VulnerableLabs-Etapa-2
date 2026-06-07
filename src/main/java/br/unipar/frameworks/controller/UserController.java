package br.unipar.frameworks.controller;

import br.unipar.frameworks.dto.UserResponse;
import br.unipar.frameworks.repository.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping
    public Page<UserResponse> listUsers(@PageableDefault(size = 10) Pageable pageable) {
        return userRepository.findAll(pageable)
                .map(UserResponse::fromEntity);
    }

    @GetMapping("/{id}")
    public UserResponse getUser(@PathVariable Long id) {
        return userRepository.findById(id)
                .map(UserResponse::fromEntity)
                .orElseThrow();
    }

    @GetMapping("/search-safe")
    public Page<UserResponse> safeSearch(
            @RequestParam String term,
            @PageableDefault(size = 10) Pageable pageable) {
        return userRepository.safeSearchByName(term, pageable)
                .map(UserResponse::fromEntity);
    }

    @GetMapping("/search-unsafe")
    public Page<UserResponse> unsafeSearch(
            @RequestParam String term,
            @PageableDefault(size = 10) Pageable pageable) {
        String jpql = "select u from br.unipar.frameworks.model.User u where lower(u.name) like lower(concat('%', :term, '%'))";
        List<br.unipar.frameworks.model.User> list = entityManager.createQuery(jpql, br.unipar.frameworks.model.User.class)
                .setParameter("term", term)
                .setFirstResult((int) pageable.getOffset())
                .setMaxResults(pageable.getPageSize())
                .getResultList();

        String countJpql = "select count(u) from br.unipar.frameworks.model.User u where lower(u.name) like lower(concat('%', :term, '%'))";
        long total = entityManager.createQuery(countJpql, Long.class)
                .setParameter("term", term)
                .getSingleResult();

        List<UserResponse> responseList = list.stream()
                .map(UserResponse::fromEntity)
                .toList();

        return new PageImpl<>(responseList, pageable, total);
    }
}

