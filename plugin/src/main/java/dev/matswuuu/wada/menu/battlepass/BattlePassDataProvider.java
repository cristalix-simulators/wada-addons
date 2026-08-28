package dev.matswuuu.wada.menu.battlepass;

import dev.matswuuu.wada.menu.battlepass.data.BattlePassData;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.ApiStatus;

import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

@ApiStatus.ScheduledForRemoval
@Deprecated
public interface BattlePassDataProvider extends Function<Player, CompletableFuture<BattlePassData>> {

}
