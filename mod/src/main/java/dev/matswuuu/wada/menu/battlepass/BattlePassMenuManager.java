package dev.matswuuu.wada.menu.battlepass;

import dev.matswuuu.wada.AbstractModule;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassData;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassItem;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassLevel;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassSettings;
import dev.matswuuu.wada.menu.battlepass.data.mission.BattlePassMission;
import dev.matswuuu.wada.menu.battlepass.data.mission.BattlePassMissionPeriod;
import dev.xdark.clientapi.event.chat.ChatSend;
import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.nbt.NBTTagString;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.Palette;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;
import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class BattlePassMenuManager extends AbstractModule {

    BattlePassMenu battlePassMenu;
    @Getter
    BattlePassSettings battlePassSettings;
    @Getter
    BattlePassData battlePassData;

    private void setBattlePassSettings(BattlePassSettings battlePassSettings) {
        this.battlePassSettings = battlePassSettings;
        this.battlePassData = new BattlePassData();
        this.battlePassMenu = new BattlePassMenu(wada.getMenuManager(), this, battlePassSettings);
    }

    @Override
    public void init() {
        val levels = new ArrayList<BattlePassLevel>();
        for (int i = 1; i <= 50; i++) {
            val item = ItemStack.of(Item.of(337), 1, 0);

            val freeItem = new BattlePassItem()
                    .setItem(item);
            val donateItem = new BattlePassItem()
                    .setItem(item)
                    .setColor(Palette.ORANGE_62);

            if (i == 50) {
                item.setTagInfo("p13nModelId", NBTTagString.of("06b83dc5-d1a5-45b8-9777-4966113a49ae"));
            }

            val level = new BattlePassLevel()
                    .setRequiredExperience(i * 1_000)
                    .addItem("free", i == 50 || new Random().nextBoolean() ? freeItem : null)
                    .addItem("donate", donateItem);
            levels.add(level);
        }

        val settings = new BattlePassSettings()
                .setLevels(levels)
                .setEndDate(System.currentTimeMillis() + Duration.ofDays(90).toMillis());
        setBattlePassSettings(settings);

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

        battlePassData.setTier("donate")
                .setExperience(100)
                .setLevel(13)
                .setMissionPeriods(Arrays.asList(period1, period2, period3));

        Enginex.registerEvent(ChatSend.class, event -> {
            if (event.getMessage().equals("1"))
                battlePassMenu.open();
        });
    }

    @Override
    public void load() {

    }

    @Override
    public void unload() {
        battlePassMenu = null;
    }

}
