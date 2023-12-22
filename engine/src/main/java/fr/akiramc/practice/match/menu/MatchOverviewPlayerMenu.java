package fr.akiramc.practice.match.menu;

import fr.akiramc.bukkit.command.parameter.defaults.PotionType;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.button.DisplayButton;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.match.Match;
import fr.akiramc.practice.match.MatchPlayer;
import fr.akiramc.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;

import java.util.*;

@RequiredArgsConstructor
public class MatchOverviewPlayerMenu extends Menu {
    private final Match match;
    private final MatchPlayer matchPlayer;
    private final Menu oldMenu;

    @Override
    public String getTitle(Player player) {
        return "Inventaire de " + matchPlayer.getName();
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (ItemStack itemStack : matchPlayer.getDeathInventory()) {
            if (itemStack == null || itemStack.getType() == Material.AIR) {
                buttons.put(buttons.size(), new DisplayButton(new ItemStack(Material.AIR)));
            } else {
                buttons.put(buttons.size(), new DisplayButton(itemStack));
            }
        }

        int i = 36;
        for (ItemStack itemStack : matchPlayer.getDeathArmor()) {
            if (itemStack == null || itemStack.getType() == Material.AIR) {
                buttons.put(i, new DisplayButton(new ItemStack(Material.AIR)));
            } else {
                buttons.put(i, new DisplayButton(itemStack));
            }
            i++;
        }

        buttons.put(40, new FightStatsButton(matchPlayer));
        buttons.put(41, new HealthStatsButton(matchPlayer));
        buttons.put(42, new Button() {
            @Override
            public ItemStack getItem(Player player) {
                return new ItemBuilder(Material.SKULL_ITEM).setDurability(SkullType.PLAYER.ordinal()).setLore(
                        " ",
                        "§8┃ §7Informations :",
                        " §8» §7Health : §c" + matchPlayer.getDeathHealth() + "§4❤",
                        " §8» §7Food : §a" + (matchPlayer.getFoodLevel() / 2) + "§8/§a10",
                        " "
                ).setName("§e§l" + matchPlayer.getName()).setAmount(matchPlayer.getDeathHealth()).toItemStack();
            }
        });
        buttons.put(43, new PotionEffectsButton());
        if (oldMenu != null) {
            buttons.put(44, new BackButton(oldMenu));
        }

        return buttons;
    }

    @RequiredArgsConstructor
    private class FightStatsButton extends Button {
        private final MatchPlayer matchPlayer;

        @Override
        public ItemStack getItem(Player player) {
            List<String> lore = new ArrayList<>(Arrays.asList(
                    " ",
                    "§8┃ §7Informations :",
                    " §8» §7Coups : §a" + matchPlayer.getHits(),
                    " §8» §7Critical Hits : §a" + matchPlayer.getCriticalHits(),
                    " §8» §7Blocked Hits : §a" + matchPlayer.getBlockedHits(),
                    " §8» §7Combo : §a" + matchPlayer.getLongestCombo()
            ));
            if (matchPlayer.getShotArrows() > 0 || matchPlayer.getTakenArrows() > 0) {
                lore.add(" ");
                lore.add("§8┃ §7Flèches :");
                lore.add(" §8» §7Flèches tirées : §a" + matchPlayer.getShotArrows());
                lore.add(" §8» §7Flèches reçues : §a" + matchPlayer.getTakenArrows());
            }
            lore.add(" ");

            return new ItemBuilder(Material.DIAMOND_SWORD).hideItemFlags().setName("§a§lStatistiques").setLore(lore).toItemStack();
        }
    }

    @RequiredArgsConstructor
    private class HealthStatsButton extends Button {
        private final MatchPlayer matchPlayer;

        @Override
        public ItemStack getItem(Player player) {
            List<String> lore = new ArrayList<>(Arrays.asList(
                    " ",
                    "§8┃ §7Dégâts :",
                    " §8» §7Dégâts infligés : §c" + (int) matchPlayer.getDamageDealt() + "§4❤",
                    " §8» §7Dégâts reçus : §c" + (int) matchPlayer.getDamageTaken() + "§4❤"
            ));
            if (matchPlayer.getRegeneratedHealth() > 0) {
                lore.add(" §8» §7Régénération : §c" + (matchPlayer.getRegeneratedHealth() / 2) + "§4❤");
            }

            if (matchPlayer.getPotionAccuracy() != -1) {
                lore.add(" ");
                lore.add("§8┃ §7Potions :");
                lore.add(" §8» §7Accuracy : §c" + (int) (matchPlayer.getPotionAccuracy() * 100) + "§4%");
                lore.add(" §8» §7Overheal : §c" + matchPlayer.getOverHeal() + "§4❤");
                lore.add(" §8» §7Potions : §c" + matchPlayer.getLeftPotions());
            }
            lore.add(" ");

            return new ItemBuilder(Material.POTION).setDurability(16389).setName("§c§lInformations").hideItemFlags()
                    .setAmount(matchPlayer.getLeftPotions() > 0 ? matchPlayer.getLeftPotions() : 1).setLore(lore).toItemStack();
        }
    }

    private class PotionEffectsButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            List<String> lore = new ArrayList<>(Arrays.asList(
                    " ",
                    "§8┃ §7Effets :"
            ));
            for (PotionEffect potionEffect : matchPlayer.getPotionEffects()) {
                String duration = potionEffect.getDuration() > 99999 * 20L ? "§a∞" : TimeUtil.niceTimeOM(potionEffect.getDuration() / 20);
                lore.add(" §8» §6" + PotionType.TYPE_TO_NAME.get(potionEffect.getType()) + " " + (potionEffect.getAmplifier() + 1) +
                        " §8(§e" + duration + "§8)");
            }
            if (matchPlayer.getPotionEffects().isEmpty()) {
                lore.add(" §8» §cAucun effet de potion");
            }
            lore.add(" ");
            return new ItemBuilder(Material.BREWING_STAND_ITEM).setName("§e§lEffets de potions").hideItemFlags().setLore(lore).toItemStack();
        }
    }
}
