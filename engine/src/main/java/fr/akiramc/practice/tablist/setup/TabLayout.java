package fr.akiramc.practice.tablist.setup;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.protocol.player.GameMode;
import com.github.retrooper.packetevents.protocol.player.TextureProperty;
import com.github.retrooper.packetevents.protocol.player.UserProfile;
import com.github.retrooper.packetevents.util.adventure.AdventureSerializer;
import com.github.retrooper.packetevents.wrapper.PacketWrapper;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPlayerInfo;
import com.viaversion.viaversion.api.Via;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import fr.akiramc.bukkit.util.Skin;
import fr.akiramc.practice.profile.data.ProfileData;
import fr.akiramc.practice.tablist.TabEntry;
import fr.akiramc.practice.tablist.TablistHandler;
import fr.akiramc.practice.tablist.utils.StringUtils;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import lombok.Getter;
import lombok.extern.log4j.Log4j2;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.*;

@Getter
@Log4j2
public class TabLayout {
    public static final Skin DEFAULT_SKIN = new Skin(
            "eyJ0aW1lc3RhbXAiOjE0MTEyNjg3OTI3NjUsInByb2ZpbGVJZCI6IjNmYmVjN2RkMGE1ZjQwYmY5ZDExODg1YTU0NTA3MTEyIiwicHJvZmlsZU5hbWUiOiJsYXN" +
                    "0X3VzZXJuYW1lIiwidGV4dHVyZXMiOnsiU0tJTiI6eyJ1cmwiOiJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzg0N2I1Mjc5OTg0NjUx" +
                    "NTRhZDZjMjM4YTFlM2MyZGQzZTMyOTY1MzUyZTNhNjRmMzZlMTZhOTQwNWFiOCJ9fX0=",
            "u8sG8tlbmiekrfAdQjy4nXIcCfNdnUZzXSx9BE1X5K27NiUvE1dDNIeBBSPdZzQG1kHGijuokuHPdNi/KXHZkQM7OJ4aCu5JiUoOY28uz3wZhW4D+KG3dH4e" +
                    "i5ww2KwvjcqVL7LFKfr/ONU5Hvi7MIIty1eKpoGDYpWj3WjnbN4ye5Zo88I2ZEkP1wBw2eDDN4P3YEDYTumQndcbXFPuRRTntoGdZq3N5EBKfDZxlw4L3pgkcS" +
                    "LU5rWkd5UH4ZUOHAP/VaJ04mpFLsFXzzdU4xNZ5fthCwxwVBNLtHRWO26k/qcVBzvEXtKGFJmxfLGCzXScET/OjUBak/JEkkRG2m+kpmBMgFRNtjyZgQ1w08U6" +
                    "HHnLTiAiio3JswPlW5v56pGWRHQT5XWSkfnrXDalxtSmPnB5LmacpIImKgL8V9wLnWvBzI7SHjlyQbbgd+kUOkLlu7+717ySDEJwsFJekfuR6N/rpcYgNZYrxD" +
                    "we4w57uDPlwNL6cJPfNUHV7WEbIU1pMgxsxaXe8WSvV87qLsR7H06xocl2C0JFfe2jZR4Zh3k9xzEnfCeFKBgGb4lrOWBu1eDWYgtKV67M2Y+B3W5pjuAjwAxn" +
                    "0waODtEn/3jKPbc/sxbPvljUCw65X+ok0UUN1eOwXV5l2EGzn05t3Yhwq19/GxARg63ISGE8CKw="
    );
    public static String[] TAB_NAMES = new String[80];

    private final TablistHandler tablistHandler;

    private final Map<Integer, TabEntryInfo> entryMapping = new Int2ObjectArrayMap<>();

    private final int mod;
    private final int maxEntries;

    private final Player player;

    private final Scoreboard scoreboard;

    public TabLayout(TablistHandler tablistHandler, Player player) {
        this.tablistHandler = tablistHandler;
        this.mod = isLegacyClient(player) ? 3 : 4;
        this.maxEntries = isLegacyClient(player) ? 60 : 80;
        this.player = player;

        if (tablistHandler.isHook() || !(player.getScoreboard() == Bukkit.getScoreboardManager().getMainScoreboard())) {
            this.scoreboard = player.getScoreboard();
        } else {
            this.scoreboard = Bukkit.getScoreboardManager().getNewScoreboard();
        }

        player.setScoreboard(this.scoreboard);
    }

    public void create() {
        boolean legacy = isLegacyClient(player);
        for (int i = 0; i < (legacy ? 60 : 80); i++) {
            UserProfile profile = createProfile(TAB_NAMES[i] + i);
            TabEntryInfo entryInfo = new TabEntryInfo(profile);

            WrapperPlayServerPlayerInfo playerInfo = new WrapperPlayServerPlayerInfo(WrapperPlayServerPlayerInfo.Action.ADD_PLAYER, List.of(
                    new WrapperPlayServerPlayerInfo.PlayerData(Component.text(TAB_NAMES[i]), profile, GameMode.SURVIVAL, -1)
            ));
            sendPacket(playerInfo);

            entryMapping.put(i, entryInfo);
        }
        refresh();
    }

    private UserProfile createProfile(String name) {
        return new UserProfile(UUID.randomUUID(), name, List.of(new TextureProperty("textures", DEFAULT_SKIN.getValue(), DEFAULT_SKIN.getSignature())));
    }

    public void refresh() {
        ProfileData profileData = tablistHandler.getPracticeEngine().getProfileHandler().getProfileData(player.getUniqueId());
        boolean enabled = profileData.getSettings().isEloTab();
        boolean rendered = !entryMapping.isEmpty();

        if (!enabled) {
            if (rendered) {
                removeAll();
                destroy();
            }
            return;
        }

        if (!rendered) {
            List<WrapperPlayServerPlayerInfo.PlayerData> playerData = new ArrayList<>();
            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                Profile profile = API.getProfileHandler().getProfile(onlinePlayer.getUniqueId());
                UserProfile userProfile = new UserProfile(onlinePlayer.getUniqueId(), onlinePlayer.getName(), List.of(
                        new TextureProperty("textures", profile.getDisplayTextureValue(), profile.getDisplayTextureSignature())
                ));
                playerData.add(new WrapperPlayServerPlayerInfo.PlayerData(null, userProfile, GameMode.SURVIVAL, -1));
            }

            WrapperPlayServerPlayerInfo removePlayerInfo = new WrapperPlayServerPlayerInfo(WrapperPlayServerPlayerInfo.Action.REMOVE_PLAYER, playerData);
            sendPacket(removePlayerInfo);

            create();

            WrapperPlayServerPlayerInfo addPlayerInfo = new WrapperPlayServerPlayerInfo(WrapperPlayServerPlayerInfo.Action.ADD_PLAYER, playerData);
            sendPacket(addPlayerInfo);
            return;
        }

        boolean legacy = isLegacyClient(player);
        Map<Integer, TabEntry> entries = tablistHandler.getAdapter().getLines(player).stream().collect(HashMap::new, (map, tabEntry) -> {
            int x = tabEntry.getX();
            int y = tabEntry.getY();
            if (x >= 3 && legacy) {
                return;
            }

            int index = y * mod + x;
            if (index < maxEntries) {
                map.put(index, tabEntry);
            }
        }, Map::putAll);

        for (int index = 0; index < maxEntries; index++) {
            TabEntryInfo entryInfo = entryMapping.get(index);
            if (entryInfo == null) {
                continue;
            }

            TabEntry tabEntry = entries.get(index);
            String newText;
            if (tabEntry == null) {
                newText = "";
            } else {
                newText = tabEntry.getText();
            }

            if (legacy) {
                String[] splitString = StringUtils.split(newText);

                String prefix = splitString[0];
                String suffix = splitString[1];

                String displayName = getTeamAt(index);
                String team = "$" + displayName;

                Scoreboard scoreboard = player.getScoreboard();
                Team bukkitTeam = scoreboard.getTeam(team);

                if (bukkitTeam == null) {
                    bukkitTeam = scoreboard.registerNewTeam(team);
                    bukkitTeam.addEntry(displayName);
                }

                if (!(bukkitTeam.getPrefix().equals(prefix) && bukkitTeam.getSuffix().equals(suffix))) {
                    bukkitTeam.setPrefix(prefix);
                    bukkitTeam.setSuffix(!suffix.isEmpty() ? suffix : "");
                }
            } else {
                if (entryInfo.getPlayerData() != null && entryInfo.getPlayerData().getDisplayName() != null &&
                        entryInfo.getPlayerData().getDisplayName().equals(Component.text(TAB_NAMES[index] + newText))) {
                    continue;
                }
                WrapperPlayServerPlayerInfo.PlayerData playerData = new WrapperPlayServerPlayerInfo.PlayerData(Component.text(TAB_NAMES[index] + newText),
                        entryInfo.getProfile(), GameMode.SURVIVAL, -1);
                entryInfo.setPlayerData(playerData);
                WrapperPlayServerPlayerInfo playerInfo = new WrapperPlayServerPlayerInfo(WrapperPlayServerPlayerInfo.Action.UPDATE_DISPLAY_NAME,
                        List.of(playerData));
                updateSkin(entryInfo, tabEntry == null ? null : tabEntry.getSkin(), newText);
                sendPacket(playerInfo);
            }
        }
    }

    private void updateSkin(TabEntryInfo info, Skin skin, String text) {
        if (skin == null) {
            skin = DEFAULT_SKIN;
        }

        Skin lastSkin = info.getSkin();
        if (skin.equals(lastSkin)) {
            return;
        }

        info.setSkin(skin);

        UserProfile userProfile = info.getProfile();
        TextureProperty textureProperty = new TextureProperty("textures", skin.getValue(), skin.getSignature());
        userProfile.setTextureProperties(Collections.singletonList(textureProperty));

        int ping = info.getPing();

        WrapperPlayServerPlayerInfo.PlayerData data = new WrapperPlayServerPlayerInfo.PlayerData(
                !isLegacyClient(player) ? AdventureSerializer.fromLegacyFormat(text) : null,
                userProfile,
                GameMode.SURVIVAL,
                ping
        );

        PacketWrapper<?> playerInfoAdd = new WrapperPlayServerPlayerInfo(WrapperPlayServerPlayerInfo.Action.ADD_PLAYER, data);
        this.sendPacket(playerInfoAdd);

    }

    public void removeAll() {
        List<WrapperPlayServerPlayerInfo.PlayerData> playerData = new ArrayList<>();
        for (int i = 0; i < maxEntries; i++) {
            TabEntryInfo entryInfo = entryMapping.get(i);
            if (entryInfo == null) {
                continue;
            }

            if (entryInfo.getPlayerData() != null) {
                playerData.add(entryInfo.getPlayerData());
            } else {
                playerData.add(new WrapperPlayServerPlayerInfo.PlayerData(null, entryInfo.getProfile(), GameMode.SURVIVAL, -1));
            }
        }

        WrapperPlayServerPlayerInfo playerInfo = new WrapperPlayServerPlayerInfo(WrapperPlayServerPlayerInfo.Action.REMOVE_PLAYER, playerData);
        sendPacket(playerInfo);
    }

    private void sendPacket(PacketWrapper<?> packetWrapper) {
        if (player == null) {
            return; // Null Safety
        }

        PacketEvents.getAPI().getPlayerManager().sendPacket(player, packetWrapper);
    }

    public String getTeamAt(int index) {
        return TAB_NAMES[index];
    }

    public boolean isLegacyClient(Player player) {
        return Via.getAPI().getPlayerProtocolVersion(player).olderThan(ProtocolVersion.v1_8);
    }

    static {
        for (int i = 0; i < TAB_NAMES.length; i++) {
            int x = i % 4;
            int y = i / 4;
            String name = "§0§" + x
                    + (y > 9 ? "§" + String.valueOf(y).toCharArray()[0]
                    + "§" + String.valueOf(y).toCharArray()[1] :
                    "§0§" + String.valueOf(y).toCharArray()[0])
                    + ChatColor.RESET;
            TAB_NAMES[i] = name;
        }
    }

    public void destroy() {
        entryMapping.clear();
    }
}