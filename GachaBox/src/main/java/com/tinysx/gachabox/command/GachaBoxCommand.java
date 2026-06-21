package com.tinysx.gachabox.command;

import com.tinysx.gachabox.cursor.CursorManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class GachaBoxCommand implements CommandExecutor {

    private final CursorManager cursorManager;

    public GachaBoxCommand(CursorManager cursorManager) {
        this.cursorManager = cursorManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        if (args.length > 0 && args[0].equalsIgnoreCase("debug")) {
            if (!player.isOp() && !player.hasPermission("gachabox.*")) {
                player.sendMessage("§cYou don't have permission to use this command.");
                return true;
            }
            if (!cursorManager.isActive(player)) {
                player.sendMessage("§cYou must open the menu first with /gb.");
                return true;
            }
            cursorManager.toggleDebug(player);
            boolean on = cursorManager.isDebug(player);
            player.sendMessage("§7[GachaBox] §fDebug mode " + (on ? "§aenabled" : "§cdisabled") + "§f.");
            return true;
        }

        if (cursorManager.isActive(player)) {
            cursorManager.closeMenu(player);
        } else {
            cursorManager.openMenu(player);
        }
        return true;
    }
}
