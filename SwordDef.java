package vn.enderix.swords;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;

/** Mot loai kiem dac biet: kiem goc, model trong resource pack, ten hien thi. */
public record SwordDef(String key, Material material, NamespacedKey model, String name, String normalizedName) {
}
