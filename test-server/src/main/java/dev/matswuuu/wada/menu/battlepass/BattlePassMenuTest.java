package dev.matswuuu.wada.menu.battlepass;

import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassData;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassItem;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassLevel;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassSettings;
import dev.matswuuu.wada.menu.battlepass.data.mission.BattlePassMission;
import dev.matswuuu.wada.menu.battlepass.data.mission.BattlePassMissionPeriod;
import gg.cristalix.wada.color.Color;
import gg.cristalix.wada.common.item.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.inventory.ItemStack;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class BattlePassMenuTest {

    public void init() {
        ArrayList<BattlePassLevel> levels = new ArrayList<BattlePassLevel>();

        for (int i = 1; i <= 50; i++) {
            ItemStack item = new ItemStack(Material.CLAY_BALL, i);
            ItemStack item2 = new ItemStack(Material.CLAY_BALL, i);
            if (i == 50) {
                item = ItemBuilder.of(item)
                        .nbt("p13nModelId", "7be77ded-a262-41ac-a804-dcac5d434516")
                        .build();
                item2 = ItemBuilder.of(item)
                        .nbt("p13nModelId", "e54c2361-cadf-4cb4-9a51-a0cec1b63dab")
                        .build();
            }

            BattlePassItem freeItem = new BattlePassItem()
                    .setItem(item);
            BattlePassItem donateItem = new BattlePassItem()
                    .setItem(item2)
                    .setColor(new Color(224, 118, 20, 0.62));

            BattlePassLevel level = new BattlePassLevel()
                    .setRequiredExperience(i * 1_000)
                    .addItem("free", freeItem)
                    .addItem("donate", donateItem);
            levels.add(level);
        }

        BattlePassSettings settings = new BattlePassSettings()
                .setLevels(levels)
                .setEndDate(-1)
                .setEnableLevelSkip(false)
                .setEnableGift(false);
        WadaAddons.get().getMenuManager().getBattlePassMenu().setBattlePassSettings(settings);

        ArrayList<BattlePassMission> missions = new ArrayList<BattlePassMission>();
        for (int i = 1; i <= 10; i++) {
            BattlePassMission mission = new BattlePassMission()
                    .setText("Этот сервис предоставляет возможность создавать и управлять несколькими игровыми аренами на одном сервере")
                    .setRequired(i * 10)
                    .setExperienceReward(i * 100)
                    .setProgress(i * 5);
            missions.add(mission);
        }

        BattlePassMissionPeriod period1 = new BattlePassMissionPeriod()
                .setText("Ежечасные")
                .setMissions(missions);
        BattlePassMissionPeriod period2 = new BattlePassMissionPeriod()
                .setText("Ежедневные")
                .setUpdateTime(Duration.ofHours(7).toMillis())
                .setMissions(missions);
        BattlePassMissionPeriod period3 = new BattlePassMissionPeriod()
                .setText("Еженедельные")
                .setUpdateTime(Duration.ofDays(5).toMillis())
                .setMissions(missions);

        WadaAddons.get().getMenuManager().getBattlePassMenu().setPlayerDataProvider(player -> {
            BattlePassData data = new BattlePassData()
                    .setTiers(Set.of("free", "donate"))
                    .setExperience(100)
                    .setLevel(1)
                    .setMissionPeriods(Arrays.asList(period1, period2, period3))
                    .setClaimedRewards(Map.of(
                            0, Set.of("free"),
                            1, Set.of("free", "donate"),
                            2, Set.of()
                    ));
            return CompletableFuture.completedFuture(data);
        });
    }

}
