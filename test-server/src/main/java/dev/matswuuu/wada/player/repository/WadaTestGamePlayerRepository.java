package dev.matswuuu.wada.player.repository;

import dev.matswuuu.sprukkit.database.GamePlayerRepository;
import dev.matswuuu.wada.player.WadaTestGamePlayer;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Component
public class WadaTestGamePlayerRepository implements GamePlayerRepository<WadaTestGamePlayer> {

    @Override
    public Optional<WadaTestGamePlayer> findById(UUID id) {
        return Optional.empty();
    }

    @Override
    public <S extends WadaTestGamePlayer> S save(S entity) {
        return null;
    }

}
