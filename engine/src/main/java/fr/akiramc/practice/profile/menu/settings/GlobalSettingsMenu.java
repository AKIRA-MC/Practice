package fr.akiramc.practice.profile.menu.settings;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.DisplayButton;
import fr.akiramc.bukkit.menu.button.GlassButton;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.profile.PracticeProfile;
import fr.akiramc.practice.profile.data.ProfileData;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.rank.RankWeight;
import it.unimi.dsi.fastutil.Pair;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class GlobalSettingsMenu extends Menu {
    private final PracticeEngine practiceEngine;

    private SettingsType type = SettingsType.PRACTICE;

    @Override
    public String getTitle(Player player) {
        return CC.translateOrDefault(player, "global_settings_menu_title", "Paramètres");
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (int i = 0; i < getSize(); i++) {
            buttons.put(i, new GlassButton(7));
        }

        int size = getSize();

        for (int i : new int[]{0, 1, 7, 8, 9, 17, size - 18, size - 10, size - 9, size - 8, size - 2, size - 1}) {
            buttons.put(i, new GlassButton(type == SettingsType.PRACTICE ? 14 : 11));
        }

        for (int i : new int[]{2, 6, 10, 19, 16, 25, 29, 30, 32, 33}) {
            buttons.put(i, new GlassButton(15));
        }

        buttons.put(3, new GlobalSettingsButton());
        buttons.put(4, new PracticeSettingsButton());
        buttons.put(5, new DisplayButton(new ItemBuilder(Material.INK_SACK, 1, (byte) 8).setName(" ").toItemStack()));

        if (type == SettingsType.PRACTICE) {
            buttons.put(11, new DuelRequestsButton());
            buttons.put(12, new EloTabButton());
            buttons.put(13, new MatchmakingButton());
            buttons.put(14, new PingRangeButton());
            buttons.put(15, new LobbyVisibilityButton());
            buttons.put(20, new PartyInvitesButton());
            buttons.put(21, new HighestEloButton());
            buttons.put(22, new TitlesButton());
            buttons.put(23, new BlockHitSoundButton());
            buttons.put(24, new RankPrefixButton());
        } else {

        }

        return buttons;
    }

    @Override
    public int getSize() {
        return 4 * 9;
    }

    private class PracticeSettingsButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder itemBuilder = new ItemBuilder(Material.DIAMOND_SWORD)
                    .setName(CC.translateOrDefault(player, "practice_settings_button_title", "§c§LParamètres Practice") +
                            (type == SettingsType.PRACTICE ? " §a§l✔" : ""))
                    .setLore(
                            CC.translateOrDefault(player, "practice_settings_button_lore_1", "§7Permet de modifier ses paramètres"),
                            CC.translateOrDefault(player, "practice_settings_button_lore_2", "§7du practice."),
                            " ",
                            CC.translate(player, type == SettingsType.PRACTICE ? "already_selected" : "click_me")
                    ).hideItemFlags();
            if (type == SettingsType.PRACTICE) {
                itemBuilder.addEnchant(Enchantment.DURABILITY, 1);
            }

            return itemBuilder.toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            player.playSound(player.getLocation(), Sound.LEVEL_UP, 1f, 2f);
            if (type == SettingsType.PRACTICE) {
                return;
            }

            type = SettingsType.PRACTICE;
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    private class GlobalSettingsButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder itemBuilder = new ItemBuilder(Material.REDSTONE_COMPARATOR)
                    .setName(CC.translateOrDefault(player, "global_settings_button_title", "§6§LParamètres Globaux") +
                            (type == SettingsType.GLOBAL ? " §a§l✔" : ""))
                    .setLore(
                            CC.translateOrDefault(player, "global_settings_button_lore_1", "§7Permet de modifier ses paramètres"),
                            CC.translateOrDefault(player, "global_settings_button_lore_2", "§7globaux sur le serveur."),
                            " ",
                            CC.translate(player, type == SettingsType.GLOBAL ? "already_selected" : "click_me")
                    ).hideItemFlags();
            if (type == SettingsType.GLOBAL) {
                itemBuilder.addEnchant(Enchantment.DURABILITY, 1);
            }

            return itemBuilder.toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            player.playSound(player.getLocation(), Sound.LEVEL_UP, 1f, 2f);
            if (type == SettingsType.GLOBAL) {
                return;
            }

            type = SettingsType.GLOBAL;
        }
    }

    private class DuelRequestsButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
            boolean duels = profileData.getSettings().isDuelRequests();
            return new ItemBuilder(Material.GOLD_SWORD)
                    .setName(CC.translateOrDefault(player, "settings_duel_requests_title", "§6§lDuel Requests"))
                    .setLore(
                            CC.translateOrDefault(player, "settings_duel_requests_lore_1", "§7Permet de modifier vos"),
                            CC.translateOrDefault(player, "settings_duel_requests_lore_2", "§7demandes de duel."),
                            " ",
                            " " + (!duels ? "§8" : "§2") + "▪" + (!duels ? "§7" : "§a") + " " + CC.translateOrDefault(player, "settings_enabled", "Activés"),
                            " " + (duels ? "§8" : "§4") + "▪" + (duels ? "§7" : "§c") + " " + CC.translateOrDefault(player, "settings_disabled", "Désactivés"),
                            " ",
                            CC.translateOrDefault(player, "settings_click_to_change", "§6§l»§r §eClique ici pour changer")
                    ).hideItemFlags().toItemStack();
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
            profileData.getSettings().setDuelRequests(!profileData.getSettings().isDuelRequests());
            practiceEngine.getProfileHandler().saveProfileData(profileData);
            player.playSound(player.getLocation(), Sound.ORB_PICKUP, 1f, 1f);
        }
    }

    private class EloTabButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
            boolean eloTab = profileData.getSettings().isEloTab();
            return new ItemBuilder(Material.EYE_OF_ENDER)
                    .setName(CC.translateOrDefault(player, "settings_tab_disposition_title", "§6§lDisposition du Tab"))
                    .setLore(
                            CC.translateOrDefault(player, "settings_tab_disposition_lore_1", "§7Permet de modifier la disposition"),
                            CC.translateOrDefault(player, "settings_tab_disposition_lore_2", "§7de l'affichage du tab."),
                            " ",
                            " " + (eloTab ? "§8" : "§2") + "▪" + (eloTab ? "§7" : "§a") + " " + CC.translateOrDefault(player, "settings_tab_vanilla", "Affichage vanilla"),
                            " " + (!eloTab ? "§8" : "§2") + "▪" + (!eloTab ? "§7" : "§a") + " " + CC.translateOrDefault(player, "settings_tab_elo", "Affichage des elos"),
                            " ",
                            CC.translateOrDefault(player, "settings_click_to_change", "§6§l»§r §eClique ici pour changer")
                    ).toItemStack();
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
            profileData.getSettings().setEloTab(!profileData.getSettings().isEloTab());
            practiceEngine.getProfileHandler().saveProfileData(profileData);
            player.playSound(player.getLocation(), Sound.ORB_PICKUP, 1f, 1f);
        }
    }

    private class MatchmakingButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
            boolean ranked = profileData.getSettings().isOnlyRanked();
            return new ItemBuilder(Material.DIAMOND_AXE)
                    .setName(CC.translateOrDefault(player, "settings_matchmaking_title", "§6§lMatchmaking"))
                    .setLore(
                            CC.translateOrDefault(player, "settings_matchmaking_lore_1", "§7Permet de modifier votre"),
                            CC.translateOrDefault(player, "settings_matchmaking_lore_2", "§7type de matchmaking."),
                            " ",
                            " " + (ranked ? "§8" : "§2") + "▪" + (ranked ? "§7" : "§a") + " " + CC.translateOrDefault(player, "settings_unranked_only", "Unranked Only"),
                            " " + (!ranked ? "§8" : "§4") + "▪" + (!ranked ? "§7" : "§c") + " " + CC.translateOrDefault(player, "settings_ranked_only", "Ranked only"),
                            " ",
                            CC.translateOrDefault(player, "settings_click_to_change", "§6§l»§r §eClique ici pour changer")
                    ).hideItemFlags().toItemStack();
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
            profileData.getSettings().setOnlyRanked(!profileData.getSettings().isOnlyRanked());
            practiceEngine.getProfileHandler().saveProfileData(profileData);
            player.playSound(player.getLocation(), Sound.ORB_PICKUP, 1f, 1f);
        }
    }

    private class PingRangeButton extends Button {
        // true is for LITE and false is for PRIME (prime can have lite options)
        public static final List<Pair<Integer, Boolean>> PING_RANGES = List.of(
                Pair.of(100, true),
                Pair.of(50, false),
                Pair.of(25, false)
        );

        @Override
        public ItemStack getItem(Player player) {
            ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
            PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
            int pingRange = profileData.getSettings().getPingRange();
            ItemBuilder itemBuilder = new ItemBuilder(Material.PAPER)
                    .setName(CC.translateOrDefault(player, "settings_ping_range_title", "§6§lPing Range"))
                    .setLore(
                            CC.translateOrDefault(player, "settings_ping_range_lore_1", "§7Permet de modifier votre"),
                            CC.translateOrDefault(player, "settings_ping_range_lore_2", "§7affichage du ping."),
                            " "
                    );

            boolean prime = practiceProfile.hasPrime(player);
            boolean lite = practiceProfile.hasLite(player);
            boolean disabled = pingRange > 100 || pingRange == -1;

            itemBuilder.addLoreLine(" " + (disabled ? "§2" : "§8") + "▪" + (disabled ? "§a" : "§7") + " " + CC.translateOrDefault(player, "settings_ping_range_unlimited", "Illimité"));
            for (Pair<Integer, Boolean> pingRangePair : PING_RANGES) {
                int ping = pingRangePair.key();
                boolean isLite = pingRangePair.value();
                if ((isLite && !lite) || (!isLite && !prime)) {
                    itemBuilder.addLoreLine(" §4" + "▪" + " §c§m" + ping + "ms");
                    continue;
                }

                itemBuilder.addLoreLine(" " + (ping == pingRange ? "§2" : "§8") + "▪" + (ping == pingRange ? "§a" : "§7") + " " + ping + "ms");
            }

            itemBuilder.addLoreLine(" ");
            itemBuilder.addLoreLine(CC.translateOrDefault(player, "settings_click_to_change", "§6§l»§r §eClique ici pour changer"));

            return itemBuilder.toItemStack();
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
            PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player.getUniqueId());
            int pingRange = profileData.getSettings().getPingRange();
            boolean prime = practiceProfile.hasPrime(player);
            boolean lite = practiceProfile.hasLite(player);

            int nextPingRange = -1;

            if (!lite) {
                player.playSound(player.getLocation(), Sound.VILLAGER_NO, 1f, 1f);
                return;
            }

            if (!prime) {
                if (pingRange == 100) {
                    nextPingRange = 101;
                } else {
                    nextPingRange = 100;
                }
            }

            if (nextPingRange == -1) {
                for (Pair<Integer, Boolean> pingRangePair : PING_RANGES) {
                    int ping = pingRangePair.key();

                    if (ping < pingRange) {
                        nextPingRange = ping;
                        break;
                    }
                }
            }

            if (nextPingRange == -1) {
                nextPingRange = 101;
            }

            profileData.getSettings().setPingRange(nextPingRange);
            practiceEngine.getProfileHandler().saveProfileData(profileData);
            player.playSound(player.getLocation(), Sound.ORB_PICKUP, 1f, 1f);
        }
    }

    private class LobbyVisibilityButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
            boolean lobbyVisibility = profileData.getSettings().isLobbyVisibility();
            return new ItemBuilder(Material.INK_SACK).setDurability(lobbyVisibility ? 10 : 1)
                    .setName(CC.translateOrDefault(player, "settings_lobby_visibility_title", "§6§lVisibilité des Joueurs"))
                    .setLore(
                            CC.translateOrDefault(player, "settings_lobby_visibility_lore_1", "§7Permet de modifier la visibilité"),
                            CC.translateOrDefault(player, "settings_lobby_visibility_lore_2", "§7des joueurs dans le lobby."),
                            " ",
                            " " + (lobbyVisibility ? "§2" : "§8") + "▪" + (lobbyVisibility ? "§a" : "§7") + " " + CC.translateOrDefault(player, "settings_enabled", "Visibles"),
                            " " + (!lobbyVisibility ? "§4" : "§8") + "▪" + (!lobbyVisibility ? "§c" : "§7") + " " + CC.translateOrDefault(player, "settings_disabled", "Invisibles"),
                            " ",
                            CC.translateOrDefault(player, "settings_click_to_change", "§6§l»§r §eClique ici pour changer")
                    ).toItemStack();
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
            profileData.getSettings().setLobbyVisibility(!profileData.getSettings().isLobbyVisibility());
            practiceEngine.getProfileHandler().saveProfileData(profileData);
            player.playSound(player.getLocation(), Sound.ORB_PICKUP, 1f, 1f);

            PracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player);
            if (practiceProfile.isInLobby()) {
                for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                    if (profileData.getSettings().isLobbyVisibility()) {
                        player.showPlayer(onlinePlayer);
                    } else {
                        player.hidePlayer(onlinePlayer);
                    }
                }
            }
        }
    }

    private class PartyInvitesButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
            boolean partyInvites = profileData.getSettings().isDisabledPartyInvites();
            return new ItemBuilder(Material.FIREWORK)
                    .setName(CC.translateOrDefault(player, "settings_party_invites_title", "§6§lInvitations de Party"))
                    .setLore(
                            CC.translateOrDefault(player, "settings_party_invites_lore_1", "§7Permet de modifier vos"),
                            CC.translateOrDefault(player, "settings_party_invites_lore_2", "§7invitations de party."),
                            " ",
                            " " + (!partyInvites ? "§8" : "§2") + "▪" + (!partyInvites ? "§7" : "§a") + " " + CC.translateOrDefault(player, "settings_enabled", "Activés"),
                            " " + (partyInvites ? "§8" : "§4") + "▪" + (partyInvites ? "§7" : "§c") + " " + CC.translateOrDefault(player, "settings_disabled", "Désactivés"),
                            " ",
                            CC.translateOrDefault(player, "settings_click_to_change", "§6§l»§r §eClique ici pour changer")
                    ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
            profileData.getSettings().setDisabledPartyInvites(!profileData.getSettings().isDisabledPartyInvites());
            practiceEngine.getProfileHandler().saveProfileData(profileData);
            player.playSound(player.getLocation(), Sound.ORB_PICKUP, 1f, 1f);
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    private class HighestEloButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
            boolean highestElo = profileData.getSettings().isDisabledPeakEloInTabElo();
            return new ItemBuilder(Material.ENDER_PEARL)
                    .setName(CC.translateOrDefault(player, "settings_highest_elo_title", "§6§lPeak Elo"))
                    .setLore(
                            CC.translateOrDefault(player, "settings_highest_elo_lore_1", "§7Permet de modifier l'affichage"),
                            CC.translateOrDefault(player, "settings_highest_elo_lore_2", "§7de votre plus haut élo dans"),
                            CC.translateOrDefault(player, "settings_highest_elo_lore_3", "§7le tab en affichage élo."),
                            " ",
                            " " + (!highestElo ? "§8" : "§2") + "▪" + (!highestElo ? "§7" : "§a") + " " + CC.translateOrDefault(player, "settings_enabled", "Activés"),
                            " " + (highestElo ? "§8" : "§4") + "▪" + (highestElo ? "§7" : "§c") + " " + CC.translateOrDefault(player, "settings_disabled", "Désactivés"),
                            " ",
                            CC.translateOrDefault(player, "settings_click_to_change", "§6§l»§r §eClique ici pour changer")
                    ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
            profileData.getSettings().setDisabledPeakEloInTabElo(!profileData.getSettings().isDisabledPeakEloInTabElo());
            practiceEngine.getProfileHandler().saveProfileData(profileData);
            player.playSound(player.getLocation(), Sound.ORB_PICKUP, 1f, 1f);
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    private class TitlesButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
            boolean titles = profileData.getSettings().isDisabledTitles();
            return new ItemBuilder(Material.GOLD_RECORD)
                    .setName(CC.translateOrDefault(player, "settings_titles_title", "§6§lTitres"))
                    .setLore(
                            CC.translateOrDefault(player, "settings_titles_lore_1", "§7Permet de modifier l'affichage"),
                            CC.translateOrDefault(player, "settings_titles_lore_2", "§7des titles."),
                            " ",
                            " " + (!titles ? "§8" : "§2") + "▪" + (!titles ? "§7" : "§a") + " " + CC.translateOrDefault(player, "settings_enabled", "Activés"),
                            " " + (titles ? "§8" : "§4") + "▪" + (titles ? "§7" : "§c") + " " + CC.translateOrDefault(player, "settings_disabled", "Désactivés"),
                            " ",
                            CC.translateOrDefault(player, "settings_click_to_change", "§6§l»§r §eClique ici pour changer")
                    ).hideItemFlags().toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
            profileData.getSettings().setDisabledTitles(!profileData.getSettings().isDisabledTitles());
            practiceEngine.getProfileHandler().saveProfileData(profileData);
            player.playSound(player.getLocation(), Sound.ORB_PICKUP, 1f, 1f);
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    private class BlockHitSoundButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
            boolean blockHitSound = profileData.getSettings().isBlockHitSounds();
            return new ItemBuilder(Material.ANVIL)
                    .setName(CC.translateOrDefault(player, "settings_block_hit_sound_title", "§6§lSons du Block Hit"))
                    .setLore(
                            CC.translateOrDefault(player, "settings_block_hit_sound_lore_1", "§7Permet d'activer ou de"),
                            CC.translateOrDefault(player, "settings_block_hit_sound_lore_2", "§7désactiver les sons du block hit."),
                            " ",
                            " " + (!blockHitSound ? "§8" : "§2") + "▪" + (!blockHitSound ? "§7" : "§a") + " " + CC.translateOrDefault(player, "settings_enabled", "Activés"),
                            " " + (blockHitSound ? "§8" : "§4") + "▪" + (blockHitSound ? "§7" : "§c") + " " + CC.translateOrDefault(player, "settings_disabled", "Désactivés"),
                            " ",
                            CC.translateOrDefault(player, "settings_click_to_change", "§6§l»§r §eClique ici pour changer")
                    ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
            profileData.getSettings().setBlockHitSounds(!profileData.getSettings().isBlockHitSounds());
            practiceEngine.getProfileHandler().saveProfileData(profileData);
            player.playSound(player.getLocation(), Sound.ORB_PICKUP, 1f, 1f);
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    private class RankPrefixButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
            boolean rankPrefix = profileData.getSettings().isRankPrefix();
            return new ItemBuilder(Material.NAME_TAG)
                    .setName(CC.translateOrDefault(player, "settings_rank_prefix_title", "§6§lPrefix de Grade"))
                    .setLore(
                            CC.translateOrDefault(player, "settings_rank_prefix_lore_1", "§7Permet d'activer ou de"),
                            CC.translateOrDefault(player, "settings_rank_prefix_lore_2", "§7désactiver le prefix de grade."),
                            " ",
                            " " + (!rankPrefix ? "§8" : "§2") + "▪" + (!rankPrefix ? "§7" : "§a") + " " + CC.translateOrDefault(player, "settings_enabled", "Activés"),
                            " " + (rankPrefix ? "§8" : "§4") + "▪" + (rankPrefix ? "§7" : "§c") + " " + CC.translateOrDefault(player, "settings_disabled", "Désactivés"),
                            " ",
                            CC.translateOrDefault(player, "settings_click_to_change", "§6§l»§r §eClique ici pour changer")
                    ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            ProfileData profileData = practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            if (profile.getRanks().hasPermission(RankWeight.STAFF)) {
                player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "settings_rank_prefix_no_change", "§cVous ne pouvez pas changer le prefix de grade si vous êtes staff."));
                return;
            }

            profileData.getSettings().setRankPrefix(!profileData.getSettings().isRankPrefix());
            practiceEngine.getProfileHandler().saveProfileData(profileData);
            player.playSound(player.getLocation(), Sound.ORB_PICKUP, 1f, 1f);
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }
}
