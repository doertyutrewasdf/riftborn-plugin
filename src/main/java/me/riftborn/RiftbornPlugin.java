package me.riftborn;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class RiftbornPlugin extends JavaPlugin {
    private PlayerData data;
    private Abilities abilities;
    private Items items;
    private TearEvent tear;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        data = new PlayerData(this);
        abilities = new Abilities(this);
        items = new Items(this);
        tear = new TearEvent(this);

        items.registerRecipe();
        getServer().getPluginManager().registerEvents(new GameListener(this), this);
        RiftCommand command = new RiftCommand(this);
        getCommand("rift").setExecutor(command);
        getCommand("rift").setTabCompleter(command);
        Bukkit.getOnlinePlayers().forEach(data::init);

        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player p : Bukkit.getOnlinePlayers()) {
                abilities.passive(p);
                hud(p);
            }
            tear.tick();
        }, 20L, 20L);
    }

    @Override
    public void onDisable() {
        if (tear != null) tear.stop();
    }

    private void hud(Player p) {
        Rift r = data.rift(p);
        long one = data.cooldownLeft(p, 1);
        long two = data.cooldownLeft(p, 2);
        long ult = data.cooldownLeft(p, 3);
        p.sendActionBar(Component.text(r.title + (data.tier(p) >= 2 ? " II" : "") + " | Shards " + data.shards(p)
                + " | Instability " + (int) data.instability(p) + "%"
                + " | F " + (one == 0 ? "ready" : one + "s")
                + " | Sneak+F " + (two == 0 ? "ready" : two + "s")
                + (data.shards(p) >= getConfig().getInt("ultimate-shards")
                        ? " | ULT " + (ult == 0 ? "ready" : ult + "s") : ""), r.color));
    }

    public PlayerData data() { return data; }
    public Abilities abilities() { return abilities; }
    public Items items() { return items; }
    public TearEvent tear() { return tear; }
}
