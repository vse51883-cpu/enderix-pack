package vn.enderix.swords;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.text.Normalizer;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

public final class EnderixSwords extends JavaPlugin {

    /** Namespace trong resource pack: assets/enderix/... */
    public static final String NAMESPACE = "enderix";

    private static final Pattern COLOR_CODE = Pattern.compile("(?i)[&\u00a7](#[0-9a-f]{6}|[0-9a-fk-or])");
    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.builder()
            .character('&').hexColors().build();

    private final Map<String, SwordDef> byKey = new LinkedHashMap<>();
    private final Map<Material, SwordDef> byMaterial = new HashMap<>();
    private NamespacedKey authKey;
    private boolean blockPlayerColor = true;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        authKey = new NamespacedKey(this, "sword_id");
        loadSwords();
        getServer().getPluginManager().registerEvents(new AnvilListener(this), this);
        SwordCommand cmd = new SwordCommand(this);
        var pc = getCommand("enderix");
        if (pc != null) {
            pc.setExecutor(cmd);
            pc.setTabCompleter(cmd);
        }
    }

    public void loadSwords() {
        reloadConfig();
        byKey.clear();
        byMaterial.clear();
        blockPlayerColor = getConfig().getBoolean("chan-mau-nguoi-choi", true);

        ConfigurationSection sec = getConfig().getConfigurationSection("kiem");
        if (sec == null) {
            getLogger().warning("Khong tim thay muc 'kiem' trong config.yml");
            return;
        }
        for (String key : sec.getKeys(false)) {
            String name = sec.getString(key + ".ten");
            if (name == null || name.isBlank()) {
                getLogger().warning("Bo qua '" + key + "': thieu 'ten'");
                continue;
            }
            Material mat = Material.matchMaterial(key.toUpperCase(Locale.ROOT) + "_SWORD");
            if (mat == null) {
                getLogger().warning("Bo qua '" + key + "': khong co loai kiem " + key.toUpperCase(Locale.ROOT) + "_SWORD");
                continue;
            }
            String id = key.toLowerCase(Locale.ROOT);
            NamespacedKey model = new NamespacedKey(NAMESPACE, "sword_" + id);
            SwordDef def = new SwordDef(id, mat, model, name, normalize(name));
            byKey.put(id, def);
            byMaterial.put(mat, def);
        }
        getLogger().info("Da nap " + byKey.size() + " kiem dac biet.");
    }

    public SwordDef byMaterial(Material m) {
        return byMaterial.get(m);
    }

    public SwordDef byKey(String key) {
        return key == null ? null : byKey.get(key.toLowerCase(Locale.ROOT));
    }

    public Collection<SwordDef> all() {
        return byKey.values();
    }

    public boolean blockPlayerColor() {
        return blockPlayerColor;
    }

    /** Tao thanh kiem dac biet (dung cho /enderix give va khi doi ten tren de). */
    public ItemStack createSword(SwordDef def) {
        ItemStack item = new ItemStack(def.material());
        applyTo(item, def);
        return item;
    }

    /** Gan model + ten mau + dau xac thuc len mot thanh kiem. */
    public void applyTo(ItemStack item, SwordDef def) {
        ItemMeta meta = item.getItemMeta();
        meta.displayName(toComponent(def.name()));
        meta.setItemModel(def.model());
        meta.getPersistentDataContainer().set(authKey, PersistentDataType.STRING, def.key());
        item.setItemMeta(meta);
    }

    /** Chuyen chuoi co ma & thanh Component (tat chu nghieng mac dinh). */
    public static Component toComponent(String text) {
        return LEGACY.deserialize(text.replace('\u00a7', '&'))
                .decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE);
    }

    public static boolean hasColorCode(String text) {
        return COLOR_CODE.matcher(text).find();
    }

    public static String stripColor(String text) {
        return COLOR_CODE.matcher(text).replaceAll("");
    }

    /** Bo mau, bo dau tieng Viet, ve chu thuong, gon khoang trang de so sanh ten. */
    public static String normalize(String text) {
        String s = stripColor(text).toLowerCase(Locale.ROOT).replace('\u0111', 'd');
        s = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        return s.trim().replaceAll("\\s+", " ");
    }
}
