package me.riftborn;

import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public class Items {
    private final NamespacedKey type;
    private final NamespacedKey recipe;
    private final NamespacedKey upgradeRecipe;

    public Items(RiftbornPlugin plugin) {
        type = new NamespacedKey(plugin, "item");
        recipe = new NamespacedKey(plugin, "reroll_core");
        upgradeRecipe = new NamespacedKey(plugin, "rift_upgrader");
    }

    public ItemStack shard() {
        return make(Material.ECHO_SHARD, "shard", "Rift Shard", NamedTextColor.LIGHT_PURPLE,
                "Right-click to absorb");
    }

    public ItemStack core() {
        return make(Material.HEART_OF_THE_SEA, "core", "Reroll Core", NamedTextColor.AQUA,
                "Right-click for a new Rift");
    }

    public ItemStack upgrader() {
        return make(Material.NETHER_STAR, "upgrader", "Rift Upgrader", NamedTextColor.GOLD,
                "Right-click to reach Tier II");
    }

    public void discover(Player p) {
        p.discoverRecipe(recipe);
        p.discoverRecipe(upgradeRecipe);
    }

    private ItemStack make(Material m, String id, String name, NamedTextColor color, String hint) {
        ItemStack item = new ItemStack(m);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(name, color).decoration(TextDecoration.ITALIC, false));
        meta.lore(List.of(Component.text(hint, NamedTextColor.GRAY)));
        meta.setEnchantmentGlintOverride(true);
        meta.getPersistentDataContainer().set(type, PersistentDataType.STRING, id);
        item.setItemMeta(meta);
        return item;
    }

    public String idOf(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(type, PersistentDataType.STRING);
    }

    public void registerRecipe() {
        // Remove first so a server reload does not fail on a duplicate key
        Bukkit.removeRecipe(recipe);
        Bukkit.removeRecipe(upgradeRecipe);

        ShapedRecipe r = new ShapedRecipe(recipe, core());
        r.shape("DAD", "ANA", "DAD");
        r.setIngredient('D', Material.DIAMOND_BLOCK);
        r.setIngredient('A', Material.AMETHYST_BLOCK);
        r.setIngredient('N', Material.NETHERITE_INGOT);
        Bukkit.addRecipe(r);

        ShapedRecipe u = new ShapedRecipe(upgradeRecipe, upgrader());
        u.shape("NDN", "DSD", "NDN");
        u.setIngredient('N', Material.NETHERITE_INGOT);
        u.setIngredient('D', Material.DIAMOND_BLOCK);
        u.setIngredient('S', Material.NETHER_STAR);
        Bukkit.addRecipe(u);
    }
}
