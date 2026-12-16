package vn.enderix.swords;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.HumanEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.view.AnvilView;

public final class AnvilListener implements Listener {

    private final EnderixSwords plugin;

    public AnvilListener(EnderixSwords plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPrepareAnvil(PrepareAnvilEvent event) {
        ItemStack result = event.getResult();
        if (result == null || result.getType().isAir()) return;

        AnvilView view = event.getView();
        String rename = view.getRenameText();
        if (rename == null || rename.isBlank()) return;

        HumanEntity who = view.getPlayer();
        boolean canColor = who.hasPermission("enderix.mau");
        boolean typedColor = EnderixSwords.hasColorCode(rename);

        // 1) Kiem dac biet: dung ten + co quyen cho loai kiem nay -> model + ten mau
        SwordDef def = plugin.byMaterial(result.getType());
        if (def != null
                && EnderixSwords.normalize(rename).equals(def.normalizedName())
                && who.hasPermission("enderix.kiem." + def.key())) {
            ItemStack out = result.clone();
            plugin.applyTo(out, def);
            event.setResult(out);
            return;
        }

        // 2) Admin (enderix.mau): doi ten co mau binh thuong
        if (canColor) {
            if (typedColor) {
                ItemStack out = result.clone();
                ItemMeta meta = out.getItemMeta();
                meta.displayName(EnderixSwords.toComponent(rename));
                out.setItemMeta(meta);
                event.setResult(out);
            }
            return;
        }

        // 3) Nguoi choi thuong: xoa ma mau khoi ten
        if (typedColor && plugin.blockPlayerColor()) {
            ItemStack out = result.clone();
            ItemMeta meta = out.getItemMeta();
            String clean = EnderixSwords.stripColor(rename).trim();
            meta.displayName(clean.isEmpty() ? null : Component.text(clean));
            out.setItemMeta(meta);
            event.setResult(out);
        }
    }
}
