package dev.matswuuu.wada;

import gg.cristalix.wada.Wada;
import net.minecraft.server.v1_12_R1.EntityArmorStand;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftEntity;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class ModelTest implements CommandExecutor {


    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String s, String[] strings) {
        var path = strings[0];
        if (commandSender instanceof Player player) {
            var entityPlayer = ((CraftPlayer) player).getHandle();
//            setString(player, "bedrockModel2", "bedrock/scp-096/scp-096.model");

//            entityPlayer.updateCustomNBT(nbt -> {
//                nbt.setString("bedrockModel2", path);
//                return nbt;
//            });
//            player.updateProfile();


        }
        return true;
    }

}
