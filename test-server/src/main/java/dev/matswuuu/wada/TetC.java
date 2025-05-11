package dev.matswuuu.wada;

import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.wada.menu.donate.deserializer.ItemPriceDeserializer;
import dev.matswuuu.wada.menu.donate.data.BalanceData;
import dev.matswuuu.wada.menu.donate.data.Currency;
import dev.matswuuu.wada.menu.donate.data.price.ItemPrice;
import org.apache.commons.lang3.RandomUtils;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;
import ru.cristalix.core.invoice.IInvoiceService;

import java.util.HashMap;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

@Configuration
public class TetC {

    @GenericEventHandler
    public void a(AsyncPlayerChatEvent event) {
        if (event.getMessage().equals("1")) {
            WadaAddons.get().getMenuManager().getDonateMenu().open(event.getPlayer());
        }
    }

    @Bean
    public Function<UUID, CompletableFuture<BalanceData>> balanceProvider(IInvoiceService invoiceService) {
        return playerId -> invoiceService.getBalanceData(playerId).thenApply(balance -> {
            var balanceMap = new HashMap<String, Integer>();
            balanceMap.put(Currency.CRYSTALS.getKey(), balance.getCrystals());
            balanceMap.put(Currency.COINS.getKey(), balance.getCoins());
            return new BalanceData(balanceMap);
        }).exceptionally(e -> {
            e.printStackTrace();
            return null;
        });
    }

}
