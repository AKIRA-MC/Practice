//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package fr.akiramc.practice.match.kits.advanced.head;

import com.viaversion.viaversion.api.Via;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

public enum AllStarsHeads {
    EREN(
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmMxNTBiZDIzNmM2MWFiMDU5ZmQ4M2" +
                    "Y4NGVlMTQ2NmQwODIzOWM0MTgyNWI3ZmYyNGFiZDQwMTZjMmU2YTk1YiJ9fX0=",
            new ItemBuilder(Material.INK_SACK).setDurability(15).toItemStack()
    ),
    NATSU(
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZmMwYTYzYmJmZGY1M2VhZDE0ZTA5ZT" +
                    "BjN2UzZTMxY2Y4ZTYzODU0NjhmMWQzMzMyNjViYWViZTI3ZTEwMTlmNSJ9fX0=",
            new ItemStack(Material.MAGMA_CREAM)
    )

    ;

    private final String base;
    private final ItemStack fallback;

    AllStarsHeads(String base, ItemStack fallback) {
        this.base = base;
        this.fallback = fallback;
    }

    public String getBase() {
        return this.base;
    }

    public ItemStack getFallback() {
        return this.fallback;
    }

    public ItemStack createItemStack(@Nullable Player player) {
        return getSafeHead(player);
    }

    public ItemStack getSafeHead(Player player) {
        return player != null && !Via.getAPI().getPlayerProtocolVersion(player).newerThanOrEqualTo(ProtocolVersion.v1_8) ? fallback.clone() :
                (new ItemBuilder(Material.SKULL_ITEM, 1, (byte) SkullType.PLAYER.ordinal())).setTexture(base).toItemStack();
    }
}
