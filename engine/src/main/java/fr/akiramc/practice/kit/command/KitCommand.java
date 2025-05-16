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
@MainCommand(names =
        "kit", description = "Manage kits", helpCommand = "help", weight = RankWeight.ADMIN, displayName = "Kits")
public class KitCommand {
    private final PracticeEngine practiceEngine;
    private final EngineKitHandler kitHandler;

    @SubCommand(names = "list", description = "Liste des kits", weight = RankWeight.ADMIN)
    public void kitList(Player player) {
        Collection<Kit> kits = kitHandler.getKits();

        player.sendMessage("§7§m-----------------------------------");
        player.sendMessage(CC.prefix("Il y a un total de §a" + kits.size() + " §fkits.", CC.AKIRA_PREFIX));
        player.sendMessage(" ");
        for (Kit kit : kits) {
            boolean valid = kit.getPosition() != -1;
            player.sendMessage(CC.prefix("§e" + kit.getName(), CC.AKIRA_PREFIX + " " + (valid ? "§a✔" : "§c✗")));
        }
        player.sendMessage("§7§m-----------------------------------");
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
        }, Throwable::printStackTrace, () -> player.sendMessage(CC.prefix("§aLes kits ont été réinitialisés.", CC.AKIRA_PREFIX)));
    }

    @SubCommand(names = "create", description = "Créer un kit", weight = RankWeight.ADMIN)
    public void createKit(Player player, @Param(name = "name") String name, @Param(name = "icon") Material icon,
                          @Param(name = "data", baseValue = "0") int data) {
        if (kitHandler.getKit(name) != null) {
            player.sendMessage(CC.prefix("§cCe kit existe déjà.", CC.AKIRA_PREFIX));
            return;
        }

        EngineKit engineKit = new EngineKit(practiceEngine, name, icon);
        engineKit.setData((short) data);
        kitHandler.addKit(engineKit);
        kitHandler.saveKit(engineKit);

        player.sendMessage(CC.prefix("Le kit §e" + name + " §fa été créé avec §asuccès§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setdescription", description = "Change la description d'un kit", weight = RankWeight.ADMIN)
    public void setDescription(Player player, @Param(name = "name") Kit kit, @Param(name = "description") String description) {
        kit.setDescription(description);
        kitHandler.saveKit(kit);

        player.sendMessage(CC.prefix("La description du kit §e" + kit.getName() + " §fa été changée avec §asuccès§f.", CC.AKIRA_PREFIX));
        player.sendMessage(CC.prefix("§8[" + ChatColor.translateAlternateColorCodes('&', kit.getDescription()) + "§8]", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "delete", description = "Supprimer un kit", weight = RankWeight.ADMIN)
    public void deleteKit(Player player, @Param(name = "name") Kit kit) {
        kitHandler.removeKit(kit);

        player.sendMessage(CC.prefix("Le kit §e" + kit.getName() + " §fa été supprimé avec §asuccès§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "seticon", description = "Change l'icône d'un kit", weight = RankWeight.ADMIN)
    public void setIcon(Player player, @Param(name = "name") Kit kit, @Param(name = "icon") Material icon) {
        kit.setIcon(icon);
        kitHandler.saveKit(kit);

        player.sendMessage(CC.prefix("L'icône du kit §e" + kit.getName() + " §fa été changée avec §asuccès§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "toggleranked", description = "Mettre un kit en ranked", weight = RankWeight.ADMIN)
    public void toggleRanked(Player player, @Param(name = "name") Kit kit) {
        kit.setRanked(!kit.isRanked());
        kitHandler.saveKit(kit);

        player.sendMessage(CC.prefix("Le kit §e" + kit.getName() + " §fa été mis en mode §e" +
                (kit.isRanked() ? "ranked" : "unranked") + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "togglequeue", description = "Mettre un kit en quue", weight = RankWeight.ADMIN)
    public void toggleQueue(Player player, @Param(name = "name") Kit kit) {
        kit.setQueue(!kit.isQueue());
        kitHandler.saveKit(kit);

        player.sendMessage(CC.prefix("Le kit §e" + kit.getName() + " §fa été mis en mode §e" +
                (kit.isQueue() ? "queue" : "non queue") + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "togglenohunger", description = "Mettre un kit en nohunger", weight = RankWeight.ADMIN)
    public void toggleNoHunger(Player player, @Param(name = "name") Kit kit) {
        kit.setNoHunger(!kit.isNoHunger());
        kitHandler.saveKit(kit);

        player.sendMessage(CC.prefix("Le kit §e" + kit.getName() + " §fa été mis en mode §e" +
                (kit.isNoHunger() ? "nohunger" : "hunger") + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "toggleshowhealth", description = "Mettre un kit en showhealth", weight = RankWeight.ADMIN)
    public void toggleShowHealth(Player player, @Param(name = "name") Kit kit) {
        kit.setShowHealth(!kit.isShowHealth());
        kitHandler.saveKit(kit);

        player.sendMessage(CC.prefix("Le kit §e" + kit.getName() + " §fa été mis en mode §e" +
                (kit.isShowHealth() ? "showhealth" : "nohealth") + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setitems", description = "Change les items d'un kit", weight = RankWeight.ADMIN)
    public void setItems(Player player, @Param(name = "name") Kit kit) {
        kit.setItems(player.getInventory().getContents());
        kitHandler.saveKit(kit);

        player.sendMessage(CC.prefix("Les items du kit §e" + kit.getName() + " §font été changés avec §asuccès§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setarmor", description = "Change l'armure d'un kit", weight = RankWeight.ADMIN)
    public void setArmor(Player player, @Param(name = "name") Kit kit) {
        kit.setArmor(player.getInventory().getArmorContents());
        kitHandler.saveKit(kit);

        player.sendMessage(CC.prefix("L'armure du kit §e" + kit.getName() + " §fa été changée avec §asuccès§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "getinv", description = "Recevoir l'inventaire d'un kit", weight = RankWeight.ADMIN)
    public void getInv(Player player, @Param(name = "name") Kit kit) {
        player.getInventory().setContents(kit.getItems());
        player.getInventory().setArmorContents(kit.getArmor());

        player.sendMessage(CC.prefix("Vous avez reçu l'inventaire du kit §e" + kit.getName() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "togglenaturalregen", description = "Mettre un kit en naturalregen", weight = RankWeight.ADMIN)
    public void toggleNaturalRegen(Player player, @Param(name = "name") Kit kit) {
        kit.setNaturalRegen(!kit.isNaturalRegen());
        kitHandler.saveKit(kit);

        player.sendMessage(CC.prefix("Le kit §e" + kit.getName() + " §fa été mis en mode §e" +
                (kit.isNaturalRegen() ? "naturalregen" : "nohealth") + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "info", description = "Informations sur un kit", weight = RankWeight.ADMIN)
    public void info(Player player, @Param(name = "name") Kit kit) {
        player.sendMessage("§7§m-----------------------------------");
        player.sendMessage(CC.prefix("§e" + kit.getName(), CC.AKIRA_PREFIX));
        player.sendMessage(" ");
        player.sendMessage(CC.prefix("§eIcon: §f" + kit.getIcon().name(), CC.AKIRA_PREFIX));
        player.sendMessage(CC.prefix("§eRanked: §f" + kit.isRanked(), CC.AKIRA_PREFIX));
        player.sendMessage(CC.prefix("§eNoHunger: §f" + kit.isNoHunger(), CC.AKIRA_PREFIX));
        player.sendMessage(CC.prefix("§eShowHealth: §f" + kit.isShowHealth(), CC.AKIRA_PREFIX));
        player.sendMessage(CC.prefix("§eItems: §f" + kit.getItems().length, CC.AKIRA_PREFIX));
        player.sendMessage(CC.prefix("§eArmor: §f" + kit.getArmor().length, CC.AKIRA_PREFIX));
        player.sendMessage("§7§m-----------------------------------");
    }

    @SubCommand(names = "togglecrafting", description = "Mettre un kit en craftable", weight = RankWeight.ADMIN)
    public void toggleCrafting(Player player, @Param(name = "name") Kit kit) {
        kit.setCanCraft(!kit.isCanCraft());
        kitHandler.saveKit(kit);

        player.sendMessage(CC.prefix("Le kit §e" + kit.getName() + " §fa été mis en mode §e" +
                (kit.isCanCraft() ? "craftable" : "uncraftable") + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "toggleobsidiankill", description = "Mettre un kit en obsidian kill", weight = RankWeight.ADMIN)
    public void toggleObsidianKill(Player player, @Param(name = "name") Kit kit) {
        EngineKit engineKit = (EngineKit) kit;
        engineKit.setObsidianKill(!engineKit.isObsidianKill());
        kitHandler.saveKit(kit);

        player.sendMessage(CC.prefix("Le kit §e" + kit.getName() + " §fa été mis en mode §e" +
                (engineKit.isObsidianKill() ? "obsidian kill" : "no obsidian kill") + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setheadvalue", description = "Change la valeur de la tête d'un kit", weight = RankWeight.ADMIN)
    public void setHeadValue(Player player, @Param(name = "name") Kit kit, @Param(name = "headValue") String headValue) {
        kit.setHeadValue(headValue);
        kitHandler.saveKit(kit);

        player.sendMessage(CC.prefix("La valeur de la tête du kit §e" + kit.getName() + " §fa été changée avec §asuccès§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setposition", description = "Change la position d'un kit", weight = RankWeight.ADMIN)
    public void setPosition(Player player, @Param(name = "name") Kit kit, @Param(name = "position") int position) {
        kit.setPosition(position);
        kitHandler.saveKit(kit);

        player.sendMessage(CC.prefix("La position du kit §e" + kit.getName() + " §fa été changée avec §asuccès§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setcustomdamage", description = "Change les dégâts d'un kit", weight = RankWeight.ADMIN)
    public void setCustomDamage(Player player, @Param(name = "name") Kit kit, @Param(name = "item") Material item, @Param(name = "damage") double damage) {
        kit.getCustomDamages().put(item, damage);
        kitHandler.saveKit(kit);

        player.sendMessage(CC.prefix("Les dégâts de l'item §e" + item.name() + " §fa été changée avec §asuccès§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "removecustomdamage", description = "Supprime les dégâts d'un kit", weight = RankWeight.ADMIN)
    public void removeCustomDamage(Player player, @Param(name = "name") Kit kit, @Param(name = "item") Material item) {
        kit.getCustomDamages().remove(item);
        kitHandler.saveKit(kit);

        player.sendMessage(CC.prefix("Les dégâts de l'item §e" + item.name() + " §font été supprimés avec §asuccès§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "getkits", description = "Récupérer la liste de kits", weight = RankWeight.ADMIN)
    public void getKits(Player player, @Param(name = "name") Kit kit) {
        EngineKit engineKit = (EngineKit) kit;

        player.sendMessage("§7§m-----------------------------------");
        player.sendMessage(CC.prefix("§a" + engineKit.getKits().size() + " §fkits associés à §e" + engineKit.getName(), CC.AKIRA_PREFIX));
        player.sendMessage(" ");
        for (MatchKit matchKit : engineKit.getKits()) {
            player.sendMessage(CC.prefix("§e" + matchKit.getName(), CC.AKIRA_PREFIX));
        }

        player.sendMessage("§7§m-----------------------------------");
    }

    @SubCommand(names = "addkit", description = "Ajouter un kit à un kit", weight = RankWeight.ADMIN)
    public void addKit(Player player, @Param(name = "name") Kit kit, @Param(name = "matchKit") MatchKit matchKit) {
        EngineKit engineKit = (EngineKit) kit;
        engineKit.getKits().add(matchKit);
        kitHandler.saveKit(engineKit);

        player.sendMessage(CC.prefix("Le kit §e" + matchKit.getName() + " §fa été ajouté au kit §e" + engineKit.getName() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "removekit", description = "Supprimer un kit d'un kit", weight = RankWeight.ADMIN)
    public void removeKit(Player player, @Param(name = "name") Kit kit, @Param(name = "matchKit") MatchKit matchKit) {
        EngineKit engineKit = (EngineKit) kit;
        engineKit.getKits().remove(matchKit);
        kitHandler.saveKit(engineKit);

        player.sendMessage(CC.prefix("Le kit §e" + matchKit.getName() + " §fa été supprimé du kit §e" + engineKit.getName() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setpotioneffects", description = "Change les potions d'un kit", weight = RankWeight.ADMIN)
    public void setPotionEffects(Player player, @Param(name = "name") Kit kit) {
        EngineKit engineKit = (EngineKit) kit;

        engineKit.setPotionEffects(new ArrayList<>(player.getActivePotionEffects()));
        kitHandler.saveKit(kit);

        player.sendMessage(CC.prefix("Les potions du kit §e" + kit.getName() + " §fa été changées avec §asuccès§f.", CC.AKIRA_PREFIX));
    }
}
