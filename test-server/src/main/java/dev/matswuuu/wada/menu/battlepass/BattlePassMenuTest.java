package dev.matswuuu.wada.menu.battlepass;

import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.util.NBTUtils;
import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassData;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassItem;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassLevel;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassSettings;
import dev.matswuuu.wada.menu.battlepass.data.mission.BattlePassMission;
import dev.matswuuu.wada.menu.battlepass.data.mission.BattlePassMissionPeriod;
import jakarta.annotation.PostConstruct;
import lombok.val;
import org.bukkit.Material;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.inventory.ItemStack;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.util.Color;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

@Component
public class BattlePassMenuTest {

    BattlePassSettings settings;

    @PostConstruct
    public void init() {
        val levels = new ArrayList<BattlePassLevel>();

        for (int i = 1; i <= 50; i++) {
            var item = new ItemStack(Material.CLAY_BALL, i);
            var item2 = new ItemStack(Material.CLAY_BALL, i);
            if (i == 50) {
                item = NBTUtils.setString(item, "p13nModelId", "6dc67d4e-6498-4d6c-ac21-c7b734ad56ee");
                item2 = NBTUtils.setString(item, "p13nModelId", "6c53c2c4-a450-4d12-b8f0-65a314f6d0d6");
            }

            var freeItem = new BattlePassItem()
                    .setItem(item);
            var donateItem = new BattlePassItem()
                    .setItem(item2)
                    .setColor(new Color(224, 118, 20, 0.62));

            val level = new BattlePassLevel()
                    .setRequiredExperience(i * 1_000)
                    .addItem("free", freeItem)
                    .addItem("donate", donateItem);
            levels.add(level);
        }

        settings = new BattlePassSettings()
                .setLevels(levels)
                .setEndDate(System.currentTimeMillis() + Duration.ofDays(90).toMillis());
        WadaAddons.get().getMenuManager().getBattlePassMenu().setBattlePassSettings(settings);

        val missions = new ArrayList<BattlePassMission>();
        for (var i = 1; i <= 10; i++) {
            val mission = new BattlePassMission()
                    .setText("Этот сервис предоставляет возможность создавать и управлять несколькими игровыми аренами на одном сервере")
                    .setRequired(i * 10)
                    .setExperienceReward(i * 100)
                    .setProgress(i * 5);
            missions.add(mission);
        }

        val period1 = new BattlePassMissionPeriod()
                .setText("Ежечасные")
                .setMissions(missions);
        val period2 = new BattlePassMissionPeriod()
                .setText("Ежедневные")
                .setUpdateTime(Duration.ofHours(7).toMillis())
                .setMissions(missions);
        val period3 = new BattlePassMissionPeriod()
                .setText("Еженедельные")
                .setUpdateTime(Duration.ofDays(5).toMillis())
                .setMissions(missions);

        WadaAddons.get().getMenuManager().getBattlePassMenu().setPlayerDataProvider(player -> {
            val data = new BattlePassData()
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

    @GenericEventHandler
    public void onMessage(AsyncPlayerChatEvent event) {
        if (event.getMessage().equals("bp-u")) {
            event.setCancelled(true);
            var bpMenu = WadaAddons.get().getMenuManager().getBattlePassMenu();
            bpMenu.sendSettings(settings, event.getPlayer());
        }
    }

}
