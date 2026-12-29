package me.riftborn;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Sound;
import org.bukkit.block.Crafter;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.CrafterCraftEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;

public class GameListener implements Listener {
    private final RiftbornPlugin plugin;

    public GameListener(RiftbornPlugin plugin) { this.plugin = plugin; }

    @EventHandler
    public void join(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        plugin.data().init(p);
        plugin.items().discover(p);
        Rift r = plugin.data().rift(p);
        p.sendMessage(Component.text("Your Rift: " + r.title + ". Type /rift for help.", r.color));
    }

    /** F = ability 1, sneak + F = ability 2, sneak + F looking straight up = ultimate. */
    @EventHandler(ignoreCancelled = true)
    public void swap(PlayerSwapHandItemsEvent e) {
        Player p = e.getPlayer();
        if (!plugin.data().keysEnabled(p)) return;
        e.setCancelled(true);
        int slot = !p.isSneaking() ? 1 : p.getLocation().getPitch() <= -60 ? 3 : 2;
        plugin.abilities().use(p, slot);
    }

    @EventHandler
    public void use(PlayerInteractEvent e) {
        if (e.getAction() != Action.RIGHT_CLICK_AIR && e.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        ItemStack item = e.getItem();
        String id = plugin.items().idOf(item);
        if (id == null) return;
        e.setCancelled(true);
        Player p = e.getPlayer();
        PlayerData data = plugin.data();
        if (id.equals("shard")) {
            if (data.shards(p) >= plugin.getConfig().getInt("max-shards")) {
                p.sendMessage(Component.text("You're already at max shards.", NamedTextColor.RED));
                return;
            }
            item.subtract();
            data.setShards(p, data.shards(p) + 1);
            p.sendMessage(Component.text("Shards: " + data.shards(p), NamedTextColor.LIGHT_PURPLE));
        } else if (id.equals("upgrader")) {
            if (data.tier(p) >= 2) {
                p.sendMessage(Component.text("You're already Tier II.", NamedTextColor.RED));
                return;
            }
            item.subtract();
            data.setTier(p, 2);
            p.sendMessage(Component.text("Your Rift is now Tier II!", NamedTextColor.GOLD));
            p.playSound(p.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1f);
        } else if (id.equals("core")) {
            item.subtract();
            Rift next = data.randomRift(data.rift(p));
            data.setRift(p, next);
            p.sendMessage(Component.text("You are now " + next.title + "!", next.color));
        }
    }

    @EventHandler
    public void death(PlayerDeathEvent e) {
        Player victim = e.getEntity();
        PlayerData data = plugin.data();
        data.setInstability(victim, 0);
        Player killer = victim.getKiller();
        if (killer == null || killer.equals(victim) || data.shards(victim) == 0) return;
        if (!data.claimKill(killer, victim.getUniqueId())) return;
        data.setShards(victim, data.shards(victim) - 1);
        if (data.shards(killer) >= plugin.getConfig().getInt("max-shards")) {
            e.getDrops().add(plugin.items().shard());
        } else {
            data.setShards(killer, data.shards(killer) + 1);
        }
        killer.sendMessage(Component.text("You stole a shard from " + victim.getName(), NamedTextColor.LIGHT_PURPLE));
        victim.sendMessage(Component.text("You lost a shard. Now: " + data.shards(victim), NamedTextColor.RED));
    }

    @EventHandler(ignoreCancelled = true)
    public void fall(EntityDamageEvent e) {
        if (e.getCause() == EntityDamageEvent.DamageCause.FALL && e.getEntity() instanceof Player p
                && plugin.data().rift(p) == Rift.GALE && plugin.data().shards(p) > 0) {
            e.setCancelled(true);
        }
    }

    /** Frost slows attackers, Blood heals on melee hits. */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void combat(EntityDamageByEntityEvent e) {
        if (e.getCause() != EntityDamageEvent.DamageCause.ENTITY_ATTACK) return;
        PlayerData data = plugin.data();
        if (e.getEntity() instanceof Player v && data.shards(v) > 0 && data.rift(v) == Rift.FROST
                && e.getDamager() instanceof LivingEntity attacker) {
            attacker.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 40, data.tier(v) - 1));
        }
        if (e.getDamager() instanceof Player a && !a.isDead() && data.shards(a) > 0 && data.rift(a) == Rift.BLOOD) {
            a.heal(data.tier(a));
        }
    }

    /** Stops custom items being used up by the Crafter block. */
    @EventHandler(ignoreCancelled = true)
    public void crafter(CrafterCraftEvent e) {
        if (!(e.getBlock().getState() instanceof Crafter c)) return;
        for (ItemStack i : c.getInventory().getContents()) {
            if (plugin.items().idOf(i) != null) {
                e.setCancelled(true);
                return;
            }
        }
    }

    /** Stops custom items being used up in vanilla recipes. */
    @EventHandler
    public void craft(PrepareItemCraftEvent e) {
        for (ItemStack i : e.getInventory().getMatrix()) {
            if (plugin.items().idOf(i) != null) {
                e.getInventory().setResult(null);
                return;
            }
        }
    }
}
