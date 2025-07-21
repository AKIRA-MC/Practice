package fr.akiramc.practice.kit.command;

import fr.akiramc.bukkit.command.annotations.MainCommand;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.annotations.SubCommand;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.EngineKit;
import fr.akiramc.practice.kit.EngineKitHandler;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.match.kits.MatchKit;
import fr.akiramc.practice.profile.EngineProfileHandler;
import fr.akiramc.practice.profile.data.EngineProfileData;
import fr.akiramc.shared.mongo.MongoCollection;
import fr.akiramc.shared.rank.RankWeight;
import lombok.RequiredArgsConstructor;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collection;

@RequiredArgsConstructor
@MainCommand(names = "kit", helpCommand = "help", weight = RankWeight.ADMIN, displayName = "Kits")
public class KitCommand {
    private final PracticeEngine practiceEngine;
    private final EngineKitHandler kitHandler;

    @SubCommand(names = "list", description = "Liste des kits", weight = RankWeight.ADMIN)
    public void kitList(Player player) {
        Collection<Kit> kits = kitHandler.getKits();

        player.sendMessage(CC.translateOrDefault(player, "kit_list_separator", "§7§m-----------------------------------"));
        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "kit_list_total", 
            "Il y a un total de §a{0} §fkits.", String.valueOf(kits.size())));
        player.sendMessage(" ");
        for (Kit kit : kits) {
            boolean valid = kit.getPosition() != -1;
            player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "kit_list_item", 
                "§e{0}{1}", kit.getName(), (valid ? " §a✔" : " §c✗")));
        }
        player.sendMessage(CC.translateOrDefault(player, "kit_list_separator", "§7§m-----------------------------------"));
    }

    @SubCommand(names = "resetkits", description = "Reset le kit des joueurs", weight = RankWeight.ADMIN)
    public void resetKits(Player player, @Param(name = "kit") Kit kit) {
        EngineProfileHandler profileHandler = practiceEngine.getProfileHandler();
        MongoCollection profileCollection = profileHandler.getProfileDataCollection();
        profileCollection.findAll(EngineProfileData.class).subscribe(profileData -> {
            if (profileHandler.getOnlineProfilesData().containsKey(profileData.getUniqueId())) {
                profileData = profileHandler.getOnlineProfilesData().get(profileData.getUniqueId());
            } else if (profileHandler.getProfileDataMap().containsKey(profileData.getUniqueId())) {
                profileData = (EngineProfileData) profileHandler.getProfileDataMap().get(profileData.getUniqueId());
            }

            profileData.getSavedInventories().remove(kit.getName());
            profileHandler.saveProfileData(profileData);
        }, Throwable::printStackTrace, () -> player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "kit_reset_success", "§aLes kits ont été réinitialisés.")));
    }

    @SubCommand(names = "create", description = "Créer un kit", weight = RankWeight.ADMIN)
    public void createKit(Player player, @Param(name = "name") String name, @Param(name = "icon") Material icon,
                          @Param(name = "data", baseValue = "0") int data) {
        if (kitHandler.getKit(name) != null) {
            player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "kit_already_exists", "§cCe kit existe déjà."));
            return;
        }

        EngineKit engineKit = new EngineKit(practiceEngine, name, icon);
        engineKit.setData((short) data);
        kitHandler.addKit(engineKit);
        kitHandler.saveKit(engineKit);

        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "kit_create_success", 
            "Le kit §e{0} §fa été créé avec §asuccès§f.", name));
    }

    @SubCommand(names = "setdescription", description = "Change la description d'un kit", weight = RankWeight.ADMIN)
    public void setDescription(Player player, @Param(name = "name") Kit kit, @Param(name = "description") String description) {
        kit.setDescription(description);
        kitHandler.saveKit(kit);

        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "kit_description_changed", 
            "La description du kit §e{0} §fa été changée avec §asuccès§f.", kit.getName()));
        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "kit_description_preview", 
            "§8[{0}§8]", ChatColor.translateAlternateColorCodes('&', kit.getDescription())));
    }

    @SubCommand(names = "delete", description = "Supprimer un kit", weight = RankWeight.ADMIN)
    public void deleteKit(Player player, @Param(name = "name") Kit kit) {
        kitHandler.removeKit(kit);

        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "kit_delete_success", 
            "Le kit §e{0} §fa été supprimé avec §asuccès§f.", kit.getName()));
    }

    @SubCommand(names = "seticon", description = "Change l'icône d'un kit", weight = RankWeight.ADMIN)
    public void setIcon(Player player, @Param(name = "name") Kit kit, @Param(name = "icon") Material icon) {
        kit.setIcon(icon);
        kitHandler.saveKit(kit);

        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "kit_icon_changed", 
            "L'icône du kit §e{0} §fa été changée avec §asuccès§f.", kit.getName()));
    }

    @SubCommand(names = "toggleranked", description = "Mettre un kit en ranked", weight = RankWeight.ADMIN)
    public void toggleRanked(Player player, @Param(name = "name") Kit kit) {
        kit.setRanked(!kit.isRanked());
        kitHandler.saveKit(kit);

        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "kit_ranked_toggle", 
            "Le kit §e{0} §fa été mis en mode §e{1}§f.", 
            kit.getName(), (kit.isRanked() ? 
                CC.translateOrDefault(player, "kit_ranked_mode", "ranked") : 
                CC.translateOrDefault(player, "kit_unranked_mode", "unranked"))));
    }

    @SubCommand(names = "togglequeue", description = "Mettre un kit en quue", weight = RankWeight.ADMIN)
    public void toggleQueue(Player player, @Param(name = "name") Kit kit) {
        kit.setQueue(!kit.isQueue());
        kitHandler.saveKit(kit);

        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "kit_queue_toggle", 
            "Le kit §e{0} §fa été mis en mode §e{1}§f.", 
            kit.getName(), (kit.isQueue() ? 
                CC.translateOrDefault(player, "kit_queue_mode", "queue") : 
                CC.translateOrDefault(player, "kit_non_queue_mode", "non queue"))));
    }

    @SubCommand(names = "togglenohunger", description = "Mettre un kit en nohunger", weight = RankWeight.ADMIN)
    public void toggleNoHunger(Player player, @Param(name = "name") Kit kit) {
        kit.setNoHunger(!kit.isNoHunger());
        kitHandler.saveKit(kit);

        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "kit_hunger_toggle", 
            "Le kit §e{0} §fa été mis en mode §e{1}§f.", 
            kit.getName(), (kit.isNoHunger() ? 
                CC.translateOrDefault(player, "kit_nohunger_mode", "nohunger") : 
                CC.translateOrDefault(player, "kit_hunger_mode", "hunger"))));
    }

    @SubCommand(names = "toggleshowhealth", description = "Mettre un kit en showhealth", weight = RankWeight.ADMIN)
    public void toggleShowHealth(Player player, @Param(name = "name") Kit kit) {
        kit.setShowHealth(!kit.isShowHealth());
        kitHandler.saveKit(kit);

        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "kit_health_toggle", 
            "Le kit §e{0} §fa été mis en mode §e{1}§f.", 
            kit.getName(), (kit.isShowHealth() ? 
                CC.translateOrDefault(player, "kit_showhealth_mode", "showhealth") : 
                CC.translateOrDefault(player, "kit_nohealth_mode", "nohealth"))));
    }

    @SubCommand(names = "setitems", description = "Change les items d'un kit", weight = RankWeight.ADMIN)
    public void setItems(Player player, @Param(name = "name") Kit kit) {
        kit.setItems(player.getInventory().getContents());
        kitHandler.saveKit(kit);

        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "kit_items_changed", 
            "Les items du kit §e{0} §font été changés avec §asuccès§f.", kit.getName()));
    }

    @SubCommand(names = "setarmor", description = "Change l'armure d'un kit", weight = RankWeight.ADMIN)
    public void setArmor(Player player, @Param(name = "name") Kit kit) {
        kit.setArmor(player.getInventory().getArmorContents());
        kitHandler.saveKit(kit);

        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "kit_armor_changed", 
            "L'armure du kit §e{0} §fa été changée avec §asuccès§f.", kit.getName()));
    }

    @SubCommand(names = "getinv", description = "Recevoir l'inventaire d'un kit", weight = RankWeight.ADMIN)
    public void getInv(Player player, @Param(name = "name") Kit kit) {
        player.getInventory().setContents(kit.getItems());
        player.getInventory().setArmorContents(kit.getArmor());

        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "kit_getinv_success", 
            "Vous avez reçu l'inventaire du kit §e{0}§f.", kit.getName()));
    }

    @SubCommand(names = "togglenaturalregen", description = "Mettre un kit en naturalregen", weight = RankWeight.ADMIN)
    public void toggleNaturalRegen(Player player, @Param(name = "name") Kit kit) {
        kit.setNaturalRegen(!kit.isNaturalRegen());
        kitHandler.saveKit(kit);

        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "kit_regen_toggle", 
            "Le kit §e{0} §fa été mis en mode §e{1}§f.", 
            kit.getName(), (kit.isNaturalRegen() ? 
                CC.translateOrDefault(player, "kit_naturalregen_mode", "naturalregen") : 
                CC.translateOrDefault(player, "kit_nohealth_mode", "nohealth"))));
    }

    @SubCommand(names = "info", description = "Informations sur un kit", weight = RankWeight.ADMIN)
    public void info(Player player, @Param(name = "name") Kit kit) {
        player.sendMessage(CC.translateOrDefault(player, "kit_info_separator", "§7§m-----------------------------------"));
        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "kit_info_name", "§e{0}", kit.getName()));
        player.sendMessage(" ");
        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "kit_info_icon", "§eIcon: §f{0}", kit.getIcon().name()));
        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "kit_info_ranked", "§eRanked: §f{0}", String.valueOf(kit.isRanked())));
        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "kit_info_nohunger", "§eNoHunger: §f{0}", String.valueOf(kit.isNoHunger())));
        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "kit_info_showhealth", "§eShowHealth: §f{0}", String.valueOf(kit.isShowHealth())));
        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "kit_info_items", "§eItems: §f{0}", String.valueOf(kit.getItems().length)));
        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "kit_info_armor", "§eArmor: §f{0}", String.valueOf(kit.getArmor().length)));
        player.sendMessage(CC.translateOrDefault(player, "kit_info_separator", "§7§m-----------------------------------"));
    }

    @SubCommand(names = "togglecrafting", description = "Mettre un kit en craftable", weight = RankWeight.ADMIN)
    public void toggleCrafting(Player player, @Param(name = "name") Kit kit) {
        kit.setCanCraft(!kit.isCanCraft());
        kitHandler.saveKit(kit);

        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "kit_craft_toggle", 
            "Le kit §e{0} §fa été mis en mode §e{1}§f.", 
            kit.getName(), (kit.isCanCraft() ? 
                CC.translateOrDefault(player, "kit_craftable_mode", "craftable") : 
                CC.translateOrDefault(player, "kit_uncraftable_mode", "uncraftable"))));
    }

    @SubCommand(names = "toggleobsidiankill", description = "Mettre un kit en obsidian kill", weight = RankWeight.ADMIN)
    public void toggleObsidianKill(Player player, @Param(name = "name") Kit kit) {
        EngineKit engineKit = (EngineKit) kit;
        engineKit.setObsidianKill(!engineKit.isObsidianKill());
        kitHandler.saveKit(kit);

        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "kit_obsidian_toggle", 
            "Le kit §e{0} §fa été mis en mode §e{1}§f.", 
            kit.getName(), (engineKit.isObsidianKill() ? 
                CC.translateOrDefault(player, "kit_obsidian_kill_mode", "obsidian kill") : 
                CC.translateOrDefault(player, "kit_no_obsidian_kill_mode", "no obsidian kill"))));
    }

    @SubCommand(names = "setheadvalue", description = "Change la valeur de la tête d'un kit", weight = RankWeight.ADMIN)
    public void setHeadValue(Player player, @Param(name = "name") Kit kit, @Param(name = "headValue") String headValue) {
        kit.setHeadValue(headValue);
        kitHandler.saveKit(kit);

        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "kit_headvalue_changed", 
            "La valeur de la tête du kit §e{0} §fa été changée avec §asuccès§f.", kit.getName()));
    }

    @SubCommand(names = "setposition", description = "Change la position d'un kit", weight = RankWeight.ADMIN)
    public void setPosition(Player player, @Param(name = "name") Kit kit, @Param(name = "position") int position) {
        kit.setPosition(position);
        kitHandler.saveKit(kit);

        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "kit_position_changed", 
            "La position du kit §e{0} §fa été changée avec §asuccès§f.", kit.getName()));
    }

    @SubCommand(names = "setcustomdamage", description = "Change les dégâts d'un kit", weight = RankWeight.ADMIN)
    public void setCustomDamage(Player player, @Param(name = "name") Kit kit, @Param(name = "item") Material item, @Param(name = "damage") double damage) {
        kit.getCustomDamages().put(item, damage);
        kitHandler.saveKit(kit);

        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "kit_damage_changed", 
            "Les dégâts de l'item §e{0} §fa été changée avec §asuccès§f.", item.name()));
    }

    @SubCommand(names = "removecustomdamage", description = "Supprime les dégâts d'un kit", weight = RankWeight.ADMIN)
    public void removeCustomDamage(Player player, @Param(name = "name") Kit kit, @Param(name = "item") Material item) {
        kit.getCustomDamages().remove(item);
        kitHandler.saveKit(kit);

        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "kit_damage_removed", 
            "Les dégâts de l'item §e{0} §font été supprimés avec §asuccès§f.", item.name()));
    }

    @SubCommand(names = "getkits", description = "Récupérer la liste de kits", weight = RankWeight.ADMIN)
    public void getKits(Player player, @Param(name = "name") Kit kit) {
        EngineKit engineKit = (EngineKit) kit;

        player.sendMessage(CC.translateOrDefault(player, "kit_matchkits_separator", "§7§m-----------------------------------"));
        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "kit_matchkits_total", 
            "§a{0} §fkits associés à §e{1}", String.valueOf(engineKit.getKits().size()), engineKit.getName()));
        player.sendMessage(" ");
        for (MatchKit matchKit : engineKit.getKits()) {
            player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "kit_matchkit_item", 
                "§e{0}", matchKit.getName()));
        }

        player.sendMessage(CC.translateOrDefault(player, "kit_matchkits_separator", "§7§m-----------------------------------"));
    }

    @SubCommand(names = "addkit", description = "Ajouter un kit à un kit", weight = RankWeight.ADMIN)
    public void addKit(Player player, @Param(name = "name") Kit kit, @Param(name = "matchKit") MatchKit matchKit) {
        EngineKit engineKit = (EngineKit) kit;
        engineKit.getKits().add(matchKit);
        kitHandler.saveKit(engineKit);

        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "kit_matchkit_added", 
            "Le kit §e{0} §fa été ajouté au kit §e{1}§f.", matchKit.getName(), engineKit.getName()));
    }

    @SubCommand(names = "removekit", description = "Supprimer un kit d'un kit", weight = RankWeight.ADMIN)
    public void removeKit(Player player, @Param(name = "name") Kit kit, @Param(name = "matchKit") MatchKit matchKit) {
        EngineKit engineKit = (EngineKit) kit;
        engineKit.getKits().remove(matchKit);
        kitHandler.saveKit(engineKit);

        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "kit_matchkit_removed", 
            "Le kit §e{0} §fa été supprimé du kit §e{1}§f.", matchKit.getName(), engineKit.getName()));
    }

    @SubCommand(names = "setpotioneffects", description = "Change les potions d'un kit", weight = RankWeight.ADMIN)
    public void setPotionEffects(Player player, @Param(name = "name") Kit kit) {
        EngineKit engineKit = (EngineKit) kit;

        engineKit.setPotionEffects(new ArrayList<>(player.getActivePotionEffects()));
        kitHandler.saveKit(kit);

        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "kit_potions_changed", 
            "Les potions du kit §e{0} §fa été changées avec §asuccès§f.", kit.getName()));
    }

    @SubCommand(names = "setmaxmatchminutes", description = "Change le temps max d'un kit", weight = RankWeight.ADMIN)
    public void setMaxMatchMinutes(Player player, @Param(name = "name") Kit kit, @Param(name = "minutes") int minutes) {
        EngineKit engineKit = (EngineKit) kit;

        engineKit.setMaxMatchMinutes(minutes);
        kitHandler.saveKit(kit);

        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "kit_maxmatchminutes_changed",
            "Le temps max du kit §e{0} §fa été changé avec §asuccès§f.", kit.getName()));
    }

    @SubCommand(names = "setknockbackprofile", description = "Change le profil de knockback d'un kit", weight = RankWeight.ADMIN)
    public void setKnockbackProfile(Player player, @Param(name = "name") Kit kit, @Param(name = "profile") String profileName) {
        EngineKit engineKit = (EngineKit) kit;

        engineKit.setKnockbackProfile(profileName);
        kitHandler.saveKit(kit);

        player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "kit_knockbackprofile_changed",
            "Le profil de knockback du kit §e{0} §fa été changé avec §asuccès§f.", kit.getName()));
    }

    @SubCommand(names = "togglestartsit", description = "Toggle start sit for a kit", weight = RankWeight.ADMIN)
    public void toggleStartSit(Player player, @Param(name = "name") Kit kit) {
        EngineKit engineKit = (EngineKit) kit;
        engineKit.setRemoveStartSit(engineKit.isStartSit());
        kitHandler.saveKit(engineKit);

        player.sendMessage("Value is now " + (engineKit.isStartSit()));
    }

    @SubCommand(names = "setunrankedpower", description = "Set unranked power for a kit", weight = RankWeight.ADMIN)
    public void setUnrankedPower(Player player, @Param(name = "name") Kit kit, @Param(name = "power") int power) {
        EngineKit engineKit = (EngineKit) kit;
        engineKit.setUnrankedPower(power);
        kitHandler.saveKit(engineKit);

        player.sendMessage("New value for " + engineKit.getName() + " is " + power);
    }
}
