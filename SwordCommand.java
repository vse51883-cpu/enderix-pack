package vn.enderix.swords;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class SwordCommand implements TabExecutor {

    private final EnderixSwords plugin;

    public SwordCommand(EnderixSwords plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("enderix.admin")) {
            sender.sendMessage("§cBạn không có quyền dùng lệnh này.");
            return true;
        }
        if (args.length == 0) {
            sender.sendMessage("§e/" + label + " give <người> <loại> [số lượng]  §7- đưa kiếm đặc biệt");
            sender.sendMessage("§e/" + label + " list  §7- xem các loại kiếm");
            sender.sendMessage("§e/" + label + " reload  §7- nạp lại config");
            return true;
        }
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "reload" -> {
                plugin.loadSwords();
                sender.sendMessage("§aĐã nạp lại config (" + plugin.all().size() + " kiếm).");
            }
            case "list" -> {
                for (SwordDef d : plugin.all()) {
                    sender.sendMessage("§7- §f" + d.key() + " §8(" + d.material().name() + ") §7-> §r"
                            + d.name().replace('&', '§'));
                }
            }
            case "give" -> {
                if (args.length < 3) {
                    sender.sendMessage("§cDùng: /" + label + " give <người> <loại> [số lượng]");
                    return true;
                }
                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) {
                    sender.sendMessage("§cNgười chơi không online: " + args[1]);
                    return true;
                }
                SwordDef def = plugin.byKey(args[2]);
                if (def == null) {
                    sender.sendMessage("§cKhông có loại kiếm '" + args[2] + "'. Dùng /" + label + " list");
                    return true;
                }
                int amount = 1;
                if (args.length >= 4) {
                    try {
                        amount = Math.max(1, Math.min(64, Integer.parseInt(args[3])));
                    } catch (NumberFormatException e) {
                        sender.sendMessage("§cSố lượng không hợp lệ.");
                        return true;
                    }
                }
                for (int i = 0; i < amount; i++) {
                    ItemStack sword = plugin.createSword(def);
                    var left = target.getInventory().addItem(sword);
                    left.values().forEach(it -> target.getWorld().dropItemNaturally(target.getLocation(), it));
                }
                sender.sendMessage("§aĐã đưa " + amount + " kiếm " + def.key() + " cho " + target.getName() + ".");
            }
            default -> sender.sendMessage("§cLệnh không hợp lệ. Gõ /" + label);
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> out = new ArrayList<>();
        if (!sender.hasPermission("enderix.admin")) return out;
        String last = args[args.length - 1].toLowerCase(Locale.ROOT);
        if (args.length == 1) {
            for (String s : List.of("give", "list", "reload")) if (s.startsWith(last)) out.add(s);
        } else if (args.length == 2 && args[0].equalsIgnoreCase("give")) {
            Bukkit.getOnlinePlayers().forEach(p -> {
                if (p.getName().toLowerCase(Locale.ROOT).startsWith(last)) out.add(p.getName());
            });
        } else if (args.length == 3 && args[0].equalsIgnoreCase("give")) {
            plugin.all().forEach(d -> {
                if (d.key().startsWith(last)) out.add(d.key());
            });
        }
        return out;
    }
}
