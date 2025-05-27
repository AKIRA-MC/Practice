package fr.akiramc.practice.match.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.button.DisplayButton;
import fr.akiramc.bukkit.menu.button.GlassButton;
import fr.akiramc.bukkit.util.EffectUtils;
import fr.akiramc.bukkit.util.chat.CC;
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
        return CC.translateOrDefault(player, "match_overview_player_menu_title", "Inventaire de {0}", matchPlayer.getName());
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
                        .setName(CC.translateOrDefault(player, "match_overview_player_menu_next_inventory", "§6§l»§r §eInventaire de {0}", nextInventory.getName())).toItemStack();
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

                    lore.add(" " + (kit == null ? "§c" : kit.getColor()) + "▪ §f" + 
                           CC.translateOrDefault(player, "match_overview_player_menu_selected_kit", "Kit sélectionné: {0}", 
                           (kit == null ? "§cAucun" : kit.getColor() + kit.getName())));
                    if (bannedKit != null) {
                        lore.add("   §7(" + CC.translateOrDefault(player, "match_overview_player_menu_banned_kit", "§cA banni: {0}", bannedKit.getName()) + "§7)");
                    }
                    lore.add(" ");
                }

                lore.addAll(List.of(
                        " §c▪ §f" + CC.translateOrDefault(player, "match_overview_player_menu_health", "Health: §c{0}§4❤", String.valueOf(matchPlayer.getDeathHealth())),
                        " §a▪ §f" + CC.translateOrDefault(player, "match_overview_player_menu_food", "Food: §a{0}§7/§a10", String.valueOf((matchPlayer.getFoodLevel() / 2)))
                ));
                return new ItemBuilder(Material.SKULL_ITEM).setDurability(SkullType.PLAYER.ordinal()).setLore(lore)
                        .setSkullOwner(matchPlayer.getName())
                        .setName(CC.translateOrDefault(player, "match_overview_player_menu_player_name", "§6§l{0}", matchPlayer.getName()))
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
                    " §e▪ §f" + CC.translateOrDefault(player, "match_overview_player_menu_hits", "Coups: §e{0}", String.valueOf(matchPlayer.getHits())),
                    " §e▪ §f" + CC.translateOrDefault(player, "match_overview_player_menu_critical_hits", "Critical Hits: §e{0}", String.valueOf(matchPlayer.getCriticalHits())),
                    " §e▪ §f" + CC.translateOrDefault(player, "match_overview_player_menu_blocked_hits", "Blocked Hits: §e{0}", String.valueOf(matchPlayer.getBlockedHits())),
                    " §e▪ §f" + CC.translateOrDefault(player, "match_overview_player_menu_combo", "Combo: §e{0}", String.valueOf(matchPlayer.getLongestCombo()))
            ));
            if (matchPlayer.getShotArrows() > 0 || matchPlayer.getTakenArrows() > 0) {
                lore.add(" ");
                lore.add(" §b▪ §f" + CC.translateOrDefault(player, "match_overview_player_menu_shot_arrows", "Flèches tirées: §b{0}", String.valueOf(matchPlayer.getShotArrows())));
                lore.add(" §b▪ §f" + CC.translateOrDefault(player, "match_overview_player_menu_taken_arrows", "Flèches reçues: §b{0}", String.valueOf(matchPlayer.getTakenArrows())));
            }

            return new ItemBuilder(Material.DIAMOND_SWORD).hideItemFlags()
                   .setName(CC.translateOrDefault(player, "match_overview_player_menu_stats_title", "§6§lStatistiques"))
                   .setLore(lore).toItemStack();
        }
    }

    @RequiredArgsConstructor
    private class HealthStatsButton extends Button {
        private final MatchPlayer matchPlayer;

        @Override
        public ItemStack getItem(Player player) {
            List<String> lore = new ArrayList<>(Arrays.asList(
                    " §c▪ §f" + CC.translateOrDefault(player, "match_overview_player_menu_damage_dealt", "Dégâts infligés: §c{0}§4❤", String.valueOf((int) matchPlayer.getDamageDealt())),
                    " §c▪ §f" + CC.translateOrDefault(player, "match_overview_player_menu_damage_taken", "Dégâts reçus: §c{0}§4❤", String.valueOf((int) matchPlayer.getDamageTaken()))
            ));
            if (matchPlayer.getRegeneratedHealth() > 0 || matchPlayer.getOverHeal() > 0) {
                lore.add(" ");
            }
            if (matchPlayer.getRegeneratedHealth() > 0) {
                lore.add(" §c▪ §f" + CC.translateOrDefault(player, "match_overview_player_menu_regeneration", "Régénération: §c{0}§4❤", String.valueOf((matchPlayer.getRegeneratedHealth() / 2))));
            }
            if (matchPlayer.getOverHeal() > 0) {
                lore.add(" §c▪ §f" + CC.translateOrDefault(player, "match_overview_player_menu_overheal", "Overheal: §c{0}§4❤", DECIMAL_FORMAT.format(matchPlayer.getOverHeal())));
            }

            if (matchPlayer.getPotionAccuracy() != -1) {
                lore.add(" ");
                lore.add(" §c▪ §f" + CC.translateOrDefault(player, "match_overview_player_menu_accuracy", "Accuracy: §c{0}§4%", String.valueOf((int) (matchPlayer.getPotionAccuracy() * 100))));
                lore.add(" §c▪ §f" + CC.translateOrDefault(player, "match_overview_player_menu_potions", "Potions: §c{0}", String.valueOf(matchPlayer.getLeftPotions())));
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
                lore.add("§4▎ §f§l" + CC.translateOrDefault(player, "match_overview_player_menu_damage_by_type", "Dégâts reçus par type"));
                for (EntityDamageEvent.DamageCause sortedDamageCause : sortedDamageCauses) {
                    double damage = engineMatchPlayer.getDamageCauses().get(sortedDamageCause);
                    Pair<String, ChatColor> itemStackPair = DAMAGE_CAUSE_MAP.get(sortedDamageCause);

                    String name = itemStackPair.getLeft();
                    ChatColor color = itemStackPair.getRight();
                    String damageString = DECIMAL_FORMAT.format(damage);

                    lore.add(" " + color + "▪ §f" + CC.translateOrDefault(player, "match_overview_player_menu_damage_type_entry", "{0}: §c{1}§4❤", name, damageString));
                }
            }

            lore.add(" ");
            lore.add("§6§l» §e" + CC.translateOrDefault(player, details ? "match_overview_player_menu_disable_damage" : "match_overview_player_menu_enable_damage", details ? "Clique pour désactiver les dégâts" : "Clique pour activer les dégâts"));

            Material material = matchPlayer.getPotionAccuracy() == -1 ? Material.MUSHROOM_SOUP : Material.POTION;
            byte data = matchPlayer.getPotionAccuracy() == -1 ? (byte) 0 : (byte) 16389;
            return new ItemBuilder(material).setDurability(data)
                   .setName(CC.translateOrDefault(player, "match_overview_player_menu_info_title", "§c§lInformations"))
                   .hideItemFlags()
                   .setAmount(matchPlayer.getLeftPotions() > 0 ? matchPlayer.getLeftPotions() : 1).setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            EngineMatchPlayer engineMatch = (EngineMatchPlayer) matchPlayer;
            if (engineMatch.getDamageCauses() == null) {
                return;
            }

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
                lore.add(" §6▪ §f" + CC.translateOrDefault(player, "match_overview_player_menu_potion_effect", "{0} {1}: §6{2}", 
                        EffectUtils.TYPE_TO_NAME.get(potionEffect.getType()),
                        String.valueOf((potionEffect.getAmplifier() + 1)),
                        duration));
            }
            if (matchPlayer.getPotionEffects().isEmpty()) {
                lore.add(" §4▪ §c" + CC.translateOrDefault(player, "match_overview_player_menu_no_effects", "Aucun effet"));
            }

            return new ItemBuilder(Material.BREWING_STAND_ITEM)
                   .setName(CC.translateOrDefault(player, "match_overview_player_menu_potion_effects_title", "§6§lEffets de potions"))
                   .hideItemFlags()
                   .setLore(lore).toItemStack();
        }
    }
}
