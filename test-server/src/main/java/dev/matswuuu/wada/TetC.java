package dev.matswuuu.wada;

import dev.matswuuu.sprukkit.game.player.GamePlayer;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.wada.menu.donate.deserializer.ItemPriceDeserializer;
import dev.matswuuu.wada.menu.donate.data.BalanceData;
import dev.matswuuu.wada.menu.donate.data.Currency;
import dev.matswuuu.wada.menu.donate.data.price.ItemPrice;
import dev.matswuuu.wada.player.WadaTestGamePlayer;
import org.apache.commons.lang3.RandomUtils;
import org.bukkit.Bukkit;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;
import ru.cristalix.core.invoice.IInvoiceService;
import ru.cristalix.core.spectate.ISpectateService;

import java.util.HashMap;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

@Configuration
public class TetC {

    @ConditionalOnMissingBean(name = "gamePlayerCreateFunction")
    @Bean
    public Function<UUID, GamePlayer> gamePlayerCreateFunction() {
        return WadaTestGamePlayer::new;
    }

    @Bean
    public Function<UUID, CompletableFuture<BalanceData>> balanceProvider(IInvoiceService invoiceService) {
        return playerId -> invoiceService.getBalanceData(playerId).thenApply(balance -> {
            var player = Bukkit.getPlayer(playerId);
            var balanceMap = new HashMap<String, Integer>();
            balanceMap.put(Currency.CRYSTALS.getKey(), player.hasPermission("test") ? 1_000_000 : balance.getCrystals());
            balanceMap.put(Currency.COINS.getKey(), player.hasPermission("test") ? 1_000_000 : balance.getCoins());
            return new BalanceData(balanceMap);
        }).exceptionally(e -> {
            e.printStackTrace();
            return null;
        });
    }

}
