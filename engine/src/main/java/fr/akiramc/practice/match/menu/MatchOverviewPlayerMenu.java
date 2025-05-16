package fr.akiramc.practice.match.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.button.DisplayButton;
import fr.akiramc.bukkit.menu.button.GlassButton;
import fr.akiramc.bukkit.util.EffectUtils;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.match.EngineMatch;
import fr.akiramc.practice.match.EngineMatchPlayer;
import fr.akiramc.practice.match.Match;
import fr.akiramc.practice.match.MatchPlayer;
import fr.akiramc.practice.match.kits.MatchKit;
import fr.akiramc.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.tuple.Pair;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;

import java.text.DecimalFormat;
import java.util.*;

@RequiredArgsConstructor
public class MatchOverviewPlayerMenu extends Menu {
    public static final Map<EntityDamageEvent.DamageCause, Pair<String, ChatColor>> DAMAGE_CAUSE_MAP = new HashMap<>() {{
        put(EntityDamageEvent.DamageCause.BLOCK_EXPLOSION, Pair.of("Explosion", ChatColor.RED));
        put(EntityDamageEvent.DamageCause.CONTACT, Pair.of("Cactus", ChatColor.GREEN));
        put(EntityDamageEvent.DamageCause.CUSTOM, Pair.of("Custom", ChatColor.LIGHT_PURPLE));
        put(EntityDamageEvent.DamageCause.DROWNING, Pair.of("Drowning", ChatColor.BLUE));
        put(EntityDamageEvent.DamageCause.ENTITY_ATTACK, Pair.of("Player", ChatColor.RED));
        put(EntityDamageEvent.DamageCause.ENTITY_EXPLOSION, Pair.of("Explosion", ChatColor.RED));
        put(EntityDamageEvent.DamageCause.FALL, Pair.of("Fall", ChatColor.WHITE));
        put(EntityDamageEvent.DamageCause.FALLING_BLOCK, Pair.of("Falling Block", ChatColor.YELLOW));
        put(EntityDamageEvent.DamageCause.FIRE, Pair.of("Fire", ChatColor.YELLOW));
        put(EntityDamageEvent.DamageCause.FIRE_TICK, Pair.of("Fire Tick", ChatColor.YELLOW));
        put(EntityDamageEvent.DamageCause.LAVA, Pair.of("Lava", ChatColor.GOLD));
        put(EntityDamageEvent.DamageCause.LIGHTNING, Pair.of("Lightning", ChatColor.YELLOW));
        put(EntityDamageEvent.DamageCause.MAGIC, Pair.of("Magic", ChatColor.AQUA));
        put(EntityDamageEvent.DamageCause.MELTING, Pair.of("Melting", ChatColor.AQUA));
        put(EntityDamageEvent.DamageCause.POISON, Pair.of("Poison", ChatColor.DARK_GREEN));
        put(EntityDamageEvent.DamageCause.PROJECTILE, Pair.of("Projectile", ChatColor.GRAY));
        put(EntityDamageEvent.DamageCause.STARVATION, Pair.of("Starvation", ChatColor.DARK_PURPLE));
        put(EntityDamageEvent.DamageCause.SUFFOCATION, Pair.of("Suffocation", ChatColor.DARK_GRAY));
        put(EntityDamageEvent.DamageCause.THORNS, Pair.of("Thorns", ChatColor.DARK_GREEN));
        put(EntityDamageEvent.DamageCause.VOID, Pair.of("Void", ChatColor.BLACK));
        put(EntityDamageEvent.DamageCause.WITHER, Pair.of("Wither", ChatColor.DARK_GRAY));
    }};
    public static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("0.0");

    private final Match match;
    private final MatchPlayer matchPlayer;
    private final Menu oldMenu;

    private boolean details = false;

    @Override
    public String getTitle(Player player) {
        return "Inventaire de " + matchPlayer.getName();
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (int i = 0; i < 9; i++) {
            buttons.put(i, new GlassButton());
        }

        if (oldMenu != null) {
            buttons.put(0, new BackButton(oldMenu));
        }

        buttons.put(4, new Button() {
            @Override
            public ItemStack getItem(Player player) {
                MatchPlayer nextInventory = match.getNextMatchPlayer(matchPlayer);

                return new ItemBuilder(Material.ARROW).addEnchant(Enchantment.DURABILITY, 1).hideItemFlags()
                        .setName("§6§l»§r §eInventory of " + nextInventory.getName()).toItemStack();
            }

            @Override
            public void clicked(Player player, ClickType clickType) {
                BukkitAPI.getMenuHandler().openMenu(player, new MatchOverviewPlayerMenu(match, match.getNextMatchPlayer(matchPlayer), oldMenu));
            }
        });

        for (ItemStack itemStack : matchPlayer.getDeathInventory()) {
            if (itemStack == null || itemStack.getType() == Material.AIR) {
                buttons.put(buttons.size(), new DisplayButton(new ItemStack(Material.AIR)));
            } else {
                buttons.put(buttons.size(), new DisplayButton(itemStack));
            }
        }

        int i = 45;
        for (ItemStack itemStack : matchPlayer.getDeathArmor()) {
            if (itemStack == null || itemStack.getType() == Material.AIR) {
                buttons.put(i, new DisplayButton(new ItemStack(Material.AIR)));
            } else {
                buttons.put(i, new DisplayButton(itemStack));
            }
            i++;
        }

        buttons.put(49, new GlassButton());
        buttons.put(50, new FightStatsButton(matchPlayer));
        buttons.put(51, new HealthStatsButton(matchPlayer));
        buttons.put(52, new PotionEffectsButton());
        buttons.put(53, new Button() {
            @Override
            public ItemStack getItem(Player player) {
                EngineMatchPlayer engineMatchPlayer = (EngineMatchPlayer) matchPlayer;
                EngineMatch engineMatch = (EngineMatch) match;

                List<String> lore = new ArrayList<>();

                if (engineMatch.isSpecialKits()) {
                    MatchKit kit = engineMatchPlayer.getSelectedKit();
                    MatchKit bannedKit = engineMatchPlayer.getBannedKit();

                    lore.add(" " + (kit == null ? "§c" : kit.getColor()) + "▪ §fKit sélectionné: " +
                            (kit == null ? "§cAucun" : kit.getColor() + kit.getName()));
                    if (bannedKit != null) {
                        lore.add("   §7(§cA banni: " + bannedKit.getName() + "§7)");
                    }
                    lore.add(" ");
                }

                lore.addAll(List.of(
                        " §c▪ §fHealth: §c" + matchPlayer.getDeathHealth() + "§4❤",
                        " §a▪ §fFood: §a" + (matchPlayer.getFoodLevel() / 2) + "§7/§a10"
                ));
                return new ItemBuilder(Material.SKULL_ITEM).setDurability(SkullType.PLAYER.ordinal()).setLore(lore)
                        .setSkullOwner(matchPlayer.getName()).setName("§6§l" + matchPlayer.getName())
                        .setAmount(matchPlayer.getDeathHealth()).toItemStack();
            }
        });

        return buttons;
    }

    @RequiredArgsConstructor
    private class FightStatsButton extends Button {
        private final MatchPlayer matchPlayer;

        @Override
        public ItemStack getItem(Player player) {
            List<String> lore = new ArrayList<>(Arrays.asList(
                    " §e▪ §fCoups: §e" + matchPlayer.getHits(),
                    " §e▪ §fCritical Hits: §e" + matchPlayer.getCriticalHits(),
                    " §e▪ §fBlocked Hits: §e" + matchPlayer.getBlockedHits(),
                    " §e▪ §fCombo: §e" + matchPlayer.getLongestCombo()
            ));
            if (matchPlayer.getShotArrows() > 0 || matchPlayer.getTakenArrows() > 0) {
                lore.add(" ");
                lore.add(" §b▪ §fFlèches tirées: §b" + matchPlayer.getShotArrows());
                lore.add(" §b▪ §fFlèches reçues: §b" + matchPlayer.getTakenArrows());
            }

            return new ItemBuilder(Material.DIAMOND_SWORD).hideItemFlags().setName("§6§lStatistiques").setLore(lore).toItemStack();
        }
    }

    @RequiredArgsConstructor
    private class HealthStatsButton extends Button {
        private final MatchPlayer matchPlayer;

        @Override
        public ItemStack getItem(Player player) {
            List<String> lore = new ArrayList<>(Arrays.asList(
                    " §c▪ §fDégâts infligés: §c" + (int) matchPlayer.getDamageDealt() + "§4❤",
                    " §c▪ §fDégâts reçus: §c" + (int) matchPlayer.getDamageTaken() + "§4❤"
            ));
            if (matchPlayer.getRegeneratedHealth() > 0 || matchPlayer.getOverHeal() > 0) {
                lore.add(" ");
            }
            if (matchPlayer.getRegeneratedHealth() > 0) {
                lore.add(" §c▪ §fRégénération: §c" + (matchPlayer.getRegeneratedHealth() / 2) + "§4❤");
            }
            if (matchPlayer.getOverHeal() > 0) {
                lore.add(" §c▪ §fOverheal: §c" + DECIMAL_FORMAT.format(matchPlayer.getOverHeal()) + "§4❤");
            }

            if (matchPlayer.getPotionAccuracy() != -1) {
                lore.add(" ");
                lore.add(" §c▪ §fAccuracy: §c" + (int) (matchPlayer.getPotionAccuracy() * 100) + "§4%");
                lore.add(" §c▪ §fPotions: §c" + matchPlayer.getLeftPotions());
            }

            if (details) {
                EngineMatchPlayer engineMatchPlayer = (EngineMatchPlayer) matchPlayer;
                List<EntityDamageEvent.DamageCause> sortedDamageCauses = engineMatchPlayer.getDamageCauses().keySet().stream()
                        .sorted((cause1, cause2) -> {
                            double damage1 = engineMatchPlayer.getDamageCauses().get(cause1);
                            double damage2 = engineMatchPlayer.getDamageCauses().get(cause2);
                            return Double.compare(damage2, damage1);
                        }).toList();

                lore.add(" ");
                lore.add("§4▎ §f§lDégâts reçus par type");
                for (EntityDamageEvent.DamageCause sortedDamageCause : sortedDamageCauses) {
                    double damage = engineMatchPlayer.getDamageCauses().get(sortedDamageCause);
                    Pair<String, ChatColor> itemStackPair = DAMAGE_CAUSE_MAP.get(sortedDamageCause);

                    String name = itemStackPair.getLeft();
                    ChatColor color = itemStackPair.getRight();
                    String damageString = DECIMAL_FORMAT.format(damage);

                    lore.add(" " + color + "▪ §f" + name + ": §c" + damageString + "§4❤");
                }
            }

            lore.add(" ");
            lore.add("§6§l» §eClique pour " + (details ? "désactiver" : "activer") + " les dégâts");

            Material material = matchPlayer.getPotionAccuracy() == -1 ? Material.MUSHROOM_SOUP : Material.POTION;
            byte data = matchPlayer.getPotionAccuracy() == -1 ? (byte) 0 : (byte) 16389;
            return new ItemBuilder(material).setDurability(data).setName("§c§lInformations").hideItemFlags()
                    .setAmount(matchPlayer.getLeftPotions() > 0 ? matchPlayer.getLeftPotions() : 1).setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            details = !details;
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    private class PotionEffectsButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            List<String> lore = new ArrayList<>();
            for (PotionEffect potionEffect : matchPlayer.getPotionEffects()) {
                String duration = potionEffect.getDuration() > 9999  * 20L ? "§a∞" : TimeUtil.niceTimeOM(potionEffect.getDuration() / 20);
                lore.add(" §6▪ §f" + EffectUtils.TYPE_TO_NAME.get(potionEffect.getType()) + " " + (potionEffect.getAmplifier() + 1) +
                        ": §6" + duration);
            }
            if (matchPlayer.getPotionEffects().isEmpty()) {
                lore.add(" §4▪ §cAucun effet");
            }

            return new ItemBuilder(Material.BREWING_STAND_ITEM).setName("§6§lEffets de potions").hideItemFlags().setLore(lore).toItemStack();
        }
    }
}
