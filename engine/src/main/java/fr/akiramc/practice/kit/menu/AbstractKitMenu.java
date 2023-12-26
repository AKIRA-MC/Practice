package fr.akiramc.practice.kit.menu;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.reduced.ReducedPaginatedMenu;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.practice.Practice;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.kit.Kit;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public abstract class AbstractKitMenu extends ReducedPaginatedMenu {
    protected final PracticeEngine practiceEngine;
    private final Menu oldMenu;

    @Override
    public String getPrePaginatedTitle(Player p0) {
        return "Séléction de kit";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player p0) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (Kit kit : practiceEngine.getKitHandler().getKits()) {
            if (this.isValid(kit)) {
                buttons.put(buttons.size(), new KitButton(kit));
            }
        }

        return buttons;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @Override
    public int getGlassColor() {
        return 4;
    }

    @Override
    public boolean hasHeader() {
        return false;
    }

    public abstract boolean isShowKitPlayers();

    public abstract boolean isValid(Kit kit);

    public abstract void onClick(Player player, Kit kit);

    @RequiredArgsConstructor
    private class KitButton extends Button {
        private final Kit kit;

        @Override
        public ItemStack getItem(Player player) {
            int playingSize = kit.getPlayingSize();

            List<String> lore = new ArrayList<>(/*formatLineList(kit.getDescription())*/);
            if (isShowKitPlayers()) {
                lore.add(" §8» §7En Fight : §e" + playingSize);
                lore.add(" §8» §7En Queue  : §e" + 0);
                lore.add(" ");
            }
            lore.add("§6§l» §eSélectionner ce kit");

            return new ItemBuilder(kit.getIconStack()).setName("§6§l" + kit.getName()).setAmount(isShowKitPlayers() ? playingSize : 1)
                    .setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            onClick(player, kit);
        }

        public List<String> formatLineList(String line) {
            List<String> formattedLine = new ArrayList<>();
            String[] words = line.split(" ");
            int currentChar = 0;

            StringBuilder currentLine = new StringBuilder();
            for (String word : words) {
                int length = word.replaceAll("§.", "").length();

                if (currentChar + length > 35) {
                    formattedLine.add(currentLine.toString());
                    currentLine = new StringBuilder();
                    currentChar = 0;
                }
                currentLine.append(word).append(" ");
                currentChar += length + 1;
            }

            formattedLine.add(currentLine.toString());
            return formattedLine;
        }
    }
}
