package com.banking.repository;

import com.banking.model.User;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Repository
public class UserRepository {

    private static final String USER_KEY_PREFIX = "user:";
    private static final long USER_TTL_DAYS = 365;

    private final RedisTemplate<String, Object> redisTemplate;

    public UserRepository(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public User save(User user) {
        String key = USER_KEY_PREFIX + user.getUsername();
        redisTemplate.opsForValue().set(key, user, USER_TTL_DAYS, TimeUnit.DAYS);
        return user;
    }

    public Optional<User> findByUsername(String username) {
        String key = USER_KEY_PREFIX + username;
        Object user = redisTemplate.opsForValue().get(key);
        if (user instanceof User) {
            return Optional.of((User) user);
        }
        return Optional.empty();
    }

    public boolean existsByUsername(String username) {
        String key = USER_KEY_PREFIX + username;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    public void delete(String username) {
        String key = USER_KEY_PREFIX + username;
        redisTemplate.delete(key);
    }
}
