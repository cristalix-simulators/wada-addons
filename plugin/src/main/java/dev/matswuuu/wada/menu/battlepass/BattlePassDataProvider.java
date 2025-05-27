package dev.matswuuu.wada.menu.battlepass;

import dev.matswuuu.wada.menu.battlepass.data.BattlePassData;
import org.bukkit.entity.Player;

import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

public interface BattlePassDataProvider extends Function<Player, CompletableFuture<BattlePassData>> {

}
