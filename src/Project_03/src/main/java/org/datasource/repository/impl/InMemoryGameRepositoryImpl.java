package org.datasource.repository.impl;

import org.datasource.model.GameEntity;
import org.datasource.repository.GameRepository;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryGameRepositoryImpl implements GameRepository {

    // Потокобезопасная коллекция для хранения игр
    private final Map<UUID, GameEntity> gameStorage = new ConcurrentHashMap<>();

    @Override
    public GameEntity save(GameEntity gameEntity) {
        if (gameEntity == null) {
            throw new IllegalArgumentException("Game entity cannot be null");
        }
        if (gameEntity.getId() == null) {
            throw new IllegalArgumentException("Game ID cannot be null");
        }

        gameStorage.put(gameEntity.getId(), gameEntity);
        return gameEntity;
    }

    @Override
    public Optional<GameEntity> findById(UUID id) {
        if (id == null) {
            return Optional.empty();
        }

        GameEntity gameEntity = gameStorage.get(id);
        return Optional.ofNullable(gameEntity);
    }

    // Дополнительный метод для удаления игры (может пригодиться)
    public void deleteById(UUID id) {
        if (id != null) {
            gameStorage.remove(id);
        }
    }

    // Дополнительный метод для проверки существования игры
    public boolean existsById(UUID id) {
        if (id == null) {
            return false;
        }
        return gameStorage.containsKey(id);
    }
}