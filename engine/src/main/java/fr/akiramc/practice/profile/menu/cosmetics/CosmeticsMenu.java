package fr.akiramc.practice.profile.menu.cosmetics;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.defaults.ConfirmationMenu;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.player.menu.shop.ShopMenu;
import fr.akiramc.bukkit.player.menu.shop.ShopMenuType;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.profile.EnginePracticeProfile;
import fr.akiramc.practice.profile.cosmetics.BlockTrail;
import fr.akiramc.practice.profile.cosmetics.KillEffect;
import fr.akiramc.practice.profile.cosmetics.Pet;
import fr.akiramc.practice.profile.data.EngineProfileData;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

public class CosmeticsMenu extends PaginatedMenu {
    private final PracticeEngine practiceEngine;

    private CosmeticType cosmeticType = CosmeticType.KILL_EFFECTS;

    public CosmeticsMenu(PracticeEngine practiceEngine, CosmeticType cosmeticType) {
        this.practiceEngine = practiceEngine;
        this.cosmeticType = cosmeticType;
    }

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Cosmetics";
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        int i = 3;
        for (CosmeticType value : CosmeticType.values()) {
            buttons.put(i, new CosmeticTypeButton(value));
            i++;
        }

        return buttons;
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        if (cosmeticType == CosmeticType.KILL_EFFECTS) {
            for (KillEffect value : KillEffect.values()) {
                buttons.put(buttons.size(), new KillEffectsButton(value));
            }
        }

        if (cosmeticType == CosmeticType.PETS) {
            for (Pet value : Pet.values()) {
                buttons.put(buttons.size(), new PetButton(value));
            }
        }

        if (cosmeticType == CosmeticType.BLOCK_TRAILS) {
            for (BlockTrail value : BlockTrail.values()) {
                buttons.put(buttons.size(), new BlockTrailButton(value));
            }
        }

        return buttons;
    }

    @Override
    public int getGlassColor() {
        return cosmeticType.getGlassData();
    }

    @RequiredArgsConstructor
    private class CosmeticTypeButton extends Button {
        private final CosmeticType value;

        @Override
        public ItemStack getItem(Player player) {
            boolean selected = cosmeticType == value;
            ItemBuilder itemBuilder = new ItemBuilder(value.getItemStack().clone()).setName(CC.translate(player, value.getKeyName()) + (selected ? " §a§l✔" : ""))
                    .setLore(CC.translateList(player, "cosmetics_menu_type_lore")).addLoreLine(" ");
            if (selected) {
                itemBuilder.addEnchant(Enchantment.DURABILITY, 1);
            }

            itemBuilder.addLoreLine(CC.translate(player, selected ? "already_selected" : "click_me"));
            return itemBuilder.hideItemFlags().toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            player.playSound(player.getLocation(), Sound.LEVEL_UP, 1f, 2f);
            if (value == cosmeticType) {
                return;
            }

            cosmeticType = value;

            EnginePracticeProfile practiceProfile = practiceEngine.getProfileHandler().getProfile(player);
            practiceProfile.setSelectedCosmeticType(value);
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    @RequiredArgsConstructor
    private class KillEffectsButton extends Button {
        private final KillEffect value;

        @Override
        public ItemStack getItem(Player player) {
            EngineProfileData profileData = (EngineProfileData) practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
            boolean unlocked = profileData.getUnlockedKillEffects().contains(value);
            boolean selected = profileData.getKillEffect() == value;
            ItemBuilder itemBuilder = new ItemBuilder(!unlocked ? Material.INK_SACK : value.getMaterial()).setDurability(!unlocked ? 8 : 0)
                    .setName(value.getName() + (selected ? " §a§l✔" : ""));

            if (unlocked) {
                itemBuilder.addLoreLine(CC.translateOrDefault(player, "cosmetics_killeffect_unlocked_1", "§7Permet d'équiper ce"));
                itemBuilder.addLoreLine(CC.translateOrDefault(player, "cosmetics_killeffect_unlocked_2", "§7kill effect."));
                itemBuilder.addLoreLine(" ");
                if (selected) {
                    itemBuilder.addLoreLine(CC.translate(player, "already_selected"));
                    itemBuilder.addEnchant(Enchantment.DURABILITY, 1);
                } else {
                    itemBuilder.addLoreLine(CC.translateOrDefault(player, "cosmetics_killeffect_click", "§6§l» §eClic pour équiper"));
                }
            } else {
                itemBuilder.addLoreLine(CC.translateOrDefault(player, "cosmetics_killeffect_locked_1", "§cVous devez débloquer ce"));
                itemBuilder.addLoreLine(CC.translateOrDefault(player, "cosmetics_killeffect_locked_2", "§ckill effect pour pouvoir"));
                itemBuilder.addLoreLine(CC.translateOrDefault(player, "cosmetics_killeffect_locked_3", "§cl'utiliser."));
                itemBuilder.addLoreLine(" ");
                itemBuilder.addLoreLine(CC.translate(player, "cosmetics_killeffect_locked_4", String.valueOf(value.getCost())));
                itemBuilder.addLoreLine(" ");
                itemBuilder.addLoreLine(CC.translateOrDefault(player, "cosmetics_killeffect_locked_5", "§6§l» §eClic pour acheter"));
            }

            return itemBuilder.hideItemFlags().toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            EngineProfileData profileData = (EngineProfileData) practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());

            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            if (!profileData.getUnlockedKillEffects().contains(value)) {
                if (profile.getCoins().getCoins() < value.getCost()) {
                    BukkitAPI.getMenuHandler().openMenu(player, new ShopMenu(BukkitEngine.getInstance(), ShopMenuType.COINS, CosmeticsMenu.this));
                    return;
                }

                BukkitAPI.getMenuHandler().openMenu(player, new ConfirmationMenu("Confirm", getItem(player), CosmeticsMenu.this, _ -> {
                    profile.getCoins().setCoins(profile.getCoins().getCoins() - value.getCost());
                    API.getProfileHandler().saveProfile(profile);

                    profileData.getUnlockedKillEffects().add(value);
                    practiceEngine.getProfileHandler().saveProfileData(profileData);
                    player.playSound(player.getLocation(), Sound.LEVEL_UP, 1f, 1f);
                    BukkitAPI.getMenuHandler().openMenu(player, CosmeticsMenu.this);
                }));
                return;
            }

            if (profileData.getKillEffect() == value) {
                return;
            }

            profileData.setKillEffect(value);
            practiceEngine.getProfileHandler().saveProfileData(profileData);
            player.playSound(player.getLocation(), Sound.HORSE_SADDLE, 1f, 1f);
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            EngineProfileData profileData = (EngineProfileData) practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
            return profileData.getUnlockedKillEffects().contains(value);
        }
    }

    @RequiredArgsConstructor
    private class PetButton extends Button {
        private final Pet value;

        @Override
        public ItemStack getItem(Player player) {
            EngineProfileData profileData = (EngineProfileData) practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
            boolean unlocked = profileData.getUnlockedPets().contains(value);
            boolean selected = profileData.getPet() == value;
            ItemStack itemStack = unlocked ? value.getItemStack() : new ItemStack(Material.INK_SACK, 1, (short) 8);
            ItemBuilder itemBuilder = new ItemBuilder(itemStack).setName(value.getName() + (selected ? " §a§l✔" : ""));

            if (unlocked) {
                itemBuilder.addLoreLine(CC.translateOrDefault(player, "cosmetics_pet_unlocked_1", "§7Permet d'équiper ce"));
                itemBuilder.addLoreLine(CC.translateOrDefault(player, "cosmetics_pet_unlocked_2", "§7compagnon."));
                itemBuilder.addLoreLine(" ");
                if (value.isRideable()) {
                    itemBuilder.addLoreLine(CC.translateOrDefault(player, "cosmetics_pet_rideable", "§7Ce compagnon est aussi"));
                    itemBuilder.addLoreLine(CC.translateOrDefault(player, "cosmetics_pet_rideable_2", "§7une §dmonture§7."));
                } else {
                    itemBuilder.addLoreLine(CC.translateOrDefault(player, "cosmetics_pet_not_rideable", "§7Ce compagnon n'est §cpas§7"));
                    itemBuilder.addLoreLine(CC.translateOrDefault(player, "cosmetics_pet_not_rideable_2", "§7une §cmonture§7."));
                }
                itemBuilder.addLoreLine(" ");
                if (selected) {
                    itemBuilder.addLoreLine(CC.translate(player, "already_selected"));
                    itemBuilder.addEnchant(Enchantment.DURABILITY, 1);
                } else {
                    itemBuilder.addLoreLine(CC.translateOrDefault(player, "cosmetics_pet_click", "§6§l» §eClic pour équiper"));
                }
            } else {
                itemBuilder.addLoreLine(CC.translateOrDefault(player, "cosmetics_pet_locked_1", "§cVous devez débloquer ce"));
                itemBuilder.addLoreLine(CC.translateOrDefault(player, "cosmetics_pet_locked_2", "§cpet pour pouvoir l'utiliser."));
                itemBuilder.addLoreLine(" ");
                itemBuilder.addLoreLine(CC.translate(player, "cosmetics_pet_locked_3", String.valueOf(value.getCost())));
                itemBuilder.addLoreLine(" ");
                itemBuilder.addLoreLine(CC.translateOrDefault(player, "cosmetics_pet_locked_4", "§6§l» §eClic pour acheter"));
            }

            return itemBuilder.hideItemFlags().toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            EngineProfileData profileData = (EngineProfileData) practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());

            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            if (!profileData.getUnlockedPets().contains(value)) {
                if (profile.getCoins().getCoins() < value.getCost()) {
                    BukkitAPI.getMenuHandler().openMenu(player, new ShopMenu(BukkitEngine.getInstance(), ShopMenuType.COINS, CosmeticsMenu.this));
                    return;
                }

                BukkitAPI.getMenuHandler().openMenu(player, new ConfirmationMenu("Confirm", getItem(player), CosmeticsMenu.this, _ -> {
                    profile.getCoins().setCoins(profile.getCoins().getCoins() - value.getCost());
                    API.getProfileHandler().saveProfile(profile);

                    profileData.getUnlockedPets().add(value);
                    practiceEngine.getProfileHandler().saveProfileData(profileData);
                    player.playSound(player.getLocation(), Sound.LEVEL_UP, 1f, 1f);
                    BukkitAPI.getMenuHandler().openMenu(player, CosmeticsMenu.this);
                }));
                return;
            }

            if (profileData.getPet() == value) {
                return;
            }

            profileData.setPet(value);
            practiceEngine.getProfileHandler().saveProfileData(profileData);
            player.playSound(player.getLocation(), Sound.HORSE_SADDLE, 1f, 1f);
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            EngineProfileData profileData = (EngineProfileData) practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
            return profileData.getUnlockedPets().contains(value);
        }
    }

    @RequiredArgsConstructor
    private class BlockTrailButton extends Button {
        private final BlockTrail value;

        @Override
        public ItemStack getItem(Player player) {
            EngineProfileData profileData = (EngineProfileData) practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
            boolean unlocked = profileData.getUnlockedBlockTrails().contains(value);
            boolean selected = profileData.getBlockTrail() == value;
            ItemBuilder itemBuilder = new ItemBuilder(!unlocked ? Material.INK_SACK : value == BlockTrail.RAINBOW ? Material.NETHER_STAR : Material.STAINED_GLASS)
                    .setDurability(!unlocked ? 8 : value == BlockTrail.RAINBOW ? 0 : value.getColor().getWoolData())
                    .setName(value.getName() + (selected ? " §a§l✔" : ""));

            if (unlocked) {
                itemBuilder.addLoreLine(CC.translateOrDefault(player, "cosmetics_blocktrail_unlocked_1", "§7Permet d'équiper cette"));
                itemBuilder.addLoreLine(CC.translateOrDefault(player, "cosmetics_blocktrail_unlocked_2", "§7traînée de blocs."));
                itemBuilder.addLoreLine(" ");
                if (selected) {
                    itemBuilder.addLoreLine(CC.translate(player, "already_selected"));
                    itemBuilder.addEnchant(Enchantment.DURABILITY, 1);
                } else {
                    itemBuilder.addLoreLine(CC.translateOrDefault(player, "cosmetics_blocktrail_click", "§6§l» §eClic pour équiper"));
                }
            } else {
                itemBuilder.addLoreLine(CC.translateOrDefault(player, "cosmetics_blocktrail_locked_1", "§cVous devez débloquer cette"));
                itemBuilder.addLoreLine(CC.translateOrDefault(player, "cosmetics_blocktrail_locked_2", "§ctraînée de blocs pour pouvoir"));
                itemBuilder.addLoreLine(CC.translateOrDefault(player, "cosmetics_blocktrail_locked_3", "§cl'utiliser."));
                itemBuilder.addLoreLine(" ");
                itemBuilder.addLoreLine(CC.translate(player, "cosmetics_blocktrail_locked_4", String.valueOf(value.getCost())));
                itemBuilder.addLoreLine(" ");
                itemBuilder.addLoreLine(CC.translateOrDefault(player, "cosmetics_blocktrail_locked_5", "§6§l» §eClic pour acheter"));
            }

            return itemBuilder.hideItemFlags().toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            EngineProfileData profileData = (EngineProfileData) practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());

            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            if (!profileData.getUnlockedBlockTrails().contains(value)) {
                if (profile.getCoins().getCoins() < value.getCost()) {
                    BukkitAPI.getMenuHandler().openMenu(player, new ShopMenu(BukkitEngine.getInstance(), ShopMenuType.COINS, CosmeticsMenu.this));
                    return;
                }

                BukkitAPI.getMenuHandler().openMenu(player, new ConfirmationMenu("Confirm", getItem(player), CosmeticsMenu.this, _ -> {
                    profile.getCoins().setCoins(profile.getCoins().getCoins() - value.getCost());
                    API.getProfileHandler().saveProfile(profile);

                    profileData.getUnlockedBlockTrails().add(value);
                    practiceEngine.getProfileHandler().saveProfileData(profileData);
                    player.playSound(player.getLocation(), Sound.LEVEL_UP, 1f, 1f);
                    BukkitAPI.getMenuHandler().openMenu(player, CosmeticsMenu.this);
                }));
                return;
            }

            if (profileData.getBlockTrail() == value) {
                return;
            }

            profileData.setBlockTrail(value);
            practiceEngine.getProfileHandler().saveProfileData(profileData);
            player.playSound(player.getLocation(), Sound.HORSE_SADDLE, 1f, 1f);
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            EngineProfileData profileData = (EngineProfileData) practiceEngine.getProfileHandler().getProfileData(player.getUniqueId());
            return profileData.getUnlockedBlockTrails().contains(value);
        }
    }
}
